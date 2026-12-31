package mchorse.mappet.api.scripts.client.user;

/**
 * McLib icon element of a client HUD overlay.
 */
public interface IScriptHudIcon extends IScriptHudElement
{
    /** Icon ID from McLib's icon registry. */
    void setIcon(String icon);

    void setColor(int color);
}
