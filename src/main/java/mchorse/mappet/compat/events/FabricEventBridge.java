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
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Wires Fabric's public callbacks into Mappet's complete legacy trigger pipeline. */
public final class FabricEventBridge
{
    private static boolean registered;
    private static final List<RestoreTask> RESTORES = new ArrayList<>();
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
            tickRestores();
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
                restoreCanceledBlock(world, pos, state, blockEntity, player);
                scheduleRestore(world, pos, state, blockEntity, player);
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
    private static void restoreCanceledBlock(World world, BlockPos pos, BlockState state, BlockEntity blockEntity, PlayerEntity player)
    {
        if (!(world instanceof ServerWorld serverWorld))
        {
            return;
        }

        sendRestore(serverWorld, pos, state, blockEntity, player instanceof ServerPlayerEntity serverPlayer ? serverPlayer : null);
    }

    private static void scheduleRestore(World world, BlockPos pos, BlockState state, BlockEntity blockEntity, PlayerEntity player)
    {
        if (world instanceof ServerWorld serverWorld && player instanceof ServerPlayerEntity serverPlayer)
        {
            RESTORES.add(new RestoreTask(serverWorld, pos, state, blockEntity, serverPlayer, 2));
        }
    }

    private static void tickRestores()
    {
        if (RESTORES.isEmpty())
        {
            return;
        }

        Iterator<RestoreTask> iterator = RESTORES.iterator();

        while (iterator.hasNext())
        {
            RestoreTask task = iterator.next();

            if (--task.delay <= 0)
            {
                iterator.remove();
                task.restore();
            }
        }
    }

    private static void sendRestore(ServerWorld world, BlockPos pos, BlockState state, BlockEntity blockEntity, ServerPlayerEntity direct)
    {
        BlockUpdateS2CPacket blockPacket = new BlockUpdateS2CPacket(pos, state);
        BlockEntityUpdateS2CPacket entityPacket = blockEntity == null || blockEntity.isRemoved() ? null : BlockEntityUpdateS2CPacket.create(blockEntity);

        if (direct != null && !direct.isRemoved())
        {
            direct.networkHandler.sendPacket(blockPacket);

            if (entityPacket != null)
            {
                direct.networkHandler.sendPacket(entityPacket);
            }
        }

        for (ServerPlayerEntity player : PlayerLookup.tracking(world, pos))
        {
            if (player == direct)
            {
                continue;
            }

            player.networkHandler.sendPacket(blockPacket);

            if (entityPacket != null)
            {
                player.networkHandler.sendPacket(entityPacket);
            }
        }
    }

    private static final class RestoreTask
    {
        private final ServerWorld world;
        private final BlockPos pos;
        private final BlockState state;
        private final BlockEntity blockEntity;
        private final ServerPlayerEntity player;
        private int delay;

        private RestoreTask(ServerWorld world, BlockPos pos, BlockState state, BlockEntity blockEntity, ServerPlayerEntity player, int delay)
        {
            this.world = world;
            this.pos = pos;
            this.state = state;
            this.blockEntity = blockEntity;
            this.player = player;
            this.delay = delay;
        }

        private void restore()
        {
            if (this.player.isRemoved() || this.world.getBlockState(this.pos) != this.state)
            {
                return;
            }

            /* A full chunk update also carries block entity NBT and is the
             * most reliable way to undo the client's predicted break. */
            if (this.blockEntity != null && !this.blockEntity.isRemoved())
            {
                this.world.getChunkManager().markForUpdate(this.pos);
            }

            sendRestore(this.world, this.pos, this.state, this.blockEntity, this.player);
        }
    }
}
