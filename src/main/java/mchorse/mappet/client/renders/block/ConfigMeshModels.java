package mchorse.mappet.client.renders.block;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.blocks.CustomBlockForm;
import mchorse.mappet.api.blocks.CustomContentHelper;
import mchorse.mappet.api.items.CustomItemData;
import mchorse.mappet.api.items.ItemStateDefinition;
import mchorse.mappet.client.CustomBlockPack;
import mchorse.mappet.client.CustomBlockTint;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.renderer.v1.Renderer;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.mesh.Mesh;
import net.fabricmc.fabric.api.renderer.v1.mesh.MeshBuilder;
import net.fabricmc.fabric.api.renderer.v1.mesh.MutableQuadView;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.Baker;
import net.minecraft.client.render.model.ModelBakeSettings;
import net.minecraft.client.render.model.ModelRotation;
import net.minecraft.client.render.model.UnbakedModel;
import net.minecraft.client.render.model.json.ModelOverrideList;
import net.minecraft.client.render.model.json.ModelTransformation;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.client.util.SpriteIdentifier;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.AffineTransformation;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Loads OBJ, Blockbuster limbs and Chameleon geo models for custom blocks and
 * items through Fabric's model resolver. Geometry and atlas sprites are baked
 * once per resource reload; emitting quads only iterates prebuilt arrays.
 */
@Environment(EnvType.CLIENT)
public final class ConfigMeshModels
{
    private static final Identifier BLOCK_ATLAS = SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE;
    private static final Identifier BASE_BLOCK_MODEL = new Identifier("minecraft", "block/block");
    private static final Identifier MISSING_SPRITE = new Identifier("missingno");
    private static final Identifier FALLBACK_SPRITE = new Identifier("mappet", "block/facade");
    private static final Matrix4f IDENTITY = new Matrix4f();

    private ConfigMeshModels() {}

    private record SpriteSlot(Identifier sprite, int tintIndex) {}

    private static final class Descriptor
    {
        final ConfigMesh mesh;
        final SpriteSlot[] slots;
        final Identifier particle;
        final int defaultYaw;
        final boolean blockMode;

        Descriptor(ConfigMesh mesh, SpriteSlot[] slots, Identifier particle, int defaultYaw, boolean blockMode)
        {
            this.mesh = mesh;
            this.slots = slots;
            this.particle = particle;
            this.defaultYaw = defaultYaw;
            this.blockMode = blockMode;
        }
    }

    /** Inventory models for custom item states: they are not registry items, so they must be queued explicitly. */
    public static List<Identifier> extraItemModels()
    {
        List<Identifier> models = new ArrayList<Identifier>();

        if (Mappet.customItems == null)
        {
            return models;
        }

        for (String registryId : Mappet.customItems.getRegisteredRegistryIds())
        {
            CustomItemData data = CustomContentHelper.getItemByRegistryId(registryId);

            if (data == null)
            {
                continue;
            }

            for (int i = 0; i < data.stateDefinitions.size(); i++)
            {
                try
                {
                    models.add(new ModelIdentifier(CustomContentHelper.customItemStateIdentifier(registryId, i), "inventory"));
                }
                catch (Throwable ignored)
                {
                }
            }
        }

        return models;
    }

    /** Fabric model resolver entry point. Returns null so vanilla/config JSON models keep loading normally. */
    public static UnbakedModel resolve(Identifier id)
    {
        if (id == null || !CustomContentHelper.resourceNamespace().equals(id.getNamespace()))
        {
            return null;
        }

        try
        {
            String path = id.getPath();

            if (path.startsWith("block/"))
            {
                Descriptor descriptor = resolveBlock(path.substring("block/".length()));

                return descriptor == null ? null : new MeshUnbakedModel(descriptor);
            }

            if (path.startsWith("item/"))
            {
                Descriptor descriptor = resolveItem(path.substring("item/".length()));

                return descriptor == null ? null : new MeshUnbakedModel(descriptor);
            }
        }
        catch (Throwable ignored)
        {
        }

        return null;
    }

