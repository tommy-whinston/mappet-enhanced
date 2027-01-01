package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mappet.compat.Constants;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.utils.TextUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/**
 * Horizontal or vertical progress stepper UI component.
 *
 * <p>Displays an ordered sequence of steps connected by lines. Steps before
 * the current step are drawn as completed (with a check mark by default),
 * the current step is highlighted as active, and the remaining steps are
 * drawn as pending. Every step can show its number, and completed steps can
 * show an optional custom McLib check icon instead of the built-in check
 * mark.</p>
 *
 * <p>Steps are clickable: selecting a step changes the current step and,
 * when the component has an ID, writes the selected zero-based index under
 * {@code id} and the step label under {@code id + ".label"} before notifying
 * the handler script. The stepper can be laid out horizontally (default) or
 * vertically, and all colors, circle size, line thickness, spacing, padding,
 * background and border can be customized.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var steps = ui.progressSteps("Cart", "Payment", "Done").id("checkout");
 *
 *     steps.selected(1).circleSize(20).lineThickness(2);
 *     steps.rxy(0.5, 0.5).wh(240, 48).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var context = c.getSubject().getUIContext();
 *
 *     if (context.getLast() === "checkout")
 *     {
 *         var data = context.getData();
 *         c.send("Step " + data.getInt("checkout") + ": " + data.getString("checkout.label"));
 *     }
 * }
 * }</pre>
 */
public class UIProgressStepsComponent extends UIComponent
{
    /** Step labels in order. */
    public List<String> steps = new ArrayList<String>();

    /** Zero-based index of the currently active step. */
    public int selected = 0;

    /** Circle color of completed steps in ARGB format. */
    public int completedColor = 0xff22c55e;

    /** Circle color of the active step in ARGB format. */
    public int activeColor = 0xff3b82f6;

    /** Circle color of pending steps in ARGB format. */
    public int pendingColor = 0xff475569;

    /** Connecting line color after completed steps in ARGB format. */
    public int completedLineColor = 0xff22c55e;

    /** Connecting line color toward pending steps in ARGB format. */
    public int pendingLineColor = 0xff334155;

    /** Label text color of completed steps in ARGB format. */
    public int completedTextColor = 0xffcbd5e1;

    /** Label text color of the active step in ARGB format. */
    public int activeTextColor = 0xfff8fafc;

    /** Label text color of pending steps in ARGB format. */
    public int pendingTextColor = 0xff64748b;

    /** Number text color inside circles in ARGB format. */
    public int numberColor = 0xffffffff;

    /** Check mark color inside completed circles in ARGB format. */
    public int checkColor = 0xffffffff;

    /** Diameter of step circles in pixels. */
    public int circleSize = 18;

    /** Thickness of connecting lines in pixels. */
    public int lineThickness = 2;

    /** Gap between circle and label in pixels. */
    public int labelGap = 6;

    /** Inner padding in pixels. */
    public int padding = 4;

    /** Whether steps are laid out vertically instead of horizontally. */
    public boolean vertical = false;

    /** Whether step numbers are drawn inside circles. */
    public boolean showNumbers = true;

    /** Whether completed steps show a check mark instead of a number. */
    public boolean showCheck = true;

    /** Optional McLib icon ID used as the completed step check mark. */
    public String checkIcon = "";

    /** Whether labels and numbers are drawn with a drop shadow. */
    public boolean textShadow = true;

    /** Optional overall background color in ARGB format. */
    public Integer background;

    /** Optional border color in ARGB format. */
    public Integer borderColor;

    /** Border thickness in pixels. */
    public int borderThickness = 1;

    /**
     * Replace all step labels.
     *
     * <pre>{@code ui.progressSteps().steps("Cart", "Payment", "Done");}</pre>
     *
     * @param steps step labels in order
     * @return this component
     */
    public UIProgressStepsComponent steps(String... steps)
    {
        this.change("Steps");
        this.steps.clear();

        if (steps != null)
        {
            for (String step : steps)
            {
                this.steps.add(step == null ? "" : step);
            }
        }

        return this;
    }

    /**
     * Replace all step labels from the given list.
     *
     * <pre>{@code ui.progressSteps().steps(["Cart", "Payment", "Done"]);}</pre>
     *
     * @param steps list of step labels in order
     * @return this component
     */
    public UIProgressStepsComponent steps(List<String> steps)
    {
        this.change("Steps");
        this.steps.clear();

        if (steps != null)
        {
            for (Object step : steps)
            {
                this.steps.add(step == null ? "" : String.valueOf(step));
            }
        }

        return this;
    }

    /**
     * Append a single step label to the end of the stepper.
     *
     * <pre>{@code ui.progressSteps().addStep("Cart").addStep("Payment");}</pre>
     *
     * @param label step label
     * @return this component
     */
    public UIProgressStepsComponent addStep(String label)
    {
        this.change("Steps");
        this.steps.add(label == null ? "" : label);

        return this;
    }

