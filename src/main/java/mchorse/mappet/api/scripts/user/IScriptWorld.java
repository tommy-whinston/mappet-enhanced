package mchorse.mappet.api.scripts.user;

import mchorse.mappet.api.scripts.user.blocks.IScriptBlockState;
import mchorse.mappet.api.scripts.user.blocks.IScriptTileEntity;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.api.scripts.user.entities.IScriptEntityItem;
import mchorse.mappet.api.scripts.user.entities.IScriptNpc;
import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;
import mchorse.mappet.api.scripts.user.items.IScriptInventory;
import mchorse.mappet.api.scripts.user.items.IScriptItemStack;
import mchorse.mappet.api.scripts.user.mappet.IMappetSchematic;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.scripts.user.scoreboard.IScriptScoreboard;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.world.World;

import javax.vecmath.Vector3d;
import java.util.List;

/**
 * This interface represent a world passed in the event.
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var world = c.getWorld();
 *
 *        // Do something with world...
 *    }
 * }</pre>
 */
public interface IScriptWorld
{
    /**
     * Get MinecraftClient world instance. <b>BEWARE:</b> you need to know the MCP
     * mappings in order to directly call methods on this instance!
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var seaLevel = c.getWorld().getMinecraftWorld().field_181546_a //Sea level
     *
     *     c.send(seaLevel)
     * }
     * }</pre>
     */
    public World getMinecraftWorld();

    /**
     * Set a game rule to a given value.
     *
     * <pre>{@code
     *   c.getWorld().setGameRule("keepInventory", true); //btw you can NOT write 1 instead of true
     *   c.getWorld().setGameRule("randomTickSpeed", 100);
     * }</pre>
     *
     * @param gameRule The name of the game rule to be set.
     * @param value The value to set the game rule to. The type of the value should match the expected type for the game rule.
     */
    public void setGameRule(String gameRule, Object value);

    /**
     * Get a game rule value.
     *
     * <pre>{@code
     *   var keepInventory = c.getWorld().getGameRule("keepInventory");
     *   var randomTickSpeed = c.getWorld().getGameRule("randomTickSpeed");
     *
     *   c.send("Keep inventory: " + keepInventory);
     *   c.send("Random tick speed: " + randomTickSpeed);
     * }</pre>
     *
     * @param gameRule The name of the game rule to get the value of.
     * @return The value of the game rule. The type of the value will match the expected type for the game rule.
     */
    public Object getGameRule(String gameRule);

    /**
     * Set a block at XYZ, use {@link IScriptFactory#createBlockState(String, int)}
     * to get the block state.
     *
     * <pre>{@code
     *    var coarse_dirt = mappet.createBlockState("minecraft:dirt", 1);
     *
     *    c.getWorld().setBlock(coarse_dirt, 214, 3, 509);
     * }</pre>
     */
    public void setBlock(IScriptBlockState state, int x, int y, int z);

    /**
     * Set a block at XYZ with explicit Minecraft update flags
     * (1 = notify neighbors, 2 = notify listeners, 16 = no neighbor drops,
     * 32 = no neighbor drops, etc.).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stone = mappet.createBlockState("minecraft:stone");
     *
     *     // Flags 3 notify neighbors and listeners
     *     var changed = c.getWorld().setBlock(stone, 10, 64, 10, 3);
     *
     *     c.send("Block changed: " + changed);
     * }
     * }</pre>
     *
     * @return whether the block was changed
     */
    public boolean setBlock(IScriptBlockState state, int x, int y, int z, int flags);

    /**
     * Set a block at XYZ, optionally notifying neighboring blocks (physics,
     * redstone, sand falling, etc.). Uses flags 3 when true and 2 when false.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var glass = mappet.createBlockState("minecraft:glass");
     *
     *     // Notify neighboring blocks so sand above can fall
     *     var changed = c.getWorld().setBlock(glass, 10, 64, 10, true);
     *
     *     c.send("Block changed: " + changed);
     * }
     * }</pre>
     *
     * @return whether the block was changed
     */
    public boolean setBlock(IScriptBlockState state, int x, int y, int z, boolean notifyNeighbors);

    /**
     * Set a block at XYZ and notify neighbors (flags = 3).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var gold = mappet.createBlockState("minecraft:gold_block");
     *     var pos = c.getSubject().getPosition();
     *     var changed = c.getWorld().setBlockAndUpdate(gold, Math.floor(pos.x), Math.floor(pos.y), Math.floor(pos.z));
     *
     *     c.send("Placed block: " + changed);
     * }
     * }</pre>
     *
     * @return whether the block was changed
     */
    public boolean setBlockAndUpdate(IScriptBlockState state, int x, int y, int z);

    /**
     * Break a block at XYZ, optionally dropping its items and attributing the
     * break to the given entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var broke = c.getWorld().breakBlock(10, 64, 10, true, c.getSubject());
     *
     *     if (broke)
     *     {
     *         c.send("Block broken and its drops were spawned");
     *     }
     * }
     * }</pre>
     *
     * @return whether the block was broken
     */
    public boolean breakBlock(int x, int y, int z, boolean dropItems, IScriptEntity breaker);

    /**
     * Break a block at XYZ without dropping items.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getWorld().breakBlock(10, 64, 10))
     *     {
     *         c.send("Block removed without drops");
     *     }
     * }
     * }</pre>
     *
     * @return whether the block was broken
     */
    public default boolean breakBlock(int x, int y, int z)
    {
        return this.breakBlock(x, y, z, false, null);
    }

    /**
     * Set a block at XYZ by registry ID, optionally with properties in brackets.
     *
     * <pre>{@code
     *    c.getWorld().setBlock("minecraft:oak_stairs[facing=east,half=top]", 214, 3, 509);
     *    c.getWorld().setBlock("mappet:custom/demo_lamp[lit=true,color=green,level=3]", 214, 3, 509);
     * }</pre>
     */
    public void setBlock(String blockId, int x, int y, int z);

    /**
     * Remove a block at given XYZ.
     *
     * <pre>{@code
     *   c.getWorld().removeBlock(214, 3, 509);
     * }</pre>
     */
    public void removeBlock(int x, int y, int z);

    /**
     * Get block state at given XYZ.
     *
     * <pre>{@code
     *    var block = c.getWorld().getBlock(214, 3, 509);
     *
     *    c.send("Block at (214, 3, 509) is " + block.getBlockId());
     * }</pre>
     *
     * @return a block state at given XYZ, or null if the chunk isn't loaded
     */
    public IScriptBlockState getBlock(int x, int y, int z);

    /**
     * Get block state at given XYZ.
     *
     * <pre>{@code
     *    var block = c.getWorld().getBlock(mappet.vector3(214, 3, 509));
     *
     *    c.send("Block at (214, 3, 509) is " + block.getBlockId());
     * }</pre>
     *
     * @return a block state at given XYZ, or null if the chunk isn't loaded
     */
    public IScriptBlockState getBlock(ScriptVector pos);

    /**
     * Whether a tile entity is present at given XYZ.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hasBlockEntity = c.getWorld().hasBlockEntity(0, 80, 0)
     *
     *     c.send(hasBlockEntity)
     * }
     * }</pre>
     */
    public boolean hasBlockEntity(int x, int y, int z);

    /**
     * Legacy 1.12 API name retained so existing scripts keep working.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getWorld().hasTileEntity(10, 64, 10))
     *     {
     *         c.send("There is a block entity at (10, 64, 10)");
     *     }
     * }
     * }</pre>
     */
    @Deprecated
    public default boolean hasTileEntity(int x, int y, int z)
    {
        return this.hasBlockEntity(x, y, z);
    }

    /**
     * Replace all blocks in the given area with the given block state.
     *
     * <pre>{@code
     * c.getWorld().replaceBlocks(
     *    mappet.createBlockState("minecraft:dirt", 0),
     *    mappet.createBlockState("minecraft:dirt", 1),
     *    mappet.vector3(214, 3, 509),
     *    mappet.vector3(214, 3, 509)
     * );
     * }</pre>
     */
    public int replaceBlocks(IScriptBlockState blockToBeReplaced, IScriptBlockState newBlock, Vector3d pos1, Vector3d pos2);

    /**
     * Replace blocks in the area between two corner vectors, returning the
     * number of replaced blocks. The operation is limited to 32768 blocks and
     * skips unloaded chunks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var count = c.getWorld().replaceBlocks(
     *         mappet.createBlockState("minecraft:stone"),
     *         mappet.createBlockState("minecraft:diamond_block"),
     *         mappet.vector(0, 60, 0),
     *         mappet.vector(15, 70, 15)
     *     );
     *
     *     c.send("Replaced blocks: " + count);
     * }
     * }</pre>
     *
     * @param blockToBeReplaced block state that should be replaced
     * @param newBlock block state to place in its place
     * @param pos1 first corner of the area
     * @param pos2 opposite corner of the area
     * @return number of replaced blocks
     */
    public int replaceBlocks(IScriptBlockState blockToBeReplaced, IScriptBlockState newBlock, ScriptVector pos1, ScriptVector pos2);