    private static Descriptor resolveBlock(String rest)
    {
        if (Mappet.customBlocks == null)
        {
            return null;
        }

        /* Exact base paths win over the "_top" door suffix so a block named foo_top is never shadowed. */
        for (String registryId : Mappet.customBlocks.getRegisteredRegistryIds())
        {
            if (rest.equals(CustomContentHelper.registryPath(registryId)))
            {
                return describeBlock(registryId, false);
            }
        }

        for (String registryId : Mappet.customBlocks.getRegisteredRegistryIds())
        {
            CustomBlockData data = CustomContentHelper.getBlockByRegistryId(registryId);

            if (data == null || !CustomBlockForm.byName(data.form).isDoor())
            {
                continue;
            }

            if (rest.equals(CustomContentHelper.registryPath(registryId) + "_top"))
            {
                return describeBlock(registryId, true);
            }
        }

        return null;
    }

    private static Descriptor describeBlock(String registryId, boolean upperDoor)
    {
        CustomBlockData data = CustomContentHelper.getBlockByRegistryId(registryId);

        if (data == null || data.model == null || data.model.trim().isEmpty())
        {
            return null;
        }

        ConfigMesh mesh = meshFor(data.model, false);

        if (mesh == null)
        {
            return null;
        }

        CustomBlockForm form = CustomBlockForm.byName(data.form);
        CustomBlockPack.ResolvedModelTextures textures = CustomBlockPack.resolveModelTextures(data, upperDoor);
        SpriteSlot[] slots = blockSlots(textures.faceRefs(), data, upperDoor, false);
        Identifier particle = textureId(textures.particleRef());

        if (particle == null)
        {
            particle = firstSprite(slots);
        }

        return new Descriptor(mesh, slots, particle, CustomBlockPack.customModelDefaultYaw(form), true);
    }

    private static Descriptor resolveItem(String rest)
    {
        if (Mappet.customBlocks != null)
        {
            for (String registryId : Mappet.customBlocks.getRegisteredRegistryIds())
            {
                if (!rest.equals(CustomContentHelper.registryPath(registryId)))
                {
                    continue;
                }

                CustomBlockData data = CustomContentHelper.getBlockByRegistryId(registryId);

                if (data == null || CustomBlockTint.isUsableTexture(data.itemTexture)
                    || data.model == null || data.model.trim().isEmpty())
                {
                    return null;
                }

                ConfigMesh mesh = meshFor(data.model, false);

                if (mesh == null)
                {
                    return null;
                }

                CustomBlockForm form = CustomBlockForm.byName(data.form);
                CustomBlockPack.ResolvedModelTextures textures = CustomBlockPack.resolveModelTextures(data, false);
                SpriteSlot[] slots = blockSlots(textures.faceRefs(), data, false, true);
                Identifier particle = textureId(textures.particleRef());

                if (particle == null)
                {
                    particle = firstSprite(slots);
                }

                return new Descriptor(mesh, slots, particle, CustomBlockPack.customModelDefaultYaw(form), true);
            }
        }

        if (Mappet.customItems == null)
        {
            return null;
        }

        for (String registryId : Mappet.customItems.getRegisteredRegistryIds())
        {
            CustomItemData data = CustomContentHelper.getItemByRegistryId(registryId);

            if (data == null)
            {
                continue;
            }

            String basePath = CustomContentHelper.customItemPath(registryId);
            int stateIndex = rest.equals(basePath) ? -1 : -2;

            if (stateIndex == -2)
            {
                for (int i = 0; i < data.stateDefinitions.size(); i++)
                {
                    if (rest.equals(CustomContentHelper.customItemStatePath(registryId, i)))
                    {
                        stateIndex = i;
                        break;
                    }
                }
            }

            if (stateIndex == -2)
            {
                continue;
            }

            ItemStateDefinition state = stateIndex >= 0 && stateIndex < data.stateDefinitions.size()
                ? data.stateDefinitions.get(stateIndex) : null;
            String type = state != null && state.modelType != null && !state.modelType.isEmpty()
                ? state.modelType : data.modelType;
            String model = state != null && state.model != null && !state.model.isEmpty() ? state.model : data.model;
            String texture = state != null && CustomBlockTint.isUsableTexture(state.texture) ? state.texture : data.texture;

            if (!"custom".equals(CustomItemData.normalizeModelType(type)) || model == null || model.trim().isEmpty())
            {
                return null;
            }

            ConfigMesh mesh = meshFor(model, true);

            if (mesh == null)
            {
                return null;
            }

            Identifier sprite = textureId(CustomBlockPack.modelTextureReference(
                CustomBlockTint.isUsableTexture(texture) ? texture : CustomItemData.DEFAULT_TEXTURE));
            SpriteSlot slot = new SpriteSlot(sprite == null ? FALLBACK_SPRITE : sprite, -1);
            SpriteSlot[] slots = {slot, slot, slot, slot, slot, slot};

            return new Descriptor(mesh, slots, slot.sprite(), 0, false);
        }

        return null;
    }

