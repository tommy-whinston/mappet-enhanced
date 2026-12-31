package mchorse.mappet.client.gui.events;

import mchorse.mappet.api.misc.commands.CustomCommand;
import mchorse.mappet.api.misc.commands.CustomCommandArgument;
import mchorse.mappet.client.gui.utils.GuiMappetUtils;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlayPanel;
import mchorse.mappet.client.gui.utils.text.GuiText;
import mchorse.mappet.utils.Colors;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.GuiScrollElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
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

public class GuiCommandArgumentsOverlayPanel extends GuiOverlayPanel
{
    public GuiArgumentList list;

    public GuiScrollElement editor;
    public GuiTextElement name;
    public GuiButtonElement type;
    public GuiToggleElement optional;
    public GuiElement choicesSection;
    public GuiTextElement choices;
    public GuiTextElement defaultValue;
    public GuiButtonElement add;

    private CustomCommand command;
    private CustomCommandArgument argument;
    private Runnable onChange;
    private boolean loading;

    public GuiCommandArgumentsOverlayPanel(MinecraftClient mc, CustomCommand command, Runnable onChange)
    {
        super(mc, IKey.lang("mappet.gui.commands.arguments.title"));

        this.command = command;
        this.onChange = onChange;

        this.list = new GuiArgumentList(mc, (l) -> this.pickArgument(l.get(0), false));
        this.list.setList(command.arguments);
        this.list.context(() ->
        {
            GuiSimpleContextMenu menu = new GuiSimpleContextMenu(this.mc)
                .action(Icons.ADD, IKey.lang("mappet.gui.commands.arg.context.add"), this::addArgument);

            if (!this.command.arguments.isEmpty())
            {
                menu.action(Icons.REMOVE, IKey.lang("mappet.gui.commands.arg.context.remove"), this::removeArgument, Colors.NEGATIVE);

                if (this.list.getIndex() > 0)
                {
                    menu.action(Icons.MOVE_UP, IKey.lang("mappet.gui.commands.arg.context.up"), () -> this.moveArgument(-1));
                }

                if (this.list.getIndex() < this.command.arguments.size() - 1)
                {
                    menu.action(Icons.MOVE_DOWN, IKey.lang("mappet.gui.commands.arg.context.down"), () -> this.moveArgument(1));
                }
            }

            return menu.shadow();
        });

        this.editor = new GuiScrollElement(mc);
        this.editor.flex().relative(this.content).x(160).w(1F, -160).h(1F).column(5).vertical().stretch().scroll().padding(10);

        this.name = new GuiTextElement(mc, 64, (text) ->
        {
            if (this.argument != null && !this.loading)
            {
                this.argument.name = text;
                this.list.update();
                this.changed();
            }
        });

        this.type = new GuiButtonElement(mc, IKey.str(""), (b) -> this.openTypeMenu());

        this.optional = new GuiToggleElement(mc, IKey.lang("mappet.gui.commands.arg.optional"), (b) ->
        {
            if (this.argument != null && !this.loading)
            {
                this.argument.optional = b.isToggled();
                this.list.update();
                this.changed();
            }
        });

        this.choices = new GuiTextElement(mc, 512, (text) ->
        {
            if (this.argument != null && !this.loading)
            {
                this.argument.choices = text;
                this.changed();
            }
        });

        this.choicesSection = new GuiElement(mc);
        this.choicesSection.flex().column(5).vertical().stretch();
        this.choicesSection.add(Elements.label(IKey.lang("mappet.gui.commands.arg.choices")), this.choices);

        this.defaultValue = new GuiTextElement(mc, 256, (text) ->
        {
            if (this.argument != null && !this.loading)
            {
                this.argument.defaultValue = text;
                this.changed();
            }
        });

        this.add = new GuiButtonElement(mc, IKey.lang("mappet.gui.commands.arg.context.add"), (b) -> this.addArgument());

        this.list.flex().relative(this.content).w(160).h(1F, -24);
        this.add.flex().relative(this.content).x(0).y(1F, -22).w(160).h(20);

        this.editor.add(new GuiText(mc).text(IKey.lang("mappet.gui.commands.arg.hint")).marginBottom(4));
        this.editor.add(Elements.label(IKey.lang("mappet.gui.commands.arg.name")), this.name);
        this.editor.add(Elements.label(IKey.lang("mappet.gui.commands.arg.type")).marginTop(6), this.type);
        this.editor.add(this.optional.marginTop(6));
        this.editor.add(this.choicesSection.marginTop(6));
        this.editor.add(Elements.label(IKey.lang("mappet.gui.commands.arg.default")).marginTop(6), this.defaultValue);

        this.content.add(this.editor, this.list, this.add);

        this.pickArgument(command.arguments.isEmpty() ? null : command.arguments.get(0), true);
    }

