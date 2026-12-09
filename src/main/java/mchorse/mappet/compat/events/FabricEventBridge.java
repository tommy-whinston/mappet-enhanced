package mchorse.mappet.compat.events;

import mchorse.mappet.CommonProxy;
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
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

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
                restoreCanceledBlock(world, pos, state, blockEntity);
                return false;
            }

            return true;
        });
        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            PlayerInteractEvent.LeftClickBlock event = new PlayerInteractEvent.LeftClickBlock(player, hand, pos);
            CommonProxy.eventHandler.onPlayerLeftClick(event);
            CommonProxy.scriptedItemEventHandler.onPlayerWithScriptedItemLeftClick(event);
            return event.isCanceled() ? ActionResult.FAIL : ActionResult.PASS;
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

    /**
     * Restores a block and its block entity on clients after a canceled break.
     * The client may have already predicted the break and removed the sign or
     * its text, so the server has to resend both the state and the NBT.
     */
    private static void restoreCanceledBlock(World world, BlockPos pos, BlockState state, BlockEntity blockEntity)
    {
        if (!(world instanceof ServerWorld serverWorld))
        {
            return;
        }

        BlockUpdateS2CPacket blockPacket = new BlockUpdateS2CPacket(pos, state);
        BlockEntityUpdateS2CPacket entityPacket = blockEntity == null ? null : BlockEntityUpdateS2CPacket.create(blockEntity);

        for (ServerPlayerEntity player : PlayerLookup.tracking(serverWorld, pos))
        {
            player.networkHandler.sendPacket(blockPacket);

            if (entityPacket != null)
            {
                player.networkHandler.sendPacket(entityPacket);
            }
        }
    }
}
