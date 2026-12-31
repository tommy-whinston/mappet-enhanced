package mchorse.mappet.api.scripts.code.content;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.CustomBlockSync;
import mchorse.mappet.api.blocks.CustomContentHelper;
import mchorse.mappet.api.blocks.StatePropertyData;
import mchorse.mappet.api.items.CustomItemData;
import mchorse.mappet.api.items.RuntimeCustomItems;
import mchorse.mappet.api.scripts.code.items.ScriptItemStack;
import mchorse.mappet.api.scripts.code.triggers.ScriptTrigger;
import mchorse.mappet.api.scripts.user.content.IScriptCustomItem;
import mchorse.mappet.api.scripts.user.items.IScriptItemStack;
import mchorse.mappet.api.scripts.user.triggers.IScriptTrigger;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.items.ItemCustom;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Script implementation for custom item definitions.
 */
public class ScriptCustomItem implements IScriptCustomItem
{
    public static final List<String> TRIGGER_TYPES = Collections.unmodifiableList(Arrays.asList(
        "use", "use_on_block", "crafted", "hit_entity", "inventory_tick", "held_tick", "stop_using",
        "finish_using", "projectile_shot", "dropped", "block_broken", "swing", "helmet_tick",
        "chestplate_tick", "leggings_tick", "boots_tick", "dispense"
    ));

    private CustomItemData data;

    public ScriptCustomItem(CustomItemData data)
    {
        this.data = data;
    }

    public CustomItemData getData()
    {
        return this.data;
    }

    public static Trigger getTrigger(CustomItemData data, String type)
    {
        if (data == null || type == null)
        {
            return null;
        }

        return switch (type.trim().toLowerCase(Locale.ROOT))
        {
            case "use" -> data.triggerUse;
            case "use_on_block" -> data.triggerUseOnBlock;
            case "crafted" -> data.triggerCrafted;
            case "hit_entity" -> data.triggerHitEntity;
            case "inventory_tick" -> data.triggerInventoryTick;
            case "held_tick" -> data.triggerHeldTick;
            case "stop_using" -> data.triggerStopUsing;
            case "finish_using" -> data.triggerFinishUsing;
            case "projectile_shot" -> data.triggerProjectileShot;
            case "dropped" -> data.triggerDropped;
            case "block_broken" -> data.triggerBlockBroken;
            case "swing" -> data.triggerSwing;
            case "helmet_tick" -> data.triggerHelmetTick;
            case "chestplate_tick" -> data.triggerChestplateTick;
            case "leggings_tick" -> data.triggerLeggingsTick;
            case "boots_tick" -> data.triggerBootsTick;
            case "dispense" -> data.triggerDispense;
            default -> null;
        };
    }

    private List<CustomItemData> getRegisterableItems()
    {
        if (this.data.armorSet && Mappet.customItems != null)
        {
            return Mappet.customItems.getRegisterableItems(this.data);
        }

        return Collections.singletonList(this.data);
    }

    private CustomItemData getPrimaryPiece()
    {
        List<CustomItemData> pieces = this.getRegisterableItems();

        return pieces.isEmpty() ? this.data : pieces.get(0);
    }

    private String getActualRegistryId()
    {
        CustomItemData piece = this.getPrimaryPiece();

        return piece.registryId == null || piece.registryId.isEmpty() ? this.data.registryId : piece.registryId;
    }

    private Item getItemInstance()
    {
        if (Mappet.customItems == null)
        {
            return null;
        }

        CustomItemData piece = this.getPrimaryPiece();
        Item item = Mappet.customItems.getItemInstance(piece.registryId);

        if (item == null && !this.data.armorSet)
        {
            RuntimeCustomItems.ensureAllRegistered(this.data);
            item = Mappet.customItems.getItemInstance(piece.registryId);
        }

        if (item == null && piece.registryId != null && !piece.registryId.isEmpty())
        {
            item = Registries.ITEM.getOrEmpty(CustomContentHelper.customItemIdentifier(piece.registryId)).orElse(null);
        }

        return item;
    }

    @Override
    public String getId()
    {
        return this.data.getId();
    }

    @Override
    public String getRegistryId()
    {
        return this.data.registryId == null ? "" : this.data.registryId;
    }

    @Override
    public String getItemId()
    {
        Item item = this.getItemInstance();

        if (item != null && item != net.minecraft.item.Items.AIR)
        {
            Identifier id = Registries.ITEM.getId(item);

            if (id != null)
            {
                return id.toString();
            }
        }

        String registryId = this.getActualRegistryId();

        return registryId == null || registryId.isEmpty() ? ""
            : CustomContentHelper.customItemIdentifier(registryId).toString();
    }

    @Override
    public String getName()
    {
        return this.data.name == null ? "" : this.data.name;
    }

    @Override
    public List<String> getStateProperties()
    {
        List<String> result = new ArrayList<String>();

        for (StatePropertyData property : this.data.stateProperties)
        {
            if (property != null)
            {
                property.normalize();

                if (!result.contains(property.name))
                {
                    result.add(property.name);
                }
            }
        }

        return result;
    }

    @Override
    public IScriptItemStack createStack()
    {
        return this.createStack(1);
    }