    /**
     * Replace blocks within a spherical radius around the center vector,
     * returning the number of replaced blocks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getSubject().getPosition();
     *     var count = c.getWorld().replaceBlocks(
     *         mappet.createBlockState("minecraft:dirt"),
     *         mappet.createBlockState("minecraft:grass_block"),
     *         mappet.vector(pos.x, pos.y, pos.z),
     *         5
     *     );
     *
     *     c.send("Replaced blocks: " + count);
     * }
     * }</pre>
     *
     * @param blockToBeReplaced block state that should be replaced
     * @param newBlock block state to place in its place
     * @param center center of the sphere
     * @param radius radius in blocks
     * @return number of replaced blocks
     */
    public int replaceBlocks(IScriptBlockState blockToBeReplaced, IScriptBlockState newBlock, ScriptVector center, int radius);

    /**
     * Replace all blocks in the given area with the given block state and tile entity data.
     *
     * <pre>{@code
     * c.getWorld().replaceBlocks(
     *    mappet.createBlockState("minecraft:dirt", 0),
     *    mappet.createBlockState("blockbuster:model", 0),
     *    mappet.createCompound('{Morph:{Settings:{Hands:1b},Name:"blockbuster.fred"},id:"minecraft:blockbuster_model_tile_entity"}'),
     *    mappet.vector3(171, 61, 279),
     *    mappet.vector3(176, 64, 276)
     * );
     * }</pre>
     */
    public int replaceBlocks(IScriptBlockState blockToBeReplaced, IScriptBlockState newBlock, INBTCompound tileData, Vector3d pos1, Vector3d pos2);

    /**
     * Replace blocks in the area between two corner vectors and write the
     * given tile entity data into each replaced block, returning the number of
     * replaced blocks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var loot = mappet.createCompound('{LootTable:"minecraft:chests/simple_dungeon"}');
     *     var count = c.getWorld().replaceBlocks(
     *         mappet.createBlockState("minecraft:dirt"),
     *         mappet.createBlockState("minecraft:chest[facing=north]"),
     *         loot,
     *         mappet.vector(0, 60, 0),
     *         mappet.vector(4, 62, 4)
     *     );
     *
     *     c.send("Placed chests: " + count);
     * }
     * }</pre>
     *
     * @param blockToBeReplaced block state that should be replaced
     * @param newBlock block state to place in its place
     * @param tileData tile entity NBT data written into every replaced block
     * @param pos1 first corner of the area
     * @param pos2 opposite corner of the area
     * @return number of replaced blocks
     */
    public int replaceBlocks(IScriptBlockState blockToBeReplaced, IScriptBlockState newBlock, INBTCompound tileData, ScriptVector pos1, ScriptVector pos2);

    /**
     * Replace blocks within a spherical radius around the center vector and
     * write the given tile entity data into each replaced block.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getSubject().getPosition();
     *     var loot = mappet.createCompound('{LootTable:"minecraft:chests/simple_dungeon"}');
     *     var count = c.getWorld().replaceBlocks(
     *         mappet.createBlockState("minecraft:stone"),
     *         mappet.createBlockState("minecraft:chest"),
     *         loot,
     *         mappet.vector(pos.x, pos.y, pos.z),
     *         3
     *     );
     *
     *     c.send("Placed chests: " + count);
     * }
     * }</pre>
     *
     * @param blockToBeReplaced block state that should be replaced
     * @param newBlock block state to place in its place
     * @param tileData tile entity NBT data written into every replaced block
     * @param center center of the sphere
     * @param radius radius in blocks
     * @return number of replaced blocks
     */
    public int replaceBlocks(IScriptBlockState blockToBeReplaced, IScriptBlockState newBlock, INBTCompound tileData, ScriptVector center, int radius);

    /**
     * Get tile entity at given XYZ.
     *
     * <pre>{@code
     *    var tile = c.getWorld().getBlockEntity(214, 3, 509);
     *
     *    if (tile)
     *    {
     *        c.send("Tile entity at (214, 3, 509) is " + tile.getId());
     *    }
     *    else
     *    {
     *        c.send("There is no tile entity at (214, 3, 509)");
     *    }
     * }</pre>
     */
    public IScriptTileEntity getBlockEntity(int x, int y, int z);

    /**
     * Get block entity at the given position (rounded down to block coordinates).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getSubject().getPosition();
     *     var tile = c.getWorld().getBlockEntity(mappet.vector(pos.x, pos.y - 1, pos.z));
     *
     *     if (tile !== null)
     *     {
     *         c.send("Block entity below player: " + tile.getId());
     *     }
     * }
     * }</pre>
     *
     * @param pos position of the block entity
     * @return block entity at the given position, or {@code null}
     */
    public IScriptTileEntity getBlockEntity(ScriptVector pos);

    /**
     * Legacy 1.12 API name retained so existing scripts keep working.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getTileEntity(10, 64, 10);
     *
     *     if (tile !== null)
     *     {
     *         c.send("Tile entity: " + tile.getId());
     *     }
     * }
     * }</pre>
     */
    @Deprecated
    public default IScriptTileEntity getTileEntity(int x, int y, int z)
    {
        return this.getBlockEntity(x, y, z);
    }

    /**
     * Get the biome ID at the given block coordinates.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var biome = c.getWorld().getBiome(10, 64, 10);
     *
     *     c.send("Biome ID: " + biome);
     * }
     * }</pre>
     *
     * @return biome registry ID, or an empty string when the chunk isn't loaded
     */
    public String getBiome(int x, int y, int z);

    /**
     * Get the biome ID at the given position.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getSubject().getPosition();
     *     var biome = c.getWorld().getBiome(mappet.vector(pos.x, pos.y, pos.z));
     *
     *     c.send("Current biome: " + biome);
     * }
     * }</pre>
     *
     * @param pos position to check
     * @return biome registry ID, or an empty string when the chunk isn't loaded
     */
    public String getBiome(ScriptVector pos);

    /**
     * Get the combined light level at the given block coordinates.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var light = c.getWorld().getLight(10, 64, 10);
     *
     *     c.send("Combined light level: " + light);
     * }
     * }</pre>
     *
     * @return combined light level (0-15)
     */
    public int getLight(int x, int y, int z);

    /**
     * Get the combined light level at the given position.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getSubject().getPosition();
     *     var light = c.getWorld().getLight(mappet.vector(pos.x, pos.y + 1, pos.z));
     *
     *     c.send("Light at head: " + light);
     * }
     * }</pre>
     *
     * @param pos position to check
     * @return combined light level (0-15)
     */
    public int getLight(ScriptVector pos);

    /**
     * Get the combined light level at the given block coordinates.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var light = c.getWorld().getLight(10, 64, 10, true);
     *
     *     c.send("Light including neighbors: " + light);
     * }
     * }</pre>
     *
     * @param checkNeighbors whether to also check neighboring block light levels and pick the brightest one
     * @return combined light level (0-15)
     */
    public int getLight(int x, int y, int z, boolean checkNeighbors);

    /**
     * Get the combined light level at the given position.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getSubject().getPosition();
     *     var light = c.getWorld().getLight(mappet.vector(pos.x, pos.y + 1, pos.z), true);
     *
     *     c.send("Light at head: " + light);
     * }
     * }</pre>
     *
     * @param pos position to check
     * @param checkNeighbors kept for symmetry with the coordinate overload; this overload currently ignores it
     * @return combined light level (0-15)
     */
    public int getLight(ScriptVector pos, boolean checkNeighbors);

    /**
     * Get the block light level at the given coordinates (0 when the chunk isn't loaded).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var blockLight = c.getWorld().getBlockLight(10, 64, 10);
     *
     *     c.send("Block light: " + blockLight);
     * }
     * }</pre>
     *
     * @return block light level (0-15)
     */
    public int getBlockLight(int x, int y, int z);

    /**
     * Get the sky light level at the given coordinates (0 when the chunk isn't loaded).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var skyLight = c.getWorld().getSkyLight(10, 64, 10);
     *
     *     c.send("Sky light: " + skyLight);
     * }
     * }</pre>
     *
     * @return sky light level (0-15)
     */
    public int getSkyLight(int x, int y, int z);

    /**
     * Get the top solid/motion-blocking Y coordinate at the given X and Z.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getSubject().getPosition();
     *     var topY = c.getWorld().getTopY(Math.floor(pos.x), Math.floor(pos.z));
     *
     *     c.send("Highest motion-blocking block Y: " + topY);
     * }
     * }</pre>
     *
     * @return Y coordinate of the highest motion-blocking block
     */
    public int getTopY(int x, int z);

    /**
     * Whether the block position's chunk is loaded.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getSubject().getPosition();
     *     var loaded = c.getWorld().isBlockLoaded(Math.floor(pos.x), Math.floor(pos.y), Math.floor(pos.z));
     *
     *     c.send("Player's block is loaded: " + loaded);
     * }
     * }</pre>
     *
     * @return whether the chunk at the given block position is loaded
     */
    public boolean isBlockLoaded(int x, int y, int z);

