package mchorse.mappet.api.scripts.client.user;

/**
 * Text element of a client HUD overlay.
 */
public interface IScriptHudText extends IScriptHudElement
{
    void setText(String text);

    void setColor(int color);

    void setShadow(boolean shadow);

    /**
     * Sets both horizontal and vertical text alignment anchor ({@code 0..1}).
     */
    void setAlign(float anchorX, float anchorY);
}
