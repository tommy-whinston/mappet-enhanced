package mchorse.mappet.client;

import mchorse.mappet.client.api.ClientTriggerResult;
import mchorse.mappet.client.scripts.ClientTriggerManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

import java.util.Locale;

/** Wires client-side Fabric callbacks into client triggers. */
@Environment(EnvType.CLIENT)
public final class ClientEventBridge
{
    private static boolean registered;

    private ClientEventBridge() {}

    public static void register()
    {
        if (registered)
        {
            return;
        }

        registered = true;

        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) ->
        {
            if (world.isClient)
            {
                ClientTriggerResult result = ClientTriggerManager.get().runResult("client_block_break_start", blockData(state, pos));

                return !result.isCanceled();
            }

            return true;
        });

        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) ->
        {
            if (world.isClient)
            {
                ClientTriggerManager.get().run("client_block_break", blockData(state, pos));
            }
        });

        UseBlockCallback.EVENT.register((player, world, hand, hit) ->
        {
            if (world.isClient)
            {
                BlockPos pos = hit.getBlockPos();
                BlockState state = world.getBlockState(pos);
                NbtCompound data = blockData(state, pos);

                data.putString("face", hit.getSide().getName());
                data.putString("hand", hand.name().toLowerCase(Locale.ROOT));

                ItemStack stack = player.getStackInHand(hand);

                if (stack.getItem() instanceof BlockItem blockItem)
                {
                    NbtCompound place = data.copy();
                    BlockPos target = pos.offset(hit.getSide());

                    place.putString("clicked", data.getString("block"));
                    place.putString("block", Registries.BLOCK.getId(blockItem.getBlock()).toString());
                    place.putInt("x", target.getX());
                    place.putInt("y", target.getY());
                    place.putInt("z", target.getZ());

                    ClientTriggerResult result = ClientTriggerManager.get().runResult("client_block_place", place);

                    if (result.isCanceled())
                    {
                        return ActionResult.FAIL;
                    }
                }

                ClientTriggerResult result = ClientTriggerManager.get().runResult("client_block_interact", data);

                if (result.isCanceled())
                {
                    return ActionResult.FAIL;
                }
            }

            return ActionResult.PASS;
        });

        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) ->
        {
            if (world.isClient)
            {
                BlockState state = world.getBlockState(pos);
                NbtCompound data = blockData(state, pos);

                data.putString("face", direction.getName());
                data.putString("hand", hand.name().toLowerCase(Locale.ROOT));

                ClientTriggerResult result = ClientTriggerManager.get().runResult("client_attack_block", data);

                if (result.isCanceled())
                {
                    return ActionResult.FAIL;
                }

                result = ClientTriggerManager.get().runResult("client_block_break_start", data.copy());

                if (result.isCanceled())
                {
                    return ActionResult.FAIL;
                }
            }

            return ActionResult.PASS;
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) ->
        {
            if (world.isClient)
            {
                ClientTriggerResult result = ClientTriggerManager.get().runResult("client_entity_attack", entityData(entity));

                if (result.isCanceled())
                {
                    return ActionResult.FAIL;
                }
            }

            return ActionResult.PASS;
        });

        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) ->
        {
            if (world.isClient)
            {
                ClientTriggerResult result = ClientTriggerManager.get().runResult("client_entity_interact", entityData(entity));

                if (result.isCanceled())
                {
                    return ActionResult.FAIL;
                }
            }

            return ActionResult.PASS;
        });
    }

    private static NbtCompound blockData(BlockState state, BlockPos pos)
    {
        NbtCompound data = new NbtCompound();

        data.putString("block", Registries.BLOCK.getId(state.getBlock()).toString());
        data.putInt("x", pos.getX());
        data.putInt("y", pos.getY());
        data.putInt("z", pos.getZ());

        return data;
    }

    private static NbtCompound entityData(Entity entity)
    {
        NbtCompound data = new NbtCompound();

        data.putString("entity", entity.getUuidAsString());
        data.putString("entity_name", entity.getName().getString());
        data.putString("entity_type", Registries.ENTITY_TYPE.getId(entity.getType()).toString());

        return data;
    }
}