    /**
     * Set the zero-based index of the active step. The index is clamped to
     * the available steps when drawing and when writing data.
     *
     * <pre>{@code ui.progressSteps("Cart", "Payment", "Done").id("checkout").selected(1);}</pre>
     *
     * @param index zero-based active step index
     * @return this component
     */
    public UIProgressStepsComponent selected(int index)
    {
        int value = Math.max(0, index);

        if (this.selected != value)
        {
            this.change("Selected");
            this.selected = value;
        }

        return this;
    }

    /**
     * Alias for {@link #selected(int)} that sets the current step index.
     *
     * <pre>{@code ui.progressSteps("Cart", "Payment", "Done").current(1);}</pre>
     *
     * @param index zero-based current step index
     * @return this component
     */
    public UIProgressStepsComponent current(int index)
    {
        return this.selected(index);
    }

    /**
     * Set the completed, active and pending circle colors together in ARGB
     * format.
     *
     * <pre>{@code ui.progressSteps("A", "B").colors(0xff22c55e, 0xff3b82f6, 0xff475569);}</pre>
     *
     * @param completed completed circle color
     * @param active active circle color
     * @param pending pending circle color
     * @return this component
     */
    public UIProgressStepsComponent colors(int completed, int active, int pending)
    {
        this.change("CompletedColor", "ActiveColor", "PendingColor");
        this.completedColor = completed;
        this.activeColor = active;
        this.pendingColor = pending;

        return this;
    }

    /**
     * Set the colors of connecting lines for completed and pending segments
     * in ARGB format.
     *
     * <pre>{@code ui.progressSteps("A", "B").lineColors(0xff22c55e, 0xff334155);}</pre>
     *
     * @param completed completed line color
     * @param pending pending line color
     * @return this component
     */
    public UIProgressStepsComponent lineColors(int completed, int pending)
    {
        this.change("CompletedLineColor", "PendingLineColor");
        this.completedLineColor = completed;
        this.pendingLineColor = pending;

        return this;
    }

    /**
     * Set the completed, active and pending label text colors together in
     * ARGB format.
     *
     * <pre>{@code ui.progressSteps("A", "B").textColors(0xffcbd5e1, 0xffffffff, 0xff64748b);}</pre>
     *
     * @param completed completed label color
     * @param active active label color
     * @param pending pending label color
     * @return this component
     */
    public UIProgressStepsComponent textColors(int completed, int active, int pending)
    {
        this.change("CompletedTextColor", "ActiveTextColor", "PendingTextColor");
        this.completedTextColor = completed;
        this.activeTextColor = active;
        this.pendingTextColor = pending;

        return this;
    }

    /**
     * Set the completed step circle color in ARGB format.
     *
     * <pre>{@code ui.progressSteps("A", "B").completedColor(0xff22c55e);}</pre>
     *
     * @param color ARGB completed circle color
     * @return this component
     */
    public UIProgressStepsComponent completedColor(int color)
    {
        this.change("CompletedColor");
        this.completedColor = color;

        return this;
    }

    /**
     * Set the active step circle color in ARGB format.
     *
     * <pre>{@code ui.progressSteps("A", "B").activeColor(0xff3b82f6);}</pre>
     *
     * @param color ARGB active circle color
     * @return this component
     */
    public UIProgressStepsComponent activeColor(int color)
    {
        this.change("ActiveColor");
        this.activeColor = color;

        return this;
    }

    /**
     * Set the pending step circle color in ARGB format.
     *
     * <pre>{@code ui.progressSteps("A", "B").pendingColor(0xff475569);}</pre>
     *
     * @param color ARGB pending circle color
     * @return this component
     */
    public UIProgressStepsComponent pendingColor(int color)
    {
        this.change("PendingColor");
        this.pendingColor = color;

        return this;
    }

    /**
     * Set the connecting line color for completed segments in ARGB format.
     *
     * <pre>{@code ui.progressSteps("A", "B").completedLineColor(0xff22c55e);}</pre>
     *
     * @param color ARGB completed line color
     * @return this component
     */
    public UIProgressStepsComponent completedLineColor(int color)
    {
        this.change("CompletedLineColor");
        this.completedLineColor = color;

        return this;
    }

    /**
     * Set the connecting line color for pending segments in ARGB format.
     *
     * <pre>{@code ui.progressSteps("A", "B").pendingLineColor(0xff334155);}</pre>
     *
     * @param color ARGB pending line color
     * @return this component
     */
    public UIProgressStepsComponent pendingLineColor(int color)
    {
        this.change("PendingLineColor");
        this.pendingLineColor = color;

        return this;
    }

