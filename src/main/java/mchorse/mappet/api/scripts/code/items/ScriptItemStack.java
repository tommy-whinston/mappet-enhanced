package mchorse.mappet.api.scripts.code.items;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.StatePropertyData;
import mchorse.mappet.api.items.CustomItemData;
import mchorse.mappet.api.scripts.code.nbt.ScriptNBTCompound;
import mchorse.mappet.api.scripts.user.items.IScriptItem;
import mchorse.mappet.api.scripts.user.items.IScriptItemStack;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.utils.MappetText;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import mchorse.mappet.compat.Constants;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ScriptItemStack implements IScriptItemStack
{
    public static final ScriptItemStack EMPTY = new ScriptItemStack(ItemStack.EMPTY);

    private static final String CAN_DESTROY = "CanDestroy";
    private static final String CAN_PLACE_ON = "CanPlaceOn";

    private ItemStack stack;
    private IScriptItem item;

    public static IScriptItemStack create(ItemStack stack)
    {
        if (stack == null || stack.isEmpty())
        {
            return EMPTY;
        }

        return new ScriptItemStack(stack);
    }

    private ScriptItemStack(ItemStack stack)
    {
        this.stack = stack;
    }

    @Override
    public ItemStack getMinecraftItemStack()
    {
        return this.stack;
    }

    @Override
    public boolean isEmpty()
    {
        return this.stack.isEmpty();
    }

    @Override
    public IScriptItemStack copy()
    {
        return new ScriptItemStack(this.getMinecraftItemStack().copy());
    }

    @Override
    public IScriptItem getItem()
    {
        if (this.item == null)
        {
            this.item = new ScriptItem(this.stack.getItem());
        }

        return this.item;
    }

    @Override
    public int getMaxCount()
    {
        return this.stack.getMaxCount();
    }

    @Override
    public int getCount()
    {
        return this.stack.getCount();
    }

    @Override
    public void setCount(int count)
    {
        this.stack.setCount(Math.max(0, Math.min(count, this.stack.getMaxCount())));
    }

    @Override
    public int getMeta()
    {
        return this.stack.getDamage();
    }

    @Override
    public void setMeta(int meta)
    {
        if (this.stack.isDamageable())
        {
            this.stack.setDamage(meta);
        }
    }

    @Override
    public boolean hasData()
    {
        return this.stack.hasNbt();
    }

    @Override
    public INBTCompound getData()
    {
        return new ScriptNBTCompound(this.stack.getOrCreateNbt());
    }

    @Override
    public void setData(INBTCompound tag)
    {
        this.stack.setNbt(tag == null ? null : tag.getNbtCompound());
    }

    @Override
    public INBTCompound serialize()
    {
        return new ScriptNBTCompound(mchorse.mappet.compat.NbtCompat.write(this.stack));
    }

    @Override
    public String getDisplayName()
    {
        return this.stack.getName().getString();
    }

    @Override
    public void setDisplayName(String name)
    {
        this.stack.setCustomName(MappetText.literal(name));
    }

    private NbtList getLoreNBTList(boolean create)
    {
        NbtCompound tag = create ? this.stack.getOrCreateNbt() : this.stack.getNbt();

        if (tag == null)
        {
            return null;
        }

        if (!tag.contains("display", Constants.NBT.TAG_COMPOUND))
        {
            if (!create)
            {
                return null;
            }

            tag.put("display", new NbtCompound());
        }

        NbtCompound display = tag.getCompound("display");

        if (!display.contains("Lore", Constants.NBT.TAG_LIST))
        {
            if (!create)
            {
                return null;
            }

            display.put("Lore", new NbtList());
        }

        return display.getList("Lore", Constants.NBT.TAG_STRING);
    }

    private static String encodeLore(String lore)
    {
        return net.minecraft.text.Text.Serializer.toJson(MappetText.literal(lore));
    }

    private static String decodeLore(String lore)
    {
        try
        {
            net.minecraft.text.Text text = net.minecraft.text.Text.Serializer.fromJson(lore);

            return text == null ? lore : text.getString();
        }
        catch (Exception e)
        {
            return lore;
        }
    }

    @Override
    public String getLore(int index)
    {
        NbtList list = this.getLoreNBTList(false);

        if (list != null && index >= 0 && index < list.size())
        {
            return decodeLore(list.getString(index));
        }

        throw new IllegalStateException("Lore index out of bounds, or no lore exists.");
    }

    @Override
    public List<String> getLoreList()
    {
        NbtList lore = this.getLoreNBTList(false);

        if (lore == null)
        {
            return Collections.emptyList();
        }

        List<String> loreList = new ArrayList<String>();

        for (int i = 0; i < lore.size(); i++)
        {
            loreList.add(decodeLore(lore.getString(i)));
        }

        return loreList;
    }

    @Override
    public void setLore(int index, String string)
    {
        NbtList lore = this.getLoreNBTList(true);

        if (index >= 0 && index < lore.size())
        {
            lore.set(index, NbtString.of(encodeLore(string)));
        }
        else if (index == lore.size())
        {
            lore.add(NbtString.of(encodeLore(string)));
        }
        else
        {
            throw new IllegalStateException("Lore index out of bounds.");
        }
    }

    @Override
    public void addLore(String string)
    {
        this.getLoreNBTList(true).add(NbtString.of(encodeLore(string)));
    }

    @Override
    public void clearAllLores()
    {
        NbtList lore = this.getLoreNBTList(false);

        if (lore != null)
        {
            while (lore.size() > 0)
            {
                lore.remove(lore.size() - 1);
            }
        }
    }

    @Override
    public void clearLore(int index)
    {
        NbtList lore = this.getLoreNBTList(false);

        if (lore != null && index >= 0 && index < lore.size())
        {
            lore.remove(index);
        }
        else
        {
            throw new IllegalStateException("Lore index out of bounds, or no lore exists.");
        }
    }

    @Override
    public void clearAllEnchantments()
    {
        NbtCompound tag = this.stack.getNbt();

        if (tag != null)
        {
            tag.remove("ench");
            tag.remove("Enchantments");
            tag.remove("StoredEnchantments");
        }
    }

    @Override
    public List<String> getCanDestroyBlocks()
    {
        NbtCompound tag = this.stack.getNbt();

        if (tag == null || !tag.contains(CAN_DESTROY, Constants.NBT.TAG_LIST))
        {
            return Collections.emptyList();
        }

        List<String> canDestroyBlocks = new ArrayList<String>();
        NbtList list = tag.getList(CAN_DESTROY, Constants.NBT.TAG_STRING);

        for (int i = 0; i < list.size(); i++)
        {
            canDestroyBlocks.add(list.getString(i));
        }

        return canDestroyBlocks;
    }

    @Override
    public void addCanDestroyBlock(String block)
    {
        NbtCompound tag = this.stack.getNbt();

        if (tag == null)
        {
            tag = new NbtCompound();
            this.stack.setNbt(tag);
        }

        NbtList canDestroyList;
        if (!tag.contains(CAN_DESTROY, Constants.NBT.TAG_LIST))
        {
            canDestroyList = new NbtList();
            tag.put(CAN_DESTROY, canDestroyList);
        }
        else
        {
            canDestroyList = tag.getList(CAN_DESTROY, Constants.NBT.TAG_STRING);
        }

        for (int i = 0; i < canDestroyList.size(); i++)
        {
            if (canDestroyList.getString(i).equals(block))
            {
                return; // If the block is already in the list, do not add it again.
            }
        }

        canDestroyList.add(NbtString.of(block));
    }

    @Override
    public void clearAllCanDestroyBlocks()
    {
        NbtCompound tag = this.stack.getNbt();

        if (tag != null)
        {
            tag.remove(CAN_DESTROY);
        }
    }

    @Override
    public void clearCanDestroyBlock(String block)
    {
        NbtCompound tag = this.stack.getNbt();

        if (tag != null && tag.contains(CAN_DESTROY, Constants.NBT.TAG_LIST))
        {
            NbtList canDestroy = tag.getList(CAN_DESTROY, Constants.NBT.TAG_STRING);
            NbtList newCanDestroy = new NbtList();

            for (int i = 0; i < canDestroy.size(); i++)
            {
                if (!canDestroy.getString(i).equals(block))
                {
                    newCanDestroy.add(canDestroy.get(i));
                }
            }

            if (newCanDestroy.isEmpty())
            {
                tag.remove(CAN_DESTROY);
            }
            else
            {
                tag.put(CAN_DESTROY, newCanDestroy);
            }
        }
    }

    @Override
    public List<String> getCanPlaceOnBlocks()
    {
        NbtCompound tag = this.stack.getNbt();

        if (tag == null || !tag.contains(CAN_PLACE_ON, Constants.NBT.TAG_LIST))
        {
            return Collections.emptyList();
        }

        List<String> canPlaceOn = new ArrayList<String>();
        NbtList list = tag.getList(CAN_PLACE_ON, Constants.NBT.TAG_STRING);

        for (int i = 0; i < list.size(); i++)
        {
            canPlaceOn.add(list.getString(i));
        }

        return canPlaceOn;
    }

    @Override
    public void addCanPlaceOnBlock(String block)
    {
        NbtCompound tag = this.stack.getOrCreateNbt();
        NbtList list;

        if (!tag.contains(CAN_PLACE_ON, Constants.NBT.TAG_LIST))
        {
            list = new NbtList();
            tag.put(CAN_PLACE_ON, list);
        }
        else
        {
            list = tag.getList(CAN_PLACE_ON, Constants.NBT.TAG_STRING);
        }

        for (int i = 0; i < list.size(); i++)
        {
            if (list.getString(i).equals(block))
            {
                return;
            }
        }

        list.add(NbtString.of(block));
    }

    @Override
    public void clearAllCanPlaceOnBlocks()
    {
        NbtCompound tag = this.stack.getNbt();

        if (tag != null)
        {
            tag.remove(CAN_PLACE_ON);
        }
    }

    @Override
    public void clearCanPlaceOnBlock(String block)
    {
        NbtCompound tag = this.stack.getNbt();

        if (tag != null && tag.contains(CAN_PLACE_ON, Constants.NBT.TAG_LIST))
        {
            NbtList canPlaceOn = tag.getList(CAN_PLACE_ON, Constants.NBT.TAG_STRING);
            NbtList newCanPlaceOn = new NbtList();

            for (int i = 0; i < canPlaceOn.size(); i++)
            {
                if (!canPlaceOn.getString(i).equals(block))
                {
                    newCanPlaceOn.add(canPlaceOn.get(i));
                }
            }

            if (newCanPlaceOn.isEmpty())
            {
                tag.remove(CAN_PLACE_ON);
            }
            else
            {
                tag.put(CAN_PLACE_ON, newCanPlaceOn);
            }
        }
    }

    @Override
    public int getRepairCost()
    {
        return this.stack.getRepairCost();
    }

    @Override
    public void setRepairCost(int cost)
    {
        this.stack.setRepairCost(cost);
    }

    @Override
    public boolean isUnbreakable()
    {
        NbtCompound tag = this.stack.getNbt();

        return tag != null && tag.getBoolean("Unbreakable");
    }

    @Override
    public void setUnbreakable(boolean unbreakable)
    {
        if (unbreakable)
        {
            this.stack.getOrCreateNbt().putBoolean("Unbreakable", true);
        }
        else
        {
            NbtCompound tag = this.stack.getNbt();

            if (tag != null)
            {
                tag.remove("Unbreakable");
            }
        }
    }

    @Override
    public void add(int amount)
    {
        if (amount == 0)
        {
            return;
        }

        long newCount = (long) this.stack.getCount() + amount;

        if (newCount <= 0)
        {
            this.stack.decrement(this.stack.getCount());
        }
        else
        {
            this.stack.setCount((int) Math.min(newCount, this.stack.getMaxCount()));
        }
    }

    @Override
    public boolean equals(ScriptItemStack other)
    {
        return other != null && ItemStack.canCombine(this.stack, other.stack);
    }

    @Override
    public String getItemState(String property)
    {
        CustomItemData data = this.getCustomItemData();
        StatePropertyData prop = this.findStateProperty(data, property);

        if (prop == null)
        {
            return null;
        }

        return canonicalStateValue(prop, data.getStateValueRaw(prop.name, this.stack));
    }

    @Override
    public boolean setItemState(String property, Object value)
    {
        CustomItemData data = this.getCustomItemData();
        StatePropertyData prop = this.findStateProperty(data, property);

        if (prop == null || value == null)
        {
            return false;
        }

        String raw;

        if ("integer".equals(prop.type) && value instanceof Number)
        {
            raw = String.valueOf((int) ((Number) value).doubleValue());
        }
        else if ("logic".equals(prop.type) && value instanceof Number)
        {
            raw = ((Number) value).doubleValue() != 0 ? "true" : "false";
        }
        else
        {
            raw = String.valueOf(value);
        }

        String canonical = canonicalStateValue(prop, raw);

        if (canonical == null)
        {
            return false;
        }

        NbtCompound tag = this.stack.getOrCreateNbt();
        NbtCompound states = tag.getCompound(CustomItemData.STATE_TAG);

        states.putString(prop.name, canonical);
        tag.put(CustomItemData.STATE_TAG, states);

        return true;
    }

    private CustomItemData getCustomItemData()
    {
        if (this.stack.isEmpty() || Mappet.customItems == null)
        {
            return null;
        }

        if (this.stack.getItem() instanceof mchorse.mappet.items.ItemCustom custom)
        {
            return Mappet.customItems.getByRegistryId(custom.getRegistryId());
        }

        return null;
    }

    private StatePropertyData findStateProperty(CustomItemData data, String property)
    {
        if (data == null || property == null)
        {
            return null;
        }

        for (StatePropertyData prop : data.stateProperties)
        {
            if (prop != null && property.equals(prop.name))
            {
                prop.normalize();

                return prop;
            }
        }

        return null;
    }

    private static String canonicalStateValue(StatePropertyData prop, String raw)
    {
        if (raw == null)
        {
            return null;
        }

        String value = raw.trim();

        if ("logic".equals(prop.type))
        {
            return "true".equalsIgnoreCase(value) || "1".equals(value) ? "true" : "false";
        }

        if ("integer".equals(prop.type))
        {
            try
            {
                int number = Integer.parseInt(value);
                number = Math.max(prop.min, Math.min(prop.max, number));

                return String.valueOf(number);
            }
            catch (Exception ignored)
            {
                return null;
            }
        }

        String lower = value.toLowerCase(java.util.Locale.ROOT);

        return prop.getEnumValues().contains(lower) ? lower : null;
    }
}
