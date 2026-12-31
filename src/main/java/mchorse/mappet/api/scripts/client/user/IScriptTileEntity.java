package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import net.minecraft.block.entity.BlockEntity;

/**
 * Client-safe view of a block entity.
 *
 * <p>Obtained from {@link IScriptWorld#getBlockEntity(int, int, int)}. It exposes
 * the block entity type and NBT data; changes made through
 * {@link #setData(INBTCompound)} are local-only and are not sent to the
 * server.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
 *
 *     if (tile === null || tile.isInvalid())
 *     {
 *         c.send("No valid block entity at (10, 64, 10)");
 *         return;
 *     }
 *
 *     c.send("Block entity type: " + tile.getId());
 *
 *     var data = tile.getData();
 *
 *     data.setString("CustomName", "Local Chest");
 *     tile.setData(data);
 *
 *     c.send("Local tile data: " + tile.getData().stringify());
 * }
 * }</pre>
 */
public interface IScriptTileEntity
{
    /**
     * Get the underlying Minecraft block entity instance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (tile !== null)
     *     {
     *         c.send("Minecraft block entity: " + tile.getMinecraftBlockEntity());
     *     }
     * }
     * }</pre>
     *
     * @return underlying Minecraft block entity
     */
    BlockEntity getMinecraftBlockEntity();

    /**
     * Block entity type ID, e.g. {@code minecraft:chest}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (tile !== null)
     *     {
     *         c.send("Block entity type: " + tile.getId());
     *     }
     * }
     * }</pre>
     */
    String getId();

    /**
     * Whether this block entity has been removed or is otherwise invalid.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (tile !== null && tile.isInvalid())
     *     {
     *         c.send("Block entity is no longer valid");
     *     }
     * }
     * }</pre>
     *
     * @return true when the block entity is invalid
     */
    boolean isInvalid();

    /**
     * Get a copy of this block entity's NBT data.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (tile !== null)
     *     {
     *         c.send("Tile data: " + tile.getData().stringify());
     *     }
     * }
     * }</pre>
     *
     * @return copy of the block entity's NBT data
     */
    INBTCompound getData();

    /**
     * Local-only NBT overwrite. Changes only the client-side block entity and
     * are not sent to the server.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (tile !== null)
     *     {
     *         var data = tile.getData();
     *
     *         data.setString("CustomName", "Local Chest");
     *         tile.setData(data);
     *     }
     * }
     * }</pre>
     *
     * @param data NBT compound to apply locally
     */
    void setData(INBTCompound data);
}
