package mchorse.mappet.items;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.items.CustomItemData;
import mchorse.mappet.api.items.CustomItemEvents;
import mchorse.mappet.api.items.ItemStateDefinition;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.mixins.ItemFieldsAccessor;
import mchorse.mappet.utils.MappetText;
import net.fabricmc.fabric.api.registry.CompostingChanceRegistry;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DispenserBlock;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Equipment;
import net.minecraft.item.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.MusicDiscItem;
import net.minecraft.item.TippedArrowItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

/** Runtime item implementation; every property is read live from CustomItemData. */
public class ItemCustom extends MusicDiscItem implements Equipment
{
    private static final SoundEvent DUMMY_SOUND = SoundEvent.of(new Identifier("mappet", "custom_item_disc"));

    private final String registryId;

    public ItemCustom(String registryId, Item.Settings settings)
    {
        super(0, DUMMY_SOUND, settings, 1);
        this.registryId = registryId;
        DispenserBlock.registerBehavior(this, CustomItemDispenserBehavior.INSTANCE);
    }

    public String getRegistryId()
    {
        return this.registryId;
    }

    public CustomItemData getData()
    {
        return Mappet.customItems == null ? null : Mappet.customItems.getByRegistryId(this.registryId);
    }

    /** Armor slot configured on this item, or null when it is not an armor piece. */
    public static EquipmentSlot armorSlotOf(CustomItemData data)
    {
        if (data == null)
        {
            return null;
        }

        return switch (CustomItemData.normalizeArmorSlot(data.armorSlot))
        {
            case "head" -> EquipmentSlot.HEAD;
            case "chest" -> EquipmentSlot.CHEST;
            case "legs" -> EquipmentSlot.LEGS;
            case "feet" -> EquipmentSlot.FEET;
            default -> null;
        };
    }

    public boolean isArmorPiece()
    {
        return armorSlotOf(this.getData()) != null;
    }

    public boolean isAxeTool()
    {
        CustomItemData data = this.getData();

        return data != null && "axe".equals(CustomItemData.normalizeToolType(data.toolType));
    }

    @Override
    public EquipmentSlot getSlotType()
    {
        EquipmentSlot slot = armorSlotOf(this.getData());

        return slot == null ? EquipmentSlot.MAINHAND : slot;
    }

    @Override
    public SoundEvent getEquipSound()
    {
        CustomItemData data = this.getData();

        if (data != null && data.equipSound != null && !data.equipSound.isEmpty())
        {
            Identifier id = Identifier.tryParse(data.equipSound);

            if (id != null)
            {
                SoundEvent sound = Registries.SOUND_EVENT.get(id);

                if (sound != null)
                {
                    return sound;
                }
            }
        }

        return Equipment.super.getEquipSound();
    }

    /** Applies fields that Minecraft stores in final Item fields. */
    public void syncSettings()
    {
        CustomItemData data = this.getData();
        ItemFieldsAccessor accessor = (ItemFieldsAccessor) this;

        if (data == null)
        {
            accessor.mappet$setMaxCount(64);
            accessor.mappet$setMaxDamage(0);
            accessor.mappet$setRecipeRemainder(null);
            CompostingChanceRegistry.INSTANCE.remove(this);
            return;
        }

        double compostChance = Math.max(0D, Math.min(1D, data.compostChance));

        if (compostChance > 0D)
        {
            CompostingChanceRegistry.INSTANCE.add(this, (float) compostChance);
        }
        else
        {
            CompostingChanceRegistry.INSTANCE.remove(this);
        }

        boolean single = data.inventoryEnabled || armorSlotOf(data) != null
            || !"none".equals(CustomItemData.normalizeToolType(data.toolType));
        int maxCount = single ? 1 : Math.max(1, Math.min(64, data.maxStackSize));

        accessor.mappet$setMaxCount(maxCount);
        accessor.mappet$setMaxDamage(Math.max(0, data.durability));

        Item remainder = null;

        if (data.containerItem != null && !data.containerItem.isEmpty())
        {
            Identifier id = Identifier.tryParse(data.containerItem);

            if (id != null)
            {
                remainder = Registries.ITEM.getOrEmpty(id).orElse(null);

                if (remainder == net.minecraft.item.Items.AIR)
                {
                    remainder = null;
                }
            }
        }

        if (remainder == null && data.staysInCraftingGrid)
        {
            remainder = this;
        }

        accessor.mappet$setRecipeRemainder(remainder);
    }

