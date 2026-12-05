package mchorse.mappet.items;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.npcs.Npc;
import mchorse.mappet.api.npcs.NpcState;
import mchorse.mappet.entities.EntityNpc;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.npc.PacketNpcList;
import mchorse.mappet.network.common.npc.PacketNpcState;
import mchorse.mclib.utils.OpHelper;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.text.Text;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.math.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class ItemNpcTool extends Item
{
    public ItemNpcTool()
    {
        super(new Item.Settings().maxCount(1));
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendTooltip(ItemStack stack, @Nullable World worldIn, List<Text> tooltip, TooltipContext flagIn)
    {
        tooltip.add(Text.translatable("item.mappet.npc_tool.tooltip"));
    }

    @Override
    public ActionResult useOnEntity(ItemStack stack, PlayerEntity player, LivingEntity target, Hand hand)
    {
        if (!player.getWorld().isClient && target instanceof EntityNpc)
        {
            if (Mappet.npcsToolOnlyOP.get() && !OpHelper.isPlayerOp((ServerPlayerEntity) player))
            {
                return super.useOnEntity(stack, player, target, hand);
            }

            if (Mappet.npcsToolOnlyCreative.get() && !player.isCreative())
            {
                return super.useOnEntity(stack, player, target, hand);
            }

            EntityNpc npc = (EntityNpc) target;

            if (player.isSneaking())
            {
                npc.discard();
            }
            else
            {
                Dispatcher.sendTo(new PacketNpcState(target.getId(), npc.getState().serializeNBT()), (ServerPlayerEntity) player);
            }

            return ActionResult.SUCCESS;
        }

        return super.useOnEntity(stack, player, target, hand);
    }

    @Override
    public TypedActionResult<ItemStack> use(World worldIn, PlayerEntity playerIn, Hand handIn)
    {
        if (!worldIn.isClient)
        {
            if (Mappet.npcsToolOnlyOP.get() && !OpHelper.isPlayerOp((ServerPlayerEntity) playerIn))
            {
                return super.use(worldIn, playerIn, handIn);
            }

            if (Mappet.npcsToolOnlyCreative.get() && !playerIn.isCreative())
            {
                return super.use(worldIn, playerIn, handIn);
            }

            if (this.openNpcTool(playerIn, playerIn.getStackInHand(handIn)))
            {
                return TypedActionResult.success(playerIn.getStackInHand(handIn));
            }
        }

        return super.use(worldIn, playerIn, handIn);
    }

    private boolean openNpcTool(PlayerEntity player, ItemStack stack)
    {
        Collection<String> npcs = Mappet.npcs.getKeys();

        if (!npcs.isEmpty() && player instanceof ServerPlayerEntity)
        {
            List<String> states = new ArrayList<String>();

            try
            {
                NbtCompound tag = stack.getNbt();
                Npc npc = Mappet.npcs.load(tag.getString("Npc"));

                states.addAll(npc.states.keySet());
            }
            catch (Exception e)
            {}

            Dispatcher.sendTo(new PacketNpcList(npcs, states), (ServerPlayerEntity) player);

            return true;
        }

        return false;
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context)
    {
        PlayerEntity player = context.getPlayer();
        World worldIn = context.getWorld();
        BlockPos pos = context.getBlockPos();
        Hand hand = context.getHand();
        Direction facing = context.getSide();
        double hitX = context.getHitPos().x - pos.getX();
        double hitY = context.getHitPos().y - pos.getY();
        double hitZ = context.getHitPos().z - pos.getZ();
        ItemStack stack = player.getStackInHand(hand);

        if (!worldIn.isClient)
        {
            if (Mappet.npcsToolOnlyOP.get() && !OpHelper.isPlayerOp((ServerPlayerEntity) player))
            {
                return ActionResult.PASS;
            }

            if (Mappet.npcsToolOnlyCreative.get() && !player.isCreative())
            {
                return ActionResult.PASS;
            }

            EntityNpc entity = new EntityNpc(Mappet.npcEntity, worldIn);
            BlockPos posOffset = pos.offset(facing);

            entity.setPosition(posOffset.getX() + hitX, posOffset.getY() + hitY, posOffset.getZ() + hitZ);

            this.setupState(entity, stack);

            entity.getWorld().spawnEntity(entity);
            entity.initialize();

            if (!player.isSneaking())
            {
                Dispatcher.sendTo(new PacketNpcState(entity.getId(), entity.getState().serializeNBT()), (ServerPlayerEntity) player);
            }
        }

        return stack.getItem() == Mappet.npcTool ? ActionResult.SUCCESS : super.useOnBlock(context);
    }

    private void setupState(EntityNpc entity, ItemStack stack)
    {
        NbtCompound tag = stack.getNbt();

        if (tag != null)
        {
            String npcId = tag.getString("Npc");
            String stateId = tag.getString("State");

            Npc npc = Mappet.npcs.load(npcId);
            NpcState state = npc == null ? null : npc.states.get(stateId);

            if (npc != null && state == null && npc.states.containsKey("default"))
            {
                state = npc.states.get("default");
            }

            if (state != null)
            {
                entity.setNpc(npc, state);

                if (!npc.serializeNBT().getString("StateName").equals("default"))
                {
                    entity.setStringInData("StateName", stateId);
                }
            }
        }
        else
        {
            tag = new NbtCompound();
            tag.putString("Name", "blockbuster.fred");

            AbstractMorph morph = MorphManager.INSTANCE.morphFromNBT(tag);

            entity.getState().morph = morph;
            entity.setMorph(morph);
        }
    }
}
