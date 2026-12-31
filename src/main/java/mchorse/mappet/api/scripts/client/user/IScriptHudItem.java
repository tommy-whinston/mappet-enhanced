package mchorse.mappet.api.scripts.client.user;

/**
 * Item stack element of a client HUD overlay.
 */
public interface IScriptHudItem extends IScriptHudElement
{
    void setItem(IScriptItemStack stack);
}