    private static ConfigMesh meshFor(String model, boolean forItem)
    {
        File file = CustomBlockPack.resolveModelFile(model, forItem);

        if (file == null || !file.isFile())
        {
            return null;
        }

        if (!ConfigMeshParser.isMeshKind(ConfigMeshParser.detect(file)))
        {
            return null;
        }

        return ConfigMeshParser.parseMesh(file);
    }

    private static SpriteSlot[] blockSlots(String[] refs, CustomBlockData data, boolean upperDoor, boolean itemMode)
    {
        SpriteSlot[] slots = new SpriteSlot[6];

        for (int i = 0; i < 6; i++)
        {
            if (refs != null && i < refs.length && refs[i] != null)
            {
                Identifier sprite = textureId(refs[i]);

                if (sprite != null)
                {
                    int tintIndex = faceNeedsTint(data, i, upperDoor, itemMode)
                        ? CustomBlockTint.FACE_TINT_OFFSET + i : -1;

                    slots[i] = new SpriteSlot(sprite, tintIndex);
                }
            }
        }

        return slots;
    }

    private static boolean faceNeedsTint(CustomBlockData data, int sideId, boolean upperDoor, boolean itemMode)
    {
        if (data == null)
        {
            return true;
        }

        Direction side = Direction.byId(sideId);

        if (side == null)
        {
            return true;
        }

        if (CustomBlockTint.isUsableTexture(data.getTexture(side, upperDoor)))
        {
            if (itemMode)
            {
                return data.itemTint;
            }

            return data.tintType != null && !"No tint".equals(data.tintType);
        }

        String block = data.getBlockMaterial(side, upperDoor);

        return block != null && !block.isEmpty() && !"air".equals(block) && !"minecraft:air".equals(block);
    }

    private static Identifier textureId(String ref)
    {
        return ref == null || ref.isEmpty() ? null : Identifier.tryParse(ref);
    }

    private static Identifier firstSprite(SpriteSlot[] slots)
    {
        for (SpriteSlot slot : slots)
        {
            if (slot != null && slot.sprite() != null)
            {
                return slot.sprite();
            }
        }

        return null;
    }

    private static Direction rotateDirection(Direction face, int yaw)
    {
        int steps = (((yaw / 90) % 4) + 4) % 4;

        if (steps == 0 || face == null || face.getAxis().isVertical())
        {
            return face == null ? Direction.NORTH : face;
        }

        int index = switch (face)
        {
            case NORTH -> 0;
            case EAST -> 1;
            case SOUTH -> 2;
            case WEST -> 3;
            default -> 0;
        };

        return switch ((index + steps) % 4)
        {
            case 0 -> Direction.NORTH;
            case 1 -> Direction.EAST;
            case 2 -> Direction.SOUTH;
            default -> Direction.WEST;
        };
    }

    private static Direction nearestDirection(float nx, float ny, float nz)
    {
        float ax = Math.abs(nx);
        float ay = Math.abs(ny);
        float az = Math.abs(nz);

        if (ax == 0F && ay == 0F && az == 0F)
        {
            return Direction.UP;
        }

        if (ax >= ay && ax >= az)
        {
            return nx > 0F ? Direction.EAST : Direction.WEST;
        }

        if (ay >= az)
        {
            return ny > 0F ? Direction.UP : Direction.DOWN;
        }

        return nz > 0F ? Direction.SOUTH : Direction.NORTH;
    }

    /* ------------------------------------------------------------------ */
    /* Unbaked model                                                       */
    /* ------------------------------------------------------------------ */

    private static final class MeshUnbakedModel implements UnbakedModel
    {
        private final Descriptor descriptor;

        MeshUnbakedModel(Descriptor descriptor)
        {
            this.descriptor = descriptor;
        }

