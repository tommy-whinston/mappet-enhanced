package mchorse.mappet.client.gui.utils.graphics;

import mchorse.mappet.api.ui.components.UIComponent;
import mchorse.mappet.api.ui.components.UIGraphicsComponent;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.api.ui.utils.UIArea;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.utils.Area;
import net.minecraft.nbt.NbtCompound;
import mchorse.mappet.compat.INBTSerializable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Graphic element.
 *
 * <p>This is a base interface for all graphic elements that are being constructed
 * by {@link UIGraphicsComponent}. Besides storing extra information per a type of
 * graphic, every graphic has position and relative measurements (just like
 * {@link UIComponent} has).</p>
 */
public abstract class Graphic implements INBTSerializable<NbtCompound>
{
    private static UIArea computed = new UIArea();

    public UIArea pixels = new UIArea();
    public float relativeX;
    public float relativeY;
    public float relativeW;
    public float relativeH;
    public float anchorX;
    public float anchorY;
    public int primary;
    public boolean hover;

    private UIGraphicsComponent owner;

    public void setOwner(UIGraphicsComponent owner)
    {
        this.owner = owner;
    }

    protected void markChanged()
    {
        if (this.owner != null)
        {
            this.owner.markGraphicsChanged();
        }
    }

    @DiscardMethod
    public static Graphic fromNBT(NbtCompound tag)
    {
        String type = tag.getString("Type");
        Graphic graphic = null;

        if (type.equals("rect"))
        {
            graphic = new RectGraphic();
        }
        else if (type.equals("gradient"))
        {
            graphic = new GradientGraphic();
        }
        else if (type.equals("image"))
        {
            graphic = new ImageGraphic();
        }
        else if (type.equals("text"))
        {
            graphic = new TextGraphic();
        }
        else if (type.equals("icon"))
        {
            graphic = new IconGraphic();
        }
        else if (type.equals("shadow"))
        {
            graphic = new ShadowGraphic();
        }
        else if (type.equals("outline"))
        {
            graphic = new OutlineGraphic();
        }
        else if (type.equals("line"))
        {
            graphic = new LineGraphic();
        }
        else if (type.equals("ellipse"))
        {
            graphic = new EllipseGraphic();
        }
        else if (type.equals("rounded_rect"))
        {
            graphic = new RoundedRectGraphic();
        }
        else if (type.equals("vignette"))
        {
            graphic = new VignetteGraphic();
        }

        if (graphic != null)
        {
            graphic.deserializeNBT(tag);
        }

        return graphic;
    }

    @DiscardMethod
    public static NbtCompound toNBT(Graphic graphic)
    {
        NbtCompound tag = graphic.serializeNBT();
        String type = "rect";

        if (graphic instanceof GradientGraphic)
        {
            type = "gradient";
        }
        else if (graphic instanceof ImageGraphic)
        {
            type = "image";
        }
        else if (graphic instanceof TextGraphic)
        {
            type = "text";
        }
        else if (graphic instanceof IconGraphic)
        {
            type = "icon";
        }
        else if (graphic instanceof ShadowGraphic)
        {
            type = "shadow";
        }
        else if (graphic instanceof OutlineGraphic)
        {
            type = "outline";
        }
        else if (graphic instanceof LineGraphic)
        {
            type = "line";
        }
        else if (graphic instanceof EllipseGraphic)
        {
            type = "ellipse";
        }
        else if (graphic instanceof RoundedRectGraphic)
        {
            type = "rounded_rect";
        }
        else if (graphic instanceof VignetteGraphic)
        {
            type = "vignette";
        }

        tag.putString("Type", type);

        return tag;
    }

    /**
     * Set X in pixels relative to parent component.
     */
    public Graphic x(int value)
    {
        this.relativeX = 0F;
        this.pixels.x = value;
        this.markChanged();

        return this;
    }

    /**
     * Set X relative in percents to parent component. Passed value should be
     * <code>0..1</code>, where <code>0</code> is fully left, and <code>1</code> is fully right.
     */
    public Graphic rx(float value)
    {
        return this.rx(value, 0);
    }

    /**
     * Set X relative in percents to parent component with offset. Passed value should be
     * <code>0..1</code>, where <code>0</code> is fully left, and <code>1</code> is fully right.
     *
     * @param value Percentage how far into X.
     * @param offset Offset in pixels (can be negative).
     */
    public Graphic rx(float value, int offset)
    {
        this.relativeX = value;
        this.pixels.x = offset;
        this.markChanged();

        return this;
    }

    /**
     * Set Y in pixels relative to parent component.
     */
    public Graphic y(int value)
    {
        this.relativeY = 0F;
        this.pixels.y = value;
        this.markChanged();

        return this;
    }

    /**
     * Set Y relative in percents to parent component. Passed value should be
     * <code>0..1</code>, where <code>0</code> is fully top, and <code>1</code> is fully bottom.
     */
    public Graphic ry(float value)
    {
        return this.ry(value, 0);
    }

    /**
     * Set Y relative in percents to parent component with offset. Passed value should be
     * <code>0..1</code>, where <code>0</code> is fully top, and <code>1</code> is fully bottom.
     *
     * @param value Percentage how far into Y.
     * @param offset Offset in pixels (can be negative).
     */
    public Graphic ry(float value, int offset)
    {
        this.relativeY = value;
        this.pixels.y = offset;
        this.markChanged();

        return this;
    }

    /**
     * Set width in pixels.
     */
    public Graphic w(int value)
    {
        this.relativeW = 0F;
        this.pixels.w = value;
        this.markChanged();

        return this;
    }

