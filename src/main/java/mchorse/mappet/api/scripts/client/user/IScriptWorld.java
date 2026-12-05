package mchorse.mappet.api.scripts.client.user;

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
}
