package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.data.ScriptVector;
import net.minecraft.world.World;

import java.util.List;

/**
 * Client-safe view of the local world.
 *
 * <p>Available as {@code c.getWorld()} (or {@code c.getClient().getWorld()}) in
 * client scripts. It provides read access to the local world as well as
 * local-only block, entity and particle changes that are not sent to the
 * server.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var world = c.getWorld();
 *     var pos = c.getPlayer().getPosition();
 *     var x = Math.floor(pos.x) + 2;
 *     var y = Math.floor(pos.y);
 *     var z = Math.floor(pos.z);
 *
 *     c.send("Dimension: " + world.getDimensionKey() + ", time: " + world.getTime());
 *
 *     // Change a block and spawn particles locally (server is not notified)
 *     var state = world.createBlockState("minecraft:oak_stairs[facing=east,half=top]");
 *
 *     world.setBlock(state, x, y, z);
 *     world.spawnParticles("minecraft:flame", 20, x + 0.5, y + 1, z + 0.5, 0.3, 0.3, 0.3, 0.02);
 *
 *     c.send("Local block at (" + x + ", " + y + ", " + z + ") is now " + world.getBlock(x, y, z).getBlockId());
 * }
 * }</pre>
 */
public interface IScriptWorld
{
    /**
     * Direct Minecraft world instance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var minecraftWorld = c.getWorld().getMinecraftWorld();
     *
     *     c.send("Minecraft world: " + minecraftWorld);
     * }
     * }</pre>
     *
     * @return underlying Minecraft world
     */
    World getMinecraftWorld();

    /**
     * Dimension ID: 0 - overworld, -1 - nether, 1 - end.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var dimension = c.getWorld().getDimensionId();
     *
     *     if (dimension === 0)
     *     {
     *         c.send("You are in the Overworld");
     *     }
     *     else if (dimension === -1)
     *     {
     *         c.send("You are in the Nether");
     *     }
     *     else if (dimension === 1)
     *     {
     *         c.send("You are in the End");
     *     }
     * }
     * }</pre>
     *
     * @return dimension ID
     */
    int getDimensionId();

    /**
     * Current time of day in ticks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var time = c.getWorld().getTime() % 24000;
     *
     *     if (time > 12000)
     *     {
     *         c.send("It is nighttime");
     *     }
     *     else
     *     {
     *         c.send("It is daytime");
     *     }
     * }
     * }</pre>
     *
     * @return time of day in ticks
     */
    long getTime();

    /**
     * Whether it is currently raining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getWorld().isRaining())
     *     {
     *         c.send("It is raining outside");
     *     }
     * }
     * }</pre>
     *
     * @return true when it is raining
     */
    boolean isRaining();

    /**
     * Block state at the given position.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = c.getWorld().getBlock(100, 64, 100);
     *
     *     c.send("Block at (100, 64, 100): " + block.getBlockId());
     * }
     * }</pre>
     *
     * @return block state at the given position
     */
    IScriptBlockState getBlock(int x, int y, int z);

    /**
     * Block state at the given position.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = mappet.vector(100, 64, 100);
     *     var block = c.getWorld().getBlock(pos);
     *
     *     c.send("Block at " + pos.x + ", " + pos.y + ", " + pos.z + ": " + block.getBlockId());
     * }
     * }</pre>
     *
     * @param pos position to check
     * @return block state at the given position
     */
    IScriptBlockState getBlock(ScriptVector pos);

    /**
     * Set a block locally. This only changes the client world; the server is
     * not notified and may overwrite it later.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var state = c.getWorld().createBlockState("minecraft:stone");
     *
     *     c.getWorld().setBlock(state, 100, 64, 100);
     * }
     * }</pre>
     */
    void setBlock(IScriptBlockState state, int x, int y, int z);