    /**
     * Get the world's spawn point.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var spawn = c.getWorld().getSpawnPoint();
     *
     *     c.send("Spawn point: " + spawn.x + ", " + spawn.y + ", " + spawn.z);
     * }
     * }</pre>
     *
     * @return spawn point coordinates
     */
    public ScriptVector getSpawnPoint();

    /**
     * Set the world's spawn point with the given angle.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     // Set spawn at x=0, y=70, z=0 facing south
     *     c.getWorld().setSpawnPoint(0.5, 70, 0.5, 90);
     *
     *     c.send("Spawn point updated");
     * }
     * }</pre>
     *
     * @param x X coordinate of the new spawn point
     * @param y Y coordinate of the new spawn point
     * @param z Z coordinate of the new spawn point
     * @param angle spawn yaw angle in degrees
     */
    public void setSpawnPoint(double x, double y, double z, float angle);

    /**
     * Whether it is daytime in this world.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getWorld().isDay())
     *     {
     *         c.send("It is daytime");
     *     }
     * }
     * }</pre>
     *
     * @return whether it is daytime
     */
    public boolean isDay();

    /**
     * Whether it is nighttime in this world.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getWorld().isNight())
     *     {
     *         c.send("It is nighttime");
     *     }
     * }
     * }</pre>
     *
     * @return whether it is nighttime
     */
    public boolean isNight();

    /**
     * Get all players currently in this world.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var players = c.getWorld().getPlayers();
     *
     *     c.send("Players in this world: " + players.size());
     *
     *     for each (var player in players)
     *     {
     *         c.send(player.getName() + " at " + player.getPosition());
     *     }
     * }
     * }</pre>
     *
     * @return list of players in this world
     */
    public List<IScriptPlayer> getPlayers();

    /**
     * Get the closest player to the given point within the maximum distance,
     * or null when no player is close enough.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getSubject().getPosition();
     *     var player = c.getWorld().getClosestPlayer(pos.x, pos.y, pos.z, 10);
     *
     *     if (player !== null)
     *     {
     *         c.send("Closest player: " + player.getName());
     *     }
     * }
     * }</pre>
     *
     * @return closest player within the given distance, or {@code null}
     */
    public IScriptPlayer getClosestPlayer(double x, double y, double z, double maxDistance);

    /**
     * Get the dimension key like {@code "minecraft:overworld"} or {@code "mod:custom"}.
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
    public String getDimensionKey();

    /**
     * Check whether the chunk with the given block coordinates is loaded.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getSubject().getPosition();
     *
     *     if (!c.getWorld().isChunkLoaded(Math.floor(pos.x), Math.floor(pos.z)))
     *     {
     *         c.send("This chunk is not loaded");
     *     }
     * }
     * }</pre>
     *
     * @param x block X coordinate
     * @param z block Z coordinate
     * @return whether the chunk containing the given block coordinates is loaded
     */
    public boolean isChunkLoaded(int x, int z);

    /**
     * Load the chunk with the given block coordinates.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getSubject().getPosition();
     *     var x = Math.floor(pos.x) + 64;
     *     var z = Math.floor(pos.z);
     *
     *     c.getWorld().loadChunk(x, z);
     *     c.send("Requested chunk at " + x + ", " + z);
     * }
     * }</pre>
     *
     * @param x block X coordinate
     * @param z block Z coordinate
     */
    public void loadChunk(int x, int z);

    /**
     * Delete a custom dimension. Vanilla dimensions cannot be deleted and
     * throw {@link UnsupportedOperationException}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var world = c.getServer().getWorld("mymod:custom");
     *
     *     if (world !== null)
     *     {
     *         world.delete();
     *         c.send("Custom dimension deleted");
     *     }
     * }
     * }</pre>
     */
    public void delete();

    /**
     * Check whether there is an inventory tile entity at given XYZ.
     *
     * <pre>{@code
     *    var world = c.getWorld();
     *
     *    if (world.hasInventory(214, 4, 512))
     *    {
     *        var inventory = world.getInventory(214, 4, 512);
     *
     *        inventory.setStack(0, mappet.createItem("minecraft:diamond_hoe"));
     *        c.send("There is a surprise for you in chest at (214, 4, 512) :)");
     *    }
     *    else
     *    {
     *        c.send("There is no chest at (214, 4, 512)...");
     *    }
     * }</pre>
     */
    public boolean hasInventory(int x, int y, int z);

    /**
     * Get inventory tile entity at given XYZ. Works for vanilla containers and
     * custom blocks with an inventory (see also {@link IScriptTileEntity#getInventory()}).
     *
     * <pre>{@code
     *    var world = c.getWorld();
     *    var inventory = world.getInventory(214, 4, 512);
     *
     *    if (world.hasInventory(214, 4, 512))
     *    {
     *        var inventory = world.getInventory(214, 4, 512);
     *
     *        inventory.clear();
     *    }
     * }</pre>
     *
     * @return an inventory at given XYZ, or <code>null</code> if an inventory tile entity isn't present.
     */
    public IScriptInventory getInventory(int x, int y, int z);

    /**
     * Trigger a custom block trigger by its type at given position.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getBlockPos();
     *
     *     if (pos !== null)
     *     {
     *         var triggered = c.getWorld().triggerCustomBlock(pos.x, pos.y, pos.z, "interact", c);
     *
     *         c.send("Triggered: " + triggered);
     *     }
     * }
     * }</pre>
     *
     * @param x X coordinate of the custom block
     * @param y Y coordinate of the custom block
     * @param z Z coordinate of the custom block
     * @param type trigger type name (for example {@code "interact"}, {@code "break"} or {@code "place"})
     * @param event event used as trigger context
     * @return whether the custom block has a matching non-empty trigger
     */
    public boolean triggerCustomBlock(int x, int y, int z, String type, mchorse.mappet.api.scripts.user.IScriptEvent event);

    /**
     * Get typed region block entity at given position, or null.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = c.getWorld().getRegion(100, 64, -50);
     *
     *     if (region !== null)
     *     {
     *         c.send("Region name: " + region.getName());
     *     }
     * }
     * }</pre>
     *
     * @param x X coordinate of the region block
     * @param y Y coordinate of the region block
     * @param z Z coordinate of the region block
     * @return region block entity at the given position, or {@code null}
     */
    public mchorse.mappet.api.scripts.user.content.IScriptRegionTileEntity getRegion(int x, int y, int z);

    /**
     * Get all typed region block entities in this world.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var regions = c.getWorld().getRegions();
     *
     *     for each (var region in regions)
     *     {
     *         c.send("Region: " + region.getName() + " at " + region.getPosition());
     *     }
     * }
     * }</pre>
     *
     * @return list of all region block entities in this world
     */
    public java.util.List<mchorse.mappet.api.scripts.user.content.IScriptRegionTileEntity> getRegions();

    /**
     * Get all typed region block entities in this world with given name.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var spawnRegions = c.getWorld().getRegions("spawn");
     *
     *     c.send("Found " + spawnRegions.size() + " spawn region(s)");
     * }
     * }</pre>
     *
     * @param name region name to filter by
     * @return list of matching region block entities
     */
    public java.util.List<mchorse.mappet.api.scripts.user.content.IScriptRegionTileEntity> getRegions(String name);

    /**
     * Check whether it's raining in the world.
     *
     * <pre>{@code
     *    var world = c.getWorld();
     *    var pos = c.getSubject().getPosition();
     *
     *    // If it's raining in the world, then drop a diamond
     *    // If not, then drop a dirt block
     *    if (world.isRaining())
     *    {
     *        world.dropItemStack(mappet.createItem("minecraft:diamond"), pos.x, pos.y + 3, pos.z);
     *    }
     *    else
     *    {
     *        world.dropItemStack(mappet.createItem("minecraft:dirt"), pos.x, pos.y + 3, pos.z);
     *    }
     * }</pre>
     *
     * @return whether it is currently raining in this world
     */
    public boolean isRaining();

    /**
     * Set raining state.
     *
     * <pre>{@code
     *    c.getWorld().setRaining(true);
     *    c.send("The ritual dance got successfully completed!");
     * }</pre>
     */
    public void setRaining(boolean raining);

    /**
     * Get whether it's currently thundering in the world.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getWorld().isThundering())
     *     {
     *         c.send("A thunderstorm is raging");
     *     }
     * }
     * }</pre>
     *
     * @return whether it is currently thundering
     */
    public boolean isThundering();

    /**
     * Set thundering state (without changing the current raining state).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getWorld().setThundering(true);
     *     c.send("Thunderstorm started");
     * }
     * }</pre>
     *
     * @param thundering whether it should thunder
     */
    public void setThundering(boolean thundering);

    /**
     * Configure weather with explicit durations.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     // Clear weather for 6000 ticks, then rain with thunder for 12000 ticks
     *     c.getWorld().setWeather(6000, 12000, true, true);
     *     c.send("Weather changed");
     * }
     * }</pre>
     *
     * @param clearTicks ticks until weather becomes clear
     * @param rainTicks ticks the weather event lasts
     * @param raining whether it should rain
     * @param thundering whether it should thunder
     */
    public void setWeather(int clearTicks, int rainTicks, boolean raining, boolean thundering);

