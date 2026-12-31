package mchorse.mappet.client.gui.events;

import mchorse.mappet.api.misc.commands.CustomCommand;
import mchorse.mappet.api.misc.commands.CustomCommands;
import mchorse.mappet.client.gui.conditions.GuiCheckerElement;
import mchorse.mappet.client.gui.triggers.GuiTriggerElement;
import mchorse.mappet.client.gui.utils.GuiMappetUtils;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlay;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlayPanel;
import mchorse.mappet.client.gui.utils.text.GuiText;
import mchorse.mappet.utils.Colors;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiScrollElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.context.GuiSimpleContextMenu;
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.framework.elements.list.GuiListElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;

import java.util.List;
import java.util.function.Consumer;

public class GuiCustomCommandsOverlayPanel extends GuiOverlayPanel
{
    public GuiCustomCommandList list;

    public GuiScrollElement editor;
    public GuiTextElement name;
    public GuiTextElement aliases;
    public GuiText usage;
    public GuiButtonElement arguments;
    public GuiTriggerElement trigger;
    public GuiCheckerElement enabled;
    public GuiButtonElement add;

    private CustomCommands commands;
    private CustomCommand command;
    private Runnable onChange;

    public GuiCustomCommandsOverlayPanel(MinecraftClient mc, CustomCommands commands, Runnable onChange)
    {
        super(mc, IKey.lang("mappet.gui.commands.title"));

        this.commands = commands;
        this.onChange = onChange;

        this.list = new GuiCustomCommandList(mc, (l) -> this.pickCommand(l.get(0), false));
        this.list.setList(commands.commands);
        this.list.context(() ->
        {
            GuiSimpleContextMenu menu = new GuiSimpleContextMenu(this.mc).action(Icons.ADD, IKey.lang("mappet.gui.commands.context.add"), this::addCommand);

            if (!this.commands.commands.isEmpty())
            {
                menu.action(Icons.REMOVE, IKey.lang("mappet.gui.commands.context.remove"), this::removeCommand, Colors.NEGATIVE);
            }

            return menu.shadow();
        });

        this.editor = new GuiScrollElement(mc);
        this.name = new GuiTextElement(mc, 64, (text) ->
        {
            if (this.command != null)
            {
                this.command.name = text;
                this.list.update();
                this.updateUsage();
                this.changed();
            }
        });
        this.aliases = new GuiTextElement(mc, 128, (text) ->
        {
            if (this.command != null)
            {
                this.command.aliases = text;
                this.list.update();
                this.updateUsage();
                this.changed();
            }
        });
        this.usage = new GuiText(mc).text(IKey.str(""));
        this.arguments = new GuiButtonElement(mc, this.argumentsLabel(), (b) -> this.openArgumentsEditor());
        this.trigger = new GuiTriggerElement(mc).onChange(this::changed);
        this.enabled = new GuiCheckerElement(mc).onChange(this::changed);
        this.add = new GuiButtonElement(mc, IKey.lang("mappet.gui.commands.context.add"), (b) -> this.addCommand());

        this.list.flex().relative(this.content).w(160).h(1F, -24);
        this.add.flex().relative(this.content).x(0).y(1F, -22).w(160).h(20);
        this.editor.flex().relative(this.content).x(160).w(1F, -160).h(1F).column(5).vertical().stretch().scroll().padding(10);

        this.editor.add(Elements.label(IKey.lang("mappet.gui.commands.name")), this.name);
        this.editor.add(Elements.label(IKey.lang("mappet.gui.commands.aliases")).marginTop(6), this.aliases);
        this.editor.add(this.usage.marginTop(4));
        this.editor.add(new GuiText(mc).text(IKey.lang("mappet.gui.commands.hint")).marginTop(4));
        this.editor.add(Elements.label(IKey.lang("mappet.gui.commands.arguments")).marginTop(8), this.arguments);
        this.editor.add(Elements.label(IKey.lang("mappet.gui.commands.actions")).marginTop(12), this.trigger);
        this.editor.add(Elements.label(IKey.lang("mappet.gui.commands.enabled")).marginTop(12), this.enabled);

        this.content.add(this.editor, this.list, this.add);

        this.pickCommand(commands.commands.isEmpty() ? null : commands.commands.get(0), true);
    }

    private void addCommand()
    {
        CustomCommand command = new CustomCommand();

        this.commands.commands.add(command);
        this.pickCommand(command, true);
        this.list.update();
        this.changed();
    }

    private void removeCommand()
    {
        int index = this.list.getIndex();

        if (index < 0 || index >= this.commands.commands.size())
        {
            return;
        }

        this.commands.commands.remove(index);
        this.pickCommand(this.commands.commands.isEmpty() ? null : this.commands.commands.get(Math.max(index - 1, 0)), true);
        this.list.update();
        this.changed();
    }

    private void changed()
    {
        if (this.onChange != null)
        {
            this.onChange.run();
        }
    }

    private IKey argumentsLabel()
    {
        int count = this.command == null ? 0 : this.command.arguments.size();

        return IKey.format("mappet.gui.commands.arguments_button", count);
    }

    private void openArgumentsEditor()
    {
        if (this.command == null)
        {
            return;
        }

        GuiCommandArgumentsOverlayPanel overlay = new GuiCommandArgumentsOverlayPanel(this.mc, this.command, () ->
        {
            this.arguments.label = this.argumentsLabel();
            this.updateUsage();
            this.changed();
        });

        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.7F);
    }

    private void updateUsage()
    {
        this.usage.text(IKey.str(this.command == null ? "" : this.command.getUsage()));
        this.editor.resize();
    }

    private void pickCommand(CustomCommand command, boolean select)
    {
        this.command = command;

        this.editor.setVisible(command != null);

        if (command != null)
        {
            this.name.setText(command.name == null ? "" : command.name);
            this.aliases.setText(command.aliases == null ? "" : command.aliases);
            this.arguments.label = this.argumentsLabel();
            this.updateUsage();
            this.trigger.set(command.trigger);
            this.enabled.set(command.enabled);

            if (select)
            {
                this.list.setCurrentScroll(command);
            }
        }
    }

    @Override
    public void draw(GuiContext context)
    {
        super.draw(context);

        if (this.commands.commands.isEmpty())
        {
            GuiMappetUtils.drawRightClickHere(context, this.list.area);
        }
    }

    public static class GuiCustomCommandList extends GuiListElement<CustomCommand>
    {
        public GuiCustomCommandList(MinecraftClient mc, Consumer<List<CustomCommand>> callback)
        {
            super(mc, callback);
        }

        @Override
        protected String elementToString(CustomCommand element)
        {
            String name = CustomCommand.normalizeLabel(element.name);

            return name.isEmpty() ? I18n.translate("mappet.gui.commands.unnamed") : "/" + name;
        }
    }
}
