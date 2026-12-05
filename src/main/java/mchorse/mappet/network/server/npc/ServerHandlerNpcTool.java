package mchorse.mappet.network.server.npc;

import mchorse.mappet.Mappet;
import mchorse.mappet.network.common.npc.PacketNpcTool;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

public class ServerHandlerNpcTool extends ServerMessageHandler<PacketNpcTool>
{
    @Override
    public void run(ServerPlayerEntity player, PacketNpcTool message)
    {
        ItemStack stack = player.getMainHandStack();

        if (stack.getItem() == Mappet.npcTool)
        {
            NbtCompound tag = stack.getNbt();

            if (tag == null)
            {
                tag = new NbtCompound();
                stack.setNbt(tag);
            }

            if (message.npc.isEmpty())
            {
                tag.remove("Npc");
            }
            else
            {
                tag.putString("Npc", message.npc);
            }

            if (message.state.isEmpty())
            {
                tag.remove("State");
            }
            else
            {
                tag.putString("State", message.state);
            }
        }
    }
}