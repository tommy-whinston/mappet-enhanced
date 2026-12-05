package mchorse.mappet.network.client.items;

import mchorse.mappet.network.common.items.PacketScriptedItemInfo;
import mchorse.mappet.utils.NBTUtils;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;


public class ClientHandlerScriptedItemInfo extends ClientMessageHandler<PacketScriptedItemInfo>
{
    @Override
    @Environment(EnvType.CLIENT)
    public void run(ClientPlayerEntity player, PacketScriptedItemInfo message)
    {
        Entity entity = player.getWorld().getEntityById(message.entity);

        if (entity instanceof LivingEntity)
        {
            LivingEntity base = (LivingEntity) entity;
            ItemStack stack = base.getMainHandStack();

            if (stack.isEmpty())
            {
                return;
            }

            if (message.stackTag != null)
            {
                stack.setNbt(message.stackTag);
            }

            NBTUtils.saveScriptedItemProps(stack, message.tag);
        }
    }
}
