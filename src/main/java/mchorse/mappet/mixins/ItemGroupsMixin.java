package mchorse.mappet.mixins;

import mchorse.mappet.api.blocks.CreativeTabData;
import mchorse.mappet.api.blocks.CustomContentHelper;
import net.fabricmc.fabric.impl.itemgroup.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Hides unused pre-registered custom creative tab slots. */
@Mixin(ItemGroups.class)
public class ItemGroupsMixin
{
    @Inject(method = "getGroupsToDisplay", at = @At("RETURN"), cancellable = true)
    private static void mappet$filterDisplayTabs(CallbackInfoReturnable<List<ItemGroup>> cir)
    {
        List<ItemGroup> filtered = filter(cir.getReturnValue());

        if (filtered != null)
        {
            cir.setReturnValue(filtered);
        }
    }

    @Inject(method = "getGroups", at = @At("RETURN"), cancellable = true)
    private static void mappet$filterTabs(CallbackInfoReturnable<List<ItemGroup>> cir)
    {
        List<ItemGroup> filtered = filter(cir.getReturnValue());

        if (filtered != null)
        {
            cir.setReturnValue(filtered);
        }
    }

    private static List<ItemGroup> filter(List<ItemGroup> groups)
    {
        if (groups == null)
        {
            return null;
        }

        List<ItemGroup> filtered = new ArrayList<ItemGroup>();

        for (ItemGroup group : groups)
        {
            if (!isInactivePoolTab(group))
            {
                filtered.add(group);
            }
        }

        compactCustomTabs(filtered);

        return filtered;
    }

    private static void compactCustomTabs(List<ItemGroup> groups)
    {
        List<ItemGroup> custom = new ArrayList<ItemGroup>();

        for (ItemGroup group : groups)
        {
            try
            {
                if (((FabricItemGroup) group).getPage() >= 1)
                {
                    custom.add(group);
                }
            }
            catch (Exception ignored)
            {
            }
        }

        custom.sort(Comparator.comparing(group -> String.valueOf(Registries.ITEM_GROUP.getId(group))));

        for (int i = 0; i < custom.size(); i++)
        {
            ItemGroup group = custom.get(i);
            int page = 1 + i / 10;
            int index = i % 10;
            ItemGroup.Row row = index < 5 ? ItemGroup.Row.TOP : ItemGroup.Row.BOTTOM;
            int column = index < 5 ? index : index - 5;

            try
            {
                ((FabricItemGroup) group).setPage(page);
                ((ItemGroupFieldsAccessor) group).mappet$setRow(row);
                ((ItemGroupFieldsAccessor) group).mappet$setColumn(column);
            }
            catch (Exception ignored)
            {
            }
        }
    }

    private static boolean isInactivePoolTab(ItemGroup group)
    {
        Identifier id = Registries.ITEM_GROUP.getId(group);

        if (id == null || !"mappet".equals(id.getNamespace()) || !id.getPath().startsWith("custom_tab_"))
        {
            return false;
        }

        try
        {
            int slot = Integer.parseInt(id.getPath().substring("custom_tab_".length())) - 1;
            CreativeTabData tab = CustomContentHelper.getTab(slot);

            return tab == null;
        }
        catch (Exception ignored)
        {
            return false;
        }
    }
}
