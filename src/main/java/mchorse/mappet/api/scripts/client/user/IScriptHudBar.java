package mchorse.mappet.api.scripts.client.user;

/**
 * Progress bar element of a client HUD overlay.
 */
public interface IScriptHudBar extends IScriptHudElement
{
    /** Sets progress within {@code 0..1}. */
    void setProgress(double progress);

    void setColors(int fillColor, int backgroundColor);

    void setLabel(String label);
}