    /**
     * Set the label color of completed steps in ARGB format.
     *
     * <pre>{@code ui.progressSteps("A", "B").completedTextColor(0xffcbd5e1);}</pre>
     *
     * @param color ARGB completed label color
     * @return this component
     */
    public UIProgressStepsComponent completedTextColor(int color)
    {
        this.change("CompletedTextColor");
        this.completedTextColor = color;

        return this;
    }

    /**
     * Set the label color of the active step in ARGB format.
     *
     * <pre>{@code ui.progressSteps("A", "B").activeTextColor(0xfff8fafc);}</pre>
     *
     * @param color ARGB active label color
     * @return this component
     */
    public UIProgressStepsComponent activeTextColor(int color)
    {
        this.change("ActiveTextColor");
        this.activeTextColor = color;

        return this;
    }

    /**
     * Set the label color of pending steps in ARGB format.
     *
     * <pre>{@code ui.progressSteps("A", "B").pendingTextColor(0xff64748b);}</pre>
     *
     * @param color ARGB pending label color
     * @return this component
     */
    public UIProgressStepsComponent pendingTextColor(int color)
    {
        this.change("PendingTextColor");
        this.pendingTextColor = color;

        return this;
    }

    /**
     * Set the number text color inside step circles in ARGB format.
     *
     * <pre>{@code ui.progressSteps("A", "B").numberColor(0xffffffff);}</pre>
     *
     * @param color ARGB number color
     * @return this component
     */
    public UIProgressStepsComponent numberColor(int color)
    {
        this.change("NumberColor");
        this.numberColor = color;

        return this;
    }

    /**
     * Set the check mark color inside completed step circles in ARGB format.
     *
     * <pre>{@code ui.progressSteps("A", "B").checkColor(0xffffffff);}</pre>
     *
     * @param color ARGB check mark color
     * @return this component
     */
    public UIProgressStepsComponent checkColor(int color)
    {
        this.change("CheckColor");
        this.checkColor = color;

        return this;
    }

    /**
     * Set the diameter of step circles in pixels. Values are clamped to the
     * {@code 8..48} range.
     *
     * <pre>{@code ui.progressSteps("A", "B").circleSize(20);}</pre>
     *
     * @param size circle diameter in pixels
     * @return this component
     */
    public UIProgressStepsComponent circleSize(int size)
    {
        this.change("CircleSize");
        this.circleSize = Math.max(8, Math.min(48, size));

        return this;
    }

    /**
     * Set the thickness of connecting lines in pixels. Values are clamped to
     * the {@code 1..8} range.
     *
     * <pre>{@code ui.progressSteps("A", "B").lineThickness(2);}</pre>
     *
     * @param thickness line thickness in pixels
     * @return this component
     */
    public UIProgressStepsComponent lineThickness(int thickness)
    {
        this.change("LineThickness");
        this.lineThickness = Math.max(1, Math.min(8, thickness));

        return this;
    }

    /**
     * Set the gap between step circles and their labels in pixels. Values are
     * clamped to the {@code 0..32} range.
     *
     * <pre>{@code ui.progressSteps("A", "B").labelGap(6);}</pre>
     *
     * @param gap gap in pixels
     * @return this component
     */
    public UIProgressStepsComponent labelGap(int gap)
    {
        this.change("LabelGap");
        this.labelGap = Math.max(0, Math.min(32, gap));

        return this;
    }

    /**
     * Set the inner padding in pixels. Values are clamped to the
     * {@code 0..64} range.
     *
     * <pre>{@code ui.progressSteps("A", "B").padding(6);}</pre>
     *
     * @param padding inner padding in pixels
     * @return this component
     */
    public UIProgressStepsComponent padding(int padding)
    {
        this.change("Padding");
        this.padding = Math.max(0, Math.min(64, padding));

        return this;
    }

    /**
     * Set whether steps are laid out vertically instead of horizontally.
     *
     * <pre>{@code ui.progressSteps("A", "B").vertical(true);}</pre>
     *
     * @param vertical {@code true} for vertical layout, {@code false} for horizontal
     * @return this component
     */
    public UIProgressStepsComponent vertical(boolean vertical)
    {
        this.change("Vertical");
        this.vertical = vertical;

        return this;
    }

    /**
     * Set whether step numbers are drawn inside circles.
     *
     * <pre>{@code ui.progressSteps("A", "B").showNumbers(false);}</pre>
     *
     * @param show {@code true} to show numbers, {@code false} to hide them
     * @return this component
     */
    public UIProgressStepsComponent showNumbers(boolean show)
    {
        this.change("ShowNumbers");
        this.showNumbers = show;

        return this;
    }

    /**
     * Set whether completed steps display a check mark instead of their
     * number.
     *
     * <pre>{@code ui.progressSteps("A", "B").showCheck(true);}</pre>
     *
     * @param show {@code true} to show check marks on completed steps
     * @return this component
     */
    public UIProgressStepsComponent showCheck(boolean show)
    {
        this.change("ShowCheck");
        this.showCheck = show;

        return this;
    }

