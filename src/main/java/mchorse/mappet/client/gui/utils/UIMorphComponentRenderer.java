package mchorse.mappet.client.gui.utils;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.components.UIMorphComponent;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.gui.utils.GuiMorphRenderer;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.input.GuiTrackpadElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.utils.GuiUtils;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.client.gui.creative.GuiNestedEdit;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;

import java.text.DecimalFormat;

/**
 * Client-only rendering half of {@link UIMorphComponent}.
 *
 * <p>{@code UIMorphComponent} itself is also used on a dedicated server to
 * build UI data, so its client rendering code lives here and is invoked via
 * reflection. This prevents Fabric from rejecting client-only Gui classes
 * while the server is constructing a UI.</p>
 */
@Environment(EnvType.CLIENT)
public final class UIMorphComponentRenderer
{
    private UIMorphComponentRenderer()
    {}

    public static Object create(UIMorphComponent component, Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        StyledMorphRenderer renderer = new StyledMorphRenderer(mc);

        renderer.applyStyle(component);

        if (component.morph != null)
        {
            renderer.morph.set(MorphManager.INSTANCE.morphFromNBT(component.morph));
        }

        GuiNestedEdit edit = new GuiNestedEdit(mc, (editing) ->
        {
            GuiMappetDashboard.get(mc).openMorphMenu(renderer.getRoot(), editing, renderer.morph.copy(), (morph) ->
            {
                if (component.id.isEmpty())
                {
                    return;
                }

                AbstractMorph copy = MorphUtils.copy(morph);
                NbtCompound copyTag = MorphUtils.toNBT(copy);

                renderer.morph.setDirect(copy);
                context.data.put(component.id, copyTag == null ? new NbtCompound() : copyTag);
                context.dirty(component.id, component.updateDelay);
            });
        });

        edit.flex().relative(renderer).x(0.5F).y(1F, -30).wh(100, 20).anchorX(0.5F);
        edit.setVisible(component.editing);
        renderer.add(edit);

        if (component.pos != null)
        {
            renderer.setPosition(component.pos.x, component.pos.y, component.pos.z);
        }

        if (component.rot != null)
        {
            renderer.setRotation(component.rot.y, component.rot.x);
        }

        renderer.scale = component.distance;
        renderer.fov = component.fov;

        return component.apply(renderer, context);
    }

    public static void applyProperty(UIMorphComponent component, UIContext context, String key, Object element)
    {
        GuiMorphRenderer renderer = (GuiMorphRenderer) element;

        if (renderer instanceof StyledMorphRenderer styled)
        {
            styled.applyStyle(component);
        }

        if (key.equals("Morph"))
        {
            if (component.morph != null)
            {
                renderer.morph.set(MorphManager.INSTANCE.morphFromNBT(component.morph));
            }
        }
        else if (key.equals("Editing"))
        {
            renderer.getChildren(GuiNestedEdit.class).get(0).setVisible(component.editing);
        }
        else if (key.equals("Position") && component.pos != null)
        {
            renderer.setPosition(component.pos.x, component.pos.y, component.pos.z);
        }
        else if (key.equals("Rotation") && component.rot != null)
        {
            renderer.setRotation(component.rot.y, component.rot.x);
        }
        else if (key.equals("Distance"))
        {
            renderer.scale = component.distance;
        }
        else if (key.equals("Fov"))
        {
            renderer.fov = component.fov;
        }
    }

    public static void copyCameraProperties(UIMorphComponent component, GuiMorphRenderer renderer)
    {
        DecimalFormat formatter = GuiTrackpadElement.FORMAT;

        GuiUtils.setClipboardString(".position(" +
                formatter.format(renderer.pos.x) + ", " +
                formatter.format(renderer.pos.y) + ", " +
                formatter.format(renderer.pos.z) + ").rotation(" +
                formatter.format(renderer.pitch) + ", " +
                formatter.format(renderer.yaw) + ").distance(" +
                formatter.format(renderer.scale) + ").fov(" +
                formatter.format(renderer.fov) + ")");
    }

    @Environment(EnvType.CLIENT)
    private static class StyledMorphRenderer extends GuiMorphRenderer
    {
        public Integer background;
        public Integer hoverBackground;
        public Integer disabledBackground;
        public Integer borderColor;
        public Integer hoverBorderColor;
        public Integer disabledBorderColor;
        public int borderThickness = 1;

        /**
         * Corner radius in pixels used for the morph viewport background and
         * border; {@code 0} draws square corners.
         */
        public int radius = 0;

        StyledMorphRenderer(MinecraftClient mc)
        {
            super(mc);
        }

        void applyStyle(UIMorphComponent component)
        {
            this.background = component.background;
            this.hoverBackground = component.hoverBackground;
            this.disabledBackground = component.disabledBackground;
            this.borderColor = component.borderColor;
            this.hoverBorderColor = component.hoverBorderColor;
            this.disabledBorderColor = component.disabledBorderColor;
            this.borderThickness = Math.max(1, component.borderThickness);
            this.radius = Math.max(0, Math.min(32, component.radius));
        }

        @Override
        protected void setupViewport(GuiContext context)
        {
            /* Scrollable parents move the element visually with a matrix
               translation, while the GL viewport must use global coordinates. */
            int originalX = this.area.x;
            int originalY = this.area.y;

            this.area.x = context.globalX(originalX);
            this.area.y = context.globalY(originalY);

            try
            {
                super.setupViewport(context);
            }
            finally
            {
                this.area.x = originalX;
                this.area.y = originalY;
            }
        }

        @Override
        public void draw(GuiContext context)
        {
            DrawContext draw = context.drawContext;
            boolean disabled = !this.isEnabled();
            boolean hovered = !disabled && this.area.isInside(context);

            if (draw != null && this.area.w > 0 && this.area.h > 0)
            {
                Integer bg = GuiUIUtils.stateColor(this.background, this.hoverBackground,
                    this.disabledBackground, disabled, hovered);

                if (bg != null)
                {
                    GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalize(bg), this.radius);
                }
            }

            super.draw(context);

            if (draw != null && this.area.w > 0 && this.area.h > 0)
            {
                Integer border = GuiUIUtils.stateColor(this.borderColor, this.hoverBorderColor,
                    this.disabledBorderColor, disabled, hovered);

                if (border != null)
                {
                    GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalize(border), Math.max(1, this.borderThickness), this.radius);
                }
            }
        }

        private static int normalize(int color)
        {
            return (color & 0xFF000000) == 0 ? (0xFF000000 | color) : color;
        }
    }
}