        @Override
        public Collection<Identifier> getModelDependencies()
        {
            return Collections.emptyList();
        }

        @Override
        public void setParents(Function<Identifier, UnbakedModel> modelLoader)
        {
        }

        @Override
        public BakedModel bake(Baker baker, Function<SpriteIdentifier, Sprite> textureGetter, ModelBakeSettings settings,
            Identifier modelId)
        {
            Descriptor descriptor = this.descriptor;
            SpriteSlot[] slots = descriptor.slots;
            int fallbackSlotIndex = -1;

            for (int i = 0; i < 6; i++)
            {
                if (slots[i] != null)
                {
                    fallbackSlotIndex = i;
                    break;
                }
            }

            if (fallbackSlotIndex < 0)
            {
                return null;
            }

            Sprite[] sprites = new Sprite[6];
            int[] tints = new int[6];
            Sprite fallbackSprite = this.resolveSprite(textureGetter, slots[fallbackSlotIndex].sprite());

            if (fallbackSprite == null)
            {
                fallbackSprite = this.resolveSprite(textureGetter, MISSING_SPRITE);
            }

            for (int i = 0; i < 6; i++)
            {
                SpriteSlot slot = slots[i];

                if (slot == null)
                {
                    /* Unset faces keep the model visible but untinted instead of borrowing a material tint. */
                    sprites[i] = fallbackSprite;
                    tints[i] = -1;
                }
                else
                {
                    sprites[i] = slot == slots[fallbackSlotIndex] ? fallbackSprite : this.resolveSprite(textureGetter, slot.sprite());
                    tints[i] = slot.tintIndex();
                }

                if (sprites[i] == null)
                {
                    sprites[i] = fallbackSprite != null ? fallbackSprite : this.resolveSprite(textureGetter, MISSING_SPRITE);
                }
            }

            Sprite particle = descriptor.particle == null ? null : this.resolveSprite(textureGetter, descriptor.particle);

            if (particle == null)
            {
                particle = sprites[fallbackSlotIndex];
            }

            ModelTransformation transformation = ModelTransformation.NONE;
            boolean sideLit = true;
            boolean ao = true;

            try
            {
                BakedModel base = baker.bake(BASE_BLOCK_MODEL, ModelRotation.X0_Y0);

                if (base != null)
                {
                    transformation = base.getTransformation();
                    sideLit = base.isSideLit();
                    ao = base.useAmbientOcclusion();
                }
            }
            catch (Throwable ignored)
            {
            }

            Matrix4f rotation = null;

            if (settings != null && settings.getRotation() != null)
            {
                AffineTransformation affine = settings.getRotation();
                Matrix4f matrix = affine.getMatrix();

                if (matrix != null && !IDENTITY.equals(matrix))
                {
                    rotation = new Matrix4f(matrix);
                }
            }

            List<ConfigMesh.Quad> meshQuads = descriptor.mesh.quads;
            PreparedQuad[] prepared = new PreparedQuad[meshQuads.size()];
            List<BakedQuad> bakedQuads = new ArrayList<BakedQuad>(meshQuads.size());
            int count = 0;

            for (ConfigMesh.Quad quad : meshQuads)
            {
                Direction slotDir = descriptor.blockMode
                    ? rotateDirection(quad.face(), descriptor.defaultYaw) : Direction.UP;
                int slotIndex = descriptor.blockMode ? slotDir.getId() : 0;
                Sprite sprite = sprites[slotIndex];
                int tint = tints[slotIndex];

                if (sprite == null)
                {
                    continue;
                }

                PreparedQuad pq = new PreparedQuad();

                for (int i = 0; i < 4; i++)
                {
                    ConfigMesh.Vertex v = quad.vertices()[i];
                    float x = v.x();
                    float y = v.y();
                    float z = v.z();

                    if (rotation != null)
                    {
                        Vector3f pos = rotation.transformPosition(new Vector3f(x - 0.5F, y - 0.5F, z - 0.5F));
                        x = pos.x + 0.5F;
                        y = pos.y + 0.5F;
                        z = pos.z + 0.5F;
                    }

                    pq.set(i, x, y, z, v.u(), v.v());
                }

                Direction face = quad.face();

                if (rotation != null)
                {
                    Vector3f normal = new Vector3f(
                        face.getOffsetX(), face.getOffsetY(), face.getOffsetZ());
                    Vector3f origin = new Vector3f();
                    rotation.transformPosition(origin);
                    rotation.transformPosition(normal);
                    normal.sub(origin);
                    face = nearestDirection(normal.x, normal.y, normal.z);
                }

                pq.face = face;
                pq.sprite = sprite;
                pq.tint = tint;
                pq.cullFace = boundaryCullFace(pq, face);
                pq.baked = buildBakedQuad(pq, sprite, tint, face);
                prepared[count++] = pq;
                bakedQuads.add(pq.baked);
            }

            if (count == 0)
            {
                return null;
            }

            if (count != prepared.length)
            {
                PreparedQuad[] trimmed = new PreparedQuad[count];
                System.arraycopy(prepared, 0, trimmed, 0, count);
                prepared = trimmed;
            }

            Mesh mesh = buildFabricMesh(prepared, count);

            return new MeshBakedModel(prepared, bakedQuads, mesh, particle, transformation, sideLit, ao);
        }

