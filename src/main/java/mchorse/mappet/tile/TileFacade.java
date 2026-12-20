package mchorse.mappet.tile;

import mchorse.mappet.Mappet;
import mchorse.mappet.utils.FacadeSyncQueue;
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

import java.util.Objects;

public class TileFacade extends BlockEntity implements RenderDataBlockEntity
{
    /** A face shows either a block material (face of its model) or a direct texture. */
    public record FaceRenderData(BlockState state, Identifier texture, Direction sourceFace) {}
    public record FacadeRenderData(FaceRenderData[] faces) {}

    private final BlockState[] materials = new BlockState[6];
    private final Identifier[] textures = new Identifier[6];
    private final Direction[] sourceFaces = new Direction[6];
    private BlockState dominantMaterial = Blocks.AIR.getDefaultState();
    private Identifier sound;
    private BlockSoundGroup soundGroup;
    private Direction facing = Direction.NORTH;
    private boolean locked;
    private boolean rotateByView;
    private boolean customTextures;
    private volatile FacadeRenderData renderData;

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

    /** Whether any face uses a direct texture that needs the block entity renderer. */
    public boolean hasCustomTextures()
    {
        return this.customTextures;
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
        this.renderData = null;
        this.markDirtyAndUpdate();
    }

    public void setFaceTexture(Direction side, Identifier texture)
    {
        this.materials[side.getId()] = Blocks.AIR.getDefaultState();
        this.textures[side.getId()] = sanitizeTexture(texture);
        this.recalculateDominantMaterial();
        this.customTextures = this.computeCustomTextures();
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

    /** Face data is edited per door half; only the opening lock and sound are shared. */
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

            if (partner.rotateByView != this.rotateByView)
            {
                partner.rotateByView = this.rotateByView;
                changed = true;
            }

            if (changed)
            {
                partner.markDirtyAndUpdate();
            }
        }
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

        if (this.sound != null)
        {
            tag.putString("Sound", this.sound.toString());
        }

        tag.putString("Facing", this.facing.getName());
        tag.putBoolean("RotateByView", this.rotateByView);

        return tag;
    }

    private void readFacadeNbt(NbtCompound tag)
    {
        this.locked = tag.getBoolean("Locked");
        this.rotateByView = tag.getBoolean("RotateByView");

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

            this.textures[side.getId()] = this.sanitizeTexture(texture);
            this.materials[side.getId()] = texture != null ? Blocks.AIR.getDefaultState() : this.sanitize(
                net.minecraft.nbt.NbtHelper.toBlockState(
                    net.minecraft.registry.Registries.BLOCK.getReadOnlyWrapper(), face.getCompound("State")));
            this.sourceFaces[side.getId()] = Direction.byId(face.getInt("SourceFace"));
        }

        this.recalculateDominantMaterial();
        this.customTextures = this.computeCustomTextures();
        this.renderData = null;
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
        this.readFacadeNbt(tag);

        /*
         * Facade textures are emitted from Fabric block-entity render data while
         * the chunk is being rebuilt.  A block-entity update packet changes that
         * data, but does not always invalidate the already baked chunk on the
         * client.  Vanilla then appears to update only after a neighbouring
         * block causes another rebuild.
         */
        if (this.world != null && this.world.isClient)
        {
            net.minecraft.client.MinecraftClient client = net.minecraft.client.MinecraftClient.getInstance();
            if (client.worldRenderer != null)
            {
                /*
                 * Rebuild the neighbouring sections as well: a face becoming
                 * opaque or see-through changes whether the blocks touching
                 * this facade should draw their own hidden faces.
                 */
                client.worldRenderer.scheduleBlockRenders(this.pos.getX(), this.pos.getY(), this.pos.getZ(),
                    this.pos.getX(), this.pos.getY(), this.pos.getZ());

                /*
                 * The placement packet can rebuild the chunk before the block
                 * entity NBT packet is processed. Queue one more rebuild after
                 * the packet/update-listener sequence has finished, otherwise
                 * the old empty render data may remain until a chunk reload.
                 */
                client.execute(() -> {
                    if (client.world != null && client.world.getBlockEntity(this.pos) == this)
                    {
                        client.worldRenderer.scheduleBlockRenders(this.pos.getX(), this.pos.getY(), this.pos.getZ(),
                            this.pos.getX(), this.pos.getY(), this.pos.getZ());
                    }
                });
            }
        }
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

            data = new FacadeRenderData(faces);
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
