package mchorse.mappet.client.gui;

import mchorse.mappet.api.npcs.NpcState;
import mchorse.mappet.client.gui.npc.GuiNpcEditor;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.npc.PacketNpcState;
import mchorse.mclib.client.gui.framework.GuiBase;
import net.minecraft.client.MinecraftClient;

public class GuiNpcStateScreen extends GuiBase
{
    public GuiNpcEditor editor;

    private int entityId;

    public GuiNpcStateScreen(MinecraftClient mc, int entityId, NpcState state)
    {
        this.entityId = entityId;

        this.editor = new GuiNpcEditor(mc, true);
        this.editor.flex().relative(this.root).w(1F).h(1F);

        this.root.add(this.editor);

        this.editor.set(state);
    }

    @Override
    public boolean shouldPause()
    {
        return false;
    }

    @Override
    protected void closeScreen()
    {
        super.closeScreen();

        Dispatcher.sendToServer(new PacketNpcState(this.entityId, this.editor.get().serializeNBT()));
    }

    @Override
    public void render(net.minecraft.client.gui.DrawContext drawContext, int mouseX, int mouseY, float partialTicks)
    {
        this.renderBackground(drawContext);

        super.render(drawContext, mouseX, mouseY, partialTicks);
    }
}