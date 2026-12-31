package mchorse.mappet.api.items;

import mchorse.mappet.api.blocks.CustomContentHelper;
import mchorse.mappet.api.blocks.StatePropertyData;
import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.utils.AbstractData;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.nbt.NbtString;
import net.minecraft.util.UseAction;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Configuration of one custom item stored in config/mappet/items. */
public class CustomItemData extends AbstractData
{
    public static final String DEFAULT_TEXTURE = "minecraft:textures/item/paper.png";
    public static final String[] RARITIES = {"COMMON", "UNCOMMON", "RARE", "EPIC"};
    public static final String[] MODEL_TYPES = {"normal", "tool", "custom"};
    public static final String[] ANIMATIONS = {
        "none", "eat", "drink", "block", "bow", "spear", "crossbow", "spyglass", "toot_horn", "brush"
    };
    public static final String STATE_TAG = "MappetItemState";

    /** Stable registry slug assigned when the definition is created. */
    public String registryId = "";
    public String name = "Custom item";
    /** Creative tabs this item is shown in (custom tab registry ids or vanilla group ids). */
    public final List<String> creativeTabs = new ArrayList<String>();

    /* Display */
    public String texture = DEFAULT_TEXTURE;
    /** normal, tool or custom. */
    public String modelType = "normal";
    /** Custom JSON model path relative to config/mappet/models/items. */
    public String model = "";
    public boolean glow = false;
    public final List<String> extraInfo = new ArrayList<String>();

    /* General properties */
    public String rarity = "COMMON";
    public int maxStackSize = 64;
    public int enchantability = 0;
    public double destroySpeed = 1.0D;
    public double attackDamage = 0.0D;
    public int durability = 0;
    public boolean fireResistant = false;
    public boolean canDestroyAnyBlock = false;
    public boolean staysInCraftingGrid = false;
    public boolean damageOnCrafting = false;
    public String containerItem = "";
    public String animation = "none";
    public int useDuration = 0;
    /** Cooldown applied after a successful use, in ticks (0 = no cooldown). */
    public int useCooldown = 0;
    /** Tags this item belongs to, e.g. {@code minecraft:swords} or {@code c:ingots}. */
    public final List<String> itemTags = new ArrayList<String>();

    /* Tool */
    /** none, pickaxe, axe, shovel, hoe, sword or shears. */
    public String toolType = "none";
    /** WOOD, STONE, IRON, DIAMOND, GOLD or NETHERITE. */
    public String toolTier = "WOOD";
    public double attackSpeed = 1.0D;
    /** Comma separated item ids accepted for anvil repair. */
    public String repairItems = "";
    /** none or normal. */
    public String blockingModel = "none";
    /** Blocks (ids or #tags) this tool is effective on; empty means the tool type's tags. */
    public final List<String> effectiveBlocks = new ArrayList<String>();
    /** Additional drop condition for blocks harvested with this tool. */
    public final Condition dropCondition = new Condition(true);

    /* Armor set: one entry generates up to four armor items (MCreator style). */
    public static final String[] ARMOR_PIECE_SLOTS = {"head", "chest", "legs", "feet"};
    public static final int[] DEFAULT_ARMOR_PIECE_POINTS = {2, 6, 5, 2};

    public boolean armorSet = false;
    public final boolean[] armorPieceEnabled = {true, true, true, true};
    public final String[] armorPieceNames = {"", "", "", ""};
    public final int[] armorPiecePoints = {2, 6, 5, 2};
    public final String[] armorPieceTextures = {"", "", "", ""};
    public final boolean[] armorPieceGlow = {false, false, false, false};
    public final String[] armorPieceRegistryIds = {"", "", "", ""};

    /* Armor */
    /** none, head, chest, legs or feet. */
    public String armorSlot = "none";
    public int armorPoints = 0;
    public double armorToughness = 0.0D;
    public double armorKnockback = 0.0D;
    public String armorTexture1 = "";
    public String armorTexture2 = "";
    /** Armor equip sound id, empty for vanilla generic equip sound. */
    public String equipSound = "";

    /* Food */
    public boolean isFood = false;
    public int nutrition = 4;
    public double saturation = 0.3D;
    public String eatingResult = "";
    public boolean isMeat = false;
    public boolean alwaysEdible = false;

    /* Advanced: inventory */
    public boolean inventoryEnabled = false;
    public int inventorySize = 9;
    public int inventoryStackSize = 64;

