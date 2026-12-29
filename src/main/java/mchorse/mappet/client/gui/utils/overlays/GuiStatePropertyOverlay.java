package mchorse.mappet.client.gui.utils.overlays;

import mchorse.mappet.api.blocks.StatePropertyData;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.context.GuiSimpleContextMenu;
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTrackpadElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiLabel;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/** Dialog for creating a new custom block state property. */
public class GuiStatePropertyOverlay extends GuiOverlayPanel
{
    private final Collection<StatePropertyData> existing;
    private final Consumer<StatePropertyData> callback;

    private final GuiTextElement name;
    private final GuiButtonElement typeButton;
    private final GuiTrackpadElement min;
    private final GuiTrackpadElement max;
    private final GuiTextElement values;
    private final GuiLabel error;
    private final GuiButtonElement add;
    private final GuiButtonElement cancel;

    private int typeIndex;

    public GuiStatePropertyOverlay(MinecraftClient mc, Collection<StatePropertyData> existing,
        Consumer<StatePropertyData> callback)
    {
        this(mc, existing, callback, IKey.lang("mappet.gui.blocks.states.add_title"));
    }

    public GuiStatePropertyOverlay(MinecraftClient mc, Collection<StatePropertyData> existing,
        Consumer<StatePropertyData> callback, IKey title)
    {
        super(mc, title);

        this.existing = existing;
        this.callback = callback;

        this.name = new GuiTextElement(mc, 32, text -> {});
        this.name.tooltip(IKey.lang("mappet.gui.blocks.states.name_tooltip"));

        this.typeButton = new GuiButtonElement(mc, this.typeLabel(), b -> this.openTypeMenu());

        this.min = new GuiTrackpadElement(mc, value -> {});
        this.min.limit(0, 63).integer().setValue(0);

        this.max = new GuiTrackpadElement(mc, value -> {});
        this.max.limit(0, 63).integer().setValue(1);

        this.values = new GuiTextElement(mc, 512, text -> {});
        this.values.tooltip(IKey.lang("mappet.gui.blocks.states.values_tooltip"));

        this.error = Elements.label(IKey.str("")).color(0xff5555);

        this.add = new GuiButtonElement(mc, IKey.lang("mappet.gui.blocks.states.add_confirm"), b -> this.submit());
        this.cancel = new GuiButtonElement(mc, IKey.lang("mappet.gui.blocks.states.cancel"), b -> this.close());

        GuiLabel nameLabel = Elements.label(IKey.lang("mappet.gui.blocks.states.name_label"));
        GuiLabel typeLabel = Elements.label(IKey.lang("mappet.gui.blocks.states.type_label"));
        GuiLabel minLabel = Elements.label(IKey.lang("mappet.gui.blocks.states.min_label"));
        GuiLabel maxLabel = Elements.label(IKey.lang("mappet.gui.blocks.states.max_label"));
        GuiLabel valuesLabel = Elements.label(IKey.lang("mappet.gui.blocks.states.values_label"));

        nameLabel.flex().relative(this.content).xy(8, 4).w(1F, -16).h(9);
        this.name.flex().relative(this.content).xy(8, 15).w(1F, -16).h(20);
        typeLabel.flex().relative(this.content).xy(8, 40).w(1F, -16).h(9);
        this.typeButton.flex().relative(this.content).xy(8, 51).w(1F, -16).h(20);
        minLabel.flex().relative(this.content).xy(8, 76).w(0.5F, -12).h(9);
        maxLabel.flex().relative(this.content).x(0.5F, 4).y(76).w(0.5F, -12).h(9);
        this.min.flex().relative(this.content).xy(8, 87).w(0.5F, -12).h(20);
        this.max.flex().relative(this.content).x(0.5F, 4).y(87).w(0.5F, -12).h(20);
        valuesLabel.flex().relative(this.content).xy(8, 112).w(1F, -16).h(9);
        this.values.flex().relative(this.content).xy(8, 123).w(1F, -16).h(20);
        this.error.flex().relative(this.content).xy(8, 149).w(1F, -16).h(9);
        this.add.flex().relative(this.content).x(8).y(1F, -26).w(0.5F, -12).h(20);
        this.cancel.flex().relative(this.content).x(0.5F, 4).y(1F, -26).w(0.5F, -12).h(20);

        this.content.add(nameLabel, this.name, typeLabel, this.typeButton, minLabel, maxLabel,
            this.min, this.max, valuesLabel, this.values, this.error, this.add, this.cancel);

        this.updateFields();
    }

