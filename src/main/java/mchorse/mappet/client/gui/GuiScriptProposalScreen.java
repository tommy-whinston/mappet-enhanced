package mchorse.mappet.client.gui;

import mchorse.mappet.Mappet;
import mchorse.mappet.client.gui.panels.GuiScriptPanel;
import mchorse.mappet.client.gui.scripts.GuiTextEditor;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.scripts.PacketScriptProposal;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;

/** Restricted editor used by non-operators to propose, but never directly save, scripts. */
public class GuiScriptProposalScreen extends GuiBase
{
    private final GuiTextElement filename;
    private final GuiTextEditor code;

    public GuiScriptProposalScreen()
    {
        MinecraftClient mc = MinecraftClient.getInstance();
        this.filename = new GuiTextElement(mc, 160, null);
        this.filename.setText("script.js");
        this.code = new GuiTextEditor(mc, null);
        this.code.background().context(() -> GuiScriptPanel.createScriptContextMenu(mc, this.code));
        this.code.getHighlighter().setStyle(Mappet.scriptEditorSyntaxStyle.get());
        this.code.setText("function main(c)\n{\n    var player = c.getSubject();\n}\n");

        GuiButtonElement submit = new GuiButtonElement(mc, IKey.lang("mappet.gui.script_proposal.submit"), b -> this.submit());
        GuiElement frame = new GuiElement(mc);
        GuiElement title = Elements.label(IKey.lang("mappet.gui.script_proposal.title"));

        frame.flex().relative(this.viewport).xy(0.5F, 0.5F).wh(0.9F, 0.9F).anchor(0.5F, 0.5F);
        title.flex().relative(frame).xy(5, 2).w(1F, -10).h(16);
        this.filename.flex().relative(frame).xy(5, 20).w(1F, -10).h(20);
        this.code.flex().relative(frame).xy(5, 45).w(1F, -10).h(1F, -75);
        submit.flex().relative(frame).x(5).y(1F, -25).w(1F, -10).h(20);

        frame.add(title, this.filename, this.code, submit);
        this.root.add(frame);
    }

    private void submit()
    {
        Dispatcher.sendToServer(new PacketScriptProposal(this.filename.field.getText(), this.code.getText()));
        this.closeScreen();
    }

    @Override public boolean shouldPause() { return false; }
}
