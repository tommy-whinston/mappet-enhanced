package mchorse.mappet.events;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.api.scripts.code.entities.ScriptEntityItem;
import mchorse.mappet.api.scripts.code.items.ScriptItemStack;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.common.ScriptedItemProps;
import mchorse.mappet.utils.NBTUtils;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.RaycastContext;
import mchorse.mappet.compat.events.legacy.LegacyEvents.*;
import mchorse.mappet.compat.events.SubscribeEvent;

import java.util.List;

public class ScriptedItemEventHandler
{
    @SubscribeEvent
    public void onScriptedItemRightClick(PlayerInteractEvent.RightClickItem event)
    {
        PlayerEntity playerIn = event.getPlayerEntity();
        World worldIn = event.getWorld();
        Hand handIn = event.getHand();

        if (!worldIn.isClient)
        {
            ItemStack item = playerIn.getStackInHand(handIn);
            ScriptedItemProps props = NBTUtils.getScriptedItemProps(item);

            if (props == null)
            {
                return;
            }

            double reachDistance = playerIn.getAbilities().creativeMode ? 5D : 4.5D;

            HitResult rayTraceResult = rayTraceEntityAndBlocks(worldIn, playerIn, reachDistance);
            List<Entity> entityList = getEntitiesInPlayerReach(worldIn, playerIn, reachDistance);

            triggerInteractWithAir(event, props.interactWithAir, rayTraceResult, entityList, playerIn);
        }
    }

    public HitResult rayTraceEntityAndBlocks(World worldIn, PlayerEntity playerIn, double reachDistance)
    {
        Vec3d eyePosition = playerIn.getEyePos();
        Vec3d lookVec = playerIn.getRotationVec(1F);
        Vec3d reachVec = eyePosition.add(lookVec.multiply(reachDistance));
        HitResult blockResult = worldIn.raycast(new RaycastContext(eyePosition, reachVec,
            RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, playerIn));
        EntityHitResult entityResult = ProjectileUtil.getEntityCollision(worldIn, playerIn, eyePosition, reachVec,
            playerIn.getBoundingBox().stretch(lookVec.multiply(reachDistance)).expand(1D),
            entity -> !entity.isSpectator() && entity.canHit(), (float) (reachDistance * reachDistance));

        if (entityResult == null)
        {
            return blockResult;
        }

        return blockResult.getType() == HitResult.Type.MISS || eyePosition.squaredDistanceTo(entityResult.getPos()) < eyePosition.squaredDistanceTo(blockResult.getPos())
            ? entityResult : blockResult;
    }

    @SubscribeEvent
    public void onPlayerWithScriptedItemInteractWithEntity(PlayerInteractEvent.EntityInteract event)
    {
        if (!event.getWorld().isClient)
        {
            ItemStack item = event.getPlayerEntity().getStackInHand(event.getHand());
            ScriptedItemProps props = NBTUtils.getScriptedItemProps(item);

            if (props != null && props.interactWithEntity != null && !props.interactWithEntity.blocks.isEmpty())
            {
                DataContext context = new DataContext(event.getPlayerEntity(), event.getTarget());
                context.set("hand", event.getHand() == Hand.MAIN_HAND ? "main" : "off");
                CommonProxy.eventHandler.trigger(event, props.interactWithEntity, context);
            }
        }
    }

    @SubscribeEvent
    public void onEntityAttackedWithScriptedItem(LivingAttackEvent event)
    {
        if (!event.getEntity().getWorld().isClient && event.getSource().getAttacker() instanceof PlayerEntity)
        {
            PlayerEntity player = (PlayerEntity) event.getSource().getAttacker();
            ItemStack item = player.getStackInHand(Hand.MAIN_HAND);
            ScriptedItemProps props = NBTUtils.getScriptedItemProps(item);

            if (props != null && props.attackEntity != null && !props.attackEntity.blocks.isEmpty())
            {
                DamageSource source = event.getSource();
                DataContext context = new DataContext(event.getMobEntity(), source.getAttacker())
                        .set("damage", event.getAmount());
                CommonProxy.eventHandler.trigger(event, props.attackEntity, context);
            }
        }
    }

