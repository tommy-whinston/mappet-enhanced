package mchorse.mappet.api.scripts.client.user;

/**
 * Item stack element of a client HUD overlay.
 */
public interface IScriptHudItem extends IScriptHudElement
{
    /**
     * Replace the item stack displayed by this HUD element. The stack is copied
     * from the local client view; passing {@code null} clears the element so it
     * renders as an empty slot.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("held_item");
     *     var element = hud.item(null, 10, 10, 32);
     *
     *     element.setItem(c.getPlayer().getMainItem());
     * }
     * }</pre>
     *
     * @param stack item stack to display, or {@code null} to clear the element
     */
    void setItem(IScriptItemStack stack);
}