    /* Advanced: music disc */
    public boolean isMusicDisc = false;
    public String discSound = "";
    public String discDescription = "";
    public int discLength = 100;
    public int discComparator = 0;

    /* Advanced: ranged */
    public boolean rangedEnabled = false;
    public String projectile = "minecraft:arrow";
    public boolean rangedNoAmmo = false;
    public boolean rangedContinuous = false;
    public boolean rangedPowerByUseTime = true;
    public final Condition ammoCondition = new Condition(true);

    /* Item as fuel */
    public boolean fuelEnabled = false;
    public int fuelBurnTime = 1600;
    public final Condition fuelCondition = new Condition(true);

    /* Item as compost */
    public double compostChance = 0D;

    /* Dispenser interaction */
    public boolean dispenserEnabled = false;
    public final Condition dispenseCondition = new Condition(true);
    public final Trigger triggerDispense = new Trigger();

    /* Item states */
    public final List<StatePropertyData> stateProperties = new ArrayList<StatePropertyData>();
    public final List<ItemStateDefinition> stateDefinitions = new ArrayList<ItemStateDefinition>();

    /* Triggers */
    public final Trigger triggerUse = new Trigger();
    public final Trigger triggerUseOnBlock = new Trigger();
    public final Trigger triggerCrafted = new Trigger();
    public final Trigger triggerHitEntity = new Trigger();
    public final Trigger triggerInventoryTick = new Trigger();
    public final Trigger triggerHeldTick = new Trigger();
    public final Trigger triggerStopUsing = new Trigger();
    public final Trigger triggerFinishUsing = new Trigger();
    public final Trigger triggerProjectileShot = new Trigger();
    public final Trigger triggerDropped = new Trigger();
    public final Trigger triggerBlockBroken = new Trigger();
    public final Trigger triggerSwing = new Trigger();
    public final Trigger triggerHelmetTick = new Trigger();
    public final Trigger triggerChestplateTick = new Trigger();
    public final Trigger triggerLeggingsTick = new Trigger();
    public final Trigger triggerBootsTick = new Trigger();

    public CustomItemData()
    {
        this.creativeTabs.add(CustomContentHelper.DEFAULT_CREATIVE_TAB);
    }

    public static String normalizeRarity(String value)
    {
        if (value == null)
        {
            return "COMMON";
        }

        String normalized = value.trim().toUpperCase(Locale.ROOT);

        for (String rarity : RARITIES)
        {
            if (rarity.equals(normalized))
            {
                return normalized;
            }
        }

        return "COMMON";
    }

    public static String normalizeModelType(String value)
    {
        if (value == null)
        {
            return "normal";
        }

        String normalized = value.trim().toLowerCase(Locale.ROOT);

        return "tool".equals(normalized) || "custom".equals(normalized) ? normalized : "normal";
    }

    public static String normalizeAnimation(String value)
    {
        if (value == null)
        {
            return "none";
        }

        String normalized = value.trim().toLowerCase(Locale.ROOT);

        for (String animation : ANIMATIONS)
        {
            if (animation.equals(normalized))
            {
                return normalized;
            }
        }

        return "none";
    }

    public UseAction getUseAction()
    {
        if (this.isFood && ("none".equals(this.animation) || this.animation == null))
        {
            return UseAction.EAT;
        }

        if (this.rangedEnabled && ("none".equals(this.animation) || this.animation == null))
        {
            return UseAction.BOW;
        }

        return switch (normalizeAnimation(this.animation))
        {
            case "eat" -> UseAction.EAT;
            case "drink" -> UseAction.DRINK;
            case "block" -> UseAction.BLOCK;
            case "bow" -> UseAction.BOW;
            case "spear" -> UseAction.SPEAR;
            case "crossbow" -> UseAction.CROSSBOW;
            case "spyglass" -> UseAction.SPYGLASS;
            case "toot_horn" -> UseAction.TOOT_HORN;
            case "brush" -> UseAction.BRUSH;
            default -> UseAction.NONE;
        };
    }

    public String getStateValueRaw(String property, net.minecraft.item.ItemStack stack)
    {
        if (stack != null)
        {
            NbtCompound tag = stack.getNbt();

            if (tag != null && tag.contains(STATE_TAG, NbtElement.COMPOUND_TYPE))
            {
                NbtCompound states = tag.getCompound(STATE_TAG);

                if (states.contains(property))
                {
                    return states.getString(property);
                }
            }
        }

        for (StatePropertyData prop : this.stateProperties)
        {
            if (prop != null && property.equals(prop.name))
            {
                prop.normalize();
                return prop.defaultValue;
            }
        }

        return null;
    }