    /** Burn time in ticks for furnace fuels, or 0 when this stack cannot be used as fuel. */
    public int getFuelBurnTime(ItemStack stack)
    {
        CustomItemData data = this.getData();

        if (data == null || !data.fuelEnabled || data.fuelBurnTime <= 0)
        {
            return 0;
        }

        if (data.fuelCondition != null && !data.fuelCondition.blocks.isEmpty())
        {
            try
            {
                DataContext context = CustomItemEvents.context(data, stack, null, null, null,
                    null, null, null, null);

                if (!data.fuelCondition.execute(context))
                {
                    return 0;
                }
            }
            catch (Exception ignored)
            {
                return 0;
            }
        }

        return data.fuelBurnTime;
    }

    /** Index of the first matching item state, or -1 for the default look. */
    public int resolveStateIndex(ItemStack stack, World world, LivingEntity holder)
    {
        CustomItemData data = this.getData();

        if (data == null || data.stateDefinitions.isEmpty())
        {
            return -1;
        }

        try
        {
            DataContext context = CustomItemEvents.context(data, stack, world, holder, null,
                holder == null ? null : holder.getBlockPos(), null, null, null);

            for (int i = 0; i < data.stateDefinitions.size(); i++)
            {
                ItemStateDefinition state = data.stateDefinitions.get(i);

                if (state == null)
                {
                    continue;
                }

                try
                {
                    if (state.condition.execute(context))
                    {
                        return i;
                    }
                }
                catch (Exception ignored)
                {
                }
            }
        }
        catch (Exception ignored)
        {
        }

        return -1;
    }

    @Override
    public Text getName(ItemStack stack)
    {
        CustomItemData data = this.getData();

        if (stack.hasCustomName())
        {
            return stack.getName();
        }

        if (data != null && data.name != null && !data.name.isEmpty())
        {
            return MappetText.literal(data.name);
        }

        return super.getName(stack);
    }

    @Override
    public boolean isFireproof()
    {
        CustomItemData data = this.getData();

        return data != null ? data.fireResistant : super.isFireproof();
    }

    @Override
    public Rarity getRarity(ItemStack stack)
    {
        CustomItemData data = this.getData();
        Rarity rarity = Rarity.COMMON;

        if (data != null)
        {
            try
            {
                rarity = Rarity.valueOf(CustomItemData.normalizeRarity(data.rarity));
            }
            catch (Exception ignored)
            {
            }
        }

        if (stack != null && stack.hasEnchantments())
        {
            if (rarity == Rarity.COMMON || rarity == Rarity.UNCOMMON)
            {
                return Rarity.RARE;
            }

            if (rarity == Rarity.RARE)
            {
                return Rarity.EPIC;
            }
        }

        return rarity;
    }

    @Override
    public boolean hasGlint(ItemStack stack)
    {
        CustomItemData data = this.getData();

        return super.hasGlint(stack) || (data != null && data.glow);
    }

    @Override
    public int getEnchantability()
    {
        CustomItemData data = this.getData();

        return data == null ? super.getEnchantability() : data.enchantability;
    }

    @Override
    public boolean isFood()
    {
        CustomItemData data = this.getData();

        return data != null && data.isFood;
    }

    @Override
    public FoodComponent getFoodComponent()
    {
        CustomItemData data = this.getData();

        if (data == null || !data.isFood)
        {
            return null;
        }

        FoodComponent.Builder builder = new FoodComponent.Builder()
            .hunger(Math.max(0, Math.min(20, data.nutrition)))
            .saturationModifier((float) Math.max(0D, Math.min(20D, data.saturation)));

        if (data.isMeat)
        {
            builder.meat();
        }

        if (data.alwaysEdible)
        {
            builder.alwaysEdible();
        }

        return builder.build();
    }