    /**
     * Set width relative in percents to parent component. Passed value should be
     * <code>0..1</code>, where <code>0</code> is element will be <code>0%</code> of
     * parent component's width, and <code>1</code> is <code>100%</code> of parent's
     * component width.
     */
    public Graphic rw(float value)
    {
        return this.rw(value, 0);
    }

    /**
     * Set width relative in percents to parent component with offset. Passed value should be
     * <code>0..1</code>, where <code>0</code> is element will be <code>0%</code> of
     * parent component's width, and <code>1</code> is <code>100%</code> of parent's
     * component width.
     *
     * @param value Percentage of how wide relative to parent component.
     * @param offset Offset in pixels (can be negative).
     */
    public Graphic rw(float value, int offset)
    {
        this.relativeW = value;
        this.pixels.w = offset;
        this.markChanged();

        return this;
    }

    /**
     * Set height in pixels.
     */
    public Graphic h(int value)
    {
        this.relativeH = 0F;
        this.pixels.h = value;
        this.markChanged();

        return this;
    }

    /**
     * Set height relative in percents to parent component. Passed value should be
     * <code>0..1</code>, where <code>0</code> is element will be <code>0%</code> of
     * parent component's height, and <code>1</code> is <code>100%</code> of parent's
     * component height.
     */
    public Graphic rh(float value)
    {
        return this.rh(value, 0);
    }

    /**
     * Set height relative in percents to parent component with offset. Passed value should be
     * <code>0..1</code>, where <code>0</code> is element will be <code>0%</code> of
     * parent component's height, and <code>1</code> is <code>100%</code> of parent's
     * component height.
     *
     * @param value Percentage of how tall relative to parent component.
     * @param offset Offset in pixels (can be negative).
     */
    public Graphic rh(float value, int offset)
    {
        this.relativeH = value;
        this.pixels.h = offset;
        this.markChanged();

        return this;
    }

    /**
     * Set X and Y in pixels relative to parent component.
     */
    public Graphic xy(int x, int y)
    {
        return this.x(x).y(y);
    }

    /**
     * Set X and Y in pixels in percentage relative to parent component.
     */
    public Graphic rxy(float x, float y)
    {
        return this.rx(x).ry(y);
    }

    /**
     * Set width and height in pixels.
     */
    public Graphic wh(int w, int h)
    {
        return this.w(w).h(h);
    }

    /**
     * Set relative width and height in percentage relative to parent component.
     */
    public Graphic rwh(float w, float h)
    {
        return this.rw(w).rh(h);
    }

    /**
     * Set both X and Y anchor point of this graphic object.
     */
    public Graphic anchor(float anchor)
    {
        return this.anchor(anchor, anchor);
    }

    /**
     * Set X and Y anchor point of this graphic object individually.
     */
    public Graphic anchor(float x, float y)
    {
        return this.anchorX(x).anchorY(y);
    }

    /**
     * Set X anchor point of this graphic object.
     *
     * @param x A factor <code>0..1</code>, where <code>0</code> is the left edge, <code>1</code> is the right edge.
     */
    public Graphic anchorX(float x)
    {
        this.anchorX = x;
        this.markChanged();

        return this;
    }

    /**
     * Set Y anchor point of this graphic object.
     *
     * @param y A factor <code>0..1</code>, where <code>0</code> is the top edge, <code>1</code> is the bottom edge.
     */
    public Graphic anchorY(float y)
    {
        this.anchorY = y;
        this.markChanged();

        return this;
    }

    /**
     * Set this graphic to display only when when mouse is over it.
     */
    public Graphic hoverOnly()
    {
        this.hover = true;
        this.markChanged();

        return this;
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public final void draw(GuiContext context, Area elementArea)
    {
        computed.x = elementArea.x + (int) (elementArea.w * this.relativeX) + this.pixels.x;
        computed.y = elementArea.y + (int) (elementArea.h * this.relativeY) + this.pixels.y;
        computed.w = (int) (elementArea.w * this.relativeW) + this.pixels.w;
        computed.h = (int) (elementArea.h * this.relativeH) + this.pixels.h;

        computed.x -= computed.w * this.anchorX;
        computed.y -= computed.h * this.anchorY;

        if (!this.hover || computed.isInside(context.mouseX, context.mouseY))
        {
            this.drawGraphic(computed);
        }
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected abstract void drawGraphic(UIArea area);

    @Override
    @DiscardMethod
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        this.serializeNBT(tag);

        return tag;
    }

    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        tag.putInt("X", this.pixels.x);
        tag.putInt("Y", this.pixels.y);
        tag.putInt("W", this.pixels.w);
        tag.putInt("H", this.pixels.h);
        tag.putFloat("RX", this.relativeX);
        tag.putFloat("RY", this.relativeY);
        tag.putFloat("RW", this.relativeW);
        tag.putFloat("RH", this.relativeH);
        tag.putFloat("AX", this.anchorX);
        tag.putFloat("AY", this.anchorY);
        tag.putInt("Primary", this.primary);
        tag.putBoolean("Hover", this.hover);
    }

    @Override
    @DiscardMethod
    public void deserializeNBT(NbtCompound tag)
    {
        this.pixels.x = tag.getInt("X");
        this.pixels.y = tag.getInt("Y");
        this.pixels.w = tag.getInt("W");
        this.pixels.h = tag.getInt("H");
        this.relativeX = tag.getFloat("RX");
        this.relativeY = tag.getFloat("RY");
        this.relativeW = tag.getFloat("RW");
        this.relativeH = tag.getFloat("RH");
        this.anchorX = tag.getFloat("AX");
        this.anchorY = tag.getFloat("AY");
        this.primary = tag.getInt("Primary");
        this.hover = tag.getBoolean("Hover");
    }
}