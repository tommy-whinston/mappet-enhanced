package mchorse.mappet.api.scripts.user.blocks;

import mchorse.mappet.api.scripts.user.IScriptWorld;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.items.IScriptInventory;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import net.minecraft.block.entity.BlockEntity;

/**
 * Tile entity interface.
 *
 * <p>This interface represents Minecraft block entities, which are special
 * kind of entities that exist within blocks (like crafting tables, chests,
 * furnaces, etc.).</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var te = c.getWorld().getBlockEntity(371, 4, -100);
 *
 *        if (te.getId() === "mappet:region")
 *        {
 *            var data = te.getData();
 *
 *            // Replace on enter trigger of the tile entity to /toggledownfall
 *            data.getCompound("Region").setNBT("OnEnter", '{Blocks:[{Command:"/toggledownfall",Type:"command"}]}');
 *            te.setData(data);
 *        }
 *    }
 * }</pre>
 */
public interface IScriptTileEntity
{
    /**
     * Get Minecraft block entity instance. <b>BEWARE:</b> you need to know the
     * Yarn mappings in order to directly call methods on this instance!
     */
    public BlockEntity getMinecraftBlockEntity();

    /** Legacy 1.12 API name retained so existing scripts keep working. */
    @Deprecated
    public default BlockEntity getMinecraftTileEntity()
    {
        return this.getMinecraftBlockEntity();
    }

    /** Get the position of this block entity. */
    public ScriptVector getPosition();

    /** Get the X coordinate of this block entity. */
    public int getX();

    /** Get the Y coordinate of this block entity. */
    public int getY();

    /** Get the Z coordinate of this block entity. */
    public int getZ();

    /** Get the world this block entity is in, or null if it isn't bound to a world. */
    public IScriptWorld getWorld();

    /** Get the block state at this block entity's position. */
    public IScriptBlockState getBlockState();

    /** Mark this block entity's data as modified so it is saved and synced. */
    public void markDirty();

    /** Remove this block entity from the world. Returns true if it was removed. */
    public boolean remove();

    /**
     * Get tile entity's ID.
     */
    public String getId();

    /**
     * Check whether this tile entity is invalid (i.e. was removed from the world
     * or unavailable for some reason).
     */
    public boolean isInvalid();

    /**
     * Get (a copy of) this tile entity's NBT data.
     */
    public INBTCompound getData();

    /**
     * Overwrite NBT data of this tile entity. <b>WARNING</b>: use it only if you
     * know what are you doing as this method can corrupt tile entities.
     */
    public void setData(INBTCompound compound);

    /**
     * Get custom tag compound in which you can store any data you want.
     *
     * <p>Any changes to returned compound <b>will be reflected upon the tile
     * entity's data</b>.</p>
     */
    public INBTCompound getTileData();

    /**
     * Whether this block entity has an item inventory (chests, hoppers,
     * custom blocks with an inventory, etc.).
     */
    public boolean hasInventory();

    /**
     * Get the item inventory of this block entity, or null when it has none.
     */
    public IScriptInventory getInventory();
}