    public boolean hasCreativeTab(String id)
    {
        return id != null && this.creativeTabs.contains(id);
    }

    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        tag.putString("RegistryId", this.registryId == null ? "" : this.registryId);
        tag.putString("Name", this.name == null ? "" : this.name);
        tag.putString("CreativeTab", this.creativeTabs.isEmpty() ? "" : this.creativeTabs.get(0));
        NbtList creativeTabsTag = new NbtList();

        for (String tab : this.creativeTabs)
        {
            if (tab != null && !tab.isEmpty())
            {
                creativeTabsTag.add(NbtString.of(tab));
            }
        }

        tag.put("CreativeTabs", creativeTabsTag);
        tag.putString("Texture", this.texture == null ? DEFAULT_TEXTURE : this.texture);
        tag.putString("ModelType", normalizeModelType(this.modelType));
        tag.putString("Model", this.model == null ? "" : this.model);
        tag.putBoolean("Glow", this.glow);
        NbtList extraInfoTag = new NbtList();

        for (String line : this.extraInfo)
        {
            extraInfoTag.add(NbtString.of(line == null ? "" : line));
        }

        tag.put("ExtraInfo", extraInfoTag);

        tag.putString("Rarity", normalizeRarity(this.rarity));
        tag.putInt("MaxStackSize", Math.max(1, Math.min(64, this.maxStackSize)));
        tag.putInt("Enchantability", Math.max(0, Math.min(1000, this.enchantability)));
        tag.putDouble("DestroySpeed", this.destroySpeed);
        tag.putDouble("AttackDamage", this.attackDamage);
        tag.putInt("Durability", Math.max(0, Math.min(1000000, this.durability)));
        tag.putBoolean("FireResistant", this.fireResistant);
        tag.putBoolean("CanDestroyAnyBlock", this.canDestroyAnyBlock);
        tag.putBoolean("StaysInCraftingGrid", this.staysInCraftingGrid);
        tag.putBoolean("DamageOnCrafting", this.damageOnCrafting);
        tag.putString("ContainerItem", this.containerItem == null ? "" : this.containerItem);
        tag.putString("Animation", normalizeAnimation(this.animation));
        tag.putInt("UseDuration", Math.max(0, Math.min(72000, this.useDuration)));
        tag.putInt("UseCooldown", Math.max(0, Math.min(72000, this.useCooldown)));
        NbtList itemTagsTag = new NbtList();

        for (String itemTag : this.itemTags)
        {
            if (itemTag != null && !itemTag.isEmpty())
            {
                itemTagsTag.add(NbtString.of(itemTag));
            }
        }

        tag.put("ItemTags", itemTagsTag);

        tag.putString("ToolType", normalizeToolType(this.toolType));
        tag.putString("ToolTier", normalizeToolTier(this.toolTier));
        tag.putDouble("AttackSpeed", this.attackSpeed);
        tag.putString("RepairItems", this.repairItems == null ? "" : this.repairItems);
        tag.putString("BlockingModel", normalizeBlockingModel(this.blockingModel));
        NbtList effectiveBlocksTag = new NbtList();

        for (String blockId : this.effectiveBlocks)
        {
            if (blockId != null && !blockId.isEmpty())
            {
                effectiveBlocksTag.add(NbtString.of(blockId));
            }
        }

        tag.put("EffectiveBlocks", effectiveBlocksTag);
        tag.put("ConditionDrop", this.dropCondition.serializeNBT());

        tag.putBoolean("ArmorSet", this.armorSet);
        tag.putIntArray("ArmorPieceEnabled", boolArrayToInts(this.armorPieceEnabled));
        tag.putIntArray("ArmorPiecePoints", this.armorPiecePoints.clone());
        tag.putIntArray("ArmorPieceGlow", boolArrayToInts(this.armorPieceGlow));
        tag.put("ArmorPieceNames", stringList(this.armorPieceNames));
        tag.put("ArmorPieceTextures", stringList(this.armorPieceTextures));
        tag.put("ArmorPieceRegistryIds", stringList(this.armorPieceRegistryIds));

