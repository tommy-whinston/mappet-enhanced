package mchorse.mappet.client.gui.triggers.panels;

import mchorse.mappet.api.triggers.blocks.ScriptTriggerBlock;
import mchorse.mappet.api.utils.ContentType;
import mchorse.mappet.client.gui.panels.GuiScriptPanel;
import mchorse.mappet.client.gui.scripts.GuiTextEditor;
import mchorse.mappet.client.gui.scripts.utils.ScriptDiagnostic;
import mchorse.mappet.client.gui.scripts.utils.ScriptDiagnostics;
import mchorse.mappet.client.gui.triggers.GuiTriggerOverlayPanel;
import mchorse.mappet.utils.ScriptUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;

import javax.script.Compilable;
import javax.script.ScriptEngine;
import javax.script.ScriptException;
import java.util.List;

public class GuiScriptTriggerBlockPanel extends GuiDataTriggerBlockPanel<ScriptTriggerBlock>
{
    public GuiTextElement function;

    public GuiToggleElement inline;

    public GuiTextEditor code;

    private List<GuiElement> allElements;

    private GuiElement elements;

    private boolean codeValid = true;

    public GuiScriptTriggerBlockPanel(MinecraftClient mc, GuiTriggerOverlayPanel overlay, ScriptTriggerBlock block)
    {
        super(mc, overlay, block);

        this.inline = new GuiToggleElement(mc, IKey.lang("mappet.gui.triggers.script.inline"), this.block.inline, (b) ->
        {
            this.applyPendingCode();

            this.block.inline = b.isToggled();

            this.updateFields();
            this.changed();
        });

        this.code = new GuiTextEditor(mc, (s) -> {})
        {
            @Override
            public void unfocus(GuiContext context)
            {
                super.unfocus(context);

                GuiScriptTriggerBlockPanel.this.applyPendingCode();
            }
        };
        this.code.setAutocompleteClient(this.getType() == ContentType.CLIENT_SCRIPTS);
        this.code.setValidator(this::validateCode);
        this.code.autocompleteCallback = text ->
        {
            if (!this.code.isFocused())
            {
                this.applyPendingCode();
            }
        };
        this.code.context(() -> GuiScriptPanel.createScriptContextMenu(this.mc, code));
        this.code.setText(this.block.code);
        this.code.background().flex().h(160);
        this.validateCode();

        this.function = new GuiTextElement(mc, 100, (text) ->
        {
            this.block.function = text;
            this.changed();
        });
        this.function.setText(block.function);
        this.function.tooltip(IKey.lang("mappet.gui.triggers.script.function_tooltip"));

        this.elements = Elements.column(mc, 5);

        this.add(this.picker);
        this.add(Elements.label(IKey.lang("mappet.gui.nodes.event.data")).marginTop(12), this.data);
        this.add(Elements.label(IKey.lang("mappet.gui.triggers.function")).marginTop(12), this.function);

        this.allElements = this.getChildren(GuiElement.class);
        this.allElements.remove(0);

        for (GuiElement element : this.allElements)
        {
            element.removeFromParent();
            this.elements.add(element);
        }

        this.add(this.elements);
        this.updateFields();
        this.addDelay();
    }

    private void validateCode()
    {
        List<ScriptDiagnostic> diagnostics = ScriptDiagnostics.collect(this.code.getText());

        if (!diagnostics.isEmpty())
        {
            this.code.setDiagnostics(diagnostics);
            this.codeValid = false;

            return;
        }

        try
        {
            ScriptEngine engine = this.getType() == ContentType.CLIENT_SCRIPTS ? ScriptUtils.createClientEngine() : ScriptUtils.createEngine();

            ((Compilable) engine).compile(this.code.getText());
            this.code.clearError();
            this.codeValid = true;
        }
        catch (ScriptException e)
        {
            this.code.setError(e.getLineNumber(), e.getColumnNumber(), e.getMessage());
            this.codeValid = false;
        }
        catch (Throwable e)
        {
            this.code.clearError();
            this.codeValid = false;
        }
    }

    /**
     * Push the editor's text to the trigger only after editing has finished.
     * Invalid code is never applied, so an unfinished line cannot run on the
     * server or disconnect clients with an empty text component.
     */
    public void applyPendingCode()
    {
        this.validateCode();

        if (!this.codeValid)
        {
            return;
        }

        String text = this.code.getText();

        if (!text.equals(this.block.code))
        {
            this.block.code = text;
            this.changed();
        }
    }

    private void updateFields()
    {
        this.elements.removeAll();
        this.elements.add(this.inline);

        if (this.block.inline)
        {
            this.elements.add(this.code);
        }
        else
        {
            for (GuiElement element : this.allElements)
            {
                this.elements.add(element);
            }
        }

        if (this.hasParent())
        {
            this.getParentContainer().resize();
        }
    }

    @Override
    protected IKey getLabel()
    {
        return IKey.lang("mappet.gui.overlays.script");
    }

    @Override
    protected ContentType getType()
    {
        return ContentType.SCRIPTS;
    }
}