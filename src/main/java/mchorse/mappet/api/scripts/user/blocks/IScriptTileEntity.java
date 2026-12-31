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
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var te = c.getWorld().getBlockEntity(10, 64, 10);
     *        var blockEntity = te.getMinecraftBlockEntity();
     *
     *        c.send("Minecraft block entity: " + blockEntity);
     *    }
     * }</pre>
     *
     * @return underlying Minecraft block entity
     */
    public BlockEntity getMinecraftBlockEntity();

    /**
     * Legacy 1.12 API name retained so existing scripts keep working.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var te = c.getWorld().getBlockEntity(10, 64, 10);
     *        var tileEntity = te.getMinecraftTileEntity();
     *
     *        c.send("Tile entity: " + tileEntity);
     *    }
     * }</pre>
     *
     * @return underlying Minecraft block entity
     */
    @Deprecated
    public default BlockEntity getMinecraftTileEntity()
    {
        return this.getMinecraftBlockEntity();
    }

    /**
     * Get the position of this block entity.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var te = c.getWorld().getBlockEntity(10, 64, 10);
     *        var pos = te.getPosition();
     *
     *        c.send("Block entity at " + pos.x + ", " + pos.y + ", " + pos.z);
     *    }
     * }</pre>
     *
     * @return block position as a script vector
     */
    public ScriptVector getPosition();

    /**
     * Get the X coordinate of this block entity.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var te = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *        c.send("Block entity X: " + te.getX());
     *    }
     * }</pre>
     *
     * @return X coordinate
     */
    public int getX();

    /**
     * Get the Y coordinate of this block entity.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var te = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *        c.send("Block entity Y: " + te.getY());
     *    }
     * }</pre>
     *
     * @return Y coordinate
     */
    public int getY();

    /**
     * Get the Z coordinate of this block entity.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var te = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *        c.send("Block entity Z: " + te.getZ());
     *    }
     * }</pre>
     *
     * @return Z coordinate
     */
    public int getZ();

    /**
     * Get the world this block entity is in, or null if it isn't bound to a world.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var te = c.getWorld().getBlockEntity(10, 64, 10);
     *        var world = te.getWorld();
     *
     *        if (world !== null)
     *        {
     *            c.send("Dimension: " + world.getDimensionKey());
     *        }
     *    }
     * }</pre>
     *
     * @return world containing this block entity, or null
     */
    public IScriptWorld getWorld();

    /**
     * Get the block state at this block entity's position.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var te = c.getWorld().getBlockEntity(10, 64, 10);
     *        var state = te.getBlockState();
     *
     *        c.send("Block at this position: " + state.getBlockId());
     *    }
     * }</pre>
     *
     * @return block state at this block entity's position
     */
    public IScriptBlockState getBlockState();

    /**
     * Mark this block entity's data as modified so it is saved and synced.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var te = c.getWorld().getBlockEntity(10, 64, 10);
     *        var data = te.getTileData();
     *
     *        data.setInt("visits", data.getInt("visits") + 1);
     *        te.markDirty();
     *    }
     * }</pre>
     */
    public void markDirty();

    /**
     * Remove this block entity from the world. Returns true if it was removed.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var te = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *        if (te !== null && te.remove())
     *        {
     *            c.send("Block entity removed");
     *        }
     *    }
     * }</pre>
     *
     * @return true if the block entity was removed
     */
    public boolean remove();

    /**
     * Get tile entity's ID.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var te = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *        if (te.getId() === "mappet:region")
     *        {
     *            c.send("This is a Mappet region block entity");
     *        }
     *    }
     * }</pre>
     *
     * @return block entity type ID, for example {@code "minecraft:chest"}
     */
    public String getId();

    /**
     * Check whether this tile entity is invalid (i.e. was removed from the world
     * or unavailable for some reason).
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var te = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *        if (te.isInvalid())
     *        {
     *            return;
     *        }
     *
     *        c.send("Block entity is valid: " + te.getId());
     *    }
     * }</pre>
     *
     * @return true if the block entity is invalid
     */
    public boolean isInvalid();

    /**
     * Get (a copy of) this tile entity's NBT data.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var te = c.getWorld().getBlockEntity(10, 64, 10);
     *        var data = te.getData();
     *
     *        c.send("Tile entity data: " + data.stringify());
     *    }
     * }</pre>
     *
     * @return copy of this block entity's NBT compound
     */
    public INBTCompound getData();

    /**
     * Overwrite NBT data of this tile entity. <b>WARNING</b>: use it only if you
     * know what are you doing as this method can corrupt tile entities.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var te = c.getWorld().getBlockEntity(10, 64, 10);
     *        var data = te.getData();
     *
     *        data.setString("CustomName", "Storage");
     *        te.setData(data);
     *    }
     * }</pre>
     *
     * @param compound NBT compound to apply to this block entity
     */
    public void setData(INBTCompound compound);

    /**
     * Get custom tag compound in which you can store any data you want.
     *
     * <p>Any changes to returned compound <b>will be reflected upon the tile
     * entity's data</b>.</p>
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var te = c.getWorld().getBlockEntity(10, 64, 10);
     *        var custom = te.getTileData();
     *
     *        custom.setInt("uses", custom.getInt("uses") + 1);
     *        te.markDirty();
     *    }
     * }</pre>
     *
     * @return custom NBT compound attached to this block entity
     */
    public INBTCompound getTileData();

    /**
     * Whether this block entity has an item inventory (chests, hoppers,
     * custom blocks with an inventory, etc.).
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var te = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *        if (te.hasInventory())
     *        {
     *            c.send("This block entity has an inventory");
     *        }
     *    }
     * }</pre>
     *
     * @return true if this block entity has an item inventory
     */
    public boolean hasInventory();

    /**
     * Get the item inventory of this block entity, or null when it has none.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var te = c.getWorld().getBlockEntity(10, 64, 10);
     *        var inventory = te.getInventory();
     *
     *        if (inventory !== null)
     *        {
     *            inventory.setStack(0, mappet.createItem("minecraft:diamond"));
     *        }
     *    }
     * }</pre>
     *
     * @return item inventory of this block entity, or null
     */
    public IScriptInventory getInventory();
}