    @Override
    public IScriptItemStack createStack(int count)
    {
        if (count <= 0)
        {
            return ScriptItemStack.EMPTY;
        }

        if (this.data.armorSet)
        {
            RuntimeCustomItems.ensureAllRegistered(this.data);
        }

        Item item = this.getItemInstance();

        if (item == null || item == net.minecraft.item.Items.AIR)
        {
            return ScriptItemStack.EMPTY;
        }

        ItemStack stack = new ItemStack(item, Math.max(1, Math.min(64, count)));

        return ScriptItemStack.create(stack);
    }

    @Override
    public boolean isRegistered()
    {
        if (Mappet.customItems == null)
        {
            return false;
        }

        List<CustomItemData> pieces = this.getRegisterableItems();

        if (pieces.isEmpty())
        {
            return false;
        }

        for (CustomItemData piece : pieces)
        {
            if (piece == null || piece.registryId == null || !Mappet.customItems.isRegistered(piece.registryId))
            {
                return false;
            }
        }

        return true;
    }

    @Override
    public List<String> getTriggerTypes()
    {
        return new ArrayList<String>(TRIGGER_TYPES);
    }

    @Override
    public IScriptTrigger getTrigger(String type)
    {
        Trigger trigger = getTrigger(this.data, type);

        return trigger == null ? null : new ScriptTrigger(trigger);
    }

    @Override
    public List<String> getTags()
    {
        return new ArrayList<String>(this.data.itemTags);
    }

    @Override
    public void setTags(List<String> tags)
    {
        this.data.itemTags.clear();

        if (tags != null)
        {
            for (String tag : tags)
            {
                this.addTag(tag);
            }
        }
    }

    @Override
    public void addTag(String tag)
    {
        if (tag == null)
        {
            return;
        }

        String value = tag.trim();

        if (!value.isEmpty() && !this.data.itemTags.contains(value))
        {
            this.data.itemTags.add(value);
        }
    }

    @Override
    public boolean save()
    {
        if (Mappet.customItems == null || this.data.getId() == null)
        {
            return false;
        }

        boolean result = Mappet.customItems.save(this.data.getId(), this.data.serializeNBT());

        if (result)
        {
            CustomItemData updated = Mappet.customItems.getDefinition(this.data.getId());

            if (updated != null)
            {
                this.data = updated;
            }

            RuntimeCustomItems.ensureAllRegistered(this.data);
            RuntimeCustomItems.refreshAll();
            CustomBlockSync.broadcast();
        }

        return result;
    }

    @Override
    public boolean delete()
    {
        if (Mappet.customItems == null || this.data.getId() == null)
        {
            return false;
        }

        boolean result = Mappet.customItems.delete(this.data.getId());

        if (result)
        {
            CustomBlockSync.broadcast();
        }

        return result;
    }

    /* Helpers used by factory methods for item-stack custom state API */

    public static CustomItemData getData(IScriptItemStack stack)
    {
        if (stack == null || stack.isEmpty() || Mappet.customItems == null)
        {
            return null;
        }

        ItemStack minecraft = stack.getMinecraftItemStack();

        if (minecraft == null || !(minecraft.getItem() instanceof ItemCustom custom))
        {
            return null;
        }

        return Mappet.customItems.getByRegistryId(custom.getRegistryId());
    }

    public static String getCustomItemId(IScriptItemStack stack)
    {
        CustomItemData data = getData(stack);

        return data == null ? null : data.getId();
    }

    public static Map<String, String> getItemStates(IScriptItemStack stack)
    {
        CustomItemData data = getData(stack);
        Map<String, String> result = new LinkedHashMap<String, String>();

        if (data == null)
        {
            return result;
        }

        for (StatePropertyData property : data.stateProperties)
        {
            if (property == null)
            {
                continue;
            }

            property.normalize();
            String value = stack.getItemState(property.name);

            if (value != null)
            {
                result.put(property.name, value);
            }
        }

        return result;
    }

    public static boolean hasItemState(IScriptItemStack stack, String property)
    {
        CustomItemData data = getData(stack);

        if (data == null || property == null)
        {
            return false;
        }

        for (StatePropertyData prop : data.stateProperties)
        {
            if (prop != null)
            {
                prop.normalize();

                if (property.equals(prop.name))
                {
                    return true;
                }
            }
        }

        return false;
    }

    public static void resetItemState(IScriptItemStack stack, String property)
    {
        if (stack == null || stack.isEmpty() || property == null)
        {
            return;
        }

        ItemStack minecraft = stack.getMinecraftItemStack();
        NbtCompound tag = minecraft == null ? null : minecraft.getNbt();

        if (tag == null || !tag.contains(CustomItemData.STATE_TAG, NbtElement.COMPOUND_TYPE))
        {
            return;
        }

        NbtCompound states = tag.getCompound(CustomItemData.STATE_TAG);

        if (!states.contains(property))
        {
            return;
        }

        states.remove(property);

        if (states.isEmpty())
        {
            tag.remove(CustomItemData.STATE_TAG);
        }
        else
        {
            tag.put(CustomItemData.STATE_TAG, states);
        }

        if (minecraft != null)
        {
            minecraft.setNbt(tag);
        }
    }
}
