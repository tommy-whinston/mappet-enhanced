package mchorse.mappet.api.scripts.client.user;

/**
 * Textured image element of a client HUD overlay.
 */
public interface IScriptHudImage extends IScriptHudElement
{
    /** Texture identifier, e.g. {@code minecraft:textures/...}. */
    void setTexture(String texture);

    void setColor(int color);

    void setSize(double width, double height);
}
