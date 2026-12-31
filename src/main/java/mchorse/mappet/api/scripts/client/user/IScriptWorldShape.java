package mchorse.mappet.api.scripts.client.user;

/**
 * A local shape drawn in the world by {@link IScriptWorldOverlay}.
 */
public interface IScriptWorldShape
{
    /**
     * Auto-removes this shape after the given number of ticks. Values
     * {@code <= 0} keep the shape until {@link #remove()} or world unload.
     */
    IScriptWorldShape setDuration(int ticks);

    /** When {@code true}, the shape is rendered without depth testing. */
    IScriptWorldShape setThroughWalls(boolean throughWalls);

    IScriptWorldShape setColor(int color);

    /**
     * Binds this shape to a local entity so it follows the entity as it moves.
     * Pass {@code null} to detach.
     */
    IScriptWorldShape attachTo(IScriptEntity entity);

    /** Maximum render distance from the camera in blocks; {@code <= 0} means unlimited. */
    IScriptWorldShape setMaxDistance(double distance);

    void remove();

    boolean isRemoved();
}