    @Override
    public UseAction getUseAction(ItemStack stack)
    {
        CustomItemData data = this.getData();

        if (data == null)
        {
            return super.getUseAction(stack);
        }

        UseAction action = data.getUseAction();

        if (action == UseAction.NONE && "normal".equals(CustomItemData.normalizeBlockingModel(data.blockingModel)))
        {
            return UseAction.BLOCK;
        }

        return action;
    }

    @Override
    public int getMaxUseTime(ItemStack stack)
    {
        CustomItemData data = this.getData();

        if (data == null)
        {
            return super.getMaxUseTime(stack);
        }

        if (data.useDuration > 0)
        {
            return data.useDuration;
        }

        if (data.isFood)
        {
            return 32;
        }

        if (data.rangedEnabled)
        {
            return 72000;
        }

        if ("normal".equals(CustomItemData.normalizeBlockingModel(data.blockingModel)))
        {
            return 72000;
        }

        return 0;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand)
    {
        ItemStack stack = user.getStackInHand(hand);
        CustomItemData data = this.getData();

        if (data == null)
        {
            return super.use(world, user, hand);
        }

        if (!world.isClient)
        {
            DataContext context = CustomItemEvents.context(data, stack, world, user, null,
                user.getBlockPos(), hand, null, null);

            if (CustomItemEvents.fire(data.triggerUse, context).isCanceled())
            {
                return TypedActionResult.fail(stack);
            }

            if (data.useCooldown > 0)
            {
                user.getItemCooldownManager().set(this, Math.max(0, Math.min(72000, data.useCooldown)));
            }
        }

        EquipmentSlot armorSlot = armorSlotOf(data);

        if (armorSlot != null && user.getEquippedStack(armorSlot).isEmpty())
        {
            return this.equipAndSwap(this, world, user, hand);
        }

        if (!world.isClient)
        {
            if (data.inventoryEnabled)
            {
                this.openInventory(user, stack, data);
                return TypedActionResult.success(stack);
            }
        }
        else if (data.inventoryEnabled)
        {
            return TypedActionResult.success(stack);
        }

        if (data.rangedEnabled)
        {
            if (!world.isClient && !this.canShoot(data, stack, world, user))
            {
                return TypedActionResult.fail(stack);
            }

            user.setCurrentHand(hand);
            return TypedActionResult.consume(stack);
        }

        if (data.isFood)
        {
            return super.use(world, user, hand);
        }

        if (this.getMaxUseTime(stack) > 0 && this.getUseAction(stack) != UseAction.NONE)
        {
            user.setCurrentHand(hand);
            return TypedActionResult.consume(stack);
        }

        return super.use(world, user, hand);
    }

    @Override
    public void usageTick(World world, LivingEntity user, ItemStack stack, int remainingUseTicks)
    {
        if (!world.isClient && user instanceof PlayerEntity player)
        {
            CustomItemData data = this.getData();

            if (data != null && data.rangedEnabled && data.rangedContinuous && remainingUseTicks % 5 == 0
                && this.canShoot(data, stack, world, player))
            {
                this.shoot(data, stack, world, player, 1.0D);
            }
        }

        super.usageTick(world, user, stack, remainingUseTicks);
    }

