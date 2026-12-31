package mchorse.mappet.api.scripts.code.blocks;

import mchorse.mappet.api.scripts.code.ScriptWorld;
import mchorse.mappet.api.scripts.code.items.ScriptInventory;
import mchorse.mappet.api.scripts.code.nbt.ScriptNBTCompound;
import mchorse.mappet.api.scripts.user.IScriptWorld;
import mchorse.mappet.api.scripts.user.blocks.IScriptBlockState;
import mchorse.mappet.api.scripts.user.blocks.IScriptTileEntity;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.items.IScriptInventory;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.tile.TileConditionModel;
import mchorse.mappet.tile.TileEmitter;
import mchorse.mappet.tile.TileTrigger;
import mchorse.blockbuster.common.tileentity.TileEntityModel;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.registry.Registries;

public class ScriptTileEntity implements IScriptTileEntity
{
    private BlockEntity tile;

    public ScriptTileEntity(BlockEntity tile)
    {
        this.tile = tile;
    }

    public static IScriptTileEntity create(BlockEntity tile)
    {
        if (tile == null)
        {
            return null;
        }

        if (tile instanceof mchorse.mappet.tile.TileRegion)
        {
            return new mchorse.mappet.api.scripts.code.content.ScriptRegionTileEntity(tile);
        }

        if (tile instanceof TileTrigger)
        {
            return new ScriptTriggerTileEntity(tile);
        }

        if (tile instanceof TileEmitter)
        {
            return new ScriptEmitterTileEntity(tile);
        }

        if (tile instanceof TileConditionModel)
        {
            return new ScriptConditionModelTileEntity(tile);
        }

        if (tile instanceof TileEntityModel)
        {
            return new ScriptModelTileEntity(tile);
        }

        return new ScriptTileEntity(tile);
    }

    @Override
    public BlockEntity getMinecraftBlockEntity()
    {
        return this.tile;
    }

    @Override
    public ScriptVector getPosition()
    {
        BlockPos pos = this.tile.getPos();

        return new ScriptVector(pos.getX(), pos.getY(), pos.getZ());
    }

    @Override
    public int getX()
    {
        return this.tile.getPos().getX();
    }

    @Override
    public int getY()
    {
        return this.tile.getPos().getY();
    }

    @Override
    public int getZ()
    {
        return this.tile.getPos().getZ();
    }

    @Override
    public IScriptWorld getWorld()
    {
        World world = this.tile.getWorld();

        return world == null ? null : new ScriptWorld(world);
    }

    @Override
    public IScriptBlockState getBlockState()
    {
        World world = this.tile.getWorld();
        BlockState state = world != null ? world.getBlockState(this.tile.getPos()) : this.tile.getCachedState();

        return ScriptBlockState.create(state);
    }

    @Override
    public void markDirty()
    {
        this.tile.markDirty();
    }

    @Override
    public boolean remove()
    {
        World world = this.tile.getWorld();

        if (world == null || this.tile.isRemoved())
        {
            return false;
        }

        world.removeBlockEntity(this.tile.getPos());

        if (!this.tile.isRemoved())
        {
            this.tile.markRemoved();
        }

        return true;
    }

    @Override
    public String getId()
    {
        Identifier key = Registries.BLOCK_ENTITY_TYPE.getId(this.tile.getType());

        return key == null ? "" : key.toString();
    }

    @Override
    public boolean isInvalid()
    {
        return this.tile.isRemoved();
    }

    @Override
    public INBTCompound getData()
    {
        return new ScriptNBTCompound(mchorse.mappet.compat.NbtCompat.write(this.tile));
    }

    @Override
    public void setData(INBTCompound compound)
    {
        if (compound == null)
        {
            return;
        }

        this.tile.readNbt(compound.getNbtCompound());
        this.tile.markDirty();
    }

    @Override
    public INBTCompound getTileData()
    {
        return new ScriptNBTCompound(mchorse.mappet.compat.BlockEntityData.get(this.tile));
    }

    @Override
    public boolean hasInventory()
    {
        return this.tile instanceof Inventory;
    }

    @Override
    public IScriptInventory getInventory()
    {
        return this.tile instanceof Inventory inventory ? new ScriptInventory(inventory) : null;
    }
}
