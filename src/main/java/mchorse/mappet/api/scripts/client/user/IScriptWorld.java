package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.data.ScriptVector;
import net.minecraft.world.World;

import java.util.List;

/**
 * Client-safe view of the local world.
 */
public interface IScriptWorld
{
    /** Direct Minecraft world instance. */
    World getMinecraftWorld();

    /** Dimension ID: 0 - overworld, -1 - nether, 1 - end. */
    int getDimensionId();

    /** Current time of day in ticks. */
    long getTime();

    /** Whether it is currently raining. */
    boolean isRaining();

    /** Block state at the given position. */
    IScriptBlockState getBlock(int x, int y, int z);

    /** Block state at the given position. */
    IScriptBlockState getBlock(ScriptVector pos);

    /**
     * Set a block locally. This only changes the client world; the server is
     * not notified and may overwrite it later.
     */
    void setBlock(IScriptBlockState state, int x, int y, int z);

    /** Set a block locally by registry ID. */
    void setBlock(String blockId, int x, int y, int z);

    /** Remove a block locally. The server is not notified. */
    void removeBlock(int x, int y, int z);

    /** Create a local block state by registry ID. */
    IScriptBlockState createBlockState(String blockId);

    /** Create a local block state by registry ID and meta. */
    IScriptBlockState createBlockState(String blockId, int meta);

    /** Whether a block entity exists at the given position. */
    boolean hasBlockEntity(int x, int y, int z);

    /** Block entity at the given position, or null. */
    IScriptTileEntity getBlockEntity(int x, int y, int z);

    /** Biome registry ID at the given position. */
    String getBiome(int x, int y, int z);

    /** Combined light level at the given position. */
    int getLight(int x, int y, int z);

    /** Dimension registry key, e.g. {@code minecraft:overworld}. */
    String getDimensionKey();

    /** Whether the block at the given position is air. */
    boolean isAir(int x, int y, int z);

    /** Block light level at the given position. */
    int getBlockLight(int x, int y, int z);

    /** Sky light level at the given position. */
    int getSkyLight(int x, int y, int z);

    /**
     * Find a locally known entity by UUID. Returns null if the client doesn't
     * know about this entity.
     */
    IScriptEntity getEntity(String uuid);

    /** Find a locally known entity by network entity ID. */
    IScriptEntity getEntityById(int id);

    /** All entities the client currently knows about. */
    List<IScriptEntity> getEntities();

    /** All locally known players. */
    List<IScriptEntity> getPlayers();

    /** Locally known entities within the given radius. */
    List<IScriptEntity> getEntitiesInRadius(double x, double y, double z, double radius);

    /* Client-side particles */

    /** Spawns a single local particle by registry ID. */
    void spawnParticle(String particleId, double x, double y, double z, double velocityX, double velocityY, double velocityZ);

    /** Spawns multiple local particles by registry ID. */
    void spawnParticles(String particleId, int count, double x, double y, double z, double dx, double dy, double dz, double speed);

    /** Spawns local block break particles. */
    void spawnBlockParticles(IScriptBlockState state, int count, double x, double y, double z, double dx, double dy, double dz, double speed);

    /** Spawns local item particles. */
    void spawnItemParticles(IScriptItemStack stack, int count, double x, double y, double z, double dx, double dy, double dz, double speed);

    /** Spawns local colored dust particles. */
    void spawnDustParticles(int color, float size, int count, double x, double y, double z, double dx, double dy, double dz, double speed);
}