    private void addArgument()
    {
        CustomCommandArgument argument = new CustomCommandArgument();

        argument.name = "arg" + (this.command.arguments.size() + 1);
        this.command.arguments.add(argument);
        this.pickArgument(argument, true);
        this.list.update();
        this.changed();
    }

    private void removeArgument()
    {
        int index = this.list.getIndex();

        if (index < 0 || index >= this.command.arguments.size())
        {
            return;
        }

        this.command.arguments.remove(index);
        this.pickArgument(this.command.arguments.isEmpty() ? null : this.command.arguments.get(Math.max(index - 1, 0)), true);
        this.list.update();
        this.changed();
    }

    private void moveArgument(int direction)
    {
        int index = this.list.getIndex();
        int target = index + direction;

        if (index < 0 || index >= this.command.arguments.size() || target < 0 || target >= this.command.arguments.size())
        {
            return;
        }

        CustomCommandArgument argument = this.command.arguments.get(index);

        this.command.arguments.set(index, this.command.arguments.get(target));
        this.command.arguments.set(target, argument);
        this.list.update();
        this.pickArgument(argument, true);
        this.changed();
    }

    private void openTypeMenu()
    {
        if (this.argument == null)
        {
            return;
        }

        GuiSimpleContextMenu menu = new GuiSimpleContextMenu(this.mc).shadow();
        String current = CustomCommandArgument.normalizeType(this.argument.type);

        for (String type : CustomCommandArgument.TYPES)
        {
            IKey label = IKey.lang("mappet.gui.commands.arg.type." + type);
            Runnable action = () -> this.setType(type);

            if (type.equals(current))
            {
                menu.action(Icons.SAVED, label, action);
            }
            else
            {
                menu.action(label, action);
            }
        }

        GuiContext context = GuiBase.getCurrent();

        if (context != null && !context.hasContextMenu())
        {
            context.setContextMenu(menu);
        }
    }

    private void setType(String type)
    {
        if (this.argument == null)
        {
            return;
        }

        this.argument.type = CustomCommandArgument.normalizeType(type);
        this.type.label = IKey.lang("mappet.gui.commands.arg.type." + this.argument.type);
        this.updateChoicesVisibility();
        this.changed();
    }

    private void changed()
    {
        if (this.onChange != null)
        {
            this.onChange.run();
        }
    }

    private void updateChoicesVisibility()
    {
        boolean choices = this.argument != null
            && "choices".equals(CustomCommandArgument.normalizeType(this.argument.type));

        this.choicesSection.setVisible(choices);
        this.choicesSection.resize();
    }

    private void pickArgument(CustomCommandArgument argument, boolean select)
    {
        this.argument = argument;
        this.loading = true;

        this.editor.setVisible(argument != null);

        if (argument != null)
        {
            this.argument.type = CustomCommandArgument.normalizeType(this.argument.type);
            this.name.setText(argument.name == null ? "" : argument.name);
            this.type.label = IKey.lang("mappet.gui.commands.arg.type." + argument.type);
            this.optional.toggled(argument.optional);
            this.choices.setText(argument.choices == null ? "" : argument.choices);
            this.defaultValue.setText(argument.defaultValue == null ? "" : argument.defaultValue);
            this.updateChoicesVisibility();

            if (select)
            {
                this.list.setCurrentScroll(argument);
            }
        }

        this.loading = false;
    }

    @Override
    public void draw(GuiContext context)
    {
        super.draw(context);

        if (this.command.arguments.isEmpty())
        {
            GuiMappetUtils.drawRightClickHere(context, this.list.area);
        }
    }

    public static class GuiArgumentList extends GuiListElement<CustomCommandArgument>
    {
        public GuiArgumentList(MinecraftClient mc, Consumer<List<CustomCommandArgument>> callback)
        {
            super(mc, callback);
        }

        @Override
        protected String elementToString(CustomCommandArgument element)
        {
            String name = element.name == null || element.name.trim().isEmpty() ? I18n.translate("mappet.gui.commands.arg.unnamed") : element.name.trim();
            String type = I18n.translate("mappet.gui.commands.arg.type." + CustomCommandArgument.normalizeType(element.type));

            return (element.optional ? "[" : "<") + name + ": " + type + (element.optional ? "]" : ">");
        }
    }
}
