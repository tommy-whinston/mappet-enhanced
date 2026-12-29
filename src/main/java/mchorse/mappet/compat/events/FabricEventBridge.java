package mchorse.mappet.compat.events;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.blocks.BlockCustom;
import mchorse.mappet.blocks.FacadeBlockSupport;
import mchorse.mappet.compat.events.legacy.LegacyEvents.*;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.BlockState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;

/** Wires Fabric's public callbacks into Mappet's complete legacy trigger pipeline. */
public final class FabricEventBridge
{
    private static boolean registered;
    private FabricEventBridge() {}

    public static void register()
    {
        if (registered) return;
        registered = true;

        ServerTickEvents.START_SERVER_TICK.register(server ->
            CommonProxy.eventHandler.onServerTick(new TickEvent.ServerTickEvent(TickEvent.Phase.START)));
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            CommonProxy.eventHandler.onServerTick(new TickEvent.ServerTickEvent(TickEvent.Phase.END));
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList())
            {
                TickEvent.PlayerTickEvent event = new TickEvent.PlayerTickEvent(player, Side.SERVER, TickEvent.Phase.END);
                CommonProxy.eventHandler.onPlayerTick(event);
                CommonProxy.scriptedItemEventHandler.onPlayerHoldingScriptedItemTick(event);
            }
        });
        ServerTickEvents.END_WORLD_TICK.register(world -> CommonProxy.eventHandler.onWorldTick(new TickEvent.WorldTickEvent(world, TickEvent.Phase.END)));
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> CommonProxy.eventHandler.onEntityJoinWorld(new EntityJoinWorldEvent(entity, world)));
        ServerEntityEvents.ENTITY_UNLOAD.register((entity, world) -> CommonProxy.eventHandler.unregisterLockedEntity(entity));
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) ->
            CommonProxy.eventHandler.onMobKilled(new LivingDeathEvent(entity, source)));

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            PlayerEvent.PlayerLoggedInEvent event = new PlayerEvent.PlayerLoggedInEvent(handler.player);
            CommonProxy.eventHandler.onPlayerLogsIn(event);
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> CommonProxy.eventHandler.onPlayerLogsOut(new PlayerEvent.PlayerLoggedOutEvent(handler.player)));
        ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> CommonProxy.eventHandler.onPlayerClone(new PlayerEvent.Clone(newPlayer, oldPlayer)));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> CommonProxy.eventHandler.onPlayerSpawn(new PlayerEvent.PlayerRespawnEvent(newPlayer)));
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> CommonProxy.eventHandler.onPlayerChangeDimension(player, origin, destination));
        ServerEntityWorldChangeEvents.AFTER_ENTITY_CHANGE_WORLD.register((original, entity, origin, destination) -> CommonProxy.eventHandler.onEntityChangeDimension(original, entity, origin, destination));
        ServerLifecycleEvents.SERVER_STOPPING.register(CommonProxy.eventHandler::onServerStopping);
        ServerWorldEvents.LOAD.register((server, world) -> CommonProxy.eventHandler.onWorldLoad(world));
        ServerWorldEvents.UNLOAD.register((server, world) -> CommonProxy.eventHandler.onWorldUnload(world));

        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
            BlockEvent.BreakEvent event = new BlockEvent.BreakEvent(world, pos, state, player, blockEntity);
            CommonProxy.eventHandler.onPlayerBreakBlock(event);
            CommonProxy.scriptedItemEventHandler.onPlayerWithScriptedItemBreakBlock(event);

            if (event.isCanceled())
            {
                return false;
            }

            CustomBlockData data = customBlockData(state);

            if (data != null && !data.triggerBreak.isEmpty())
            {
                DataContext context = FacadeBlockSupport.fireEvent(data.triggerBreak, world, pos, player,
                    net.minecraft.util.Hand.MAIN_HAND, null, state);

                if (context != null && context.isCanceled())
                {
                    return false;
                }
            }

            return true;
        });
        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            PlayerInteractEvent.LeftClickBlock event = new PlayerInteractEvent.LeftClickBlock(player, hand, pos);
            CommonProxy.eventHandler.onPlayerLeftClick(event);
            CommonProxy.scriptedItemEventHandler.onPlayerWithScriptedItemLeftClick(event);

            if (event.isCanceled())
            {
                return ActionResult.FAIL;
            }

            if (!world.isClient && !player.isSpectator())
            {
                BlockState state = world.getBlockState(pos);
                CustomBlockData data = customBlockData(state);

                if (data != null && !data.triggerClick.isEmpty())
                {
                    DataContext context = FacadeBlockSupport.fireEvent(data.triggerClick, world, pos, player,
                        hand, direction, state);

                    if (context != null && context.isCanceled())
                    {
                        return ActionResult.FAIL;
                    }
                }
            }

            return ActionResult.PASS;
        });
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            PlayerInteractEvent.RightClickBlock event = new PlayerInteractEvent.RightClickBlock(player, hand, hit.getBlockPos());
            CommonProxy.eventHandler.onPlayerRightClickBlock(event);
            CommonProxy.scriptedItemEventHandler.onPlayerWithScriptedItemRightClickBlock(event);
            return event.isCanceled() ? ActionResult.FAIL : ActionResult.PASS;
        });
        UseItemCallback.EVENT.register((player, world, hand) -> {
            PlayerInteractEvent.RightClickItem event = new PlayerInteractEvent.RightClickItem(player, hand);
            CommonProxy.eventHandler.onPlayerRightClickItem(event);
            CommonProxy.scriptedItemEventHandler.onScriptedItemRightClick(event);
            return event.isCanceled() ? TypedActionResult.fail(player.getStackInHand(hand)) : TypedActionResult.pass(player.getStackInHand(hand));
        });
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            PlayerInteractEvent.EntityInteract event = new PlayerInteractEvent.EntityInteract(player, hand, entity);
            CommonProxy.eventHandler.onPlayerInteractWithEntity(event);
            CommonProxy.eventHandler.onPlayerLeashEntity(event);
            CommonProxy.scriptedItemEventHandler.onPlayerWithScriptedItemInteractWithEntity(event);
            return event.isCanceled() ? ActionResult.FAIL : ActionResult.PASS;
        });
    }

    private static CustomBlockData customBlockData(BlockState state)
    {
        if (state != null && state.getBlock() instanceof BlockCustom custom)
        {
            return custom.getDefinition();
        }

        return null;
    }
}