    /**
     * Set an optional McLib icon ID used as the completed step check mark.
     * When empty or {@code null}, a built-in check mark is drawn instead.
     *
     * <pre>{@code ui.progressSteps("A", "B").checkIcon("check");}</pre>
     *
     * @param icon icon ID from McLib's icon registry
     * @return this component
     */
    public UIProgressStepsComponent checkIcon(String icon)
    {
        this.change("CheckIcon");
        this.checkIcon = icon == null ? "" : icon;

        return this;
    }

    /**
     * Set whether labels and numbers are drawn with a drop shadow.
     *
     * <pre>{@code ui.progressSteps("A", "B").textShadow(false);}</pre>
     *
     * @param shadow {@code true} to draw text shadows, {@code false} for flat text
     * @return this component
     */
    public UIProgressStepsComponent textShadow(boolean shadow)
    {
        this.change("TextShadow");
        this.textShadow = shadow;

        return this;
    }

    /**
     * Set the optional background color in ARGB format.
     *
     * <pre>{@code ui.progressSteps("A", "B").background(0xcc141a24);}</pre>
     *
     * @param color ARGB background color
     * @return this component
     */
    public UIProgressStepsComponent background(int color)
    {
        this.change("Background");
        this.background = color;

        return this;
    }

    /**
     * Set the optional border color in ARGB format.
     *
     * <pre>{@code ui.progressSteps("A", "B").borderColor(0x66334155);}</pre>
     *
     * @param color ARGB border color
     * @return this component
     */
    public UIProgressStepsComponent borderColor(int color)
    {
        this.change("BorderColor");
        this.borderColor = color;

        return this;
    }

