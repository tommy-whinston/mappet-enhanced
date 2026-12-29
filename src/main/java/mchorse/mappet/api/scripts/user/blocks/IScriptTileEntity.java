package mchorse.mappet.api.scripts.user.blocks;

import mchorse.mappet.api.scripts.user.items.IScriptInventory;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import net.minecraft.block.entity.BlockEntity;

/**
 * Tile entity interface.
 *
 * <p>This interface represents MinecraftClient tile entities, which are special
 * kind of entities that exist within blocks (like crafting tables, chests,
 * furnance, etc.).</p>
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
     * Get MinecraftClient tile entity instance. <b>BEWARE:</b> you need to know the MCP
     * mappings in order to directly call methods on this instance!
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var itemInFirstSlot = c.getWorld().getBlockEntity(-218, 101, 199).getMinecraftBlockEntity().func_70301_a(0)
     *
     *     c.send(itemInFirstSlot)
     * }
     * }</pre>
     */
    public BlockEntity getMinecraftBlockEntity();

    /** Legacy 1.12 API name retained so existing scripts keep working. */
    @Deprecated
    public default BlockEntity getMinecraftTileEntity()
    {
        return this.getMinecraftBlockEntity();
    }

    /**
     * Get tile entity's ID.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var BlockBlockEntity = c.getWorld().getBlockEntity(-218, 101, 199)
     *
     *     c.send(BlockBlockEntity.getId())
     * }
     * }</pre>
     */
    public String getId();

    /**
     * Check whether this tile entity is invalid (i.e. was removed from the world
     * or unavailable for some reason).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var BlockBlockEntity = c.getWorld().getBlockEntity(-218, 101, 199)
     *
     *     c.send(BlockBlockEntity.isRemoved())
     * }
     * }</pre>
     */
    public boolean isInvalid();

    /**
     * Get (a copy of) this tile entity's NBT data.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var BlockBlockEntity = c.getWorld().getBlockEntity(-218, 101, 199)
     *
     *     c.send(BlockBlockEntity.getData())
     * }
     * }</pre>
     */
    public INBTCompound getData();

    /**
     * Overwrite NBT data of this tile entity. <b>WARNING</b>: use it only if you
     * know what are you doing as this method can corrupt tile entities.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var BlockBlockEntity = c.getWorld().getBlockEntity(-218, 101, 199)
     *     var tag = mappet.createCompound('{CookTime:0,x:-218,BurnTime:0,y:101,z:199,Item:[],id:"minecraft:furnace",CookTimeTotal:0,Lock:""}')
     *
     *     BlockBlockEntity.setData(tag)
     * }
     * }</pre>
     */
    public void setData(INBTCompound compound);

    /**
     * Get Forge's custom tag compound in which you can story any
     * data you want.
     *
     * <p>There is no setter method as you can directly work with returned
     * NBT compound. Any changes to returned compound <b>will be reflected
     * upon tile entity's data</b>.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var BlockBlockEntity = c.getWorld().getBlockEntity(-218, 101, 199)
     *
     *     c.send(BlockBlockEntity.getTileData())
     * }
     * }</pre>
     */
    public INBTCompound getTileData();

    /**
     * Whether this block entity has an item inventory (chests, hoppers,
     * custom blocks with an inventory, etc.).
     */
    public boolean hasInventory();

    /**
     * Get the item inventory of this block entity, or null when it has none.
     * Works for vanilla containers and custom blocks with an inventory.
     *
     * <pre>{@code
     *    var tile = c.getWorld().getBlockEntity(x, y, z);
     *
     *    if (tile != null && tile.hasInventory())
     *    {
     *        var inventory = tile.getInventory();
     *
     *        inventory.setStack(0, mappet.createItem("minecraft:diamond"));
     *        c.send("Slots: " + inventory.size());
     *    }
     * }</pre>
     */
    public IScriptInventory getInventory();
}
