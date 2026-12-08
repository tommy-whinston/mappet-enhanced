package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.user.items.IScriptItem;
import net.minecraft.item.Item;

public class ClientScriptItem implements IScriptItem
{
    private final Item item;

    public ClientScriptItem(Item item)
    {
        this.item = item;
    }

    @Override
    public Item getMinecraftItem()
    {
        return this.item;
    }

    @Override
    public String getId()
    {
        return net.minecraft.registry.Registries.ITEM.getId(this.item).toString();
    }

    @Override
    public boolean isSame(IScriptItem item)
    {
        return item != null && this.item == item.getMinecraftItem();
    }
}