    /**
     * Set the border thickness in pixels. Values are clamped to the
     * {@code 0..8} range; zero hides the border.
     *
     * <pre>{@code ui.progressSteps("A", "B").borderColor(0x66334155).borderThickness(1);}</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UIProgressStepsComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");
        this.borderThickness = Math.max(0, Math.min(8, thickness));

        return this;
    }

    @DiscardMethod
    private static int clampInt(int value, int min, int max)
    {
        return Math.max(min, Math.min(max, value));
    }

    @DiscardMethod
    private String getLabel(int index)
    {
        if (index < 0 || index >= this.steps.size())
        {
            return "";
        }

        String label = this.steps.get(index);

        return label == null ? "" : label;
    }

    @DiscardMethod
    private int getSelectedIndex()
    {
        if (this.steps.isEmpty())
        {
            return 0;
        }

        return clampInt(this.selected, 0, this.steps.size() - 1);
    }

    /**
     * Create the client-side progress steps element for the given Minecraft
     * client and UI context.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var steps = ui.progressSteps("Cart", "Payment", "Done").id("checkout");
     *
     *     steps.selected(1).rxy(0.5, 0.5).wh(240, 48).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param client Minecraft client instance
     * @param context UI context used to register the element and send step data
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        ProgressStepsElement element = new ProgressStepsElement(mc, (index) ->
        {
            this.selected = index;

            if (!this.id.isEmpty())
            {
                context.data.putInt(this.id, index);
                context.data.putString(this.id + ".label", this.getLabel(index));
                context.dirty(this.id, this.updateDelay);
            }
        });

        this.applyTo(element);

        return this.apply(element, context);
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof ProgressStepsElement steps)
        {
            this.applyTo(steps);
        }
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(ProgressStepsElement element)
    {
        element.steps.clear();

        for (String step : this.steps)
        {
            element.steps.add(TextUtils.processColoredText(step == null ? "" : step));
        }

        element.selected = this.selected;
        element.completedColor = this.completedColor;
        element.activeColor = this.activeColor;
        element.pendingColor = this.pendingColor;
        element.completedLineColor = this.completedLineColor;
        element.pendingLineColor = this.pendingLineColor;
        element.completedTextColor = this.completedTextColor;
        element.activeTextColor = this.activeTextColor;
        element.pendingTextColor = this.pendingTextColor;
        element.numberColor = this.numberColor;
        element.checkColor = this.checkColor;
        element.circleSize = clampInt(this.circleSize, 8, 48);
        element.lineThickness = clampInt(this.lineThickness, 1, 8);
        element.labelGap = clampInt(this.labelGap, 0, 32);
        element.padding = clampInt(this.padding, 0, 64);
        element.vertical = this.vertical;
        element.showNumbers = this.showNumbers;
        element.showCheck = this.showCheck;
        element.checkIcon = this.checkIcon == null ? "" : this.checkIcon;
        element.textShadow = this.textShadow;
        element.background = this.background;
        element.borderColor = this.borderColor;
        element.borderThickness = clampInt(this.borderThickness, 0, 8);
    }

    /**
     * Write the current step data into the given NBT compound. When the
     * component has an ID, the clamped zero-based step index is stored as an
     * integer under {@code id} and the step label is stored as a string under
     * {@code id + ".label"}. When there are no steps, {@code 0} and an empty
     * string are written.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var steps = mappet.createUI(c, "handler").progressSteps("Cart", "Payment", "Done")
     *         .id("checkout").selected(1);
     *     var tag = mappet.createCompound();
     *
     *     steps.populateData(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param tag NBT compound to populate with the current step data
     */
    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (!this.id.isEmpty())
        {
            int index = this.getSelectedIndex();

            tag.putInt(this.id, index);
            tag.putString(this.id + ".label", this.getLabel(index));
        }
    }

    /**
     * Serialize this progress steps component, its steps, selected index and
     * all styling properties into the given NBT compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var steps = mappet.createUI(c, "handler").progressSteps("Cart", "Payment", "Done")
     *         .id("checkout").selected(1);
     *     var tag = mappet.createCompound();
     *
     *     steps.serializeNBT(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param tag NBT compound to write this component's data into
     */
    @Override
    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        NbtList list = new NbtList();

        for (String step : this.steps)
        {
            list.add(NbtString.of(step == null ? "" : step));
        }

        tag.put("Steps", list);
        tag.putInt("Selected", this.selected);
        tag.putInt("CompletedColor", this.completedColor);
        tag.putInt("ActiveColor", this.activeColor);
        tag.putInt("PendingColor", this.pendingColor);
        tag.putInt("CompletedLineColor", this.completedLineColor);
        tag.putInt("PendingLineColor", this.pendingLineColor);
        tag.putInt("CompletedTextColor", this.completedTextColor);
        tag.putInt("ActiveTextColor", this.activeTextColor);
        tag.putInt("PendingTextColor", this.pendingTextColor);
        tag.putInt("NumberColor", this.numberColor);
        tag.putInt("CheckColor", this.checkColor);
        tag.putInt("CircleSize", this.circleSize);
        tag.putInt("LineThickness", this.lineThickness);
        tag.putInt("LabelGap", this.labelGap);
        tag.putInt("Padding", this.padding);
        tag.putBoolean("Vertical", this.vertical);
        tag.putBoolean("ShowNumbers", this.showNumbers);
        tag.putBoolean("ShowCheck", this.showCheck);
        tag.putString("CheckIcon", this.checkIcon == null ? "" : this.checkIcon);
        tag.putBoolean("TextShadow", this.textShadow);

        if (this.background != null)
        {
            tag.putInt("Background", this.background);
        }
        if (this.borderColor != null)
        {
            tag.putInt("BorderColor", this.borderColor);
        }

        tag.putInt("BorderThickness", this.borderThickness);
    }

    /**
     * Restore this progress steps component's steps, selected index and
     * styling from the given NBT compound, only overwriting fields present in
     * the compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var steps = mappet.createUI(c, "handler").progressSteps();
     *     var tag = mappet.createCompound();
     *
     *     tag.setInt("Selected", 2);
     *     tag.setBoolean("Vertical", true);
     *     steps.deserializeNBT(tag.getNbtCompound());
     *     c.send("Selected: " + steps.selected);
     * }
     * }</pre>
     *
     * @param tag NBT compound to read this component's data from
     */
    @Override
    @DiscardMethod
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        if (tag.contains("Steps"))
        {
            this.steps.clear();

            NbtList list = tag.getList("Steps", Constants.NBT.TAG_STRING);

            for (int i = 0, c = list.size(); i < c; i++)
            {
                String step = list.getString(i);

                this.steps.add(step == null ? "" : step);
            }
        }

        if (tag.contains("Selected"))
        {
            this.selected = Math.max(0, tag.getInt("Selected"));
        }
        if (tag.contains("CompletedColor"))
        {
            this.completedColor = tag.getInt("CompletedColor");
        }
        if (tag.contains("ActiveColor"))
        {
            this.activeColor = tag.getInt("ActiveColor");
        }
        if (tag.contains("PendingColor"))
        {
            this.pendingColor = tag.getInt("PendingColor");
        }
        if (tag.contains("CompletedLineColor"))
        {
            this.completedLineColor = tag.getInt("CompletedLineColor");
        }
        if (tag.contains("PendingLineColor"))
        {
            this.pendingLineColor = tag.getInt("PendingLineColor");
        }
        if (tag.contains("CompletedTextColor"))
        {
            this.completedTextColor = tag.getInt("CompletedTextColor");
        }
        if (tag.contains("ActiveTextColor"))
        {
            this.activeTextColor = tag.getInt("ActiveTextColor");
        }
        if (tag.contains("PendingTextColor"))
        {
            this.pendingTextColor = tag.getInt("PendingTextColor");
        }
        if (tag.contains("NumberColor"))
        {
            this.numberColor = tag.getInt("NumberColor");
        }
        if (tag.contains("CheckColor"))
        {
            this.checkColor = tag.getInt("CheckColor");
        }
        if (tag.contains("CircleSize"))
        {
            this.circleSize = clampInt(tag.getInt("CircleSize"), 8, 48);
        }
        if (tag.contains("LineThickness"))
        {
            this.lineThickness = clampInt(tag.getInt("LineThickness"), 1, 8);
        }
        if (tag.contains("LabelGap"))
        {
            this.labelGap = clampInt(tag.getInt("LabelGap"), 0, 32);
        }
        if (tag.contains("Padding"))
        {
            this.padding = clampInt(tag.getInt("Padding"), 0, 64);
        }
        if (tag.contains("Vertical"))
        {
            this.vertical = tag.getBoolean("Vertical");
        }
        if (tag.contains("ShowNumbers"))
        {
            this.showNumbers = tag.getBoolean("ShowNumbers");
        }
        if (tag.contains("ShowCheck"))
        {
            this.showCheck = tag.getBoolean("ShowCheck");
        }
        if (tag.contains("CheckIcon"))
        {
            this.checkIcon = tag.getString("CheckIcon");
        }
        if (tag.contains("TextShadow"))
        {
            this.textShadow = tag.getBoolean("TextShadow");
        }
        if (tag.contains("Background"))
        {
            this.background = tag.getInt("Background");
        }
        if (tag.contains("BorderColor"))
        {
            this.borderColor = tag.getInt("BorderColor");
        }
        if (tag.contains("BorderThickness"))
        {
            this.borderThickness = clampInt(tag.getInt("BorderThickness"), 0, 8);
        }
    }

    /**
     * Client-side progress steps GUI element that draws circles, connecting
     * lines and labels and handles step clicks.
     */
    @Environment(EnvType.CLIENT)
    private static class ProgressStepsElement extends GuiElement
    {
        private final IntConsumer onSelect;

        private List<String> steps = new ArrayList<String>();
        private int selected;
        private int completedColor = 0xff22c55e;
        private int activeColor = 0xff3b82f6;
        private int pendingColor = 0xff475569;
        private int completedLineColor = 0xff22c55e;
        private int pendingLineColor = 0xff334155;
        private int completedTextColor = 0xffcbd5e1;
        private int activeTextColor = 0xfff8fafc;
        private int pendingTextColor = 0xff64748b;
        private int numberColor = 0xffffffff;
        private int checkColor = 0xffffffff;
        private int circleSize = 18;
        private int lineThickness = 2;
        private int labelGap = 6;
        private int padding = 4;
        private boolean vertical;
        private boolean showNumbers = true;
        private boolean showCheck = true;
        private String checkIcon = "";
        private boolean textShadow = true;
        private Integer background;
        private Integer borderColor;
        private int borderThickness = 1;

        public ProgressStepsElement(MinecraftClient mc, IntConsumer onSelect)
        {
            super(mc);
            this.onSelect = onSelect;
        }

        private int getBorder()
        {
            return Math.max(0, Math.min(8, this.borderThickness));
        }

        private int getPaddingValue()
        {
            return Math.max(0, Math.min(64, this.padding));
        }

        private int getInset()
        {
            return this.getBorder() + this.getPaddingValue();
        }

        private int getActiveIndex()
        {
            if (this.steps.isEmpty())
            {
                return 0;
            }

            return Math.max(0, Math.min(this.selected, this.steps.size() - 1));
        }

        private static String fitText(TextRenderer font, String text, int width)
        {
            if (text == null || text.isEmpty() || width <= 0)
            {
                return "";
            }

            if (GuiDraw.textWidth(font, text) <= width)
            {
                return text;
            }

            String ellipsis = "...";
            int ellipsisWidth = GuiDraw.textWidth(font, ellipsis);

            if (ellipsisWidth >= width)
            {
                return "";
            }

            int limit = width - ellipsisWidth;
            StringBuilder builder = new StringBuilder();

            for (int i = 0; i < text.length(); i++)
            {
                char ch = text.charAt(i);

                if (ch == '\u00a7' && i + 1 < text.length())
                {
                    builder.append(ch).append(text.charAt(i + 1));
                    i++;
                    continue;
                }

                builder.append(ch);

                if (GuiDraw.textWidth(font, builder.toString()) > limit)
                {
                    builder.setLength(builder.length() - 1);
                    break;
                }
            }

            return builder.toString() + ellipsis;
        }

        private static void drawCircle(DrawContext draw, int cx, int cy, int diameter, int color)
        {
            if (diameter <= 0)
            {
                return;
            }

            int half = diameter / 2;
            int top = cy - half;
            double radius = diameter / 2.0;

            if (radius <= 0)
            {
                return;
            }

            for (int j = 0; j < diameter; j++)
            {
                double ny = (j + 0.5 - radius) / radius;
                double span = Math.sqrt(Math.max(0.0, 1.0 - ny * ny)) * radius;
                int x1 = (int) Math.round(cx - span);
                int x2 = (int) Math.round(cx + span);

                if (x2 > x1)
                {
                    draw.fill(x1, top + j, x2, top + j + 1, color);
                }
            }
        }

        private static void drawStroke(DrawContext draw, double x1, double y1, double x2, double y2,
            int thickness, int color)
        {
            double dx = x2 - x1;
            double dy = y2 - y1;
            int steps = (int) Math.ceil(Math.max(Math.abs(dx), Math.abs(dy)) * 2.0) + 1;
            int half = thickness / 2;

            for (int i = 0; i <= steps; i++)
            {
                double t = steps <= 0 ? 0 : (double) i / steps;
                int x = (int) Math.round(x1 + dx * t);
                int y = (int) Math.round(y1 + dy * t);
                int x0 = x - half;
                int y0 = y - half;

                draw.fill(x0, y0, x0 + thickness, y0 + thickness, color);
            }
        }

        private static void drawCheck(DrawContext draw, int cx, int cy, int size, int color)
        {
            int thickness = Math.max(1, Math.round(size / 4f));
            double leftX = cx - size * 0.35;
            double leftY = cy + size * 0.02;
            double midX = cx - size * 0.08;
            double midY = cy + size * 0.30;
            double rightX = cx + size * 0.38;
            double rightY = cy - size * 0.30;

            drawStroke(draw, leftX, leftY, midX, midY, thickness, color);
            drawStroke(draw, midX, midY, rightX, rightY, thickness, color);
        }

        private void drawStepLabel(DrawContext draw, int index, int activeIndex, int x, int y, int maxWidth,
            boolean centered)
        {
            String label = index < this.steps.size() && this.steps.get(index) != null ? this.steps.get(index) : "";

            if (label.isEmpty() || this.font == null)
            {
                return;
            }

            String fitted = fitText(this.font, label, maxWidth);

            if (fitted.isEmpty())
            {
                return;
            }

            int color = index < activeIndex ? this.completedTextColor
                : (index == activeIndex ? this.activeTextColor : this.pendingTextColor);
            int drawX = centered ? x - GuiDraw.textWidth(this.font, fitted) / 2 : x;

            GuiDraw.drawString(this.font, fitted, drawX, y, color, this.textShadow);
        }

        @Override
        public void draw(GuiContext context)
        {
            DrawContext draw = context.drawContext;

            if (draw != null && this.area.w > 0 && this.area.h > 0)
            {
                int bt = this.getBorder();
                int pad = this.getPaddingValue();

                if (this.background != null)
                {
                    draw.fill(this.area.x, this.area.y, this.area.ex(), this.area.ey(), this.background);
                }

                int inset = bt + pad;
                int innerX = this.area.x + inset;
                int innerY = this.area.y + inset;
                int innerW = this.area.w - inset * 2;
                int innerH = this.area.h - inset * 2;

                if (!this.steps.isEmpty() && innerW > 0 && innerH > 0)
                {
                    int n = this.steps.size();
                    int circle = Math.max(8, Math.min(48, this.circleSize));
                    int lineT = Math.max(1, Math.min(8, this.lineThickness));
                    int gap = Math.max(0, Math.min(32, this.labelGap));
                    int activeIndex = this.getActiveIndex();
                    int fontHeight = GuiDraw.fontHeight(this.font);
                    boolean hasLabel = false;

                    for (int i = 0; i < n; i++)
                    {
                        String label = i < this.steps.size() && this.steps.get(i) != null ? this.steps.get(i) : "";

                        if (!label.isEmpty())
                        {
                            hasLabel = true;
                            break;
                        }
                    }

                    int labelBlock = hasLabel ? gap + fontHeight : 0;

                    GuiDraw.scissor(this.area.x + bt, this.area.y + bt,
                        Math.max(0, this.area.w - bt * 2), Math.max(0, this.area.h - bt * 2), context);

                    try
                    {
                        if (this.vertical)
                        {
                            float cellH = innerH / (float) n;
                            int circleCx = innerX + circle / 2;

                            /* Connecting lines */
                            for (int i = 0; i < n - 1; i++)
                            {
                                int cy1 = innerY + Math.round(cellH * (i + 0.5f));
                                int cy2 = innerY + Math.round(cellH * (i + 1.5f));
                                int y1 = cy1 + circle / 2;
                                int y2 = cy2 - circle / 2;

                                if (y2 > y1)
                                {
                                    int lineColor = i < activeIndex ? this.completedLineColor : this.pendingLineColor;
                                    int x0 = circleCx - lineT / 2;

                                    draw.fill(x0, y1, x0 + lineT, y2, lineColor);
                                }
                            }

                            /* Circles and labels */
                            for (int i = 0; i < n; i++)
                            {
                                int cy = innerY + Math.round(cellH * (i + 0.5f));
                                boolean completed = i < activeIndex;
                                boolean active = i == activeIndex;
                                int fillColor = completed ? this.completedColor
                                    : (active ? this.activeColor : this.pendingColor);

                                drawCircle(draw, circleCx, cy, circle, fillColor);
                                this.drawStepContent(draw, context, i, circleCx, cy, circle, completed,
                                    fontHeight);

                                int labelX = innerX + circle + gap;
                                int maxWidth = Math.max(1, innerX + innerW - labelX);

                                this.drawStepLabel(draw, i, activeIndex, labelX, cy - fontHeight / 2,
                                    maxWidth, false);
                            }
                        }
                        else
                        {
                            float cellW = innerW / (float) n;
                            int contentH = circle + labelBlock;
                            int startY = innerY + Math.max(0, (innerH - contentH) / 2);
                            int circleCy = startY + circle / 2;
                            int labelY = startY + circle + gap;

                            /* Connecting lines */
                            for (int i = 0; i < n - 1; i++)
                            {
                                int cx1 = innerX + Math.round(cellW * (i + 0.5f));
                                int cx2 = innerX + Math.round(cellW * (i + 1.5f));
                                int x1 = cx1 + circle / 2;
                                int x2 = cx2 - circle / 2;

                                if (x2 > x1)
                                {
                                    int lineColor = i < activeIndex ? this.completedLineColor : this.pendingLineColor;
                                    int y0 = circleCy - lineT / 2;

                                    draw.fill(x1, y0, x2, y0 + lineT, lineColor);
                                }
                            }

                            /* Circles and labels */
                            for (int i = 0; i < n; i++)
                            {
                                int cx = innerX + Math.round(cellW * (i + 0.5f));
                                boolean completed = i < activeIndex;
                                boolean active = i == activeIndex;
                                int fillColor = completed ? this.completedColor
                                    : (active ? this.activeColor : this.pendingColor);

                                drawCircle(draw, cx, circleCy, circle, fillColor);
                                this.drawStepContent(draw, context, i, cx, circleCy, circle, completed,
                                    fontHeight);

                                int maxWidth = Math.max(1, Math.round(cellW) - 4);

                                this.drawStepLabel(draw, i, activeIndex, cx, labelY, maxWidth, true);
                            }
                        }
                    }
                    finally
                    {
                        GuiDraw.unscissor(context);
                    }
                }

                if (this.borderColor != null && bt > 0)
                {
                    GuiUIUtils.drawOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        this.borderColor, bt);
                }
            }

            super.draw(context);
        }

        private void drawStepContent(DrawContext draw, GuiContext context, int index, int cx, int cy,
            int circle, boolean completed, int fontHeight)
        {
            if (completed && this.showCheck)
            {
                int checkSize = Math.max(6, Math.round(circle * 0.5f));

                if (this.checkIcon != null && !this.checkIcon.isEmpty())
                {
                    GuiUIUtils.drawIcon(context, this.checkIcon, cx, cy, checkSize,
                        GuiUIUtils.solidRgb(this.checkColor));
                }
                else
                {
                    drawCheck(draw, cx, cy, checkSize, GuiUIUtils.solidRgb(this.checkColor));
                }
            }
            else if (this.showNumbers && this.font != null)
            {
                String label = String.valueOf(index + 1);
                int width = GuiDraw.textWidth(this.font, label);

                GuiDraw.drawString(this.font, label, cx - width / 2, cy - fontHeight / 2,
                    this.numberColor, this.textShadow);
            }
        }

        private int getClickedIndex(int mouseX, int mouseY)
        {
            int n = this.steps.size();

            if (n <= 0)
            {
                return -1;
            }

            int inset = this.getInset();
            int innerX = this.area.x + inset;
            int innerY = this.area.y + inset;
            int innerW = this.area.w - inset * 2;
            int innerH = this.area.h - inset * 2;

            if (innerW <= 0 || innerH <= 0)
            {
                return -1;
            }

            if (mouseX < innerX || mouseX >= innerX + innerW || mouseY < innerY || mouseY >= innerY + innerH)
            {
                return -1;
            }

            if (this.vertical)
            {
                float cellH = innerH / (float) n;
                int index = (int) ((mouseY - innerY) / cellH);

                return Math.max(0, Math.min(n - 1, index));
            }

            float cellW = innerW / (float) n;
            int index = (int) ((mouseX - innerX) / cellW);

            return Math.max(0, Math.min(n - 1, index));
        }

        @Override
        public boolean mouseClicked(GuiContext context)
        {
            if (super.mouseClicked(context))
            {
                return true;
            }

            if (!this.isEnabled() || context.mouseButton != 0 || !this.area.isInside(context))
            {
                return false;
            }

            int index = this.getClickedIndex(context.mouseX, context.mouseY);

            if (index < 0)
            {
                return false;
            }

            this.selected = index;

            if (this.onSelect != null)
            {
                this.onSelect.accept(index);
            }

            return true;
        }
    }
}