    /**
     * Get current rain gradient (0..1).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var gradient = c.getWorld().getRainGradient(1.0);
     *
     *     c.send("Rain gradient: " + gradient);
     * }
     * }</pre>
     *
     * @param delta partial tick time
     * @return rain gradient in the 0..1 range
     */
    public float getRainGradient(float delta);

    /**
     * Get current thunder gradient (0..1).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var gradient = c.getWorld().getThunderGradient(1.0);
     *
     *     c.send("Thunder gradient: " + gradient);
     * }
     * }</pre>
     *
     * @param delta partial tick time
     * @return thunder gradient in the 0..1 range
     */
    public float getThunderGradient(float delta);

    /**
     * Get current time of day (the one that is set by <code>/time set</code> command).
     *
     * <pre>{@code
     *    if (c.getWorld().getTime() % 24000 > 12000)
     *    {
     *        c.getSubject().send("Good night!");
     *    }
     *    else
     *    {
     *        c.getSubject().send("Good day!");
     *    }
     * }</pre>
     */
    public long getTime();

    /**
     * Set current time of day.
     *
     * <pre>{@code
     *    c.getWorld().setTime(14000);
     *    c.send("Another ritual dance got successfully completed!");
     * }</pre>
     */
    public void setTime(long time);

    /**
     * Get total time that this world existed for (in ticks).
     *
     * <pre>{@code
     *    if (c.getWorld().getTotalTime() > 20 * 600)
     *    {
     *        c.send("You had only 10 minutes to complete the map...");
     *        c.send("Initiating SELF-DESTRUCT mode!");
     *
     *        // TODO: implement self-destruction
     *    }
     * }</pre>
     */
    public long getTotalTime();

    /**
     * Get world's dimension ID.
     *
     * <pre>{@code
     *    if (c.getWorld().getDimensionId() == 0)
     *    {
     *        c.getSubject().send("You're in overworld!");
     *    }
     *    else
     *    {
     *        c.getSubject().send("*shrugs*");
     *    }
     * }</pre>
     */
    public int getDimensionId();

    /**
     * Spawn vanilla particles.
     *
     * <pre>{@code
     *    var explode = mappet.getParticleType("explode");
     *    var pos = c.getSubject().getPosition();
     *
     *    c.getWorld().spawnParticles(explode, false, pos.x, pos.y, pos.z, 10, 0.1, 0.1, 0.1, 0.1);
     * }</pre>
     *
     * @param type Particle type, you can use {@link IScriptFactory#getParticleType(String)}
     * to get the desired particle type.
     * @param longDistance Whether particles should be spawned regardless of the distance
     * @param x X coordinate of position where particles should be spawned
     * @param y Y coordinate of position where particles should be spawned
     * @param z Z coordinate of position where particles should be spawned
     * @param n How many particles of given type should be spawned
     * @param dx X random offset that shift particle relative to X coordinate where it spawned
     * @param dy Y random offset that shift particle relative to Y coordinate where it spawned
     * @param dz Z random offset that shift particle relative to Z coordinate where it spawned
     * @param speed The speed of particle, different particles might use this argument differently
     * @param args Additional arguments that can be passed into a particle, for example for
     * "iconcrack" particle you can pass item numeric ID to spawn item particle for
     * a specific item (F3 + H shows the numeric ID of an item)
     */
    public void spawnParticles(ParticleType type, boolean longDistance, double x, double y, double z, int n, double dx, double dy, double dz, double speed, int... args);

    /**
     * Spawn vanilla particles only to a specific player.
     *
     * <pre>{@code
     *    var explode = mappet.getParticleType("explode");
     *    var pos = c.getSubject().getPosition();
     *
     *    c.getWorld().spawnParticles(c.getSubject(), explode, false, pos.x, pos.y, pos.z, 10, 0.1, 0.1, 0.1, 0.1);
     * }</pre>
     *
     * @param player The player that you want to limit seeing the particle only to
     * @param type Particle type, you can use {@link IScriptFactory#getParticleType(String)}
     * to get the desired particle type.
     * @param longDistance Whether particles should be spawned regardless of the distance
     * @param x X coordinate of position where particles should be spawned
     * @param y Y coordinate of position where particles should be spawned
     * @param z Z coordinate of position where particles should be spawned
     * @param n How many particles of given type should be spawned
     * @param dx X random offset that shift particle relative to X coordinate where it spawned
     * @param dy Y random offset that shift particle relative to Y coordinate where it spawned
     * @param dz Z random offset that shift particle relative to Z coordinate where it spawned
     * @param speed The speed of particle, different particles might use this argument differently
     * @param args Additional arguments that can be passed into a particle, for example for
     * "iconcrack" particle you can pass item numeric ID to spawn item particle for
     * a specific item (F3 + H shows the numeric ID of an item)
     */
    public void spawnParticles(IScriptPlayer player, ParticleType type, boolean longDistance, double x, double y, double z, int n, double dx, double dy, double dz, double speed, int... args);

    /**
     * Spawn an already constructed particle effect.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var flame = mappet.getParticleType("flame");
     *     var pos = c.getSubject().getPosition();
     *
     *     c.getWorld().spawnParticles(flame, false, pos.x, pos.y + 1, pos.z, 20, 0.2, 0.2, 0.2, 0.01);
     * }
     * }</pre>
     *
     * @param effect particle effect to spawn
     * @param longDistance whether particles should be spawned regardless of the distance
     * @param x X coordinate where particles should be spawned
     * @param y Y coordinate where particles should be spawned
     * @param z Z coordinate where particles should be spawned
     * @param n how many particles should be spawned
     * @param dx X random offset
     * @param dy Y random offset
     * @param dz Z random offset
     * @param speed particle speed
     */
    public void spawnParticles(ParticleEffect effect, boolean longDistance, double x, double y, double z, int n, double dx, double dy, double dz, double speed);

    /**
     * Spawn an already constructed particle effect only for a specific player.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var flame = mappet.getParticleType("flame");
     *         var pos = player.getPosition();
     *
     *         c.getWorld().spawnParticles(player, flame, false, pos.x, pos.y + 1, pos.z, 20, 0.2, 0.2, 0.2, 0.01);
     *     }
     * }
     * }</pre>
     *
     * @param player the player that should see the particles
     * @param effect particle effect to spawn
     * @param longDistance whether particles should be spawned regardless of the distance
     * @param x X coordinate where particles should be spawned
     * @param y Y coordinate where particles should be spawned
     * @param z Z coordinate where particles should be spawned
     * @param n how many particles should be spawned
     * @param dx X random offset
     * @param dy Y random offset
     * @param dz Z random offset
     * @param speed particle speed
     */
    public void spawnParticles(IScriptPlayer player, ParticleEffect effect, boolean longDistance, double x, double y, double z, int n, double dx, double dy, double dz, double speed);

    /**
     * Spawn dust particles with the given RGB color and scale.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getSubject().getPosition();
     *
     *     // Orange dust cloud around the player
     *     c.getWorld().spawnDustParticles(255, 80, 0, 1.0, false, pos.x, pos.y + 1, pos.z, 20, 0.3, 0.3, 0.3, 0.0);
     * }
     * }</pre>
     *
     * @param red red color component (0-255)
     * @param green green color component (0-255)
     * @param blue blue color component (0-255)
     * @param scale particle size
     * @param longDistance whether particles should be spawned regardless of the distance
     * @param x X coordinate where particles should be spawned
     * @param y Y coordinate where particles should be spawned
     * @param z Z coordinate where particles should be spawned
     * @param n how many particles should be spawned
     * @param dx X random offset
     * @param dy Y random offset
     * @param dz Z random offset
     * @param speed particle speed
     */
    public void spawnDustParticles(int red, int green, int blue, float scale, boolean longDistance, double x, double y, double z, int n, double dx, double dy, double dz, double speed);

    /**
     * Spawn dust particles only for a specific player.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var pos = player.getPosition();
     *
     *         // Blue dust cloud visible only to the player
     *         c.getWorld().spawnDustParticles(player, 0, 120, 255, 1.0, false, pos.x, pos.y + 1, pos.z, 20, 0.3, 0.3, 0.3, 0.0);
     *     }
     * }
     * }</pre>
     *
     * @param player the player that should see the particles
     * @param red red color component (0-255)
     * @param green green color component (0-255)
     * @param blue blue color component (0-255)
     * @param scale particle size
     * @param longDistance whether particles should be spawned regardless of the distance
     * @param x X coordinate where particles should be spawned
     * @param y Y coordinate where particles should be spawned
     * @param z Z coordinate where particles should be spawned
     * @param n how many particles should be spawned
     * @param dx X random offset
     * @param dy Y random offset
     * @param dz Z random offset
     * @param speed particle speed
     */
    public void spawnDustParticles(IScriptPlayer player, int red, int green, int blue, float scale, boolean longDistance, double x, double y, double z, int n, double dx, double dy, double dz, double speed);