    /**
     * Set a block locally by registry ID. This only changes the client world;
     * the server is not notified and may overwrite it later.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getWorld().setBlock("minecraft:glass", 100, 64, 100);
     * }
     * }</pre>
     */
    void setBlock(String blockId, int x, int y, int z);

    /**
     * Remove a block locally. The server is not notified.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getWorld().removeBlock(100, 64, 100);
     * }
     * }</pre>
     */
    void removeBlock(int x, int y, int z);

    /**
     * Create a local block state by registry ID. Properties can be given in
     * brackets after the ID, for example {@code "minecraft:oak_stairs[facing=east]"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var state = c.getWorld().createBlockState("minecraft:oak_stairs[facing=east,half=top]");
     *
     *     c.getWorld().setBlock(state, 100, 64, 100);
     * }
     * }</pre>
     *
     * @param blockId block registry ID, optionally with properties
     * @return created block state
     */
    IScriptBlockState createBlockState(String blockId);

    /**
     * Create a local block state by registry ID and meta.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var state = c.getWorld().createBlockState("minecraft:stone", 0);
     *
     *     c.send("Block ID: " + state.getBlockId() + ", meta: " + state.getMeta());
     * }
     * }</pre>
     *
     * @param blockId block registry ID
     * @param meta state index
     * @return created block state
     */
    IScriptBlockState createBlockState(String blockId, int meta);

    /**
     * Whether a block entity exists at the given position.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getWorld().hasBlockEntity(10, 64, 10))
     *     {
     *         c.send("There is a block entity at (10, 64, 10)");
     *     }
     * }
     * }</pre>
     *
     * @return true when a block entity exists at the position
     */
    boolean hasBlockEntity(int x, int y, int z);

    /**
     * Block entity at the given position, or null.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (tile !== null)
     *     {
     *         c.send("Block entity: " + tile.getId());
     *     }
     * }
     * }</pre>
     *
     * @return block entity at the given position, or null
     */
    IScriptTileEntity getBlockEntity(int x, int y, int z);

    /**
     * Biome registry ID at the given position.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var biome = c.getWorld().getBiome(100, 64, 100);
     *
     *     c.send("Biome: " + biome);
     * }
     * }</pre>
     *
     * @return biome registry ID
     */
    String getBiome(int x, int y, int z);

    /**
     * Combined light level at the given position.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getPlayer().getPosition();
     *     var light = c.getWorld().getLight(Math.floor(pos.x), Math.floor(pos.y), Math.floor(pos.z));
     *
     *     c.send("Light level at player: " + light);
     * }
     * }</pre>
     *
     * @return combined light level
     */
    int getLight(int x, int y, int z);

    /**
     * Dimension registry key, e.g. {@code minecraft:overworld}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Current dimension: " + c.getWorld().getDimensionKey());
     * }
     * }</pre>
     *
     * @return dimension registry key
     */
    String getDimensionKey();

    /**
     * Whether the block at the given position is air.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getPlayer().getPosition();
     *
     *     if (c.getWorld().isAir(Math.floor(pos.x), Math.floor(pos.y), Math.floor(pos.z)))
     *     {
     *         c.send("The block at your position is air");
     *     }
     * }
     * }</pre>
     *
     * @return true when the block is air
     */
    boolean isAir(int x, int y, int z);

    /**
     * Block light level at the given position.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Block light: " + c.getWorld().getBlockLight(100, 64, 100));
     * }
     * }</pre>
     *
     * @return block light level
     */
    int getBlockLight(int x, int y, int z);

    /**
     * Sky light level at the given position.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Sky light: " + c.getWorld().getSkyLight(100, 64, 100));
     * }
     * }</pre>
     *
     * @return sky light level
     */
    int getSkyLight(int x, int y, int z);

    /**
     * Find a locally known entity by UUID. Returns null if the client doesn't
     * know about this entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var uuid = c.getPlayer().getUniqueId();
     *     var entity = c.getWorld().getEntity(uuid);
     *
     *     if (entity !== null)
     *     {
     *         c.send("Found entity: " + entity.getName());
     *     }
     * }
     * }</pre>
     *
     * @param uuid entity UUID string
     * @return entity with the given UUID, or null
     */
    IScriptEntity getEntity(String uuid);

