package mchorse.mappet.api.scripts.client.user;

/**
 * Item stack element of a client HUD overlay.
 *
 * <p>Created with {@code hud.item(stack, x, y, size)} on a HUD overlay returned
 * by {@code c.getClient().createHud(...)}. The displayed stack can be replaced
 * later or cleared by passing {@code null}.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var player = c.getPlayer();
 *
 *     if (player === null)
 *     {
 *         return;
 *     }
 *
 *     var hud = c.getClient().createHud("held_item");
 *     var element = hud.item(player.getMainItem(), 10, 10, 32);
 *
 *     element.setItem(mappet.createItem("minecraft:diamond_sword"));
 *     element.setPosition(16, 20);
 *     element.setScale(1.25);
 * }
 * }</pre>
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