    /**
     * Spawn block particles for the given block state.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var state = mappet.createBlockState("minecraft:stone");
     *     var pos = c.getSubject().getPosition();
     *
     *     c.getWorld().spawnBlockParticles(state, false, pos.x, pos.y + 1, pos.z, 20, 0.3, 0.3, 0.3, 0.0);
     * }
     * }</pre>
     *
     * @param state block state whose break particles should be spawned
     * @param longDistance whether particles should be spawned regardless of the distance
     * @param x X coordinate where particles should be spawned
     * @param y Y coordinate where particles should be spawned
     * @param z Z coordinate where particles should be spawned
     * @param n how many particles should be spawned
     * @param dx X random offset
     * @param dy Y random offset
     * @param dz Z random offset
     * @param speed particle speed
     */
    public void spawnBlockParticles(IScriptBlockState state, boolean longDistance, double x, double y, double z, int n, double dx, double dy, double dz, double speed);

    /**
     * Spawn block particles only for a specific player.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var state = mappet.createBlockState("minecraft:oak_planks");
     *         var pos = player.getPosition();
     *
     *         c.getWorld().spawnBlockParticles(player, state, false, pos.x, pos.y + 1, pos.z, 20, 0.3, 0.3, 0.3, 0.0);
     *     }
     * }
     * }</pre>
     *
     * @param player the player that should see the particles
     * @param state block state whose break particles should be spawned
     * @param longDistance whether particles should be spawned regardless of the distance
     * @param x X coordinate where particles should be spawned
     * @param y Y coordinate where particles should be spawned
     * @param z Z coordinate where particles should be spawned
     * @param n how many particles should be spawned
     * @param dx X random offset
     * @param dy Y random offset
     * @param dz Z random offset
     * @param speed particle speed
     */
    public void spawnBlockParticles(IScriptPlayer player, IScriptBlockState state, boolean longDistance, double x, double y, double z, int n, double dx, double dy, double dz, double speed);

    /**
     * Spawn item particles for the given item stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond");
     *     var pos = c.getSubject().getPosition();
     *
     *     c.getWorld().spawnItemParticles(stack, false, pos.x, pos.y + 1, pos.z, 20, 0.3, 0.3, 0.3, 0.0);
     * }
     * }</pre>
     *
     * @param stack item stack whose particle should be spawned
     * @param longDistance whether particles should be spawned regardless of the distance
     * @param x X coordinate where particles should be spawned
     * @param y Y coordinate where particles should be spawned
     * @param z Z coordinate where particles should be spawned
     * @param n how many particles should be spawned
     * @param dx X random offset
     * @param dy Y random offset
     * @param dz Z random offset
     * @param speed particle speed
     */
    public void spawnItemParticles(IScriptItemStack stack, boolean longDistance, double x, double y, double z, int n, double dx, double dy, double dz, double speed);

    /**
     * Spawn item particles only for a specific player.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var stack = mappet.createItem("minecraft:diamond");
     *         var pos = player.getPosition();
     *
     *         c.getWorld().spawnItemParticles(player, stack, false, pos.x, pos.y + 1, pos.z, 20, 0.3, 0.3, 0.3, 0.0);
     *     }
     * }
     * }</pre>
     *
     * @param player the player that should see the particles
     * @param stack item stack whose particle should be spawned
     * @param longDistance whether particles should be spawned regardless of the distance
     * @param x X coordinate where particles should be spawned
     * @param y Y coordinate where particles should be spawned
     * @param z Z coordinate where particles should be spawned
     * @param n how many particles should be spawned
     * @param dx X random offset
     * @param dy Y random offset
     * @param dz Z random offset
     * @param speed particle speed
     */
    public void spawnItemParticles(IScriptPlayer player, IScriptItemStack stack, boolean longDistance, double x, double y, double z, int n, double dx, double dy, double dz, double speed);

    /**
     * Spawn an entity at given position.
     *
     * <pre>{@code
     *    var pos = c.getSubject().getPosition();
     *
     *    // Make an explosion at player's feet
     *    c.getWorld().spawnEntity("minecraft:tnt", pos.x, pos.y, pos.z);
     * }</pre>
     */
    public default IScriptEntity spawnEntity(String id, double x, double y, double z)
    {
        return this.spawnEntity(id, x, y, z, null);
    }

    /**
     * Spawn an entity at given position with additional data.
     *
     * <pre>{@code
     *    var pos = c.getSubject().getPosition();
     *
     *    // Spawn a baby zombie
     *    c.getWorld().spawnEntity("minecraft:zombie", pos.x, pos.y + 3, pos.z, mappet.createCompound("{IsBaby:1b}"));
     * }</pre>
     */
    public IScriptEntity spawnEntity(String id, double x, double y, double z, INBTCompound compound);

    /**
     * Spawn an NPC at given position with default state.
     *
     * <pre>{@code
     *    var pos = c.getSubject().getPosition();
     *
     *    c.getWorld().spawnNpc("herobrine", pos.x, pos.y, pos.z);
     * }</pre>
     */
    public default IScriptNpc spawnNpc(String id, double x, double y, double z)
    {
        return this.spawnNpc(id, "default", x, y, z);
    }

    /**
     * Spawn an NPC at given position with given state.
     *
     * <pre>{@code
     *    var pos = c.getSubject().getPosition();
     *
     *    c.getWorld().spawnNpc("herobrine", "dabbing", pos.x, pos.y, pos.z);
     * }</pre>
     */
    public IScriptNpc spawnNpc(String id, String state, double x, double y, double z);

    /**
     * Spawn an NPC at given position with given state and rotation.
     *
     * <pre>{@code
     *    var pos = c.getSubject().getPosition();
     *
     *    c.getWorld().spawnNpc("herobrine", "dabbing", pos.x, pos.y, pos.z, 0, 0, 0);
     * }</pre>
     */
    IScriptNpc spawnNpc(String id, String state, double x, double y, double z, float yaw, float pitch, float headYaw);

    /**
     * Get entities within the box specified by given coordinates in this world.
     * This method limits to scanning entities only within <b>100 blocks</b>
     * in any direction. If the box provided has any of its sizes that is longer
     * than 100 blocks, then it will simply return an empty list.
     *
     * <pre>{@code
     *    // Y position is at the feet, while X and Z is at center
     *    var pos = c.getSubject().getPosition();
     *    var entities = c.getWorld().getEntities(pos.x - 2, pos.y - 1, pos.z - 2, pos.x + 2, pos.y + 3, pos.z + 2);
     *
     *    for (var i in entities)
     *    {
     *        var entity = entities[i];
     *
     *        if (!entity.isSame(c.getSubject()))
     *        {
     *            entity.damage(2.0);
     *        }
     *    }
     * }</pre>
     */
    public List<IScriptEntity> getEntities(double x1, double y1, double z1, double x2, double y2, double z2);

    /**
     * Get entities within the box specified by given coordinates in this world ignoring the volume limit.
     * This method does not limit to scanning entities only within <b>100 blocks</b>
     *
     * <pre>{@code
     *    // Y position is at the feet, while X and Z is at center
     *    var pos = c.getSubject().getPosition();
     *    var entities = c.getWorld().getEntities(pos.x - 30, pos.y - 30, pos.z - 30, pos.x + 30, pos.y + 30, pos.z + 30, true);
     *
     *    for (var i in entities)
     *    {
     *        var entity = entities[i];
     *
     *        if (!entity.isSame(c.getSubject()))
     *        {
     *            entity.damage(2.0);
     *        }
     *    }
     * }</pre>
     */
    public List<IScriptEntity> getEntities(double x1, double y1, double z1, double x2, double y2, double z2, boolean ignoreVolumeLimit);

    /**
     * Get entities within the sphere specified by given coordinates and radius in
     * this world. This method limits to scanning entities only within <b>50 blocks
     * radius</b> in any direction. If the sphere provided has the radius that is
     * longer than 100 blocks, then it will simply return an empty list.
     *
     * <pre>{@code
     *    var pos = c.getSubject().getPosition();
     *    var entities = c.getWorld().getEntities(pos.x, pos.y + 1, pos.z, 3);
     *
     *    for (var i in entities)
     *    {
     *        var entity = entities[i];
     *
     *        if (!entity.isSame(c.getSubject()))
     *        {
     *            entity.damage(2.0);
     *        }
     *    }
     * }</pre>
     */
    public List<IScriptEntity> getEntities(double x, double y, double z, double radius);

    /**
     * Play a sound event in the world.
     *
     * <p>For all possible sound event IDs, please refer to either <code>/playsound</code>
     * command, or script editor's sound picker.</p>
     *
     * <pre>{@code
     *    var pos = c.getSubject().getPosition();
     *
     *    c.getWorld().playSound("minecraft:entity.pig.ambient", pos.x, pos.y, pos.z);
     * }</pre>
     */
    public default void playSound(String event, double x, double y, double z)
    {
        this.playSound(event, x, y, z, 1F, 1F);
    }

