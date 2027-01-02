package mchorse.mappet.client.gui.uibuilder;

import mchorse.mappet.api.ui.UI;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.UIProject;
import mchorse.mappet.api.ui.components.UIComponent;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/**
 * Live preview canvas for the visual UI builder. Rebuilds real Mappet UI
 * elements from the edited project and renders them inside the editor.
 */
public class GuiUIBuilderPreview extends GuiElement
{
    /**
     * Editor-only UI context: swallows all network output and dirty events
     * produced by clicking or hovering interactive preview components.
     */
    public static class PreviewContext extends UIContext
    {
        public PreviewContext(UI ui)
        {
            super(ui);
        }

        @Override
        public void dirty(String id, long delay)
        {}

        @Override
        public void sendToServer()
        {}

        @Override
        public void sendKey(String action)
        {}

        @Override
        public void sendContext(String action)
        {}
    }

    private UIProject project;
    private UIComponent selected;
    private GuiElement rootElement;
    private PreviewContext context;
    private String error = "";

    public GuiUIBuilderPreview(MinecraftClient mc)
    {
        super(mc);
    }

    public void setProject(UIProject project)
    {
        this.project = project;
        this.rebuild();
    }

    public void setSelected(UIComponent selected)
    {
        this.selected = selected;
    }

    public void rebuild()
    {
        this.removeAll();
        this.rootElement = null;
        this.context = null;
        this.error = "";

        if (this.project == null)
        {
            return;
        }

        try
        {
            /* Preview works on a runtime copy, so clicking around in the
             * preview can never mutate the edited layout by accident. */
            this.context = new PreviewContext(this.project.createRuntimeUI());
            this.rootElement = (GuiElement) this.context.ui.root.create(this.mc, this.context);
            this.rootElement.flex().relative(this).wh(1F, 1F);
            this.add(this.rootElement);
            this.resize();

            if (this.rootElement != null)
            {
                this.rootElement.resize();
            }
        }
        catch (Throwable t)
        {
            this.rootElement = null;
            this.error = String.valueOf(t.getMessage());
        }
    }

    @Override
    public void draw(GuiContext context)
    {
        DrawContext draw = context.drawContext;

        if (draw != null && this.area.w > 0 && this.area.h > 0)
        {
            if (this.project != null && this.project.ui.background)
            {
                String image = this.project.ui.backgroundImage;
                Identifier imageId = image != null && !image.isEmpty() ? Identifier.tryParse(image) : null;

                if (imageId != null)
                {
                    int texW = Math.max(1, this.project.ui.backgroundImageWidth);
                    int texH = Math.max(1, this.project.ui.backgroundImageHeight);

                    draw.drawTexture(imageId, this.area.x, this.area.y, this.area.w, this.area.h, 0f, 0f, texW, texH, texW, texH);
                }
                else
                {
                    int top = this.project.ui.backgroundTop != null ? this.project.ui.backgroundTop : (this.project.ui.backgroundBottom != null ? this.project.ui.backgroundBottom : 0xff0e131b);
                    int bottom = this.project.ui.backgroundBottom != null ? this.project.ui.backgroundBottom : top;

                    if (top == bottom)
                    {
                        GuiDraw.drawRect(this.area.x, this.area.y, this.area.ex(), this.area.ey(), top);
                    }
                    else
                    {
                        draw.fillGradient(this.area.x, this.area.y, this.area.ex(), this.area.ey(), top, bottom);
                    }
                }
            }
            /* When UI background is disabled the canvas stays transparent so
             * the world behind the dashboard is visible through it. */
        }

        if (draw != null && this.project != null && this.project.showGrid && this.area.w > 0 && this.area.h > 0)
        {
            for (int x = 0; x < this.area.w; x += 20)
            {
                GuiDraw.drawRect(this.area.x + x, this.area.y, this.area.x + x + 1, this.area.ey(), 0x208CD2FF);
            }

            for (int y = 0; y < this.area.h; y += 20)
            {
                GuiDraw.drawRect(this.area.x, this.area.y + y, this.area.ex(), this.area.y + y + 1, 0x208CD2FF);
            }
        }

        super.draw(context);

        if (draw != null && this.project != null && this.selected != null && this.context != null && this.selected.id != null && !this.selected.id.isEmpty())
        {
            GuiElement element = this.context.getElement(this.selected.id);

            if (element != null && element.area.w > 0 && element.area.h > 0)
            {
                /* Classic builder selection glow: cyan shadow fading outwards. */
                for (int i = 1; i <= 5; i++)
                {
                    int alpha = (int) (0x66 * (6 - i) / 6F);
                    int color = (alpha << 24) | 0x00ccff;

                    GuiUIUtils.drawOutline(draw, element.area.x - i, element.area.y - i,
                        element.area.ex() + i, element.area.ey() + i, color, 1);
                }

                GuiUIUtils.drawOutline(draw, element.area.x, element.area.y, element.area.ex(), element.area.ey(), 0xCC00CCFF, 1);
            }
        }

        if (!this.error.isEmpty() && this.area.w > 0)
        {
            GuiDraw.drawString(this.font, this.error, this.area.x + 4, this.area.y + 4, 0xffff5555, false);
        }
    }

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        return super.mouseClicked(context) || this.area.isInside(context);
    }
}