        tag.putString("ArmorSlot", normalizeArmorSlot(this.armorSlot));
        tag.putInt("ArmorPoints", Math.max(0, Math.min(100, this.armorPoints)));
        tag.putDouble("ArmorToughness", Math.max(0D, Math.min(100D, this.armorToughness)));
        tag.putDouble("ArmorKnockback", Math.max(0D, Math.min(10D, this.armorKnockback)));
        tag.putString("ArmorTexture1", this.armorTexture1 == null ? "" : this.armorTexture1);
        tag.putString("ArmorTexture2", this.armorTexture2 == null ? "" : this.armorTexture2);
        tag.putString("EquipSound", this.equipSound == null ? "" : this.equipSound);

        tag.putBoolean("IsFood", this.isFood);
        tag.putInt("Nutrition", Math.max(0, Math.min(20, this.nutrition)));
        tag.putDouble("Saturation", Math.max(0D, Math.min(20D, this.saturation)));
        tag.putString("EatingResult", this.eatingResult == null ? "" : this.eatingResult);
        tag.putBoolean("IsMeat", this.isMeat);
        tag.putBoolean("AlwaysEdible", this.alwaysEdible);

        tag.putBoolean("InventoryEnabled", this.inventoryEnabled);
        tag.putInt("InventorySize", Math.max(9, Math.min(54, this.inventorySize)));
        tag.putInt("InventoryStackSize", Math.max(1, Math.min(64, this.inventoryStackSize)));

        tag.putBoolean("IsMusicDisc", this.isMusicDisc);
        tag.putString("DiscSound", this.discSound == null ? "" : this.discSound);
        tag.putString("DiscDescription", this.discDescription == null ? "" : this.discDescription);
        tag.putInt("DiscLength", Math.max(0, Math.min(720000, this.discLength)));
        tag.putInt("DiscComparator", Math.max(0, Math.min(15, this.discComparator)));

        tag.putBoolean("RangedEnabled", this.rangedEnabled);
        tag.putString("Projectile", this.projectile == null || this.projectile.isEmpty() ? "minecraft:arrow" : this.projectile);
        tag.putBoolean("RangedNoAmmo", this.rangedNoAmmo);
        tag.putBoolean("RangedContinuous", this.rangedContinuous);
        tag.putBoolean("RangedPowerByUseTime", this.rangedPowerByUseTime);
        tag.put("ConditionAmmo", this.ammoCondition.serializeNBT());

        tag.putBoolean("FuelEnabled", this.fuelEnabled);
        tag.putInt("FuelBurnTime", Math.max(0, Math.min(1000000, this.fuelBurnTime)));
        tag.put("ConditionFuel", this.fuelCondition.serializeNBT());

        tag.putDouble("CompostChance", Math.max(0D, Math.min(1D, this.compostChance)));

        tag.putBoolean("DispenserEnabled", this.dispenserEnabled);
        tag.put("ConditionDispense", this.dispenseCondition.serializeNBT());
        tag.put("TriggerDispense", this.triggerDispense.serializeNBT());

        NbtList propertiesTag = new NbtList();

        for (StatePropertyData property : this.stateProperties)
        {
            propertiesTag.add(property.serializeNBT());
        }

        tag.put("StateProperties", propertiesTag);
        NbtList statesTag = new NbtList();

        for (ItemStateDefinition state : this.stateDefinitions)
        {
            statesTag.add(state.serializeNBT());
        }

        tag.put("StateDefinitions", statesTag);

        tag.put("TriggerUse", this.triggerUse.serializeNBT());
        tag.put("TriggerUseOnBlock", this.triggerUseOnBlock.serializeNBT());
        tag.put("TriggerCrafted", this.triggerCrafted.serializeNBT());
        tag.put("TriggerHitEntity", this.triggerHitEntity.serializeNBT());
        tag.put("TriggerInventoryTick", this.triggerInventoryTick.serializeNBT());
        tag.put("TriggerHeldTick", this.triggerHeldTick.serializeNBT());
        tag.put("TriggerStopUsing", this.triggerStopUsing.serializeNBT());
        tag.put("TriggerFinishUsing", this.triggerFinishUsing.serializeNBT());
        tag.put("TriggerProjectileShot", this.triggerProjectileShot.serializeNBT());
        tag.put("TriggerDropped", this.triggerDropped.serializeNBT());
        tag.put("TriggerBlockBroken", this.triggerBlockBroken.serializeNBT());
        tag.put("TriggerSwing", this.triggerSwing.serializeNBT());
        tag.put("TriggerHelmetTick", this.triggerHelmetTick.serializeNBT());
        tag.put("TriggerChestplateTick", this.triggerChestplateTick.serializeNBT());
        tag.put("TriggerLeggingsTick", this.triggerLeggingsTick.serializeNBT());
        tag.put("TriggerBootsTick", this.triggerBootsTick.serializeNBT());