    /**
     * Play a sound event in the world with volume and pitch.
     *
     * <pre>{@code
     *    var pos = c.getSubject().getPosition();
     *
     *    c.getWorld().playSound("minecraft:entity.pig.ambient", pos.x, pos.y, pos.z, 1.0, 0.8);
     * }</pre>
     */
    public void playSound(String event, double x, double y, double z, float volume, float pitch);

    /**
     * Play a sound event in the world with a sound category.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getSubject().getPosition();
     *
     *     c.getWorld().playSound("minecraft:entity.pig.ambient", "neutral", pos.x, pos.y, pos.z, 1.0, 1.0);
     * }
     * }</pre>
     *
     * @param event sound event ID, e.g. {@code "minecraft:entity.pig.ambient"}
     * @param category sound category name, e.g. {@code "master"}, {@code "block"},
     *                 {@code "music"}, {@code "neutral"} (invalid names fall back to master)
     * @param x X coordinate of the sound
     * @param y Y coordinate of the sound
     * @param z Z coordinate of the sound
     * @param volume volume of the sound
     * @param pitch pitch of the sound
     */
    public void playSound(String event, String category, double x, double y, double z, float volume, float pitch);

    /**
     * Play a sound event at the given entity's position with a category.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getWorld().playSound(c.getSubject(), "minecraft:entity.player.levelup", "player", 1.0, 1.2);
     * }
     * }</pre>
     *
     * @param source entity at whose position the sound should be played
     * @param event sound event ID
     * @param category sound category name
     * @param volume volume of the sound
     * @param pitch pitch of the sound
     */
    public void playSound(IScriptEntity source, String event, String category, float volume, float pitch);

    /**
     * Stop a sound event only for the given player.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         c.getWorld().stopSound(player, "minecraft:entity.pig.ambient", "neutral");
     *     }
     * }
     * }</pre>
     *
     * @param player player who should stop hearing the sound
     * @param event sound event ID to stop, or an empty string for all sounds
     * @param category sound category name, or an empty string for all categories
     */
    public void stopSound(IScriptPlayer player, String event, String category);

    /**
     * Stop all playing sound events for every player.
     *
     * <pre>{@code
     *    c.getWorld().stopAllSounds();
     * }</pre>
     */
    public default void stopAllSounds()
    {
        this.stopSound("", "");
    }

    /**
     * Stop specific sound event for every player.
     *
     * <pre>{@code
     *    c.getWorld().stopSound("minecraft:entity.pig.ambient");
     * }</pre>
     */
    public default void stopSound(String event)
    {
        this.stopSound(event, "");
    }

    /**
     * <p>Stop specific sound event in given sound category for every player.</p>
     *
     * <p>For list of sound categories, type into chat
     * <code>/playsound minecraft:entity.pig.ambient</code>, press space, and press
     * Tab key. The list of sounds categories will be displayed.</p>
     *
     * <pre>{@code
     *    c.getWorld().stopSound("minecraft:entity.pig.ambient", "master");
     * }</pre>
     */
    public void stopSound(String event, String category);

    /**
     * Drop item stack at given XYZ position with no velocity applied.
     *
     * <pre>{@code
     *    var item = mappet.createItem("minecraft:diamond_hoe");
     *    var pos = c.getSubject().getPosition();
     *
     *    c.getWorld().dropItemStack(item, pos.x, pos.y + 3, pos.z);
     * }</pre>
     */
    public default IScriptEntityItem dropItemStack(IScriptItemStack stack, double x, double y, double z)
    {
        return this.dropItemStack(stack, x, y, z, 0, 0, 0);
    }

    /**
     * Drop an item stack at given XYZ position in this world with desired velocity.
     *
     * <pre>{@code
     *    var item = mappet.createItem("minecraft:diamond_hoe");
     *    var pos = c.getSubject().getPosition();
     *
     *    c.getWorld().dropItemStack(item, pos.x, pos.y + 3, pos.z, 0, 1, 0);
     * }</pre>
     */
    public IScriptEntityItem dropItemStack(IScriptItemStack stack, double x, double y, double z, double mx, double my, double mz);

    /**
     * Make an explosion in this world at given coordinates, and distance that
     * destroys blocks, damages entities but not places fire. See {@link IScriptWorld#explode(IScriptEntity, double, double, double, float, boolean, boolean)}
     * for more thorough definition of arguments.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var s = c.getSubject();
     *     var pos = s.getPosition();
     *
     *     c.getWorld().explode(pos.x, pos.y, pos.z, 10)
     * }
     * }</pre>
     */
    public default void explode(double x, double y, double z, float distance)
    {
        this.explode(null, x, y, z, distance, false, true);
    }

    /**
     * Make an explosion in this world at given coordinates, and distance with
     * options to place fire and destroy blocks. See {@link IScriptWorld#explode(IScriptEntity, double, double, double, float, boolean, boolean)}
     * for more thorough definition of arguments.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var s = c.getSubject();
     *     var pos = s.getPosition();
     *
     *     c.getWorld().explode(pos.x, pos.y, pos.z, 10, false, false)
     * }
     * }</pre>
     */
    public default void explode(double x, double y, double z, float distance, boolean blazeGround, boolean destroyTerrain)
    {
        this.explode(null, x, y, z, distance, blazeGround, destroyTerrain);
    }

    /**
     * Make an explosion in this world at given coordinates, distance, and entity
     * that caused the explosion.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var s = c.getSubject();
     *     var pos = s.getPosition();
     *
     *     c.getWorld().explode(s, pos.x, pos.y, pos.z, 10, false, false)
     * }
     * }</pre>
     *
     * @param exploder Entity that causes explosion that won't receive damage from it.
     * @param x X coordinate in the world at which explosion must be caused.
     * @param y Y coordinate in the world at which explosion must be caused.
     * @param z Z coordinate in the world at which explosion must be caused.
     * @param distance Radius (in blocks of the explosion).
     * @param blazeGround Whether fire blocks should be placed randomly on top of remaining blocks.
     * @param destroyTerrain Whether blocks should be destroyed by the explosion.
     */
    public void explode(IScriptEntity exploder, double x, double y, double z, float distance, boolean blazeGround, boolean destroyTerrain);

    /**
     * Make an explosion with an explicit destruction mode.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getSubject().getPosition();
     *
     *     // Create an explosion that breaks blocks without dropping items
     *     c.getWorld().explode(c.getSubject(), pos.x, pos.y, pos.z, 4.0, false, "mob");
     * }
     * }</pre>
     *
     * @param exploder entity that caused the explosion and won't be damaged by it, or {@code null}
     * @param x X coordinate of the explosion
     * @param y Y coordinate of the explosion
     * @param z Z coordinate of the explosion
     * @param power explosion radius in blocks
     * @param createFire whether fire should be placed
     * @param mode {@code "none"} (no blocks), {@code "tnt"} (partial drops),
     *             {@code "block"} (all blocks drop) or {@code "mob"} (no drops)
     */
    public void explode(IScriptEntity exploder, double x, double y, double z, float power, boolean createFire, String mode);

    /**
     * Ray trace in this world, between two given points (including any entity intersection).
     * Check {@link IScriptRayTrace} for an example.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var from = c.getSubject().getPosition();
     *     var to = mappet.vector(from.x + 10, from.y, from.z);
     *     var trace = c.getWorld().rayTrace(from.x, from.y + 1, from.z, to.x, to.y, to.z);
     *
     *     if (trace.isBlock())
     *     {
     *         c.send("Hit block at " + trace.getBlock());
     *     }
     *     else if (trace.isEntity())
     *     {
     *         c.send("Hit entity " + trace.getEntity().getName());
     *     }
     * }
     * }</pre>
     *
     * @param x1 X coordinate of the first point.
     * @param y1 Y coordinate of the first point.
     * @param z1 Z coordinate of the first point.
     * @param x2 X coordinate of the second point.
     * @param y2 Y coordinate of the second point.
     * @param z2 Z coordinate of the second point.
     * @return ray trace result
     */
    public IScriptRayTrace rayTrace(double x1, double y1, double z1, double x2, double y2, double z2);

    /**
     * Ray trace in this world, between two given points (excluding entities).
     * Check {@link IScriptRayTrace} for an example.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getSubject().getPosition();
     *     var trace = c.getWorld().rayTraceBlock(pos.x, pos.y + 1.6, pos.z, pos.x, pos.y - 5, pos.z);
     *
     *     if (trace.isBlock())
     *     {
     *         var hit = trace.getBlock();
     *
     *         c.send("Block below: " + hit.x + ", " + hit.y + ", " + hit.z);
     *     }
     * }
     * }</pre>
     *
     * @param x1 X coordinate of the first point.
     * @param y1 Y coordinate of the first point.
     * @param z1 Z coordinate of the first point.
     * @param x2 X coordinate of the second point.
     * @param y2 Y coordinate of the second point.
     * @param z2 Z coordinate of the second point.
     * @return ray trace result
     */
    public IScriptRayTrace rayTraceBlock(double x1, double y1, double z1, double x2, double y2, double z2);

