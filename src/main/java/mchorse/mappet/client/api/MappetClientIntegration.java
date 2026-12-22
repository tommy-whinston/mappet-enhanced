package mchorse.mappet.client.api;

import mchorse.mappet.api.conditions.blocks.AbstractConditionBlock;
import mchorse.mappet.api.integration.ClientTriggerBlocks;
import mchorse.mappet.api.triggers.blocks.AbstractTriggerBlock;
import mchorse.mappet.client.gui.conditions.GuiConditionOverlayPanel;
import mchorse.mappet.client.gui.conditions.blocks.GuiAbstractConditionBlockPanel;
import mchorse.mappet.client.gui.triggers.GuiTriggerOverlayPanel;
import mchorse.mappet.client.gui.triggers.panels.GuiAbstractTriggerBlockPanel;
import mchorse.mappet.client.scripts.ClientTriggerManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;

/**
 * Client-side helpers for other mods: trigger/condition editor panels and
 * client trigger execution.
 */
@Environment(EnvType.CLIENT)
public final class MappetClientIntegration
{
    private MappetClientIntegration()
    {}

    public static void registerTriggerBlockPanel(Class<? extends AbstractTriggerBlock> blockClass, Class<? extends GuiAbstractTriggerBlockPanel<? extends AbstractTriggerBlock>> panelClass)
    {
        GuiTriggerOverlayPanel.PANELS.put(blockClass, panelClass);
    }

    public static void registerConditionBlockPanel(Class<? extends AbstractConditionBlock> blockClass, Class<? extends GuiAbstractConditionBlockPanel<? extends AbstractConditionBlock>> panelClass)
    {
        GuiConditionOverlayPanel.PANELS.put(blockClass, panelClass);
    }

    public static void registerClientTrigger(String type, Class<? extends AbstractTriggerBlock> blockClass, ClientTriggerBlocks.Executor executor)
    {
        ClientTriggerBlocks.register(type, blockClass, executor);
    }

    public static boolean runClientTrigger(String key, NbtCompound data)
    {
        return ClientTriggerManager.get().run(key, data);
    }

    /** Runs a client trigger and returns whether it was canceled and its cancel reason. */
    public static ClientTriggerResult runClientTriggerResult(String key, NbtCompound data)
    {
        return ClientTriggerManager.get().runResult(key, data);
    }
}
