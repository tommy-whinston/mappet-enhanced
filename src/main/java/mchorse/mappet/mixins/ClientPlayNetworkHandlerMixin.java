package mchorse.mappet.mixins;

import mchorse.mappet.client.scripts.ClientTriggerManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.ItemPickupAnimationS2CPacket;
import net.minecraft.registry.Registries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin
{
    @Inject(method = "onItemPickupAnimation", at = @At("HEAD"))
    private void mappet$itemPickup(ItemPickupAnimationS2CPacket packet, CallbackInfo ci)
    {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.world == null || packet.getCollectorEntityId() != client.player.getId())
        {
            return;
        }

        NbtCompound data = new NbtCompound();

        data.putInt("count", packet.getStackAmount());

        Entity entity = client.world.getEntityById(packet.getEntityId());

        if (entity instanceof ItemEntity item)
        {
            data.putString("entity", item.getUuidAsString());
            data.putString("item", Registries.ITEM.getId(item.getStack().getItem()).toString());
        }

        ClientTriggerManager.get().run("client_item_pickup", data);
    }
}