    /**
     * Ray trace between two points with optional entity and fluid intersection.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getSubject().getPosition();
     *     var trace = c.getWorld().rayTrace(pos.x, pos.y + 1, pos.z, pos.x + 5, pos.y + 1, pos.z, true, true);
     *
     *     c.send("Hit something: " + !trace.isMissed());
     * }
     * }</pre>
     *
     * @param x1 X coordinate of the first point
     * @param y1 Y coordinate of the first point
     * @param z1 Z coordinate of the first point
     * @param x2 X coordinate of the second point
     * @param y2 Y coordinate of the second point
     * @param z2 Z coordinate of the second point
     * @param hitEntities whether entities can be hit
     * @param hitFluids whether fluid source blocks can be hit
     * @return ray trace result
     */
    public IScriptRayTrace rayTrace(double x1, double y1, double z1, double x2, double y2, double z2, boolean hitEntities, boolean hitFluids);

    /**
     * Ray trace from origin along a direction vector for the given maximum distance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var subject = c.getSubject();
     *     var origin = subject.getPosition();
     *     var look = subject.getLook();
     *     var trace = c.getWorld().rayTrace(
     *         mappet.vector(origin.x, origin.y + subject.getEyeHeight(), origin.z),
     *         mappet.vector(look.x, look.y, look.z),
     *         32,
     *         true,
     *         false
     *     );
     *
     *     if (trace.isBlock())
     *     {
     *         c.send("Looking at block: " + trace.getBlock());
     *     }
     * }
     * }</pre>
     *
     * @param origin starting point of the ray
     * @param direction direction vector of the ray
     * @param maxDistance maximum ray length in blocks
     * @param hitEntities whether entities can be hit
     * @param hitFluids whether fluid source blocks can be hit
     * @return ray trace result
     */
    public IScriptRayTrace rayTrace(ScriptVector origin, ScriptVector direction, double maxDistance, boolean hitEntities, boolean hitFluids);


    /**
     * Return whether a button, plate or lever is active or not.
     *
     * <pre>{@code
     *     c.getWorld().isActive(0, 4, 0);
     * }</pre>
     */
    public boolean isActive(int x, int y, int z);

    /**
     * Test for a specific block and meta in a specific coordinates.
     *
     * <pre>{@code
     *     function main(c)
     *     {
     *         var pos = c.getSubject().getPosition()
     *
     *         if (c.getWorld().testForBlock(Math.floor(pos.x), Math.floor(pos.y), Math.floor(pos.z), "minecraft:light_weighted_pressure_plate", 1))
     *         {
     *             c.send("Prussure Plate is pressed.")
     *         }
     *     }
     * }</pre>
     */
    public boolean testForBlock(int x, int y, int z, String blockId, int meta);

    /**
     * Fill a 3D area with a block.
     *
     * <pre>{@code
     *     var coarse_dirt = mappet.createBlockState("minecraft:dirt", 1);
     *
     *     c.getWorld().fill(coarse_dirt, -3, 100, -3, 3, 100, 3);
     * }</pre>
     *
     * @param state The block to fill the area with.
     * @param x1 The first x coordinate.
     * @param y1 The first y coordinate.
     * @param z1 The first z coordinate.
     * @param x2 The second x coordinate.
     * @param y2 The second y coordinate.
     * @param z2 The second z coordinate.
     * @return the number of changed blocks (0 when the area exceeds the 32768 block limit)
     */
    public int fill(IScriptBlockState state, int x1, int y1, int z1, int x2, int y2, int z2);

    /**
     * Fill a 3D area with a block, optionally notifying neighbors.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stone = mappet.createBlockState("minecraft:stone");
     *     var count = c.getWorld().fill(stone, -2, 64, -2, 2, 64, 2, false);
     *
     *     c.send("Filled blocks: " + count);
     * }
     * }</pre>
     *
     * @param state block to fill the area with
     * @param x1 first X coordinate
     * @param y1 first Y coordinate
     * @param z1 first Z coordinate
     * @param x2 second X coordinate
     * @param y2 second Y coordinate
     * @param z2 second Z coordinate
     * @param notifyNeighbors whether neighboring blocks should be notified
     * @return number of changed blocks (0 when the area exceeds the 32768 block limit)
     */
    public int fill(IScriptBlockState state, int x1, int y1, int z1, int x2, int y2, int z2, boolean notifyNeighbors);

    /**
     * Fill an area between two corner vectors with a block.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stone = mappet.createBlockState("minecraft:stone");
     *     var pos = c.getSubject().getPosition();
     *     var count = c.getWorld().fill(
     *         stone,
     *         mappet.vector(pos.x - 2, pos.y, pos.z - 2),
     *         mappet.vector(pos.x + 2, pos.y - 3, pos.z + 2)
     *     );
     *
     *     c.send("Filled blocks: " + count);
     * }
     * }</pre>
     *
     * @param state block to fill the area with
     * @param pos1 first corner of the area
     * @param pos2 opposite corner of the area
     * @return number of changed blocks (0 when the area exceeds the 32768 block limit)
     */
    public int fill(IScriptBlockState state, ScriptVector pos1, ScriptVector pos2);

    /**
     * Summon a falling block with a specific block id and meta.
     *
     * <pre>{@code
     *     c.getWorld().summonFallingBlock(0, 100, 0, "minecraft:dirt", 1);
     * }</pre>
     *
     * @return The falling block entity.
     */
    public IScriptEntity summonFallingBlock(double x, double y, double z, String blockId, int meta);

    /**
     * Transform a block to a falling block in specific coordinates.
     *
     * <pre>{@code
     *     c.getWorld().setFallingBlock(0, 100, 0);
     * }</pre>
     *
     * @return The falling block entity.
     */
    public IScriptEntity setFallingBlock(int x, int y, int z);

    /**
     * Sets a tile entity.
     *
     * <pre>{@code
     * c.getWorld().setBlockEntity(
     *     530, 152, 546,
     *     mappet.createBlockState("blockbuster:model", 0),
     *     mappet.createCompound('{Morph:{Settings:{Hands:1b},Name:"blockbuster.fred"},id:"minecraft:blockbuster_model_tile_entity"}')
     * );
     *   }</pre>
     *
     * @param x X coordinate
     * @param y Y coordinate
     * @param z Z coordinate
     */
    public boolean setBlockEntity(int x, int y, int z, IScriptBlockState blockState, INBTCompound tileData);

    /**
     * Legacy 1.12 API name retained so existing scripts keep working.
     * Use {@link #setBlockEntity(int, int, int, IScriptBlockState, INBTCompound)} instead.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getWorld().setTileEntity(
     *         10, 64, 10,
     *         mappet.createBlockState("minecraft:chest"),
     *         mappet.createCompound('{LootTable:"minecraft:chests/simple_dungeon"}')
     *     );
     * }
     * }</pre>
     */
    @Deprecated
    public default void setTileEntity(int x, int y, int z, IScriptBlockState blockState, INBTCompound tileData)
    {
        this.setBlockEntity(x, y, z, blockState, tileData);
    }

    /**
     * Fills a range with tile entities.
     *
     * <pre>{@code
     * c.getWorld().fillTileEntities(530, 152, 546, mappet.createBlockState("blockbuster:model", 0), mappet.createCompound('{Morph:{Settings:{Hands:1b},Name:"blockbuster.fred"},id:"minecraft:blockbuster_model_tile_entity"}'));
     *   }</pre>
     *
     * @param x1 X coordinate
     * @param y1 Y coordinate
     * @param z1 Z coordinate
     * @param x2 X coordinate
     * @param y2 Y coordinate
     * @param z2 Z coordinate
     */
    public int fillTileEntities(int x1, int y1, int z1, int x2, int y2, int z2, IScriptBlockState blockState, INBTCompound tileData);

    /**
     * Clones am area to another area.
     *
     * <pre>{@code
     * c.getWorld().clone(0, 100, 0, 3, 100, 3, 0, 101, 0);
     * }</pre>
     *
     * @param x1 The first x coordinate.
     * @param y1 The first y coordinate.
     * @param z1 The first z coordinate.
     * @param x2 The second x coordinate.
     * @param y2 The second y coordinate.
     * @param z2 The second z coordinate.
     * @param xNew The new x coordinate.
     * @param yNew The new y coordinate.
     * @param zNew The new z coordinate.
     * @return the number of changed blocks
     */
    public int clone(int x1, int y1, int z1, int x2, int y2, int z2, int xNew, int yNew, int zNew);

    /**
     * Clones the block to another coordinates.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getWorld().clone(0, 80, 0, 0, 83, 0)
     * }
     * }</pre>
     */
    public boolean clone(int x, int y, int z, int xNew, int yNew, int zNew);


    /**
     * Gets the block stack at given position, including tile entity data.
     *
     * <pre>{@code
     *    var x= 0, y = 100, z = 0;
     *    var world = c.getWorld();
     *    var blockItemStack = world.getBlockStackWithTile(x, y, z);
     *    world.setBlock(mappet.createBlockState("minecraft:air", 0), x, y, z)
     *    world.dropItemStack(blockItemStack, x+0.5, y+0.5, z+0.5);
     * }</pre>
     */
    public IScriptItemStack getBlockStackWithTile(int x, int y, int z);

    /* Mappet stuff */

