package mchorse.mappet.mixins;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.compat.events.legacy.LegacyEvents.ServerChatEvent;
import mchorse.mappet.utils.ClientLanguage;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientSettingsC2SPacket;
import net.minecraft.network.packet.c2s.play.CommandExecutionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayNetworkHandler.class)
public abstract class ServerPlayNetworkHandlerMixin
{
    @Inject(method = "onClientSettings", at = @At("TAIL"))
    private void mappet$storeLanguage(ClientSettingsC2SPacket packet, CallbackInfo ci)
    {
        ServerPlayNetworkHandler handler = (ServerPlayNetworkHandler) (Object) this;

        ClientLanguage.set(handler.player.getUuid(), packet.language());
    }

    @Inject(method = "onChatMessage", at = @At("HEAD"), cancellable = true)
    private void mappet$chatMessage(ChatMessageC2SPacket packet, CallbackInfo ci)
    {
        ServerPlayNetworkHandler handler = (ServerPlayNetworkHandler) (Object) this;

        if (handler.player == null || Mappet.settings == null || Mappet.settings.playerChat.isEmpty())
        {
            return;
        }

        ServerChatEvent event = new ServerChatEvent(handler.player, packet.chatMessage());

        CommonProxy.eventHandler.onPlayerChat(event);

        if (event.isCanceled())
        {
            ci.cancel();
        }
    }

    @Inject(method = "onUpdateSelectedSlot", at = @At("HEAD"), cancellable = true)
    private void mappet$selectedSlot(UpdateSelectedSlotC2SPacket packet, CallbackInfo ci)
    {
        ServerPlayNetworkHandler handler = (ServerPlayNetworkHandler) (Object) this;

        if (handler.player == null || Mappet.settings == null || Mappet.settings.playerHotbarSlot.isEmpty())
        {
            return;
        }

        int previous = handler.player.getInventory().selectedSlot;
        int slot = packet.getSelectedSlot();

        if (slot != previous)
        {
            DataContext context = new DataContext(handler.player).set("slot", slot).set("previous", previous);

            Mappet.settings.playerHotbarSlot.trigger(context);

            if (context.isCanceled())
            {
                handler.sendPacket(new UpdateSelectedSlotS2CPacket(previous));
                ci.cancel();
            }
        }
    }

    @Inject(method = "onPlayerAction", at = @At("HEAD"), cancellable = true)
    private void mappet$swapHands(PlayerActionC2SPacket packet, CallbackInfo ci)
    {
        ServerPlayNetworkHandler handler = (ServerPlayNetworkHandler) (Object) this;

        if (packet.getAction() != PlayerActionC2SPacket.Action.SWAP_ITEM_WITH_OFFHAND || handler.player == null || Mappet.settings == null || Mappet.settings.playerSwapHands.isEmpty())
        {
            return;
        }

        ItemStack main = handler.player.getMainHandStack();
        ItemStack off = handler.player.getOffHandStack();
        DataContext context = new DataContext(handler.player)
                .set("main", Registries.ITEM.getId(main.getItem()).toString())
                .set("off", Registries.ITEM.getId(off.getItem()).toString());

        Mappet.settings.playerSwapHands.trigger(context);

        if (context.isCanceled())
        {
            ci.cancel();
        }
    }

    @Inject(method = "onCommandExecution", at = @At("HEAD"), cancellable = true)
    private void mappet$command(CommandExecutionC2SPacket packet, CallbackInfo ci)
    {
        ServerPlayNetworkHandler handler = (ServerPlayNetworkHandler) (Object) this;

        if (handler.player == null || Mappet.settings == null)
        {
            return;
        }

        String command = packet.command();

        if (command.startsWith("/"))
        {
            command = command.substring(1);
        }

        if (Mappet.settings.commands.execute(new DataContext(handler.player), command))
        {
            ci.cancel();

            return;
        }

        if (Mappet.settings.playerCommand.isEmpty())
        {
            return;
        }

        DataContext context = new DataContext(handler.player).set("command", command);

        Mappet.settings.playerCommand.trigger(context);

        if (context.isCanceled())
        {
            ci.cancel();
        }
    }
}
