package mchorse.mappet.mixins;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.compat.events.legacy.LegacyEvents.PlayerContainerEvent;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;
import java.util.OptionalInt;

/** Restores Forge's PlayerContainerEvent.Open/Close callbacks on Fabric. */
@Mixin(ServerPlayerEntity.class)
public abstract class ServerPlayerContainerEventMixin
{
    @Unique
    private Inventory mappet$openInventory;

    @Inject(method = "openHandledScreen", at = @At("RETURN"))
    private void mappet$openedContainer(NamedScreenHandlerFactory factory, CallbackInfoReturnable<OptionalInt> cir)
    {
        if (cir.getReturnValue().isEmpty()) return;

        ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;
        Inventory inventory = factory instanceof Inventory value
            ? value
            : mappet$findInventory(player.currentScreenHandler, player.getInventory());

        this.mappet$openInventory = inventory;
        CommonProxy.eventHandler.onPlayerOpenOrCloseContainer(new PlayerContainerEvent.Open(player, inventory));
    }

    /* Client and server initiated closes both converge here. */
    @Inject(method = "onHandledScreenClosed", at = @At("HEAD"))
    private void mappet$closedContainer(CallbackInfo ci)
    {
        ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;
        Inventory inventory = this.mappet$openInventory != null
            ? this.mappet$openInventory
            : mappet$findInventory(player.currentScreenHandler, player.getInventory());

        CommonProxy.eventHandler.onPlayerOpenOrCloseContainer(new PlayerContainerEvent.Close(player, inventory));
        this.mappet$openInventory = null;
    }

    @Unique
    private static Inventory mappet$findInventory(ScreenHandler handler, PlayerInventory fallback)
    {
        Inventory playerInventory = null;

        for (Class<?> type = handler.getClass(); type != null; type = type.getSuperclass())
        {
            for (Field field : type.getDeclaredFields())
            {
                if (!Inventory.class.isAssignableFrom(field.getType())) continue;

                try
                {
                    field.setAccessible(true);
                    Object value = field.get(handler);

                    if (value instanceof PlayerInventory inventory) playerInventory = inventory;
                    else if (value instanceof Inventory inventory) return inventory;
                }
                catch (ReflectiveOperationException | RuntimeException ignored)
                {}
            }
        }

        return playerInventory == null ? fallback : playerInventory;
    }
}