    /**
     * Returns a new empty Schematic object.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var schematic = c.world.createSchematic();
     *     schematic.loadFromWorld(0, 4, 0, 4, 8, 4).saveToFile("mySchematic").place(0, 4, 4).place(0, 4, 8);
     * }
     * }</pre>
     *
     * @return {@link IMappetSchematic}
     */
    public IMappetSchematic createSchematic();

    /**
     * Execute a command as the server console at the world's spawn position.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var result = c.getWorld().executeCommand("time set day");
     *
     *     c.send("Commands executed: " + result);
     * }
     * }</pre>
     *
     * @return number of successful command executions
     */
    public int executeCommand(String command);

    /**
     * Execute a command in this world at the given coordinates (permission level 4).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getSubject().getPosition();
     *     var result = c.getWorld().executeCommand(pos.x, pos.y, pos.z, "summon lightning_bolt ~ ~ ~");
     *
     *     c.send("Commands executed: " + result);
     * }
     * }</pre>
     *
     * @param x X coordinate of the command source
     * @param y Y coordinate of the command source
     * @param z Z coordinate of the command source
     * @param command command to execute
     * @return number of successful command executions
     */
    public int executeCommand(double x, double y, double z, String command);

    /**
     * Get entities matching a target selector with this world bound as context.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var zombies = c.getWorld().getEntities("@e[type=minecraft:zombie]");
     *
     *     c.send("Zombies in this world: " + zombies.size());
     * }
     * }</pre>
     *
     * @param targetSelector Minecraft target selector, e.g. {@code "@e[type=minecraft:zombie]"}
     * @return list of matching entities
     */
    public List<IScriptEntity> getEntities(String targetSelector);

    /**
     * Get entities matching a target selector with this world and position as context.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getSubject().getPosition();
     *     var players = c.getWorld().getEntities("@a[distance=..10]", pos.x, pos.y, pos.z);
     *
     *     c.send("Players nearby: " + players.size());
     * }
     * }</pre>
     *
     * @param targetSelector Minecraft target selector, e.g. {@code "@a[distance=..10]"}
     * @param x X coordinate of the selector context position
     * @param y Y coordinate of the selector context position
     * @param z Z coordinate of the selector context position
     * @return list of matching entities
     */
    public List<IScriptEntity> getEntities(String targetSelector, double x, double y, double z);

    /**
     * Schedule a script function to be executed after the given delay in ticks
     * with a server/world data context.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     // Run main() of later.js one second later
     *     c.getWorld().scheduleScript("later.js", "main", 20);
     * }
     * }</pre>
     *
     * @param script script ID/filename
     * @param function function name to call
     * @param delayTicks delay in ticks before the script is executed
     */
    public void scheduleScript(String script, String function, int delayTicks);

    /**
     * Schedule a script function with arguments after the given delay in ticks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     // In effects.js: function spawnRing(c, x, y, z, radius) { ... }
     *     c.getWorld().scheduleScript("effects.js", "spawnRing", 40, 10, 64, 10, 3);
     * }
     * }</pre>
     *
     * @param script script ID/filename
     * @param function function name to call
     * @param delayTicks delay in ticks before the script is executed
     * @param args arguments passed to the called function
     */
    public void scheduleScript(String script, String function, int delayTicks, Object... args);

    /**
     * Get the server scoreboard wrapper.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var scoreboard = c.getWorld().getScoreboard();
     *
     *     scoreboard.createObjective("kills", "dummy", "Kills");
     *     scoreboard.setScore("kills", "Steve", 10);
     *     scoreboard.displaySidebar("kills");
     * }
     * }</pre>
     *
     * @return server scoreboard wrapper, or {@code null} when there is no server
     */
    public IScriptScoreboard getScoreboard();

    /**
     * Display a world morph to all players around 64 blocks away from given point.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var s = c.getSubject();
     *     var morph = mappet.createMorph('{Name:"item"}');
     *     var pos = s.getPosition();
     *
     *     c.getWorld().displayMorph(morph, 100, pos.x, pos.y + s.getHeight() + 0.5, pos.z);
     * }
     * }</pre>
     */
    public default void displayMorph(AbstractMorph morph, int expiration, double x, double y, double z)
    {
        this.displayMorph(morph, expiration, x, y, z, 0, 0);
    }

    /**
     * Display a world morph to all players at given point.
     *
     * <pre>{@code
     *    var s = c.getSubject();
     *    var morph = mappet.createMorph('{Name:"item"}');
     *    var pos = s.getPosition();
     *
     *    // This will display a diamond hoe morph on top of the
     *    // player's head (but it won't track player's movement)
     *    c.getWorld().displayMorph(morph, 100, pos.x, pos.y + s.getHeight() + 0.5, pos.z, 64);
     * }</pre>
     *
     * @param morph Morph that will be displayed (if <code>null</code>, then it won't send anything).
     * @param expiration For how many ticks will this displayed morph exist on the client side.
     * @param range How many blocks far away will this send to players around given point.
     */
    public default void displayMorph(AbstractMorph morph, int expiration, double x, double y, double z, int range)
    {
        this.displayMorph(morph, expiration, x, y, z, 0, 0, range);
    }

    /**
     * Display a world morph to all players at given point with rotation.
     *
     * <pre>{@code
     *    var s = c.getSubject();
     *    var morph = mappet.createMorph('{Name:"item"}');
     *    var pos = s.getPosition();
     *
     *    // This will display a diamond hoe morph on top of the
     *    // player's head (but it won't track player's movement)
     *    // oriented at west
     *    c.getWorld().displayMorph(morph, 100, pos.x, pos.y + s.getHeight() + 0.5, pos.z, 90, 0);
     * }</pre>
     *
     * @param morph Morph that will be displayed (if <code>null</code>, then it won't send anything).
     * @param expiration For how many ticks will this displayed morph exist on the client side.
     * @param yaw Horizontal rotation in degrees.
     * @param pitch Vertical rotation in degrees.
     */
    public default void displayMorph(AbstractMorph morph, int expiration, double x, double y, double z, float yaw, float pitch)
    {
        this.displayMorph(morph, expiration, x, y, z, yaw, pitch, 64);
    }

    /**
     * Display a world morph to all players at given point with rotation
     * some blocks away in this world.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var s = c.getSubject();
     *     var morph = mappet.createMorph('{Name:"item"}');
     *     var pos = s.getPosition();
     *
     *     var yaw = s.getYaw()
     *     var pitch = s.getPitch()
     *
     *     c.getWorld().displayMorph(morph, 100, pos.x, pos.y + s.getHeight() + 0.5, pos.z, yaw, pitch, 90);
     * }
     * }</pre>
     *
     * @param morph Morph that will be displayed (if <code>null</code>, then it won't send anything).
     * @param expiration For how many ticks will this displayed morph exist on the client side.
     * @param yaw Horizontal rotation in degrees.
     * @param pitch Vertical rotation in degrees.
     * @param range How many blocks far away will this send to players around given point.
     */
    public default void displayMorph(AbstractMorph morph, int expiration, double x, double y, double z, float yaw, float pitch, int range)
    {
        this.displayMorph(morph, expiration, x, y, z, yaw, pitch, range, null);
    }

    /**
     * Display a world morph to all players at given point with rotation
     * some blocks away in this world only to given player.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var s = c.getSubject();
     *     var morph = mappet.createMorph('{Name:"item"}');
     *     var pos = s.getPosition();
     *
     *     var yaw = s.getYaw()
     *     var pitch = s.getPitch()
     *
     *     c.getWorld().displayMorph(morph, 100, pos.x, pos.y + s.getHeight() + 0.5, pos.z, yaw, pitch, 90, s);
     * }
     * }</pre>
     *
     * @param morph Morph that will be displayed (if <code>null</code>, then it won't send anything).
     * @param expiration For how many ticks will this displayed morph exist on the client side.
     * @param yaw Horizontal rotation in degrees.
     * @param pitch Vertical rotation in degrees.
     * @param range How many blocks far away will this send to players around given point.
     * @param player The player that only should see the morph, or null for everyone.
     */
    public void displayMorph(AbstractMorph morph, int expiration, double x, double y, double z, float yaw, float pitch, int range, IScriptPlayer player);

    /* BlockBuster stuff */

    /**
     * Shoots a gun projectile entity.
     *
     * <pre>{@code
     *     var projectile = c.getWorld().shootBBGunProjectile(c.getSubject(), 547, 160, 497, 0, -90, '{Gun:{TickCommand:"particle heart ~ ~1 ~ 0.2 0.2 0.2 1",StoredAmmo:0,Ticking:1,Damage:1.0f,Projectile:{Meta:0b,Block:"minecraft:stone",Name:"block"},Gravity:0.0f}}')
     *     c.scheduleScript(20, function (c){
     *         projectile.executeCommand("summon tnt ~ ~ ~")
     *         projectile.remove()
     *     });
     * }</pre>
     */
    public IScriptEntity shootBBGunProjectile(IScriptEntity shooter, double x, double y, double z, double yaw, double pitch, String gunPropsNbtString);
}
