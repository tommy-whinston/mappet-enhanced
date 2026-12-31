package mchorse.mappet.api.schematics;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.AbstractData;
import mchorse.mappet.compat.Constants;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class Schematic extends AbstractData
{
    /** Maximum schematic volume allowed to be placed in one call. */
    public static final long MAX_PLACE_VOLUME = 1000000L;

    private BlockState[][][] blockStates;

    private byte[][][] metadata;

    private final List<BlockEntity> tileEntities = new ArrayList<>();

    private final List<Entity> entities = new ArrayList<>();

    private int width;

    private int height;

    private int length;

    public Schematic()
    {
        this(1, 1, 1);
    }

    public Schematic(int width, int height, int length)
    {
        this.width = Math.max(0, width);
        this.height = Math.max(0, height);
        this.length = Math.max(0, length);

        this.init();
    }

    public void init()
    {
        this.blockStates = new BlockState[this.width][this.height][this.length];
        //this.metadata = new byte[this.width][this.height][this.length];
        this.tileEntities.clear();
        this.entities.clear();
    }

    public int getWidth()
    {
        return this.width;
    }

    public int getHeight()
    {
        return this.height;
    }

    public int getLength()
    {
        return this.length;
    }

    /** Total number of block positions in this schematic. */
    public int getBlockCount()
    {
        return (int) Math.min(Integer.MAX_VALUE, (long) this.width * this.height * this.length);
    }

    /** Whether this schematic contains no blocks other than air. */
    public boolean isEmpty()
    {
        if (this.width <= 0 || this.height <= 0 || this.length <= 0)
        {
            return true;
        }

        for (int x = 0; x < this.width; x++)
        {
            for (int y = 0; y < this.height; y++)
            {
                for (int z = 0; z < this.length; z++)
                {
                    BlockState state = this.blockStates[x][y][z];

                    if (state != null && !state.isAir())
                    {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    /** Clears all blocks, block entities and entities from this schematic. */
    public Schematic clear()
    {
        for (int x = 0; x < this.width; x++)
        {
            for (int y = 0; y < this.height; y++)
            {
                for (int z = 0; z < this.length; z++)
                {
                    this.blockStates[x][y][z] = Blocks.AIR.getDefaultState();
                }
            }
        }

        this.tileEntities.clear();
        this.entities.clear();

        return this;
    }

    public boolean setBlockState(BlockPos pos, BlockState blockState)
    {
        if (isInvalid(pos))
        {
            return false;
        }

        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();

        this.blockStates[x][y][z] = blockState;

        return true;
    }

    public BlockState getBlockState(BlockPos pos)
    {
        if (isInvalid(pos))
        {
            return Blocks.AIR.getDefaultState();
        }

        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();

        BlockState state = this.blockStates[x][y][z];

        return state == null ? Blocks.AIR.getDefaultState() : state;
    }

    public void setBlockEntity(final BlockPos pos, final BlockEntity tileEntity)
    {
        if (isInvalid(pos))
        {
            return;
        }

        removeBlockEntity(pos);

        if (tileEntity != null)
        {
            this.tileEntities.add(tileEntity);
        }
    }

    public BlockEntity getBlockEntity(BlockPos pos)
    {
        for (BlockEntity tileEntity : this.tileEntities)
        {
            if (tileEntity.getPos().equals(pos))
            {
                return tileEntity;
            }
        }

        return null;
    }

    public void removeBlockEntity(BlockPos pos)
    {
        this.tileEntities.removeIf(tileEntity -> tileEntity.getPos().equals(pos));
    }

    public List<BlockEntity> getTileEntities()
    {
        return this.tileEntities;
    }

    private boolean isInvalid(BlockPos pos)
    {
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();

        return x < 0 || y < 0 || z < 0 || x >= this.width || y >= this.height || z >= this.length;
    }

    /**
     * Creates a deep copy of this schematic.
     */
    public Schematic copy()
    {
        Schematic copy = new Schematic(this.width, this.height, this.length);

        for (int x = 0; x < this.width; x++)
        {
            for (int y = 0; y < this.height; y++)
            {
                for (int z = 0; z < this.length; z++)
                {
                    copy.blockStates[x][y][z] = this.blockStates[x][y][z];
                }
            }
        }

        for (BlockEntity tile : this.tileEntities)
        {
            BlockPos pos = tile.getPos().toImmutable();
            NbtCompound tag = tile.createNbtWithId();
            BlockEntity created = BlockEntity.createFromNbt(pos, copy.getBlockState(pos), tag);

            if (created != null)
            {
                copy.setBlockEntity(pos, created);
            }
        }

        copy.entities.addAll(this.entities);

        return copy;
    }

    /**
     * Returns a new schematic rotated clockwise by the given number of quarter turns.
     */
    public Schematic rotate(int quarterTurns)
    {
        int turns = ((quarterTurns % 4) + 4) % 4;

        if (turns == 0)
        {
            return this.copy();
        }

        int newWidth = turns % 2 == 0 ? this.width : this.length;
        int newHeight = this.height;
        int newLength = turns % 2 == 0 ? this.length : this.width;
        BlockRotation rotation = switch (turns)
        {
            case 1 -> BlockRotation.CLOCKWISE_90;
            case 2 -> BlockRotation.CLOCKWISE_180;
            default -> BlockRotation.COUNTERCLOCKWISE_90;
        };

        Schematic result = new Schematic(newWidth, newHeight, newLength);

        for (int x = 0; x < this.width; x++)
        {
            for (int y = 0; y < this.height; y++)
            {
                for (int z = 0; z < this.length; z++)
                {
                    BlockState state = this.blockStates[x][y][z];

                    if (state == null)
                    {
                        continue;
                    }

                    int nx;
                    int nz;

                    switch (turns)
                    {
                        case 1:
                            nx = this.length - 1 - z;
                            nz = x;
                            break;
                        case 2:
                            nx = this.width - 1 - x;
                            nz = this.length - 1 - z;
                            break;
                        default:
                            nx = z;
                            nz = this.width - 1 - x;
                            break;
                    }

                    result.blockStates[nx][y][nz] = state.rotate(rotation);
                }
            }
        }

        for (BlockEntity tile : this.tileEntities)
        {
            BlockPos oldPos = tile.getPos();
            int nx;
            int nz;

            switch (turns)
            {
                case 1:
                    nx = this.length - 1 - oldPos.getZ();
                    nz = oldPos.getX();
                    break;
                case 2:
                    nx = this.width - 1 - oldPos.getX();
                    nz = this.length - 1 - oldPos.getZ();
                    break;
                default:
                    nx = oldPos.getZ();
                    nz = this.width - 1 - oldPos.getX();
                    break;
            }

            BlockPos newPos = new BlockPos(nx, oldPos.getY(), nz);
            NbtCompound tag = tile.createNbtWithId();

            tag.putInt("x", nx);
            tag.putInt("y", oldPos.getY());
            tag.putInt("z", nz);

            BlockEntity created = BlockEntity.createFromNbt(newPos, result.getBlockState(newPos), tag);

            if (created != null)
            {
                result.setBlockEntity(newPos, created);
            }
        }

        result.entities.addAll(this.entities);

        return result;
    }

    /**
     * Returns a new mirrored schematic. Accepted axes: {@code left_right}/{@code x}
     * and {@code front_back}/{@code z}.
     */
    public Schematic mirror(String axis)
    {
        BlockMirror mirror = parseMirror(axis);

        if (mirror == BlockMirror.NONE)
        {
            return this.copy();
        }

        Schematic result = new Schematic(this.width, this.height, this.length);

        for (int x = 0; x < this.width; x++)
        {
            for (int y = 0; y < this.height; y++)
            {
                for (int z = 0; z < this.length; z++)
                {
                    BlockState state = this.blockStates[x][y][z];

                    if (state == null)
                    {
                        continue;
                    }

                    int nx = mirror == BlockMirror.LEFT_RIGHT ? this.width - 1 - x : x;
                    int nz = mirror == BlockMirror.FRONT_BACK ? this.length - 1 - z : z;

                    result.blockStates[nx][y][nz] = state.mirror(mirror);
                }
            }
        }

        for (BlockEntity tile : this.tileEntities)
        {
            BlockPos oldPos = tile.getPos();
            int nx = mirror == BlockMirror.LEFT_RIGHT ? this.width - 1 - oldPos.getX() : oldPos.getX();
            int nz = mirror == BlockMirror.FRONT_BACK ? this.length - 1 - oldPos.getZ() : oldPos.getZ();
            BlockPos newPos = new BlockPos(nx, oldPos.getY(), nz);
            NbtCompound tag = tile.createNbtWithId();

            tag.putInt("x", nx);
            tag.putInt("y", oldPos.getY());
            tag.putInt("z", nz);

            BlockEntity created = BlockEntity.createFromNbt(newPos, result.getBlockState(newPos), tag);

            if (created != null)
            {
                result.setBlockEntity(newPos, created);
            }
        }

        result.entities.addAll(this.entities);

        return result;
    }

    private static BlockMirror parseMirror(String axis)
    {
        if (axis == null)
        {
            return BlockMirror.NONE;
        }

        String value = axis.trim().toLowerCase(java.util.Locale.ROOT).replace('-', '_');

        return switch (value)
        {
            case "x", "left_right", "leftright" -> BlockMirror.LEFT_RIGHT;
            case "z", "front_back", "frontback" -> BlockMirror.FRONT_BACK;
            default -> BlockMirror.NONE;
        };
    }

    public void loadFromWorld(World world, int x1, int y1, int z1, int x2, int y2, int z2)
    {
        int minX = Math.min(x1, x2);
        int minY = Math.min(y1, y2);
        int minZ = Math.min(z1, z2);

        int maxX = Math.max(x1, x2);
        int maxY = Math.max(y1, y2);
        int maxZ = Math.max(z1, z2);

        this.width = Math.max(0, maxX - minX + 1);
        this.height = Math.max(0, maxY - minY + 1);
        this.length = Math.max(0, maxZ - minZ + 1);

        this.init();

        this.copyBlocks(world, minX, minY, minZ);
        this.copyEntities(world, minX, minY, minZ, maxX, maxY, maxZ);
    }

    public void place(World world, int x, int y, int z, boolean replaceBlocks, boolean placeAir)
    {
        this.place(world, x, y, z, replaceBlocks, placeAir, true);
    }

    public void place(World world, int x, int y, int z, boolean replaceBlocks, boolean placeAir, boolean placeEntities)
    {
        long volume = (long) this.width * this.height * this.length;

        if (volume <= 0 || volume > MAX_PLACE_VOLUME)
        {
            if (volume > MAX_PLACE_VOLUME && Mappet.LOGGER != null)
            {
                Mappet.LOGGER.warn("Schematic '{}' is too large to place ({} blocks, limit {})", this.getId(), volume, MAX_PLACE_VOLUME);
            }

            return;
        }

        for (int localX = 0; localX < this.width; localX++)
        {
            for (int localY = 0; localY < this.height; localY++)
            {
                for (int localZ = 0; localZ < this.length; localZ++)
                {
                    BlockPos blockPos = new BlockPos(x + localX, y + localY, z + localZ);
                    BlockPos localPos = new BlockPos(localX, localY, localZ);

                    if (!world.isChunkLoaded(blockPos))
                    {
                        continue;
                    }

                    BlockState blockState = this.getBlockState(localPos);

                    if (!replaceBlocks && !world.isAir(blockPos))
                    {
                        continue;
                    }

                    if (!placeAir && blockState.isAir())
                    {
                        continue;
                    }

                    world.setBlockState(blockPos, blockState, 3);

                    BlockEntity tileEntity = world.getBlockEntity(blockPos);

                    if (tileEntity != null)
                    {
                        BlockEntity source = this.getBlockEntity(localPos);

                        if (source != null)
                        {
                            NbtCompound data = source.createNbtWithId();
                            data.putInt("x", blockPos.getX());
                            data.putInt("y", blockPos.getY());
                            data.putInt("z", blockPos.getZ());
                            tileEntity.readNbt(data);
                            tileEntity.markDirty();
                        }
                    }
                }
            }
        }

        if (!placeEntities)
        {
            return;
        }

        for (Entity entity : this.entities)
        {
            if (world.isClient)
            {
                continue;
            }

            entity.setUuid(UUID.randomUUID());
            world.spawnEntity(entity);
        }
    }

    private void copyBlocks(World world, int minX, int minY, int minZ)
    {
        this.init();

        for (int localX = 0; localX < this.width; localX++)
        {
            for (int localY = 0; localY < this.height; localY++)
            {
                for (int localZ = 0; localZ < this.length; localZ++)
                {
                    BlockPos blockPos = new BlockPos(minX + localX, minY + localY, minZ + localZ);
                    BlockPos localPos = new BlockPos(localX, localY, localZ);

                    if (!world.isChunkLoaded(blockPos))
                    {
                        this.setBlockState(localPos, Blocks.AIR.getDefaultState());
                        continue;
                    }

                    BlockState blockState = world.getBlockState(blockPos);
                    Block block = blockState.getBlock();
                    boolean success = this.setBlockState(localPos, blockState);

                    if (success && blockState.hasBlockEntity())
                    {
                        this.copyBlockEntity(world, blockPos, localPos);
                    }
                }
            }
        }
    }

    private void copyEntities(World world, int minX, int minY, int minZ, int maxX, int maxY, int maxZ)
    {
        Box axisAlignedBB = new Box(minX, minY, minZ, maxX + 1, maxY + 1, maxZ + 1);
        List<Entity> entityList = world.getOtherEntities(null, axisAlignedBB).stream()
                .filter(entity -> !(entity instanceof PlayerEntity))
                .collect(Collectors.toList());

        this.entities.clear();

        for (Entity entity : entityList)
        {
            this.addEntity(entity);
        }
    }

    private void copyBlockEntity(World world, BlockPos blockPos, BlockPos localPos)
    {
        BlockEntity tileEntity = world.getBlockEntity(blockPos);

        if (tileEntity == null)
        {
            return;
        }

        try
        {
            NbtCompound tag = tileEntity.createNbtWithId();

            tag.putInt("x", localPos.getX());
            tag.putInt("y", localPos.getY());
            tag.putInt("z", localPos.getZ());

            BlockEntity copy = BlockEntity.createFromNbt(localPos, this.getBlockState(localPos), tag);

            if (copy != null)
            {
                this.setBlockEntity(localPos, copy);
            }
        }
        catch (Exception exception)
        {
            this.setBlockState(localPos, Blocks.BEDROCK.getDefaultState());
        }
    }

    public void addEntity(Entity entity)
    {
        if (entity == null || entity instanceof PlayerEntity)
        {
            return;
        }

        for (Entity e : this.entities)
        {
            if (entity.getUuid().equals(e.getUuid()))
            {
                return;
            }
        }

        this.entities.add(entity);
    }

    public void removeEntity(Entity entity)
    {
        if (entity == null)
        {
            return;
        }

        this.entities.removeIf(e -> entity.getUuid().equals(e.getUuid()));
    }

    public List<Entity> getEntities()
    {
        return this.entities;
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        tag.putShort("Width", (short) this.width);
        tag.putShort("Height", (short) this.height);
        tag.putShort("Length", (short) this.length);

        int size = this.width * this.length * this.height;
        byte[] localBlocks = new byte[size];
        byte[] localMetadata = new byte[size];
        byte[] extraBlocks = new byte[size];
        byte[] extraBlocksNibble = new byte[(int) Math.ceil(size / 2.0)];
        boolean extra = false;

        Map<String, Short> mappings = new HashMap<>();
        for (int x = 0; x < this.width; x++)
        {
            for (int y = 0; y < this.height; y++)
            {
                for (int z = 0; z < this.length; z++)
                {
                    int index = x + (y * this.length + z) * this.width;
                    BlockState blockState = this.getBlockState(new BlockPos(x, y, z));
                    Block block = blockState.getBlock();
                    int blockId = Registries.BLOCK.getRawId(block);
                    localBlocks[index] = (byte) blockId;
                    localMetadata[index] = (byte) block.getStateManager().getStates().indexOf(blockState);

                    if ((extraBlocks[index] = (byte) (blockId >> 8)) > 0)
                    {
                        extra = true;
                    }

                    final String name = String.valueOf(Registries.BLOCK.getId(block));

                    if (!mappings.containsKey(name))
                    {
                        mappings.put(name, (short) blockId);
                    }
                }
            }
        }

        final NbtList tileEntitiesList = new NbtList();

        for (final BlockEntity tileEntity : this.getTileEntities())
        {
            try
            {
                NbtCompound tileEntityTagCompound = tileEntity.createNbtWithId();

                tileEntitiesList.add(tileEntityTagCompound);
            }
            catch (final Exception e)
            {
                final BlockPos tePos = tileEntity.getPos();
                final int index = tePos.getX() + (tePos.getY() * this.length + tePos.getZ()) * this.width;

                if (index >= 0 && index < localBlocks.length)
                {
                    localBlocks[index] = (byte) Registries.BLOCK.getRawId(Blocks.BEDROCK);
                    localMetadata[index] = 0;
                    extraBlocks[index] = 0;
                }
            }
        }

        for (int i = 0; i < extraBlocksNibble.length; i++)
        {
            if (i * 2 + 1 < extraBlocks.length)
            {
                extraBlocksNibble[i] = (byte) ((extraBlocks[i * 2] << 4) | extraBlocks[i * 2 + 1]);
            }
            else
            {
                extraBlocksNibble[i] = (byte) (extraBlocks[i * 2] << 4);
            }
        }

        final NbtList entityList = new NbtList();
        final List<Entity> entities = this.getEntities();

        for (final Entity entity : entities)
        {
            final NbtCompound entityCompound = mchorse.mappet.compat.NbtCompat.write(entity);
            entityList.add(entityCompound);
        }

        tag.putString("Materials", "Alpha");
        tag.putByteArray("Blocks", localBlocks);
        tag.putByteArray("Data", localMetadata);
        if (extra)
        {
            tag.putByteArray("AddBlocks", extraBlocksNibble);
        }
        tag.put("Entities", entityList);
        tag.put("TileEntities", tileEntitiesList);

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        final short width = tag.getShort("Width");
        final short length = tag.getShort("Length");
        final short height = tag.getShort("Height");

        this.width = Math.max(0, width);
        this.length = Math.max(0, length);
        this.height = Math.max(0, height);

        this.init();

        byte[] blocks = tag.getByteArray("Blocks");
        byte[] metadata = tag.getByteArray("Data");

        boolean extra = false;
        byte[] extraBlocks = null;
        byte[] extraBlocksNibble;

        if (tag.contains("AddBlocks"))
        {
            extra = true;
            extraBlocksNibble = tag.getByteArray("AddBlocks");
            extraBlocks = new byte[extraBlocksNibble.length * 2];

            for (int i = 0; i < extraBlocksNibble.length; i++)
            {
                extraBlocks[i * 2] = (byte) ((extraBlocksNibble[i] >> 4) & 0xF);
                extraBlocks[i * 2 + 1] = (byte) (extraBlocksNibble[i] & 0xF);
            }
        }

        int size = this.width * this.height * this.length;

        if (blocks.length < size || metadata.length < size)
        {
            return;
        }

        for (int x = 0; x < this.width; x++)
        {
            for (int y = 0; y < this.height; y++)
            {
                for (int z = 0; z < this.length; z++)
                {
                    int index = x + (y * this.length + z) * this.width;
                    int blockID = (blocks[index] & 0xFF) | (extra && index < extraBlocks.length ? ((extraBlocks[index] & 0xFF) << 8) : 0);
                    int meta = metadata[index] & 0xFF;

                    Block block = Registries.BLOCK.get(blockID);
                    BlockPos blockPos = new BlockPos(x, y, z);
                    List<BlockState> states = block.getStateManager().getStates();
                    BlockState blockState = meta < states.size() ? states.get(meta) : block.getDefaultState();
                    this.setBlockState(blockPos, blockState);
                }
            }
        }

        NbtList tileEntities = tag.getList("TileEntities", Constants.NBT.TAG_COMPOUND);

        for (int i = 0; i < tileEntities.size(); i++)
        {
            NbtCompound data = tileEntities.getCompound(i);
            BlockPos pos = new BlockPos(data.getInt("x"), data.getInt("y"), data.getInt("z"));

            if (this.isInvalid(pos))
            {
                continue;
            }

            BlockEntity tileEntity = BlockEntity.createFromNbt(pos, this.getBlockState(pos), data);

            if (tileEntity != null)
            {
                this.setBlockEntity(tileEntity.getPos(), tileEntity);
            }
        }
    }
}