    private IKey typeLabel()
    {
        return IKey.str(I18n.translate("mappet.gui.blocks.states.type_button",
            I18n.translate("mappet.gui.blocks.states.type." + this.typeName())));
    }

    private String typeName()
    {
        return this.typeIndex == 0 ? "logic" : this.typeIndex == 1 ? "integer" : "enum";
    }

    private void openTypeMenu()
    {
        String[] types = {"logic", "integer", "enum"};
        String current = this.typeName();
        GuiSimpleContextMenu menu = new GuiSimpleContextMenu(this.mc).shadow();

        for (int i = 0; i < types.length; i++)
        {
            final int index = i;
            IKey label = IKey.lang("mappet.gui.blocks.states.type." + types[i]);
            Runnable action = () ->
            {
                this.typeIndex = index;
                this.typeButton.label = this.typeLabel();
                this.updateFields();
            };

            if (types[i].equals(current))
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

    private void updateFields()
    {
        boolean integer = this.typeIndex == 1;
        boolean enumeration = this.typeIndex == 2;

        this.min.setEnabled(integer);
        this.max.setEnabled(integer);
        this.values.setEnabled(enumeration);
        this.error.label = IKey.str("");
    }

    private static int combinationCount(Collection<StatePropertyData> states)
    {
        int result = 1;

        for (StatePropertyData state : states)
        {
            result *= Math.max(1, state.getValueCount());

            if (result > StatePropertyData.MAX_COMBINATIONS)
            {
                return result;
            }
        }

        return result;
    }

    private void submit()
    {
        String rawName = this.name.field.getText().trim().toLowerCase(Locale.ROOT);

        if (!StatePropertyData.isValidName(rawName) || "waterlogged".equals(rawName))
        {
            this.error.label = IKey.lang("mappet.gui.blocks.states.error_name");
            return;
        }

        for (StatePropertyData state : this.existing)
        {
            if (rawName.equals(state.name))
            {
                this.error.label = IKey.lang("mappet.gui.blocks.states.error_duplicate");
                return;
            }
        }

        if (this.existing.size() >= StatePropertyData.MAX_PROPERTIES)
        {
            this.error.label = IKey.lang("mappet.gui.blocks.states.error_limit");
            return;
        }

        StatePropertyData property;

        if (this.typeIndex == 0)
        {
            property = new StatePropertyData(rawName, rawName, "logic", 0, 1, "", "false");
        }
        else if (this.typeIndex == 1)
        {
            int minValue = Math.max(0, Math.min(63, (int) Math.round(this.min.value)));
            int maxValue = Math.max(0, Math.min(63, (int) Math.round(this.max.value)));

            if (maxValue <= minValue)
            {
                maxValue = Math.min(63, minValue + 1);
            }

            property = new StatePropertyData(rawName, rawName, "integer", minValue, maxValue, "",
                String.valueOf(minValue));
        }
        else
        {
            List<String> allowed = StatePropertyData.parseEnumValues(this.values.field.getText());

            if (allowed.isEmpty())
            {
                this.error.label = IKey.lang("mappet.gui.blocks.states.error_values");
                return;
            }

            property = new StatePropertyData(rawName, rawName, "enum", 0, 0,
                StatePropertyData.joinEnumValues(allowed), allowed.get(0));
        }

        int combinations = combinationCount(this.existing);

        if (combinations > StatePropertyData.MAX_COMBINATIONS / Math.max(1, property.getValueCount()))
        {
            this.error.label = IKey.lang("mappet.gui.blocks.states.error_combinations");
            return;
        }

        this.callback.accept(property);
        this.close();
    }
}