    @Override
    public void onStoppedUsing(ItemStack stack, World world, LivingEntity user, int remainingUseTicks)
    {
        CustomItemData data = this.getData();

        if (data != null && !world.isClient)
        {
            int elapsed = Math.max(0, this.getMaxUseTime(stack) - remainingUseTicks);
            DataContext context = CustomItemEvents.context(data, stack, world, user, null,
                user.getBlockPos(), user.getActiveHand(), null, null);
            context.set("time", elapsed);
            CustomItemEvents.fire(data.triggerStopUsing, context);

            if (data.rangedEnabled && !data.rangedContinuous && user instanceof PlayerEntity player
                && this.canShoot(data, stack, world, player))
            {
                double power = data.rangedPowerByUseTime ? Math.min(1.0D, elapsed / 20.0D) : 1.0D;
                this.shoot(data, stack, world, player, power);
            }
        }

        super.onStoppedUsing(stack, world, user, remainingUseTicks);
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user)
    {
        CustomItemData data = this.getData();

        if (data == null)
        {
            return super.finishUsing(stack, world, user);
        }

        if (!world.isClient)
        {
            DataContext context = CustomItemEvents.context(data, stack, world, user, null,
                user.getBlockPos(), user.getActiveHand(), null, null);
            CustomItemEvents.fire(data.triggerFinishUsing, context);

            if (context.isCanceled())
            {
                return stack;
            }
        }

        if (data.isFood)
        {
            ItemStack result = super.finishUsing(stack, world, user);

            if (data.eatingResult != null && !data.eatingResult.isEmpty())
            {
                Identifier id = Identifier.tryParse(data.eatingResult);

                if (id != null)
                {
                    Item item = Registries.ITEM.getOrEmpty(id).orElse(null);

                    if (item != null && item != net.minecraft.item.Items.AIR)
                    {
                        return new ItemStack(item);
                    }
                }
            }

            return result;
        }

        return super.finishUsing(stack, world, user);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context)
    {
        CustomItemData data = this.getData();

        if (data == null)
        {
            return super.useOnBlock(context);
        }

        World world = context.getWorld();
        ItemStack stack = context.getStack();
        BlockPos pos = context.getBlockPos();

        if (!world.isClient)
        {
            DataContext script = CustomItemEvents.context(data, stack, world, context.getPlayer(), null,
                pos, context.getHand(), context.getSide(), world.getBlockState(pos));

            if (CustomItemEvents.fire(data.triggerUseOnBlock, script).isCanceled())
            {
                return ActionResult.FAIL;
            }
        }

        if (data.isMusicDisc)
        {
            return super.useOnBlock(context);
        }

        return ActionResult.PASS;
    }

    @Override
    public void onCraft(ItemStack stack, World world, PlayerEntity player)
    {
        CustomItemData data = this.getData();

        if (data != null && !world.isClient)
        {
            DataContext context = CustomItemEvents.context(data, stack, world, player, null,
                player == null ? null : player.getBlockPos(), null, null, null);
            CustomItemEvents.fire(data.triggerCrafted, context);

            if (data.damageOnCrafting && stack.isDamageable() && player != null)
            {
                stack.damage(1, player, entity -> entity.sendToolBreakStatus(entity.getActiveHand()));
            }
        }

        super.onCraft(stack, world, player);
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker)
    {
        CustomItemData data = this.getData();

        if (data != null && !attacker.getWorld().isClient)
        {
            DataContext context = CustomItemEvents.context(data, stack, attacker.getWorld(), attacker, target,
                target.getBlockPos(), attacker.getActiveHand(), null, null);
            CustomItemEvents.fire(data.triggerHitEntity, context);

            if (data.durability > 0 && stack.isDamageable())
            {
                stack.damage(1, attacker, entity -> entity.sendToolBreakStatus(entity.getActiveHand()));
            }
        }

        return data != null || super.postHit(stack, target, attacker);
    }

    @Override
    public boolean postMine(ItemStack stack, World world, BlockState state, BlockPos pos, LivingEntity miner)
    {
        CustomItemData data = this.getData();

        if (data != null && !world.isClient)
        {
            DataContext context = CustomItemEvents.context(data, stack, world, miner, null,
                pos, miner.getActiveHand(), null, state);
            CustomItemEvents.fire(data.triggerBlockBroken, context);
        }

        if (data != null && data.durability > 0 && stack.isDamageable()
            && state.getHardness(world, pos) != 0.0F)
        {
            stack.damage(1, miner, entity -> entity.sendToolBreakStatus(entity.getActiveHand()));
        }

        return data != null || super.postMine(stack, world, state, pos, miner);
    }