    /**
     * Find a locally known entity by network entity ID.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var id = c.getPlayer().getMinecraftPlayer().getId();
     *     var entity = c.getWorld().getEntityById(id);
     *
     *     if (entity !== null)
     *     {
     *         c.send("Found entity: " + entity.getName());
     *     }
     * }
     * }</pre>
     *
     * @param id network entity ID
     * @return entity with the given network ID, or null
     */
    IScriptEntity getEntityById(int id);

    /**
     * All entities the client currently knows about.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entities = c.getWorld().getEntities();
     *
     *     c.send("Loaded entities: " + entities.size());
     * }
     * }</pre>
     *
     * @return list of locally known entities
     */
    List<IScriptEntity> getEntities();

    /**
     * All locally known players.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var players = c.getWorld().getPlayers();
     *
     *     for (var i = 0; i < players.size(); i++)
     *     {
     *         c.send("Player: " + players.get(i).getName());
     *     }
     * }
     * }</pre>
     *
     * @return list of locally known players
     */
    List<IScriptEntity> getPlayers();

    /**
     * Locally known entities within the given radius.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getPlayer().getPosition();
     *     var entities = c.getWorld().getEntitiesInRadius(pos.x, pos.y, pos.z, 10);
     *
     *     c.send("Entities within 10 blocks: " + entities.size());
     * }
     * }</pre>
     *
     * @return list of entities within the radius
     */
    List<IScriptEntity> getEntitiesInRadius(double x, double y, double z, double radius);

    /* Client-side particles */

    /**
     * Spawns a single local particle by registry ID.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getPlayer().getPosition();
     *
     *     c.getWorld().spawnParticle("minecraft:flame", pos.x, pos.y + 1, pos.z, 0, 0.05, 0);
     * }
     * }</pre>
     */
    void spawnParticle(String particleId, double x, double y, double z, double velocityX, double velocityY, double velocityZ);

    /**
     * Spawns multiple local particles by registry ID.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getPlayer().getPosition();
     *
     *     c.getWorld().spawnParticles("minecraft:flame", 20, pos.x, pos.y + 1, pos.z, 0.3, 0.3, 0.3, 0.02);
     * }
     * }</pre>
     */
    void spawnParticles(String particleId, int count, double x, double y, double z, double dx, double dy, double dz, double speed);

    /**
     * Spawns local block break particles.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getPlayer().getPosition();
     *     var state = c.getWorld().createBlockState("minecraft:stone");
     *
     *     c.getWorld().spawnBlockParticles(state, 20, pos.x, pos.y + 1, pos.z, 0.3, 0.3, 0.3, 0.02);
     * }
     * }</pre>
     */
    void spawnBlockParticles(IScriptBlockState state, int count, double x, double y, double z, double dx, double dy, double dz, double speed);

    /**
     * Spawns local item particles.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getPlayer().getPosition();
     *     var item = c.getPlayer().getMainItem();
     *
     *     c.getWorld().spawnItemParticles(item, 20, pos.x, pos.y + 1, pos.z, 0.3, 0.3, 0.3, 0.02);
     * }
     * }</pre>
     */
    void spawnItemParticles(IScriptItemStack stack, int count, double x, double y, double z, double dx, double dy, double dz, double speed);

    /**
     * Spawns local colored dust particles.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getPlayer().getPosition();
     *
     *     c.getWorld().spawnDustParticles(0x00aaff, 1.0, 20, pos.x, pos.y + 1, pos.z, 0.3, 0.3, 0.3, 0.02);
     * }
     * }</pre>
     */
    void spawnDustParticles(int color, float size, int count, double x, double y, double z, double dx, double dy, double dz, double speed);
}