    @SubscribeEvent
    public void onPlayerWithScriptedItemRightClickBlock(PlayerInteractEvent.RightClickBlock event)
    {
        if (!event.getWorld().isClient)
        {
            ItemStack item = event.getPlayerEntity().getStackInHand(event.getHand());
            ScriptedItemProps props = NBTUtils.getScriptedItemProps(item);

            if (props != null && props.interactWithBlock != null && !props.interactWithBlock.blocks.isEmpty())
            {
                BlockState state = event.getWorld().getBlockState(event.getPos());
                DataContext context = new DataContext(event.getPlayerEntity())
                        .set("block", net.minecraft.registry.Registries.BLOCK.getId(state.getBlock()).toString())
                        .set("meta", state.getBlock().getStateManager().getStates().indexOf(state))
                        .set("x", event.getPos().getX())
                        .set("y", event.getPos().getY())
                        .set("z", event.getPos().getZ())
                        .set("hand", event.getHand() == Hand.MAIN_HAND ? "main" : "off");
                CommonProxy.eventHandler.trigger(event, props.interactWithBlock, context);
            }
        }
    }

    @SubscribeEvent
    public void onPlayerHoldingScriptedItemTick(TickEvent.PlayerTickEvent event)
    {
        if (!event.player.getWorld().isClient)
        {
            for (Hand hand : Hand.values())
            { // Check for both main and off hands
                ItemStack item = event.player.getStackInHand(hand);

                if (!NBTUtils.hasScriptedItemProps(item))
                {
                    continue;
                }

                ScriptedItemProps props = NBTUtils.getScriptedItemProps(item);

                if (props != null && props.onHolderTick != null && !props.onHolderTick.blocks.isEmpty())
                {
                    DataContext context = new DataContext(event.player);
                    context.set("hand", hand == Hand.MAIN_HAND ? "main" : "off"); // Add the hand used to the context
                    CommonProxy.eventHandler.trigger(event, props.onHolderTick, context);
                }
            }
        }
    }

    @SubscribeEvent
    public void onPlayerWithScriptedItemLeftClick(PlayerInteractEvent.LeftClickBlock event)
    {
        if (!event.getWorld().isClient)
        {
            ItemStack item = event.getPlayerEntity().getStackInHand(event.getHand());
            ScriptedItemProps props = NBTUtils.getScriptedItemProps(item);

            if (props != null && props.hitBlock != null && !props.hitBlock.blocks.isEmpty())
            {
                DataContext context = new DataContext(event.getPlayerEntity())
                        .set("x", event.getPos().getX())
                        .set("y", event.getPos().getY())
                        .set("z", event.getPos().getZ())
                        .set("hand", event.getHand() == Hand.MAIN_HAND ? "main" : "off");
                CommonProxy.eventHandler.trigger(event, props.hitBlock, context);
            }
        }
    }

    @SubscribeEvent
    public void onPlayerWithScriptedItemPlaceBlock(BlockEvent.PlaceEvent event)
    {
        if (!event.getWorld().isClient)
        {
            PlayerEntity player = event.getPlayer();
            Hand handIn = Hand.MAIN_HAND;
            ItemStack item = player.getStackInHand(handIn);

            // Check if the item is not in the main hand, if so, switch to off hand
            if (item.isEmpty())
            {
                handIn = Hand.OFF_HAND;
                item = player.getStackInHand(handIn);
            }

            ScriptedItemProps props = NBTUtils.getScriptedItemProps(item);

            if (props != null && props.placeBlock != null && !props.placeBlock.blocks.isEmpty())
            {
                BlockState state = event.getPlacedBlock();
                DataContext context = new DataContext(player)
                        .set("block", net.minecraft.registry.Registries.BLOCK.getId(state.getBlock()).toString())
                        .set("meta", state.getBlock().getStateManager().getStates().indexOf(state))
                        .set("x", event.getPos().getX())
                        .set("y", event.getPos().getY())
                        .set("z", event.getPos().getZ())
                        .set("hand", handIn == Hand.MAIN_HAND ? "main" : "off");
                CommonProxy.eventHandler.trigger(event, props.placeBlock, context);
            }
        }
    }

    @SubscribeEvent
    public void onPlayerPickUpScriptedItem(ItemEntityPickupEvent event)
    {
        if (!event.getItem().getWorld().isClient)
        {
            PlayerEntity player = event.getPlayerEntity();
            ItemStack item = event.getItem().getStack();
            ScriptedItemProps props = NBTUtils.getScriptedItemProps(item);

            if (props != null && props.pickup != null && !props.pickup.blocks.isEmpty())
            {
                DataContext context = new DataContext(player);
                context.getValues().put("item", ScriptItemStack.create(event.getItem().getStack()));
                context.getValues().put("entityItem", ScriptEntityItem.create(event.getItem()));
                CommonProxy.eventHandler.trigger(event, props.pickup, context);
            }
        }
    }

