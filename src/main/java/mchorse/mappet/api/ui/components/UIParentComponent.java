package mchorse.mappet.api.ui.components;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import mchorse.mappet.compat.Constants;

import java.util.ArrayList;
import java.util.List;

public abstract class UIParentComponent extends UIComponent
{
    public List<UIComponent> children = new ArrayList<UIComponent>();

    @Override
    @DiscardMethod
    public List<UIComponent> getChildComponents()
    {
        return this.children;
    }

    @Override
    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        NbtList list = new NbtList();

        for (UIComponent component : this.children)
        {
            NbtCompound componentTag = component.serializeNBT();

            componentTag.putString("Type", CommonProxy.getUiComponents().getType(component));
            list.add(componentTag);
        }

        tag.put("Components", list);
    }

    @Override
    @DiscardMethod
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        NbtList list = tag.getList("Components", Constants.NBT.TAG_COMPOUND);

        for (int i = 0, c = list.size(); i < c; i++)
        {
            NbtCompound componentTag = list.getCompound(i);
            UIComponent component = CommonProxy.getUiComponents().create(componentTag.getString("Type"));

            if (component != null)
            {
                component.deserializeNBT(componentTag);
                this.children.add(component);
            }
        }
    }
}