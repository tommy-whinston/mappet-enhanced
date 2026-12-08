package mchorse.mappet.api.scripts.client.user;

import java.util.List;

/**
 * Client-safe view of the local world.
 */
public interface IScriptWorld
{
    /** Dimension ID: 0 - overworld, -1 - nether, 1 - end. */
    int getDimensionId();

    /** Current time of day in ticks. */
    long getTime();

    /** Whether it is currently raining. */
    boolean isRaining();

    /**
     * Returns the block registry ID at the given position, e.g.
     * {@code minecraft:stone}.
     */
    String getBlock(int x, int y, int z);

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
}