    @Override
    public boolean canRepair(ItemStack stack, ItemStack ingredient)
    {
        CustomItemData data = this.getData();

        if (data != null && data.repairItems != null && !data.repairItems.isEmpty())
        {
            for (String raw : data.repairItems.split(","))
            {
                Identifier id = Identifier.tryParse(raw.trim());

                if (id != null && Registries.ITEM.getOrEmpty(id).filter(ingredient::isOf).isPresent())
                {
                    return true;
                }
            }
        }

        return ingredient.isOf(this);
    }

    @Override
    public float getMiningSpeedMultiplier(ItemStack stack, BlockState state)
    {
        CustomItemData data = this.getData();

        if (data != null && data.destroySpeed > 0D
            && (data.canDestroyAnyBlock || this.isEffectiveOn(data, state)))
        {
            return (float) data.destroySpeed;
        }

        return super.getMiningSpeedMultiplier(stack, state);
    }

    @Override
    public boolean isSuitableFor(BlockState state)
    {
        CustomItemData data = this.getData();

        if (data == null)
        {
            return super.isSuitableFor(state);
        }

        if (data.canDestroyAnyBlock)
        {
            return true;
        }

        String tool = CustomItemData.normalizeToolType(data.toolType);
        boolean hasEffective = data.effectiveBlocks != null && !data.effectiveBlocks.isEmpty();

        if ("none".equals(tool) && !hasEffective)
        {
            return super.isSuitableFor(state);
        }

        return this.isEffectiveOn(data, state) && toolMatchesTier(state, data.toolTier);
    }

    /** Blocks this tool mines fast (explicit effective blocks list, or the tool type's tags). */
    private boolean isEffectiveOn(CustomItemData data, BlockState state)
    {
        if (data.effectiveBlocks != null && !data.effectiveBlocks.isEmpty())
        {
            Identifier blockId = Registries.BLOCK.getId(state.getBlock());

            for (String raw : data.effectiveBlocks)
            {
                if (raw == null || raw.isEmpty())
                {
                    continue;
                }

                String entry = raw.trim();

                if (entry.startsWith("#"))
                {
                    Identifier tagId = Identifier.tryParse(entry.substring(1));

                    if (tagId != null && state.isIn(net.minecraft.registry.tag.TagKey.of(
                        net.minecraft.registry.RegistryKeys.BLOCK, tagId)))
                    {
                        return true;
                    }
                }
                else if (entry.equals(blockId.toString()))
                {
                    return true;
                }
            }

            return false;
        }

        return switch (CustomItemData.normalizeToolType(data.toolType))
        {
            case "pickaxe" -> state.isIn(BlockTags.PICKAXE_MINEABLE);
            case "axe" -> state.isIn(BlockTags.AXE_MINEABLE);
            case "shovel" -> state.isIn(BlockTags.SHOVEL_MINEABLE);
            case "hoe" -> state.isIn(BlockTags.HOE_MINEABLE);
            case "shears" -> state.isIn(BlockTags.LEAVES) || state.isIn(BlockTags.WOOL)
                || state.isIn(BlockTags.WOOL_CARPETS) || state.isOf(Blocks.COBWEB)
                || state.isOf(Blocks.VINE) || state.isOf(Blocks.GLOW_LICHEN);
            default -> false;
        };
    }