        private static Mesh buildFabricMesh(PreparedQuad[] quads, int count)
        {
            try
            {
                Renderer renderer = RendererAccess.INSTANCE.getRenderer();

                if (renderer == null)
                {
                    return null;
                }

                MeshBuilder builder = renderer.meshBuilder();
                QuadEmitter emitter = builder.getEmitter();

                for (int q = 0; q < count; q++)
                {
                    PreparedQuad quad = quads[q];

                    for (int i = 0; i < 4; i++)
                    {
                        emitter.pos(i, quad.x[i], quad.y[i], quad.z[i]).uv(i, quad.u[i], quad.v[i]);
                    }

                    emitter.cullFace(quad.cullFace);
                    emitter.nominalFace(quad.face);
                    emitter.spriteBake(quad.sprite, MutableQuadView.BAKE_NORMALIZED);
                    emitter.color(-1, -1, -1, -1);
                    emitter.colorIndex(quad.tint);
                    emitter.emit();
                }

                return builder.build();
            }
            catch (Throwable ignored)
            {
                return null;
            }
        }

        private Sprite resolveSprite(Function<SpriteIdentifier, Sprite> textureGetter, Identifier id)
        {
            if (id == null)
            {
                return null;
            }

            try
            {
                Sprite sprite = textureGetter.apply(new SpriteIdentifier(BLOCK_ATLAS, id));

                if (sprite != null)
                {
                    return sprite;
                }
            }
            catch (Throwable ignored)
            {
            }

            try
            {
                return textureGetter.apply(new SpriteIdentifier(BLOCK_ATLAS, MISSING_SPRITE));
            }
            catch (Throwable ignored)
            {
                return null;
            }
        }

        /** Only quads lying on the matching block boundary can be culled by an opaque neighbour. */
        private static Direction boundaryCullFace(PreparedQuad quad, Direction face)
        {
            final float eps = 1.0E-4F;

            for (int i = 0; i < 4; i++)
            {
                boolean onPlane = switch (face)
                {
                    case DOWN -> Math.abs(quad.y[i]) <= eps;
                    case UP -> Math.abs(quad.y[i] - 1F) <= eps;
                    case NORTH -> Math.abs(quad.z[i]) <= eps;
                    case SOUTH -> Math.abs(quad.z[i] - 1F) <= eps;
                    case WEST -> Math.abs(quad.x[i]) <= eps;
                    case EAST -> Math.abs(quad.x[i] - 1F) <= eps;
                };

                if (!onPlane)
                {
                    return null;
                }
            }

            return face;
        }

        private static BakedQuad buildBakedQuad(PreparedQuad quad, Sprite sprite, int tint, Direction face)
        {
            int[] data = new int[32];

            for (int i = 0; i < 4; i++)
            {
                int offset = i * 8;
                data[offset] = Float.floatToRawIntBits(quad.x[i]);
                data[offset + 1] = Float.floatToRawIntBits(quad.y[i]);
                data[offset + 2] = Float.floatToRawIntBits(quad.z[i]);
                data[offset + 3] = -1;
                data[offset + 4] = Float.floatToRawIntBits(sprite.getFrameU((double) quad.u[i] * 16D));
                data[offset + 5] = Float.floatToRawIntBits(sprite.getFrameV((double) quad.v[i] * 16D));
            }

            return new BakedQuad(data, tint, face, sprite, true);
        }
    }