    @SubscribeEvent
    public void onPlayerTossScriptedItem(ItemTossEvent event)
    {
        if (!event.getItemEntity().getWorld().isClient)
        {
            PlayerEntity player = event.getPlayer();
            ItemStack item = event.getItemEntity().getStack();
            ScriptedItemProps props = NBTUtils.getScriptedItemProps(item);

            if (props != null && props.toss != null && !props.toss.blocks.isEmpty())
            {
                DataContext context = new DataContext(player);
                context.getValues().put("item", ScriptItemStack.create(event.getItemEntity().getStack()));
                context.getValues().put("entityItem", ScriptEntityItem.create(event.getItemEntity()));
                CommonProxy.eventHandler.trigger(event, props.toss, context);
            }
        }
    }

    @SubscribeEvent
    public void onPlayerWithScriptedItemBreakBlock(BlockEvent.BreakEvent event)
    {
        if (!event.getWorld().isClient)
        {
            PlayerEntity player = event.getPlayer();
            ItemStack item = player.getStackInHand(Hand.MAIN_HAND);
            ScriptedItemProps props = NBTUtils.getScriptedItemProps(item);

            if (props != null && props.breakBlock != null && !props.breakBlock.blocks.isEmpty())
            {
                BlockState state = event.getState();
                DataContext context = new DataContext(player)
                        .set("block", net.minecraft.registry.Registries.BLOCK.getId(state.getBlock()).toString())
                        .set("meta", state.getBlock().getStateManager().getStates().indexOf(state))
                        .set("x", event.getPos().getX())
                        .set("y", event.getPos().getY())
                        .set("z", event.getPos().getZ());
                CommonProxy.eventHandler.trigger(event, props.breakBlock, context);
            }
        }
    }


    private void triggerInteractWithAir(PlayerInteractEvent.RightClickItem event, Trigger interactWithAirTrigger, HitResult rayTraceResult, List<Entity> entityList, PlayerEntity playerIn)
    {
        if (interactWithAirTrigger != null && !interactWithAirTrigger.blocks.isEmpty() &&
                (rayTraceResult == null || rayTraceResult.getType() != HitResult.Type.BLOCK) && entityList.isEmpty())
        {
            DataContext context = new DataContext(playerIn)
                    .set("x", event.getPos().getX())
                    .set("y", event.getPos().getY())
                    .set("z", event.getPos().getZ())
                    .set("hand", event.getHand() == Hand.MAIN_HAND ? "main" : "off");
            CommonProxy.eventHandler.trigger(event, interactWithAirTrigger, context);
        }
    }

    private List<Entity> getEntitiesInPlayerReach(World worldIn, PlayerEntity playerIn, double reachDistance)
    {
        Vec3d eyePos = playerIn.getEyePos();
        Vec3d lookVec = playerIn.getRotationVec(1F);
        Vec3d reachVec = eyePos.add(new Vec3d(lookVec.x * reachDistance, lookVec.y * reachDistance, lookVec.z * reachDistance));

        Box playerReach = new Box(eyePos.x, eyePos.y, eyePos.z, reachVec.x, reachVec.y, reachVec.z);

        List<Entity> list = worldIn.getOtherEntities(playerIn, playerReach.expand(1D));

        list.removeIf(entity -> !entity.canHit() || !EntityPredicates.EXCEPT_SPECTATOR.test(entity));
        list.removeIf(entity -> Box.raycast(java.util.List.of(entity.getBoundingBox()), eyePos, reachVec, BlockPos.ORIGIN) == null);

        return list;
    }

    @SubscribeEvent
    public void onFirstItemPickup(ItemEntityPickupEvent event)
    {
        if (!event.getItem().getWorld().isClient)
        {
            PlayerEntity player = event.getPlayerEntity();
            ItemStack itemStack = event.getItem().getStack();

            ScriptedItemProps props = NBTUtils.getScriptedItemProps(itemStack);

            // Check if the item has been picked up before
            if (props != null && props.pickedUp)
            {
                // The item has been picked up before, so we do nothing
                return;
            }

            // Check that there's a Trigger for first pickup and it has actions
            if (props != null && props.firstPickup != null && !props.firstPickup.blocks.isEmpty())
            {
                // This is the first time the item has been picked up
                // Set the pickedUp property to true
                props.pickedUp = true;
                // Save the updated props back to the item
                NBTUtils.setScriptedItemProps(itemStack, props);

                DataContext context = new DataContext(player);
                context.getValues().put("item", ScriptItemStack.create(itemStack));
                context.getValues().put("entityItem", ScriptEntityItem.create(event.getItem()));
                CommonProxy.eventHandler.trigger(event, props.firstPickup, context);
            }
        }
    }

