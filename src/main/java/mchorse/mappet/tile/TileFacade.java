package mchorse.mappet.tile;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.utils.FacadeSyncQueue;
import mchorse.mappet.utils.NBTUtils;
import net.fabricmc.fabric.api.blockview.v2.RenderDataBlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class TileFacade extends BlockEntity implements RenderDataBlockEntity
{
    /** A face shows either a block material (face of its model) or a direct texture. */
    public record FaceRenderData(BlockState state, Identifier texture, Direction sourceFace) {}
    public record FacadeRenderData(FaceRenderData[] faces, String model, Direction rotationFront, Direction rotationUp) {}

    private final BlockState[] materials = new BlockState[6];
    private final Identifier[] textures = new Identifier[6];
    private final Direction[] sourceFaces = new Direction[6];
    private BlockState dominantMaterial = Blocks.AIR.getDefaultState();
    private String model = "";
    private Identifier sound;
    private BlockSoundGroup soundGroup;
    private Direction facing = Direction.NORTH;
    private boolean locked;
    private String rotationMode = mchorse.mappet.utils.FacadeRotation.NONE;
    private String rotationFront = Direction.NORTH.getName();
    private String rotationUp = Direction.UP.getName();
    private boolean customHitbox;
    private boolean collidable = true;
    private Vec3d hitboxPos1 = Vec3d.ZERO;
    private Vec3d hitboxPos2 = new Vec3d(1, 1, 1);
    private VoxelShape hitboxShape;
    private boolean customTextures;
    private volatile FacadeRenderData renderData;
    private int customRenderMask = -1;
    private int customRenderGeneration = -1;

    /** Client tiles awaiting a coalesced chunk rebuild after a block entity update. */
    private static final Set<TileFacade> PENDING_CLIENT_REFRESH = ConcurrentHashMap.newKeySet();
    private static final AtomicBoolean CLIENT_REFRESH_SCHEDULED = new AtomicBoolean();

    public final Trigger triggerPlace = new Trigger();
    public final Trigger triggerBreak = new Trigger();
    public final Trigger triggerInteract = new Trigger();
    public final Trigger triggerClick = new Trigger();
    public final Trigger triggerEdit = new Trigger();

    public TileFacade(BlockPos pos, BlockState state)
    {
        super(Mappet.facadeTile, pos, state);

        BlockState fallback = defaultFaceMaterial();

        for (Direction side : Direction.values())
        {
            this.materials[side.getId()] = fallback;
            this.sourceFaces[side.getId()] = side;
        }

        this.dominantMaterial = fallback;
    }

    private static BlockState defaultFaceMaterial()
    {
        return Mappet.facadeBlock == null ? Blocks.AIR.getDefaultState() : Mappet.facadeBlock.getDefaultState();
    }

    public BlockState getMaterial(Direction side)
    {
        return this.materials[side.getId()];
    }

    public Identifier getTexture(Direction side)
    {
        return this.textures[side.getId()];
    }

    public Direction getSourceFace(Direction side)
    {
        return this.sourceFaces[side.getId()];
    }

    /** Returns the cached material used by most facade sides. */
    public BlockState getDominantMaterial()
    {
        return this.dominantMaterial;
    }

    /** Selected custom model path (Java JSON, OBJ, Blockbuster or Chameleon), or empty for the form shape. */
    public String getModel()
    {
        return this.model;
    }

    /** Direction the canonical north/front orientation currently points to. */
    public Direction getRotationFront()
    {
        Direction front = mchorse.mappet.utils.FacadeRotation.directionByName(this.rotationFront);
        Direction up = mchorse.mappet.utils.FacadeRotation.directionByName(this.rotationUp);
        return front == null || up == null || front.getAxis() == up.getAxis() ? Direction.NORTH : front;
    }

    /** Direction the canonical up/top orientation currently points to. */
    public Direction getRotationUp()
    {
        Direction front = mchorse.mappet.utils.FacadeRotation.directionByName(this.rotationFront);
        Direction up = mchorse.mappet.utils.FacadeRotation.directionByName(this.rotationUp);
        return front == null || up == null || front.getAxis() == up.getAxis() ? Direction.UP : up;
    }

    /** Selected custom sound event, or null when the block derives its sound from the applied faces. */
    public Identifier getSound()
    {
        return this.sound;
    }

    /** Sound group built from the selected sound event, or null when the block uses automatic sound. */
    public BlockSoundGroup getSelectedSoundGroup()
    {
        if (this.sound == null)
        {
            return null;
        }

        if (this.soundGroup == null)
        {
            SoundEvent event = SoundEvent.of(this.sound);

            this.soundGroup = new BlockSoundGroup(1F, 1F, event, event, event, event, event);
        }

        return this.soundGroup;
    }

    /** Material used by automatic sounds for a side, falling back to the dominant face. */
    public BlockState getSoundMaterial(Direction side)
    {
        BlockState material = this.getMaterial(side);

        if (material == null || material.isAir())
        {
            material = this.getDominantMaterial();
        }

        return material == null || material.isAir() ? null : material;
    }

    /** Whether trapdoors, fence gates and doors cannot be opened. */
    public boolean isLocked()
    {
        return this.locked;
    }

    /** Face rotation mode applied when a new block is placed. */
    public String getRotationMode()
    {
        return this.rotationMode;
    }

    /** Whether the block uses a custom outline and collision box. */
    public boolean hasCustomHitbox()
    {
        return this.customHitbox;
    }

    /** Whether the block has collision when its custom hitbox is enabled. */
    public boolean isCollidable()
    {
        return this.collidable;
    }

    /** Custom hitbox shape in block-local coordinates, normalized to 0..1. */
    public VoxelShape getHitboxShape()
    {
        if (this.hitboxShape == null)
        {
            double minX = Math.min(this.hitboxPos1.x, this.hitboxPos2.x);
            double minY = Math.min(this.hitboxPos1.y, this.hitboxPos2.y);
            double minZ = Math.min(this.hitboxPos1.z, this.hitboxPos2.z);
            double maxX = Math.max(this.hitboxPos1.x, this.hitboxPos2.x);
            double maxY = Math.max(this.hitboxPos1.y, this.hitboxPos2.y);
            double maxZ = Math.max(this.hitboxPos1.z, this.hitboxPos2.z);

            this.hitboxShape = minX >= maxX || minY >= maxY || minZ >= maxZ
                ? VoxelShapes.empty() : VoxelShapes.cuboid(minX, minY, minZ, maxX, maxY, maxZ);
        }

        return this.hitboxShape;
    }

    /** Whether any face uses a direct texture. */
    public boolean hasCustomTextures()
    {
        return this.customTextures;
    }

    /** Cached bitmask of faces whose texture is not baked into the block atlas. */
    public int getCustomRenderMask()
    {
        return this.customRenderMask;
    }

    public void setCustomRenderMask(int mask, int generation)
    {
        this.customRenderMask = mask;
        this.customRenderGeneration = generation;
    }

    public boolean isCustomRenderMaskValid(int generation)
    {
        return this.customRenderMask >= 0 && this.customRenderGeneration == generation;
    }

    private void invalidateCustomRenderMask()
    {
        this.customRenderMask = -1;
        this.customRenderGeneration = -1;
    }

    private boolean computeCustomTextures()
    {
        for (Identifier texture : this.textures)
        {
            if (texture != null)
            {
                return true;
            }
        }

        return false;
    }

    public static BlockState getDominantMaterial(NbtCompound tag)
    {
        BlockState[] materials = new BlockState[Direction.values().length];

        for (Direction side : Direction.values())
        {
            NbtCompound face = tag.getCompound(side.getName());
            materials[side.getId()] = sanitizeStatic(net.minecraft.nbt.NbtHelper.toBlockState(
                net.minecraft.registry.Registries.BLOCK.getReadOnlyWrapper(), face.getCompound("State")));
        }

        return dominantMaterial(materials);
    }

    private void recalculateDominantMaterial()
    {
        this.dominantMaterial = dominantMaterial(this.materials);
    }

    private static BlockState dominantMaterial(BlockState[] materials)
    {
        BlockState dominant = Blocks.AIR.getDefaultState();
        int maximum = 0;

        /* Six sides are small enough for a fixed comparison without allocations. */
        for (int i = 0; i < materials.length; i++)
        {
            BlockState material = materials[i];
            if (material == null || material.isAir()) continue;

            int count = 1;
            for (int j = i + 1; j < materials.length; j++)
            {
                if (material.equals(materials[j])) count++;
            }

            if (count > maximum)
            {
                dominant = material;
                maximum = count;
            }
        }

        return dominant;
    }

    private static BlockState sanitizeStatic(BlockState state)
    {
        return state == null || (state.getBlock() instanceof mchorse.mappet.blocks.IFacadeBlock
            && !state.isOf(Mappet.facadeBlock)) ? Blocks.AIR.getDefaultState() : state;
    }

    public void setFace(Direction side, BlockState material, Direction sourceFace)
    {
        this.materials[side.getId()] = sanitize(material);
        this.textures[side.getId()] = null;
        this.sourceFaces[side.getId()] = sourceFace == null ? side : sourceFace;
        this.recalculateDominantMaterial();
        this.customTextures = this.computeCustomTextures();
        this.invalidateCustomRenderMask();
        this.renderData = null;
        this.markDirtyAndUpdate();
    }

    public void setFaceTexture(Direction side, Identifier texture)
    {
        this.materials[side.getId()] = Blocks.AIR.getDefaultState();
        this.textures[side.getId()] = sanitizeTexture(texture);
        this.recalculateDominantMaterial();
        this.customTextures = this.computeCustomTextures();
        this.invalidateCustomRenderMask();
        this.renderData = null;
        this.markDirtyAndUpdate();
    }

    public void apply(NbtCompound tag)
    {
        this.readFacadeNbt(tag);
        this.markDirtyAndUpdate();
        this.syncDoorShared();

        if (this.locked && this.world != null)
        {
            mchorse.mappet.blocks.FacadeBlockSupport.closeLocked(this.world, this.pos);
        }
    }

    /** Face data is edited per door half; settings, hitbox and triggers are shared. */
    private void syncDoorShared()
    {
        if (this.world == null)
        {
            return;
        }

        BlockState state = this.world.getBlockState(this.pos);

        if (state.getBlock() != Mappet.facadeDoorBlock)
        {
            return;
        }

        BlockPos partnerPos = mchorse.mappet.blocks.FacadeBlockSupport.doorPartner(state, this.pos);

        if (this.world.getBlockState(partnerPos).getBlock() == Mappet.facadeDoorBlock
            && this.world.getBlockEntity(partnerPos) instanceof TileFacade partner && partner != this)
        {
            boolean changed = false;

            if (partner.locked != this.locked)
            {
                partner.locked = this.locked;
                changed = true;
            }

            if (!Objects.equals(partner.sound, this.sound))
            {
                partner.sound = this.sound;
                partner.soundGroup = null;
                changed = true;
            }

            if (!Objects.equals(partner.rotationMode, this.rotationMode))
            {
                partner.rotationMode = this.rotationMode;
                changed = true;
            }

            if (!Objects.equals(partner.model, this.model))
            {
                partner.model = this.model;
                partner.renderData = null;
                changed = true;
            }

            changed |= this.syncTrigger(this.triggerPlace, partner.triggerPlace);
            changed |= this.syncTrigger(this.triggerBreak, partner.triggerBreak);
            changed |= this.syncTrigger(this.triggerInteract, partner.triggerInteract);
            changed |= this.syncTrigger(this.triggerClick, partner.triggerClick);
            changed |= this.syncTrigger(this.triggerEdit, partner.triggerEdit);

            boolean hitboxChanged = partner.customHitbox != this.customHitbox
                || partner.collidable != this.collidable
                || !partner.hitboxPos1.equals(this.hitboxPos1)
                || !partner.hitboxPos2.equals(this.hitboxPos2);

            if (hitboxChanged)
            {
                partner.customHitbox = this.customHitbox;
                partner.collidable = this.collidable;
                partner.hitboxPos1 = this.hitboxPos1;
                partner.hitboxPos2 = this.hitboxPos2;
                partner.hitboxShape = null;
                changed = true;
            }

            if (changed)
            {
                partner.markDirtyAndUpdate();
            }
        }
    }

    private boolean syncTrigger(Trigger source, Trigger target)
    {
        if (source.serializeNBT().equals(target.serializeNBT()))
        {
            return false;
        }

        target.copy(source);

        return true;
    }

    private static void readTrigger(NbtCompound tag, String key, Trigger trigger)
    {
        trigger.deserializeNBT(tag.contains(key) ? tag.getCompound(key) : new NbtCompound());
    }

    private static Vec3d sanitizeHitboxPoint(Vec3d point, double fallback)
    {
        if (point == null)
        {
            return new Vec3d(fallback, fallback, fallback);
        }

        return new Vec3d(clampRange(point.x), clampRange(point.y), clampRange(point.z));
    }

    private static double clampRange(double value)
    {
        return Math.max(-1D, Math.min(2D, value));
    }

    private BlockState sanitize(BlockState state)
    {
        return state == null || (state.getBlock() instanceof mchorse.mappet.blocks.IFacadeBlock
            && !state.isOf(Mappet.facadeBlock)) ? Blocks.AIR.getDefaultState() : state;
    }

    private Identifier sanitizeTexture(Identifier texture)
    {
        return texture == null || texture.getPath().isEmpty() ? null : texture;
    }

    private void markDirtyAndUpdate()
    {
        this.markDirty();

        if (this.world != null)
        {
            BlockState state = this.getCachedState();
            this.world.updateListeners(this.pos, state, state, net.minecraft.block.Block.NOTIFY_ALL | net.minecraft.block.Block.REDRAW_ON_MAIN_THREAD);

            /*
             * updateListeners does not always include the block entity NBT.
             * Facade render data lives in that NBT, so other players would
             * keep seeing the fallback model until they reloaded the chunk.
             * The queue coalesces several face edits into one packet per tick.
             */
            FacadeSyncQueue.schedule(this);
        }
    }

    public NbtCompound writeFacadeNbt(NbtCompound tag)
    {
        for (Direction side : Direction.values())
        {
            NbtCompound face = new NbtCompound();
            Identifier texture = this.getTexture(side);

            if (texture != null)
            {
                face.putString("Texture", texture.toString());
            }
            else
            {
                face.put("State", net.minecraft.nbt.NbtHelper.fromBlockState(this.getMaterial(side)));
            }

            face.putInt("SourceFace", this.getSourceFace(side).getId());
            tag.put(side.getName(), face);
        }

        tag.putBoolean("Locked", this.locked);

        if (this.model != null && !this.model.isEmpty())
        {
            tag.putString("Model", this.model);
        }
        else
        {
            tag.remove("Model");
        }

        if (this.sound != null)
        {
            tag.putString("Sound", this.sound.toString());
        }

        tag.putString("Facing", this.facing.getName());
        tag.putString("RotationMode", this.rotationMode);
        tag.putString("RotationFront", this.rotationFront);
        tag.putString("RotationUp", this.rotationUp);
        tag.putBoolean("CustomHitbox", this.customHitbox);
        tag.putBoolean("Collidable", this.collidable);
        tag.put("HitboxPos1", NBTUtils.vec3dTo(this.hitboxPos1));
        tag.put("HitboxPos2", NBTUtils.vec3dTo(this.hitboxPos2));
        tag.put("TriggerPlace", this.triggerPlace.serializeNBT());
        tag.put("TriggerBreak", this.triggerBreak.serializeNBT());
        tag.put("TriggerInteract", this.triggerInteract.serializeNBT());
        tag.put("TriggerClick", this.triggerClick.serializeNBT());
        tag.put("TriggerEdit", this.triggerEdit.serializeNBT());

        return tag;
    }

    private boolean readFacadeNbt(NbtCompound tag)
    {
        boolean facesChanged = false;
        String newModel = tag.getString("Model");

        if (!Objects.equals(this.model, newModel))
        {
            this.model = newModel == null ? "" : newModel;
            facesChanged = true;
        }

        this.locked = tag.getBoolean("Locked");
        String rotation = tag.contains("RotationMode") ? tag.getString("RotationMode")
            : (tag.getBoolean("RotateByView") ? mchorse.mappet.utils.FacadeRotation.Y_PLAYER
            : mchorse.mappet.utils.FacadeRotation.NONE);
        this.rotationMode = mchorse.mappet.utils.FacadeRotation.normalize(rotation);
        Direction rotationFront = mchorse.mappet.utils.FacadeRotation.directionByName(tag.getString("RotationFront"));
        Direction rotationUp = mchorse.mappet.utils.FacadeRotation.directionByName(tag.getString("RotationUp"));

        if (rotationFront == null || rotationUp == null || rotationFront.getAxis() == rotationUp.getAxis())
        {
            Direction legacyFacing = mchorse.mappet.utils.FacadeRotation.directionByName(tag.getString("Facing"));
            rotationFront = legacyFacing != null && legacyFacing.getAxis().isHorizontal() ? legacyFacing : Direction.NORTH;
            rotationUp = Direction.UP;
        }

        if (!rotationFront.getName().equals(this.rotationFront) || !rotationUp.getName().equals(this.rotationUp))
        {
            facesChanged = true;
        }

        this.rotationFront = rotationFront.getName();
        this.rotationUp = rotationUp.getName();
        this.customHitbox = tag.getBoolean("CustomHitbox");
        this.collidable = !tag.contains("Collidable") || tag.getBoolean("Collidable");
        this.hitboxPos1 = sanitizeHitboxPoint(tag.contains("HitboxPos1") ? NBTUtils.vec3dFrom(tag.get("HitboxPos1")) : null, 0D);
        this.hitboxPos2 = sanitizeHitboxPoint(tag.contains("HitboxPos2") ? NBTUtils.vec3dFrom(tag.get("HitboxPos2")) : null, 1D);
        this.hitboxShape = null;
        readTrigger(tag, "TriggerPlace", this.triggerPlace);
        readTrigger(tag, "TriggerBreak", this.triggerBreak);
        readTrigger(tag, "TriggerInteract", this.triggerInteract);
        readTrigger(tag, "TriggerClick", this.triggerClick);
        readTrigger(tag, "TriggerEdit", this.triggerEdit);

        String sound = tag.getString("Sound");

        this.sound = sound.isEmpty() ? null : Identifier.tryParse(sound);
        this.soundGroup = null;

        String facingName = tag.getString("Facing");
        Direction parsedFacing = null;

        for (Direction direction : Direction.values())
        {
            if (direction.getAxis().isHorizontal() && direction.getName().equals(facingName))
            {
                parsedFacing = direction;
                break;
            }
        }

        this.facing = parsedFacing == null ? Direction.NORTH : parsedFacing;

        for (Direction side : Direction.values())
        {
            if (!tag.contains(side.getName()))
            {
                continue;
            }

            NbtCompound face = tag.getCompound(side.getName());
            Identifier texture = face.contains("Texture") ? Identifier.tryParse(face.getString("Texture")) : null;
            int index = side.getId();
            Identifier newTexture = this.sanitizeTexture(texture);
            BlockState newMaterial = texture != null ? Blocks.AIR.getDefaultState() : this.sanitize(
                net.minecraft.nbt.NbtHelper.toBlockState(
                    net.minecraft.registry.Registries.BLOCK.getReadOnlyWrapper(), face.getCompound("State")));
            Direction newSourceFace = Direction.byId(face.getInt("SourceFace"));

            if (!Objects.equals(this.textures[index], newTexture)
                || !Objects.equals(this.materials[index], newMaterial)
                || this.sourceFaces[index] != newSourceFace)
            {
                facesChanged = true;
            }

            this.textures[index] = newTexture;
            this.materials[index] = newMaterial;
            this.sourceFaces[index] = newSourceFace;
        }

        this.recalculateDominantMaterial();
        this.customTextures = this.computeCustomTextures();
        this.invalidateCustomRenderMask();

        if (facesChanged)
        {
            this.renderData = null;
        }

        return facesChanged;
    }

    @Override
    protected void writeNbt(NbtCompound tag)
    {
        super.writeNbt(tag);
        this.writeFacadeNbt(tag);
    }

    @Override
    public void readNbt(NbtCompound tag)
    {
        super.readNbt(tag);
        boolean facesChanged = this.readFacadeNbt(tag);

        /*
         * Facade textures are emitted from Fabric block-entity render data while
         * the chunk is being rebuilt.  A block-entity update packet changes that
         * data, but does not always invalidate the already baked chunk on the
         * client.  Vanilla then appears to update only after a neighbouring
         * block causes another rebuild.
         */
        if (facesChanged && this.world != null && this.world.isClient)
        {
            scheduleClientRefresh(this);
        }
    }

    /**
     * Schedules one chunk rebuild for this tile now and coalesces the deferred
     * rebuilds of all tiles touched in the same batch into a single client task.
     */
    private static void scheduleClientRefresh(TileFacade tile)
    {
        net.minecraft.client.MinecraftClient client = net.minecraft.client.MinecraftClient.getInstance();

        if (client == null || client.worldRenderer == null)
        {
            return;
        }

        /*
         * Rebuild the neighbouring sections as well: a face becoming
         * opaque or see-through changes whether the blocks touching
         * this facade should draw their own hidden faces.
         */
        client.worldRenderer.scheduleBlockRenders(tile.pos.getX(), tile.pos.getY(), tile.pos.getZ(),
            tile.pos.getX(), tile.pos.getY(), tile.pos.getZ());

        /*
         * The placement packet can rebuild the chunk before the block
         * entity NBT packet is processed. Queue one more rebuild after
         * the packet/update-listener sequence has finished, otherwise
         * the old empty render data may remain until a chunk reload.
         */
        PENDING_CLIENT_REFRESH.add(tile);

        if (!CLIENT_REFRESH_SCHEDULED.compareAndSet(false, true))
        {
            return;
        }

        client.execute(() -> {
            CLIENT_REFRESH_SCHEDULED.set(false);

            if (PENDING_CLIENT_REFRESH.isEmpty())
            {
                return;
            }

            List<TileFacade> tiles = new ArrayList<>(PENDING_CLIENT_REFRESH);

            PENDING_CLIENT_REFRESH.clear();

            net.minecraft.client.MinecraftClient mc = net.minecraft.client.MinecraftClient.getInstance();

            if (mc == null || mc.world == null || mc.worldRenderer == null)
            {
                return;
            }

            for (TileFacade pending : tiles)
            {
                if (pending.isRemoved() || pending.world != mc.world)
                {
                    continue;
                }

                BlockPos p = pending.pos;
                mc.worldRenderer.scheduleBlockRenders(p.getX(), p.getY(), p.getZ(), p.getX(), p.getY(), p.getZ());
            }
        });
    }

    @Override
    public Object getRenderData()
    {
        FacadeRenderData data = this.renderData;

        if (data == null)
        {
            FaceRenderData[] faces = new FaceRenderData[6];

            for (Direction side : Direction.values())
            {
                faces[side.getId()] = new FaceRenderData(this.getMaterial(side), this.getTexture(side), this.getSourceFace(side));
            }

            data = new FacadeRenderData(faces, this.model, this.getRotationFront(), this.getRotationUp());
            this.renderData = data;
        }

        return data;
    }

    @Override
    public NbtCompound toInitialChunkDataNbt()
    {
        return this.createNbt();
    }

    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket()
    {
        return BlockEntityUpdateS2CPacket.create(this);
    }
}