    /* ------------------------------------------------------------------ */
    /* Baked model                                                         */
    /* ------------------------------------------------------------------ */

    private static final class PreparedQuad
    {
        final float[] x = new float[4];
        final float[] y = new float[4];
        final float[] z = new float[4];
        final float[] u = new float[4];
        final float[] v = new float[4];
        Direction face = Direction.UP;
        Direction cullFace;
        Sprite sprite;
        int tint = -1;
        BakedQuad baked;

        void set(int i, float px, float py, float pz, float pu, float pv)
        {
            this.x[i] = px;
            this.y[i] = py;
            this.z[i] = pz;
            this.u[i] = pu;
            this.v[i] = pv;
        }
    }

    private static final class MeshBakedModel implements BakedModel, FabricBakedModel
    {
        private static final List<BakedQuad> NO_QUADS = Collections.emptyList();

        private final PreparedQuad[] quads;
        private final List<BakedQuad> bakedQuads;
        private final Mesh mesh;
        private final Sprite particle;
        private final ModelTransformation transformation;
        private final boolean sideLit;
        private final boolean ao;

        MeshBakedModel(PreparedQuad[] quads, List<BakedQuad> bakedQuads, Mesh mesh, Sprite particle,
            ModelTransformation transformation, boolean sideLit, boolean ao)
        {
            this.quads = quads;
            this.bakedQuads = bakedQuads;
            this.mesh = mesh;
            this.particle = particle;
            this.transformation = transformation;
            this.sideLit = sideLit;
            this.ao = ao;
        }

        @Override
        public boolean isVanillaAdapter()
        {
            return false;
        }

        @Override
        public void emitBlockQuads(net.minecraft.world.BlockRenderView view, BlockState state,
            net.minecraft.util.math.BlockPos pos, Supplier<Random> randomSupplier, RenderContext context)
        {
            this.emit(context);
        }

        @Override
        public void emitItemQuads(net.minecraft.item.ItemStack stack, Supplier<Random> randomSupplier,
            RenderContext context)
        {
            this.emit(context);
        }

        private void emit(RenderContext context)
        {
            if (this.mesh != null)
            {
                this.mesh.outputTo(context.getEmitter());
                return;
            }

            QuadEmitter emitter = context.getEmitter();
            PreparedQuad[] quads = this.quads;

            for (int q = 0; q < quads.length; q++)
            {
                PreparedQuad quad = quads[q];

                emitter.pos(0, quad.x[0], quad.y[0], quad.z[0]).uv(0, quad.u[0], quad.v[0]);
                emitter.pos(1, quad.x[1], quad.y[1], quad.z[1]).uv(1, quad.u[1], quad.v[1]);
                emitter.pos(2, quad.x[2], quad.y[2], quad.z[2]).uv(2, quad.u[2], quad.v[2]);
                emitter.pos(3, quad.x[3], quad.y[3], quad.z[3]).uv(3, quad.u[3], quad.v[3]);
                /* cullFace(null) clears the nominal face too, so set the nominal face afterwards. */
                emitter.cullFace(quad.cullFace);
                emitter.nominalFace(quad.face);
                emitter.spriteBake(quad.sprite, MutableQuadView.BAKE_NORMALIZED);
                emitter.color(-1, -1, -1, -1);
                emitter.colorIndex(quad.tint);
                emitter.emit();
            }
        }

        @Override
        public List<BakedQuad> getQuads(BlockState state, Direction face, Random random)
        {
            return face == null ? this.bakedQuads : NO_QUADS;
        }

        @Override
        public boolean useAmbientOcclusion()
        {
            return this.ao;
        }

        @Override
        public boolean hasDepth()
        {
            return true;
        }

        @Override
        public boolean isSideLit()
        {
            return this.sideLit;
        }

        @Override
        public boolean isBuiltin()
        {
            return false;
        }

        @Override
        public Sprite getParticleSprite()
        {
            return this.particle;
        }

        @Override
        public ModelTransformation getTransformation()
        {
            return this.transformation;
        }

        @Override
        public ModelOverrideList getOverrides()
        {
            return ModelOverrideList.EMPTY;
        }
    }
}
