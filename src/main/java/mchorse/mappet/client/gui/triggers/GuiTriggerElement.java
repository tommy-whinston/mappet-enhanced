package mchorse.mappet.client.gui.triggers;

import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlay;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.utils.ColorUtils;
import net.minecraft.client.MinecraftClient;

import java.util.function.Consumer;

public class GuiTriggerElement extends GuiElement
{
    public GuiButtonElement open;

    private Trigger trigger;
    private Runnable onOpen;
    private Runnable onChange;
    private Runnable onClose;
    private boolean clientOnly;

    public GuiTriggerElement(MinecraftClient mc)
    {
        this(mc, null);
    }

    public GuiTriggerElement(MinecraftClient mc, Trigger trigger)
    {
        super(mc);

        this.open = new TriggerButton(mc, IKey.lang("mappet.gui.trigger.edit"), (b) -> this.openTriggerEditor());
        this.open.flex().relative(this).wh(1F, 1F);

        this.flex().h(20);

        this.add(this.open);

        this.set(trigger);
    }

    public GuiTriggerElement onOpen(Runnable onOpen)
    {
        this.onOpen = onOpen;

        return this;
    }

    public GuiTriggerElement onChange(Runnable onChange)
    {
        this.onChange = onChange;

        return this;
    }

    public GuiTriggerElement clientOnly(boolean clientOnly)
    {
        this.clientOnly = clientOnly;

        return this;
    }

    public GuiTriggerElement onClose(Runnable onClose)
    {
        this.onClose = onClose;

        return this;
    }

    private void openTriggerEditor()
    {
        if (this.onOpen != null)
        {
            this.onOpen.run();
        }

        GuiTriggerOverlayPanel panel = new GuiTriggerOverlayPanel(this.mc, this.trigger, () ->
        {
            this.updateTooltip();

            if (this.onClose != null)
            {
                this.onClose.run();
            }
        });

        panel.clientOnly(this.clientOnly);

        if (this.onChange != null)
        {
            panel.onChange(this.onChange);
        }

        GuiOverlay.addOverlay(GuiBase.getCurrent(), panel, 0.55F, 0.75F);
    }

    private void updateTooltip()
    {
        if (this.trigger == null)
        {
            this.tooltip = null;
        }
        else
        {
            this.tooltip(IKey.format("mappet.gui.trigger.quantity", this.trigger.blocks.size()));
        }

        if (this.open instanceof TriggerButton button)
        {
            button.setCount(this.trigger == null ? 0 : this.trigger.blocks.size());
        }
    }

    public Trigger get()
    {
        return this.trigger;
    }

    public void set(Trigger trigger)
    {
        this.trigger = trigger;

        this.updateTooltip();
    }

    /** Edit-actions button with an optional gold action counter after the label. */
    private static class TriggerButton extends GuiButtonElement
    {
        private static final int GOLD = 0xFFAA00;
        private int count;

        TriggerButton(MinecraftClient mc, IKey label, Consumer<GuiButtonElement> callback)
        {
            super(mc, label, callback);
        }

        void setCount(int count)
        {
            this.count = Math.max(0, count);
        }

        @Override
        protected void drawSkin(GuiContext context)
        {
            if (this.count <= 0)
            {
                super.drawSkin(context);
                return;
            }

            IKey original = this.label;
            String base = original.get();
            String suffix = " (" + this.count + ")";

            this.label = IKey.str(base + suffix);
            super.drawSkin(context);
            this.label = original;

            int total = GuiDraw.textWidth(this.font, base + suffix);
            int startX = this.area.mx(total);
            int x = startX + GuiDraw.textWidth(this.font, base);
            int y = this.area.my(GuiDraw.fontHeight(this.font) - 1);
            int color = this.hover ? ColorUtils.multiplyColor(GOLD, 0.9F) : GOLD;

            GuiDraw.drawString(this.font, suffix, x, y, color, this.textShadow);
        }
    }
}
