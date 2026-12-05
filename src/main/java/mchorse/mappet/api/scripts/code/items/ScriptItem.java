package mchorse.mappet.api.scripts.code.items;

import mchorse.mappet.api.scripts.user.items.IScriptItem;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;

public class ScriptItem implements IScriptItem
{
    private Item item;

    public ScriptItem(Item item)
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
        Identifier location = this.item == null ? null : Registries.ITEM.getId(this.item);

        return location == null ? "" : location.toString();
    }

    @Override
    public boolean isSame(IScriptItem item)
    {
        return this.item == ((ScriptItem) item).getMinecraftItem();
    }
}
