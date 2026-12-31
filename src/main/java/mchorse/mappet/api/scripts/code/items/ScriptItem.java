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
        if (item == null || this.item == null)
        {
            return false;
        }

        return this.item == item.getMinecraftItem();
    }

    @Override
    public String getCustomId()
    {
        if (this.item instanceof mchorse.mappet.items.ItemCustom custom && mchorse.mappet.Mappet.customItems != null)
        {
            mchorse.mappet.api.items.CustomItemData data = mchorse.mappet.Mappet.customItems.getByRegistryId(custom.getRegistryId());

            return data == null ? null : data.getId();
        }

        return null;
    }
}