        return tag;
    }

    public void deserializeNBT(NbtCompound tag)
    {
        this.registryId = tag.getString("RegistryId");
        this.name = tag.contains("Name") ? tag.getString("Name") : "Custom item";
        this.creativeTabs.clear();

        if (tag.contains("CreativeTabs", 9))
        {
            NbtList tabsTag = tag.getList("CreativeTabs", 8);

            for (int i = 0; i < tabsTag.size(); i++)
            {
                String tab = tabsTag.getString(i);

                if (!tab.isEmpty() && !this.creativeTabs.contains(tab))
                {
                    this.creativeTabs.add(tab);
                }
            }
        }
        else if (tag.contains("CreativeTab"))
        {
            String tab = tag.getString("CreativeTab");

            if (!tab.isEmpty())
            {
                this.creativeTabs.add(tab);
            }
        }
        else
        {
            this.creativeTabs.add(CustomContentHelper.DEFAULT_CREATIVE_TAB);
        }
        this.texture = tag.contains("Texture") ? tag.getString("Texture") : DEFAULT_TEXTURE;
        this.modelType = normalizeModelType(tag.contains("ModelType") ? tag.getString("ModelType") : "normal");
        this.model = tag.getString("Model");
        this.glow = tag.getBoolean("Glow");
        this.extraInfo.clear();
        NbtList extraInfoTag = tag.getList("ExtraInfo", NbtElement.STRING_TYPE);

        for (int i = 0; i < extraInfoTag.size(); i++)
        {
            this.extraInfo.add(extraInfoTag.getString(i));
        }

        this.rarity = normalizeRarity(tag.contains("Rarity") ? tag.getString("Rarity") : "COMMON");
        this.maxStackSize = tag.contains("MaxStackSize") ? Math.max(1, Math.min(64, tag.getInt("MaxStackSize"))) : 64;
        this.enchantability = tag.contains("Enchantability") ? Math.max(0, Math.min(1000, tag.getInt("Enchantability"))) : 0;
        this.destroySpeed = tag.contains("DestroySpeed") ? tag.getDouble("DestroySpeed") : 1.0D;
        this.attackDamage = tag.contains("AttackDamage") ? tag.getDouble("AttackDamage") : 0.0D;
        this.durability = tag.contains("Durability") ? Math.max(0, Math.min(1000000, tag.getInt("Durability"))) : 0;
        this.fireResistant = tag.getBoolean("FireResistant");
        this.canDestroyAnyBlock = tag.getBoolean("CanDestroyAnyBlock");
        this.staysInCraftingGrid = tag.getBoolean("StaysInCraftingGrid");
        this.damageOnCrafting = tag.getBoolean("DamageOnCrafting");
        this.containerItem = tag.getString("ContainerItem");
        this.animation = normalizeAnimation(tag.contains("Animation") ? tag.getString("Animation") : "none");
        this.useDuration = tag.contains("UseDuration") ? Math.max(0, Math.min(72000, tag.getInt("UseDuration"))) : 0;
        this.useCooldown = tag.contains("UseCooldown") ? Math.max(0, Math.min(72000, tag.getInt("UseCooldown"))) : 0;
        this.itemTags.clear();

        if (tag.contains("ItemTags", NbtElement.LIST_TYPE))
        {
            NbtList itemTagsTag = tag.getList("ItemTags", NbtElement.STRING_TYPE);

            for (int i = 0; i < itemTagsTag.size(); i++)
            {
                String itemTag = itemTagsTag.getString(i);

                if (itemTag != null && !itemTag.isEmpty() && !this.itemTags.contains(itemTag))
                {
                    this.itemTags.add(itemTag);
                }
            }
        }

        this.toolType = normalizeToolType(tag.contains("ToolType") ? tag.getString("ToolType") : "none");
        this.toolTier = normalizeToolTier(tag.contains("ToolTier") ? tag.getString("ToolTier") : "WOOD");
        this.attackSpeed = tag.contains("AttackSpeed") ? tag.getDouble("AttackSpeed") : 1.0D;
        this.repairItems = tag.contains("RepairItems") ? tag.getString("RepairItems") : "";
        this.blockingModel = normalizeBlockingModel(tag.contains("BlockingModel") ? tag.getString("BlockingModel") : "none");
        this.effectiveBlocks.clear();
        NbtList effectiveBlocksTag = tag.getList("EffectiveBlocks", NbtElement.STRING_TYPE);

        for (int i = 0; i < effectiveBlocksTag.size(); i++)
        {
            String blockId = effectiveBlocksTag.getString(i);

            if (!blockId.isEmpty() && !this.effectiveBlocks.contains(blockId))
            {
                this.effectiveBlocks.add(blockId);
            }
        }

        this.dropCondition.deserializeNBT(tag.getCompound("ConditionDrop"));

        this.armorSet = tag.getBoolean("ArmorSet");
        this.resetArmorPieceArrays();
        int[] armorEnabled = tag.getIntArray("ArmorPieceEnabled");
        int[] armorPointsArray = tag.getIntArray("ArmorPiecePoints");
        int[] armorGlowArray = tag.getIntArray("ArmorPieceGlow");
        readStringArray(tag.getList("ArmorPieceNames", NbtElement.STRING_TYPE), this.armorPieceNames);
        readStringArray(tag.getList("ArmorPieceTextures", NbtElement.STRING_TYPE), this.armorPieceTextures);
        readStringArray(tag.getList("ArmorPieceRegistryIds", NbtElement.STRING_TYPE), this.armorPieceRegistryIds);

        for (int i = 0; i < 4; i++)
        {
            if (armorEnabled.length > i)
            {
                this.armorPieceEnabled[i] = armorEnabled[i] != 0;
            }

            if (armorPointsArray.length > i)
            {
                this.armorPiecePoints[i] = Math.max(0, Math.min(100, armorPointsArray[i]));
            }

            if (armorGlowArray.length > i)
            {
                this.armorPieceGlow[i] = armorGlowArray[i] != 0;
            }
        }

        this.armorSlot = normalizeArmorSlot(tag.contains("ArmorSlot") ? tag.getString("ArmorSlot") : "none");
        this.armorPoints = tag.contains("ArmorPoints") ? Math.max(0, Math.min(100, tag.getInt("ArmorPoints"))) : 0;
        this.armorToughness = tag.contains("ArmorToughness") ? Math.max(0D, Math.min(100D, tag.getDouble("ArmorToughness"))) : 0D;
        this.armorKnockback = tag.contains("ArmorKnockback") ? Math.max(0D, Math.min(10D, tag.getDouble("ArmorKnockback"))) : 0D;
        this.armorTexture1 = tag.contains("ArmorTexture1") ? tag.getString("ArmorTexture1") : "";
        this.armorTexture2 = tag.contains("ArmorTexture2") ? tag.getString("ArmorTexture2") : "";
        this.equipSound = tag.contains("EquipSound") ? tag.getString("EquipSound") : "";

        this.isFood = tag.getBoolean("IsFood");
        this.nutrition = tag.contains("Nutrition") ? Math.max(0, Math.min(20, tag.getInt("Nutrition"))) : 4;
        this.saturation = tag.contains("Saturation") ? Math.max(0D, Math.min(20D, tag.getDouble("Saturation"))) : 0.3D;
        this.eatingResult = tag.getString("EatingResult");
        this.isMeat = tag.getBoolean("IsMeat");
        this.alwaysEdible = tag.getBoolean("AlwaysEdible");

        this.inventoryEnabled = tag.getBoolean("InventoryEnabled");
        this.inventorySize = tag.contains("InventorySize") ? Math.max(9, Math.min(54, tag.getInt("InventorySize"))) : 9;
        this.inventoryStackSize = tag.contains("InventoryStackSize")
            ? Math.max(1, Math.min(64, tag.getInt("InventoryStackSize"))) : 64;

        this.isMusicDisc = tag.getBoolean("IsMusicDisc");
        this.discSound = tag.getString("DiscSound");
        this.discDescription = tag.getString("DiscDescription");
        this.discLength = tag.contains("DiscLength") ? Math.max(0, Math.min(720000, tag.getInt("DiscLength"))) : 100;
        this.discComparator = tag.contains("DiscComparator") ? Math.max(0, Math.min(15, tag.getInt("DiscComparator"))) : 0;

        this.rangedEnabled = tag.getBoolean("RangedEnabled");
        this.projectile = tag.contains("Projectile") && !tag.getString("Projectile").isEmpty()
            ? tag.getString("Projectile") : "minecraft:arrow";
        this.rangedNoAmmo = tag.getBoolean("RangedNoAmmo");
        this.rangedContinuous = tag.getBoolean("RangedContinuous");
        this.rangedPowerByUseTime = !tag.contains("RangedPowerByUseTime") || tag.getBoolean("RangedPowerByUseTime");
        this.ammoCondition.deserializeNBT(tag.getCompound("ConditionAmmo"));

        this.fuelEnabled = tag.getBoolean("FuelEnabled");
        this.fuelBurnTime = tag.contains("FuelBurnTime")
            ? Math.max(0, Math.min(1000000, tag.getInt("FuelBurnTime"))) : 1600;
        this.fuelCondition.deserializeNBT(tag.getCompound("ConditionFuel"));

        this.compostChance = tag.contains("CompostChance")
            ? Math.max(0D, Math.min(1D, tag.getDouble("CompostChance"))) : 0D;

        this.dispenserEnabled = tag.getBoolean("DispenserEnabled");
        this.dispenseCondition.deserializeNBT(tag.getCompound("ConditionDispense"));
        deserializeTrigger(tag, "TriggerDispense", this.triggerDispense);

        this.stateProperties.clear();
        NbtList propertiesTag = tag.getList("StateProperties", NbtElement.COMPOUND_TYPE);

        for (int i = 0; i < propertiesTag.size() && this.stateProperties.size() < StatePropertyData.MAX_PROPERTIES; i++)
        {
            StatePropertyData property = StatePropertyData.deserializeNBT(propertiesTag.getCompound(i));
            boolean duplicate = false;

            for (StatePropertyData existing : this.stateProperties)
            {
                if (existing.name.equals(property.name))
                {
                    duplicate = true;
                    break;
                }
            }

            if (!duplicate)
            {
                this.stateProperties.add(property);
            }
        }

        this.stateDefinitions.clear();
        NbtList statesTag = tag.getList("StateDefinitions", NbtElement.COMPOUND_TYPE);

        for (int i = 0; i < statesTag.size(); i++)
        {
            this.stateDefinitions.add(ItemStateDefinition.deserializeNBT(statesTag.getCompound(i)));
        }

        deserializeTrigger(tag, "TriggerUse", this.triggerUse);
        deserializeTrigger(tag, "TriggerUseOnBlock", this.triggerUseOnBlock);
        deserializeTrigger(tag, "TriggerCrafted", this.triggerCrafted);
        deserializeTrigger(tag, "TriggerHitEntity", this.triggerHitEntity);
        deserializeTrigger(tag, "TriggerInventoryTick", this.triggerInventoryTick);
        deserializeTrigger(tag, "TriggerHeldTick", this.triggerHeldTick);
        deserializeTrigger(tag, "TriggerStopUsing", this.triggerStopUsing);
        deserializeTrigger(tag, "TriggerFinishUsing", this.triggerFinishUsing);
        deserializeTrigger(tag, "TriggerProjectileShot", this.triggerProjectileShot);
        deserializeTrigger(tag, "TriggerDropped", this.triggerDropped);
        deserializeTrigger(tag, "TriggerBlockBroken", this.triggerBlockBroken);
        deserializeTrigger(tag, "TriggerSwing", this.triggerSwing);
        deserializeTrigger(tag, "TriggerHelmetTick", this.triggerHelmetTick);
        deserializeTrigger(tag, "TriggerChestplateTick", this.triggerChestplateTick);
        deserializeTrigger(tag, "TriggerLeggingsTick", this.triggerLeggingsTick);
        deserializeTrigger(tag, "TriggerBootsTick", this.triggerBootsTick);
    }

    private void resetArmorPieceArrays()
    {
        for (int i = 0; i < 4; i++)
        {
            this.armorPieceEnabled[i] = true;
            this.armorPieceNames[i] = "";
            this.armorPiecePoints[i] = DEFAULT_ARMOR_PIECE_POINTS[i];
            this.armorPieceTextures[i] = "";
            this.armorPieceGlow[i] = false;
            this.armorPieceRegistryIds[i] = "";
        }
    }

    private static int[] boolArrayToInts(boolean[] values)
    {
        int[] result = new int[4];

        for (int i = 0; i < 4; i++)
        {
            result[i] = i < values.length && values[i] ? 1 : 0;
        }

        return result;
    }

    private static NbtList stringList(String[] values)
    {
        NbtList list = new NbtList();

        for (int i = 0; i < 4; i++)
        {
            list.add(NbtString.of(i < values.length && values[i] != null ? values[i] : ""));
        }

        return list;
    }

    private static void readStringArray(NbtList list, String[] target)
    {
        for (int i = 0; i < 4; i++)
        {
            target[i] = i < list.size() ? list.getString(i) : "";
        }
    }

    /** Builds one item definition from this armor set entry for the given piece (0..3). */
    public CustomItemData createArmorPiece(int index)
    {
        int i = Math.max(0, Math.min(3, index));
        CustomItemData piece = new CustomItemData();
        NbtCompound tag = this.serializeNBT();
        String registryId = this.armorPieceRegistryIds[i] == null ? "" : this.armorPieceRegistryIds[i];
        String name = this.armorPieceNames[i] == null ? "" : this.armorPieceNames[i];

        if (name.isEmpty())
        {
            name = this.name == null ? "" : this.name;
        }

        String texture = this.armorPieceTextures[i] == null || this.armorPieceTextures[i].isEmpty()
            ? this.texture : this.armorPieceTextures[i];

        tag.putBoolean("ArmorSet", false);
        tag.putString("RegistryId", registryId);
        tag.putString("ArmorSlot", ARMOR_PIECE_SLOTS[i]);
        tag.putString("Name", name);
        tag.putString("Texture", texture == null || texture.isEmpty() ? DEFAULT_TEXTURE : texture);
        tag.putString("ModelType", normalizeModelType(this.modelType));
        tag.putString("Model", this.model == null ? "" : this.model);
        tag.putBoolean("Glow", this.armorPieceGlow[i]);
        tag.putInt("ArmorPoints", Math.max(0, Math.min(100, this.armorPiecePoints[i])));
        tag.putInt("MaxStackSize", 1);
        tag.putInt("Durability", Math.max(0, Math.min(1000000, this.durability)));
        piece.deserializeNBT(tag);
        piece.setId(this.getId());

        return piece;
    }

    public static final String[] TOOL_TYPES = {"none", "pickaxe", "axe", "shovel", "hoe", "sword", "shears"};
    public static final String[] TOOL_TIERS = {"WOOD", "STONE", "IRON", "DIAMOND", "GOLD", "NETHERITE"};
    public static final String[] BLOCKING_MODELS = {"none", "normal"};
    public static final String[] ARMOR_SLOTS = {"none", "head", "chest", "legs", "feet"};

    public static String normalizeToolType(String value)
    {
        String normalized = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);

        for (String type : TOOL_TYPES)
        {
            if (type.equals(normalized))
            {
                return type;
            }
        }

        return "none";
    }

    public static String normalizeToolTier(String value)
    {
        String normalized = value == null ? "" : value.trim().toUpperCase(Locale.ROOT);

        for (String tier : TOOL_TIERS)
        {
            if (tier.equals(normalized))
            {
                return tier;
            }
        }

        return "WOOD";
    }

    public static String normalizeBlockingModel(String value)
    {
        String normalized = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);

        for (String model : BLOCKING_MODELS)
        {
            if (model.equals(normalized))
            {
                return model;
            }
        }

        return "none";
    }

    public static String normalizeArmorSlot(String value)
    {
        String normalized = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);

        if ("helmet".equals(normalized))
        {
            return "head";
        }

        if ("chestplate".equals(normalized))
        {
            return "chest";
        }

        if ("leggings".equals(normalized))
        {
            return "legs";
        }

        if ("boots".equals(normalized))
        {
            return "feet";
        }

        for (String slot : ARMOR_SLOTS)
        {
            if (slot.equals(normalized))
            {
                return slot;
            }
        }

        return "none";
    }

    private static void deserializeTrigger(NbtCompound tag, String key, Trigger trigger)
    {
        NbtElement element = tag.get(key);
        trigger.deserializeNBT(element instanceof NbtCompound compound ? compound : new NbtCompound());
    }
}