    /**
     * on started using & on stopped using
     */
    @SubscribeEvent
    public void onLivingEquipmentChange(LivingEquipmentChangeEvent event)
    {
        // Skip if on client side
        if (event.getMobEntity().getWorld().isClient)
        {
            return;
        }

        ItemStack previousItem = event.getFrom();
        ItemStack newItem = event.getTo();
        int slotIndex = event.getSlot().getEntitySlotId(); // Always get slot index from the event

        // Check if entity started holding an item
        if (previousItem.isEmpty() && !newItem.isEmpty())
        {
            ScriptedItemProps props = NBTUtils.getScriptedItemProps(newItem);
            if (props != null && props.startedHolding != null && !props.startedHolding.blocks.isEmpty())
            {
                DataContext context = new DataContext(event.getMobEntity());
                context.getValues().put("item", ScriptItemStack.create(newItem));
                CommonProxy.eventHandler.trigger(event, props.startedHolding, context);
            }
        }
        // Check if entity stopped holding an item
        else if (!previousItem.isEmpty() && newItem.isEmpty())
        {
            ScriptedItemProps props = NBTUtils.getScriptedItemProps(previousItem);
            if (props != null && props.stoppedHolding != null && !props.stoppedHolding.blocks.isEmpty())
            {
                DataContext context = new DataContext(event.getMobEntity());
                context.getValues().put("item", ScriptItemStack.create(previousItem));
                CommonProxy.eventHandler.trigger(event, props.stoppedHolding, context);
            }
        }
    }

    @SubscribeEvent
    public void onScriptedItemUseStart(LivingEntityUseItemEvent.Start event) {
        if (!event.getMobEntity().getWorld().isClient && event.getMobEntity() instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity) event.getMobEntity();
            ItemStack item = event.getItem();
            ScriptedItemProps props = NBTUtils.getScriptedItemProps(item);

            if (props != null && props.useStart != null && !props.useStart.blocks.isEmpty()) {
                DataContext context = new DataContext(player);
                context.getValues().put("item", ScriptItemStack.create(item));
                context.getValues().put("duration", event.getDuration());
                CommonProxy.eventHandler.trigger(event, props.useStart, context);
            }
        }
    }

    @SubscribeEvent
    public void onScriptedItemUseStop(LivingEntityUseItemEvent.Stop event) {
        if (!event.getMobEntity().getWorld().isClient && event.getMobEntity() instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity) event.getMobEntity();
            ItemStack item = event.getItem();
            ScriptedItemProps props = NBTUtils.getScriptedItemProps(item);

            if (props != null && props.useStop != null && !props.useStop.blocks.isEmpty()) {
                DataContext context = new DataContext(player);
                context.getValues().put("item", ScriptItemStack.create(item));
                context.getValues().put("duration", event.getDuration());
                CommonProxy.eventHandler.trigger(event, props.useStop, context);
            }
        }
    }

    @SubscribeEvent
    public void onScriptedItemUseTick(LivingEntityUseItemEvent.Tick event) {
        if (!event.getMobEntity().getWorld().isClient && event.getMobEntity() instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity) event.getMobEntity();
            ItemStack item = event.getItem();
            ScriptedItemProps props = NBTUtils.getScriptedItemProps(item);

            if (props != null && props.onUseTick != null && !props.onUseTick.blocks.isEmpty()) {
                DataContext context = new DataContext(player);
                context.getValues().put("item", ScriptItemStack.create(item));
                context.getValues().put("duration", event.getDuration());
                CommonProxy.eventHandler.trigger(event, props.onUseTick, context);
            }
        }
    }

    @SubscribeEvent
    public void onScriptedItemUseFinish(LivingEntityUseItemEvent.Finish event)
    {
        if (!event.getMobEntity().getWorld().isClient)
        {
            if(event.getMobEntity() instanceof PlayerEntity)
            {
                PlayerEntity player = (PlayerEntity) event.getMobEntity();
                ItemStack item = event.getItem();
                ScriptedItemProps props = NBTUtils.getScriptedItemProps(item);

                if (props != null && props.finishedUsing != null && !props.finishedUsing.blocks.isEmpty())
                {
                    DataContext context = new DataContext(player);
                    context.getValues().put("item", ScriptItemStack.create(item));
                    context.getValues().put("duration", event.getDuration());
                    CommonProxy.eventHandler.trigger(event, props.finishedUsing, context);
                }
            }
        }
    }
}
