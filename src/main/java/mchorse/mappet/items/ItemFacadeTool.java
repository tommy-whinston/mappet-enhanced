package mchorse.mappet.items;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.blocks.PacketEditFacade;
import mchorse.mappet.tile.TileFacade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ItemFacadeTool extends Item
{
    public ItemFacadeTool()
    {
        super(new Settings().maxCount(1));
    }

    public static boolean canEdit(PlayerEntity player)
    {
        return player != null && player.isCreative();
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context)
    {
        PlayerEntity player = context.getPlayer();

        if (!context.getWorld().isClient && canEdit(player) && player instanceof ServerPlayerEntity serverPlayer
            && context.getWorld().getBlockEntity(context.getBlockPos()) instanceof TileFacade tile)
        {
            Dispatcher.sendTo(new PacketEditFacade(tile, context.getSide(), true), serverPlayer);
            return ActionResult.SUCCESS;
        }

        return context.getWorld().isClient ? ActionResult.SUCCESS : ActionResult.PASS;
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context)
    {
        tooltip.add(Text.translatable("item.mappet.facade_tool.tooltip"));
    }
}
