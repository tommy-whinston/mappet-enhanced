package mchorse.mappet.api.scripts.client.user;

/**
 * Base interface for elements of a non-blocking client HUD overlay.
 */
public interface IScriptHudElement
{
    /** Local-only position change in scaled GUI pixels. */
    void setPosition(double x, double y);

    /** Toggle visibility of this element. */
    void setVisible(boolean visible);

    /** Scale factor of this element. */
    void setScale(float scale);

    /** Removes this element from its HUD overlay. */
    void remove();
}
