package mchorse.mappet.network.server.items;

import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.items.PacketScriptedItemInfo;
import mchorse.mappet.utils.NBTUtils;
import mchorse.mclib.network.ServerMessageHandler;
import mchorse.mclib.utils.OpHelper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import mchorse.mclib.network.IMessage;

public class ServerHandlerScriptedItemInfo extends ServerMessageHandler<PacketScriptedItemInfo>
{
    @Override
    public void run(ServerPlayerEntity player, PacketScriptedItemInfo message)
    {
        if (!OpHelper.isPlayerOp(player))
        {
            return;
        }

        ItemStack stack = player.getMainHandStack();

        if (message.stackTag != null)
        {
            stack.setNbt(message.stackTag);
        }

        if (NBTUtils.saveScriptedItemProps(stack, message.tag))
        {
            IMessage packet = new PacketScriptedItemInfo(message.tag, message.stackTag, player.getId());
            Dispatcher.sendTo(packet, player);
            Dispatcher.sendToTracked(player, packet);
        }
    }
}