    /** Additional drop condition from the tool properties; blocks drop only when it passes. */
    public static boolean canToolDrop(ItemStack stack, World world, BlockPos pos, Entity entity, BlockState state)
    {
        if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof ItemCustom custom))
        {
            return true;
        }

        CustomItemData data = custom.getData();

        if (data == null || data.dropCondition == null || data.dropCondition.blocks.isEmpty())
        {
            return true;
        }

        if (world == null || world.isClient || state == null)
        {
            return true;
        }

        DataContext context = CustomItemEvents.context(data, stack, world, entity, null, pos, Hand.MAIN_HAND, null, state);
        context.set("block", Registries.BLOCK.getId(state.getBlock()).toString());

        return data.dropCondition.execute(context);
    }

    private static boolean toolMatchesTier(BlockState state, String tier)
    {
        int level = switch (CustomItemData.normalizeToolTier(tier))
        {
            case "STONE" -> 1;
            case "IRON" -> 2;
            case "DIAMOND" -> 3;
            case "NETHERITE" -> 4;
            default -> 0;
        };

        if (state.isIn(BlockTags.NEEDS_DIAMOND_TOOL))
        {
            return level >= 3;
        }

        if (state.isIn(BlockTags.NEEDS_IRON_TOOL))
        {
            return level >= 2;
        }

        if (state.isIn(BlockTags.NEEDS_STONE_TOOL))
        {
            return level >= 1;
        }

        return true;
    }

    private static java.util.UUID armorModifierId(EquipmentSlot slot, String attribute)
    {
        return java.util.UUID.nameUUIDFromBytes(("mappet:armor:" + slot.getName() + ":" + attribute)
            .getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    @Override
    public Multimap<EntityAttribute, EntityAttributeModifier> getAttributeModifiers(EquipmentSlot slot)
    {
        Multimap<EntityAttribute, EntityAttributeModifier> base = super.getAttributeModifiers(slot);
        CustomItemData data = this.getData();

        if (data == null)
        {
            return base;
        }

        ImmutableMultimap.Builder<EntityAttribute, EntityAttributeModifier> builder = ImmutableMultimap.builder();
        boolean changed = false;

        if (slot == EquipmentSlot.MAINHAND && data.attackDamage != 0D)
        {
            builder.putAll(base);
            builder.put(EntityAttributes.GENERIC_ATTACK_DAMAGE,
                new EntityAttributeModifier(ATTACK_DAMAGE_MODIFIER_ID, "Weapon modifier", data.attackDamage,
                    EntityAttributeModifier.Operation.ADDITION));
            changed = true;
        }

        if (slot == EquipmentSlot.MAINHAND && !"none".equals(CustomItemData.normalizeToolType(data.toolType))
            && data.attackSpeed > 0D)
        {
            if (!changed)
            {
                builder.putAll(base);
            }

            builder.put(EntityAttributes.GENERIC_ATTACK_SPEED,
                new EntityAttributeModifier(ATTACK_SPEED_MODIFIER_ID, "Tool attack speed modifier",
                    data.attackSpeed - 4.0D, EntityAttributeModifier.Operation.ADDITION));
            changed = true;
        }

        EquipmentSlot armorSlot = armorSlotOf(data);

        if (armorSlot != null && slot == armorSlot)
        {
            if (!changed)
            {
                builder.putAll(base);
            }

            if (data.armorPoints > 0)
            {
                builder.put(EntityAttributes.GENERIC_ARMOR,
                    new EntityAttributeModifier(armorModifierId(slot, "armor"), "Armor modifier",
                        data.armorPoints, EntityAttributeModifier.Operation.ADDITION));
            }

            if (data.armorToughness > 0D)
            {
                builder.put(EntityAttributes.GENERIC_ARMOR_TOUGHNESS,
                    new EntityAttributeModifier(armorModifierId(slot, "toughness"), "Armor toughness",
                        data.armorToughness, EntityAttributeModifier.Operation.ADDITION));
            }

            if (data.armorKnockback > 0D)
            {
                builder.put(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE,
                    new EntityAttributeModifier(armorModifierId(slot, "knockback"), "Armor knockback resistance",
                        data.armorKnockback, EntityAttributeModifier.Operation.ADDITION));
            }

            changed = true;
        }

        return changed ? builder.build() : base;
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected)
    {
        if (!world.isClient)
        {
            CustomItemData data = this.getData();

            if (data != null)
            {
                boolean fire = selected ? !data.triggerHeldTick.isEmpty() : !data.triggerInventoryTick.isEmpty();

                if (fire)
                {
                    DataContext context = CustomItemEvents.context(data, stack, world, entity, null,
                        entity.getBlockPos(), null, null, null);
                    context.set("slot", slot);
                    context.set("selected", selected ? 1D : 0D);
                    CustomItemEvents.fire(selected ? data.triggerHeldTick : data.triggerInventoryTick, context);
                }

                EquipmentSlot armorSlot = armorSlotOf(data);

                if (armorSlot != null && entity instanceof LivingEntity living
                    && living.getEquippedStack(armorSlot) == stack)
                {
                    mchorse.mappet.api.triggers.Trigger armorTick = switch (armorSlot)
                    {
                        case HEAD -> data.triggerHelmetTick;
                        case CHEST -> data.triggerChestplateTick;
                        case LEGS -> data.triggerLeggingsTick;
                        case FEET -> data.triggerBootsTick;
                        default -> null;
                    };

                    if (armorTick != null && !armorTick.isEmpty())
                    {
                        DataContext context = CustomItemEvents.context(data, stack, world, entity, null,
                            entity.getBlockPos(), null, null, null);
                        context.set("slot", armorSlot.getName());
                        context.set("selected", 0D);
                        CustomItemEvents.fire(armorTick, context);
                    }
                }
            }
        }

        super.inventoryTick(stack, world, entity, slot, selected);
    }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context)
    {
        CustomItemData data = this.getData();

        if (data == null)
        {
            super.appendTooltip(stack, world, tooltip, context);
            return;
        }

        if (data.isMusicDisc && data.discDescription != null && !data.discDescription.isEmpty())
        {
            tooltip.add(MappetText.literal(data.discDescription).formatted(Formatting.GRAY));
        }

        for (String line : data.extraInfo)
        {
            if (line != null)
            {
                tooltip.add(MappetText.literal(line).formatted(Formatting.GRAY));
            }
        }
    }

    /* Music disc dynamic properties */

    @Override
    public int getComparatorOutput()
    {
        CustomItemData data = this.getData();

        return data == null ? 0 : Math.max(0, Math.min(15, data.discComparator));
    }

    @Override
    public SoundEvent getSound()
    {
        CustomItemData data = this.getData();

        if (data != null && data.discSound != null && !data.discSound.isEmpty())
        {
            Identifier id = Identifier.tryParse(data.discSound);

            if (id != null)
            {
                return SoundEvent.of(id);
            }
        }

        return SoundEvents.MUSIC_DISC_13;
    }

    @Override
    public int getSongLengthInTicks()
    {
        CustomItemData data = this.getData();

        return data == null ? 0 : Math.max(0, data.discLength);
    }

    @Override
    public MutableText getDescription()
    {
        CustomItemData data = this.getData();

        if (data != null && data.discDescription != null && !data.discDescription.isEmpty())
        {
            return Text.literal(data.discDescription);
        }

        return Text.literal("");
    }

    /* Ranged item helpers */

    private boolean canShoot(CustomItemData data, ItemStack stack, World world, PlayerEntity player)
    {
        if (!data.ammoCondition.blocks.isEmpty())
        {
            DataContext context = CustomItemEvents.context(data, stack, world, player, null,
                player.getBlockPos(), player.getActiveHand(), null, null);

            if (!data.ammoCondition.execute(context))
            {
                return false;
            }
        }

        if (!data.rangedNoAmmo && !player.isCreative() && this.findAmmo(player) < 0)
        {
            return false;
        }

        return true;
    }

    private int findAmmo(PlayerEntity player)
    {
        PlayerInventory inventory = player.getInventory();

        for (int i = 0; i < inventory.size(); i++)
        {
            ItemStack stack = inventory.getStack(i);

            if (this.isAmmo(stack))
            {
                return i;
            }
        }

        for (ItemStack stack : player.getHandItems())
        {
            if (this.isAmmo(stack))
            {
                return -2;
            }
        }

        return -1;
    }

    private boolean isAmmo(ItemStack stack)
    {
        if (stack == null || stack.isEmpty())
        {
            return false;
        }

        return stack.isOf(net.minecraft.item.Items.ARROW)
            || stack.isOf(net.minecraft.item.Items.SPECTRAL_ARROW)
            || stack.getItem() instanceof TippedArrowItem;
    }

    private boolean consumeAmmo(PlayerEntity player, CustomItemData data)
    {
        if (data.rangedNoAmmo || player.isCreative())
        {
            return true;
        }

        int slot = this.findAmmo(player);

        if (slot == -1)
        {
            return false;
        }

        if (slot >= 0)
        {
            ItemStack ammo = player.getInventory().getStack(slot);

            ammo.decrement(1);
            return true;
        }

        for (ItemStack hand : player.getHandItems())
        {
            if (this.isAmmo(hand))
            {
                hand.decrement(1);
                return true;
            }
        }

        return false;
    }

    private void shoot(CustomItemData data, ItemStack stack, World world, PlayerEntity player, double power)
    {
        if (!(world instanceof ServerWorld serverWorld))
        {
            return;
        }

        Identifier id = Identifier.tryParse(data.projectile == null ? "minecraft:arrow" : data.projectile);
        EntityType<?> type = id == null ? null : Registries.ENTITY_TYPE.getOrEmpty(id).orElse(null);

        if (type == null)
        {
            return;
        }

        if (!this.consumeAmmo(player, data))
        {
            return;
        }

        Entity entity = type.create(world);

        if (entity == null)
        {
            return;
        }

        Vec3d direction = player.getRotationVec(1.0F);
        double speed = 1.5D + 1.5D * Math.max(0.1D, Math.min(1.0D, power));

        entity.refreshPositionAndAngles(player.getX(), player.getEyeY() - 0.15D, player.getZ(),
            player.getYaw(), player.getPitch());
        entity.setVelocity(direction.x * speed, direction.y * speed, direction.z * speed);

        if (entity instanceof ProjectileEntity projectile)
        {
            projectile.setOwner(player);
        }

        serverWorld.spawnEntity(entity);

        world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_ARROW_SHOOT,
            SoundCategory.PLAYERS, 1.0F, 1.0F / (world.random.nextFloat() * 0.4F + 1.2F) + (float) power * 0.5F);

        DataContext context = CustomItemEvents.context(data, stack, world, player, null,
            player.getBlockPos(), player.getActiveHand(), null, null);
        context.projectile = entity;
        context.set("projectile", Registries.ENTITY_TYPE.getId(entity.getType()).toString());
        CustomItemEvents.fire(data.triggerProjectileShot, context);
    }

    private void openInventory(PlayerEntity player, ItemStack stack, CustomItemData data)
    {
        int slots = Math.max(9, Math.min(54, data.inventorySize));
        int rows = Math.max(1, Math.min(6, (slots + 8) / 9));
        int size = rows * 9;
        ItemStackInventory inventory = new ItemStackInventory(stack, size, data.inventoryStackSize);
        String title = data.name == null || data.name.isEmpty() ? "Inventory" : data.name;

        player.openHandledScreen(new NamedScreenHandlerFactory()
        {
            @Override
            public Text getDisplayName()
            {
                return MappetText.literal(title);
            }

            @Override
            public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity p)
            {
                ScreenHandlerType<?> type = switch (rows)
                {
                    case 1 -> ScreenHandlerType.GENERIC_9X1;
                    case 2 -> ScreenHandlerType.GENERIC_9X2;
                    case 3 -> ScreenHandlerType.GENERIC_9X3;
                    case 4 -> ScreenHandlerType.GENERIC_9X4;
                    case 5 -> ScreenHandlerType.GENERIC_9X5;
                    default -> ScreenHandlerType.GENERIC_9X6;
                };

                return new GenericContainerScreenHandler(type, syncId, playerInventory, inventory, rows);
            }
        });
    }
}
