package mchorse.mappet.api.ui.components;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.utils.NBTUtils;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import mchorse.mappet.compat.Constants;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import javax.vecmath.Vector2f;
import javax.vecmath.Vector3f;

/**
 * Morph UI component.
 *
 * <p>This component allows to display a morph. Users can inspect it, but it can also be
 * edited, if configured. If you want disable users to turn around the morph by disabling
 * user input using {@link UIComponent#enabled(boolean)}.</p>
 *
 * <p>If this component is editable, then the value that gets written to UI context's data
 * (if ID is present) is an NBT compound tag that represents a morph.</p>
 *
 * <p>This component can be created using {@link IMappetUIBuilder#morph(AbstractMorph)} method.</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var ui = mappet.createUI().background();
 *        var layout = ui.layout();
 *
 *        layout.getCurrent().rx(0.5).ry(1).wh(300, 100).anchor(0.5, 1);
 *
 *        var steve = mappet.createMorph("{CustomPose:{Size:[0.6f,1.8f,0.6f],Poses:{right_arm:{P:[-6.0f,-2.0f,0.0f],R:[-83.0f,41.0f,0.0f]},left_leg:{P:[2.0f,-12.0f,0.0f]},right_armwear:{P:[0.0f,-4.0f,0.0f]},outer:{P:[0.0f,4.0f,0.0f]},left_legwear:{P:[0.0f,-6.0f,0.0f]},body:{P:[0.0f,8.0f,0.0f]},bodywear:{P:[0.0f,-6.0f,0.0f]},head:{P:[0.0f,8.0f,0.0f],R:[18.0f,0.0f,9.0f]},left_arm:{P:[6.0f,-2.0f,0.0f]},right_leg:{P:[-2.0f,-12.0f,0.0f]},right_legwear:{P:[0.0f,-6.0f,0.0f]},anchor:{P:[0.0f,16.0f,0.0f]},left_armwear:{P:[0.0f,-4.0f,0.0f]}}},Settings:{Hands:1b},Name:\"blockbuster.fred\"}");
 *        var morph = layout.morph(steve);
 *
 *        morph.position(-0.019, 1.5, 0).rotation(-11, 24).distance(1.6).fov(40);
 *        morph.enabled(false).wh(100, 100);
 *
 *        var label = layout.label("Steve").background(0xaa000000);
 *
 *        label.xy(0, 80).wh(100, 20).labelAnchor(0.5, 0.5);
 *
 *        var graphics = layout.graphics();
 *        var h = 54;
 *        var y = 30;
 *
 *        // Draw the background bubble
 *        graphics.xy(100, y).wh(200, 100);
 *        graphics.rect(4, 5, 192, h - 12, 0xff000000);
 *        graphics.rect(5, 4, 190, h - 10, 0xff000000);
 *        graphics.rect(5, 5, 190, h - 12, 0xffffffff);
 *        graphics.rect(4, 11, 1, 4, 0xffffffff);
 *        graphics.rect(3, 10, 1, 5, 0xff000000);
 *        graphics.rect(3, 11, 1, 3, 0xffffffff);
 *        graphics.rect(2, 10, 1, 4, 0xff000000);
 *        graphics.rect(2, 11, 1, 2, 0xffffffff);
 *        graphics.rect(1, 10, 1, 3, 0xff000000);
 *        graphics.rect(1, 11, 1, 1, 0xffffffff);
 *        graphics.rect(0, 10, 1, 2, 0xff000000);
 *        graphics.rect(-1, 10, 1, 1, 0xff000000);
 *
 *        var text = layout.text("Well, hello there! I expected you...\n\nMy name is Steve, and yours?");
 *
 *        text.color(0x000000, false).xy(110, y + 10).wh(180, 80);
 *
 *        c.getSubject().openUI(ui);
 *    }
 * }</pre>
 */
public class UIMorphComponent extends UIComponent
{
    public NbtCompound morph;
    public boolean editing;

    public Vector3f pos;
    public Vector2f rot;
    public float distance = 2F;
    public float fov = 70;

    /** Optional morph viewport background color in ARGB format. */
    public Integer background;
    /** Optional morph viewport background color on hover in ARGB format. */
    public Integer hoverBackground;
    /** Optional morph viewport background color when disabled in ARGB format. */
    public Integer disabledBackground;

    /** Optional normal border color in ARGB format. */
    public Integer borderColor;
    /** Optional border color on hover in ARGB format. */
    public Integer hoverBorderColor;
    /** Optional border color when disabled in ARGB format. */
    public Integer disabledBorderColor;
    /** Border thickness in pixels. */
    public int borderThickness = 1;

    /**
     * Corner radius of the morph viewport background and border in pixels.
     * Clamped to {@code 0..32}; {@code 0} (the default) draws square corners.
     */
    public int radius = 0;

    /**
     * Set display morph.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *
     *    // Set Alex morph
     *    uiContext.get("morph").morph(mappet.createMorph('{Name:"blockbuster.alex"}'));
     * }</pre>
     */
    public UIMorphComponent morph(AbstractMorph morph)
    {
        this.change("Morph");

        this.morph = MorphUtils.toNBT(morph);

        return this;
    }

    /**
     * Enable an ability for players to pick or edit the morph.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *
     *    // Enable morph editing
     *    uiContext.get("morph").editing();
     * }</pre>
     */
    public UIMorphComponent editing()
    {
        return this.editing(true);
    }

    /**
     * Toggle an ability for players to pick or edit the morph.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *
     *    // Disable morph editing
     *    uiContext.get("morph").editing(false);
     * }</pre>
     */
    public UIMorphComponent editing(boolean editing)
    {
        this.change("Editing");

        this.editing = editing;

        return this;
    }

    /**
     * Change camera's orbit position in the morph component. The default camera position (<code>0</code>,
     * <code>1</code>, <code>0</code>).
     *
     * <p>ProTip: you can enable UI debug option in Ctrl + 0 &gt; Mappet, you can position the morph
     * after running the script, right click somewhere within its frame, and click Copy camera
     * information... context menu item. It will copy the configuration of camera, which you can
     * paste into the code.</p>
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *
     *    // Set camera position
     *    uiContext.get("morph").position(0, 1, 0.5);
     * }</pre>
     */
    public UIMorphComponent position(float x, float y, float z)
    {
        this.change("Position");

        this.pos = new Vector3f(x, y, z);

        return this;
    }

    /**
     * Change camera orbit rotation in the morph component. The default camera rotation (<code>0</code>, <code>0</code>).
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *
     *    // Set camera rotation
     *    uiContext.get("morph").rotation(15, 0);
     * }</pre>
     */
    public UIMorphComponent rotation(float pitch, float yaw)
    {
        this.change("Rotation");

        this.rot = new Vector2f(pitch, yaw);

        return this;
    }

    /**
     * Change camera distance from camera orbit position in the morph component. The default
     * camera distance is <code>2</code>.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *
     *    // Set camera distance
     *    uiContext.get("morph").distance(4);
     * }</pre>
     */
    public UIMorphComponent distance(float distance)
    {
        this.change("Distance");

        this.distance = distance;

        return this;
    }

    /**
     * Change camera Field of View in the morph component. The default FOV is <code>70</code>.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *
     *    // Set camera FOV
     *    uiContext.get("morph").fov(50);
     * }</pre>
     */
    public UIMorphComponent fov(float fov)
    {
        this.change("Fov");

        this.fov = fov;

        return this;
    }

    /**
     * Set the morph viewport background color in ARGB ({@code 0xAARRGGBB})
     * format.
     *
     * <pre>{@code
     * ui.morph(morph).background(0xcc15181d).borderColor(0xff3a4150);
     * }</pre>
     *
     * @param color background ARGB color
     * @return this component
     */
    public UIMorphComponent background(int color)
    {
        this.change("Background");
        this.background = color;

        return this;
    }

    /**
     * Set the morph viewport background color while hovered.
     *
     * <pre>{@code
     * ui.morph(morph).background(0xcc15181d).hoverBackground(0xcc1d222b);
     * }</pre>
     *
     * @param color hover background ARGB color
     * @return this component
     */
    public UIMorphComponent hoverBackground(int color)
    {
        this.change("HoverBackground");
        this.hoverBackground = color;

        return this;
    }

    /**
     * Set the morph viewport background color while disabled.
     *
     * <pre>{@code
     * ui.morph(morph).background(0xcc15181d).disabledBackground(0xaa101216).enabled(false);
     * }</pre>
     *
     * @param color disabled background ARGB color
     * @return this component
     */
    public UIMorphComponent disabledBackground(int color)
    {
        this.change("DisabledBackground");
        this.disabledBackground = color;

        return this;
    }

    /**
     * Set the normal border color around the morph viewport in ARGB format.
     *
     * <pre>{@code
     * ui.morph(morph).borderColor(0xff3a4150).borderThickness(2);
     * }</pre>
     *
     * @param color normal border ARGB color
     * @return this component
     */
    public UIMorphComponent borderColor(int color)
    {
        this.change("BorderColor");
        this.borderColor = color;

        return this;
    }

    /**
     * Set the border color around the morph viewport while hovered.
     *
     * <pre>{@code
     * ui.morph(morph).borderColor(0xff3a4150).hoverBorderColor(0xff5a6578);
     * }</pre>
     *
     * @param color hover border ARGB color
     * @return this component
     */
    public UIMorphComponent hoverBorderColor(int color)
    {
        this.change("HoverBorderColor");
        this.hoverBorderColor = color;

        return this;
    }

    /**
     * Set the border color around the morph viewport while disabled.
     *
     * <pre>{@code
     * ui.morph(morph).borderColor(0xff3a4150).disabledBorderColor(0xff22252b).enabled(false);
     * }</pre>
     *
     * @param color disabled border ARGB color
     * @return this component
     */
    public UIMorphComponent disabledBorderColor(int color)
    {
        this.change("DisabledBorderColor");
        this.disabledBorderColor = color;

        return this;
    }

    /**
     * Set normal, hover and disabled border colors around the morph viewport
     * at once.
     *
     * <pre>{@code
     * ui.morph(morph).borderColors(0xff3a4150, 0xff5a6578, 0xff22252b);
     * }</pre>
     *
     * @param normal normal border ARGB color
     * @param hover hover border ARGB color
     * @param disabled disabled border ARGB color
     * @return this component
     */
    public UIMorphComponent borderColors(int normal, int hover, int disabled)
    {
        this.change("BorderColor", "HoverBorderColor", "DisabledBorderColor");
        this.borderColor = normal;
        this.hoverBorderColor = hover;
        this.disabledBorderColor = disabled;

        return this;
    }

    /**
     * Set the border thickness around the morph viewport in pixels. Values
     * below {@code 1} are clamped to {@code 1}.
     *
     * <pre>{@code
     * ui.morph(morph).borderColor(0xff3a4150).borderThickness(2);
     * }</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UIMorphComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");
        this.borderThickness = Math.max(1, thickness);

        return this;
    }

    /**
     * Set the corner radius of the morph viewport background and border in
     * pixels. Values are clamped to {@code 0..32}; zero draws square corners.
     *
     * <pre>{@code
     * ui.morph(morph).background(0xcc15181d).borderColor(0xff3a4150).radius(8);
     * }</pre>
     *
     * @param radius corner radius in pixels, clamped to {@code 0..32}
     * @return this component
     */
    public UIMorphComponent radius(int radius)
    {
        this.change("Radius");
        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    @Override
    @DiscardMethod
    protected int getDefaultUpdateDelay()
    {
        return UIComponent.DELAY;
    }

    /**
     * Create the underlying client-side morph preview element for the given
     * Minecraft client and UI context. This internal client method is called
     * when the UI screen is built and returns the configured morph widget
     * using this component's morph, camera position, rotation, distance, FOV
     * and editing flag.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var morph = ui.morph(mappet.createMorph('{Name:"blockbuster.alex"}')).id("morph");
     *
     *     morph.position(0, 1.5, 0).rotation(-11, 24).distance(4).fov(50);
     *     morph.rxy(0.5, 0.5).wh(160, 160).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var morph = ui.morph(mappet.createMorph('{Name:"blockbuster.alex"}')).id("morph");
     *
     *     morph.position(0, 1.5, 0).rotation(-11, 24).distance(4).fov(50);
     *     morph.rxy(0.5, 0.5).wh(160, 160).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param client Minecraft client instance
     * @param context UI context for the created element
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public Object create(Object client, UIContext context)
    {
        try
        {
            Class<?> renderer = Class.forName("mchorse.mappet.client.gui.utils.UIMorphComponentRenderer");

            return renderer.getMethod("create", UIMorphComponent.class, Object.class, UIContext.class).invoke(null, this, client, context);
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        try
        {
            Class<?> renderer = Class.forName("mchorse.mappet.client.gui.utils.UIMorphComponentRenderer");

            renderer.getMethod("applyProperty", UIMorphComponent.class, UIContext.class, String.class, Object.class)
                .invoke(null, this, context, key, element);
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }

    /**
     * Populate this component's default value into the UI data compound. If
     * this morph component has an ID, a copy of its current morph compound is
     * written under that ID so the handler script receives the morph when the
     * UI is opened with default data population enabled.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var morph = ui.morph(mappet.createMorph('{Name:"blockbuster.alex"}')).id("morph");
     *     var tag = mappet.createCompound();
     *
     *     morph.populateData(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var morph = ui.morph(mappet.createMorph('{Name:"blockbuster.alex"}')).id("morph");
     *     var tag = mappet.createCompound();
     *
     *     morph.populateData(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param tag NBT compound representing the UI data
     */
    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (!this.id.isEmpty())
        {
            tag.put(this.id, this.morph == null ? new NbtCompound() : this.morph.copy());
        }
    }

    /**
     * Serialize this morph component's properties into the given NBT compound,
     * writing the morph under the {@code "Morph"} key along with the
     * {@code "Editing"} flag, optional camera {@code "Position"},
     * {@code "Rotation"}, {@code "Distance"} and {@code "Fov"} settings and the
     * {@code "Radius"} corner radius. Used
     * internally when the UI is sent between the server and client or stored
     * in NBT.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var morph = ui.morph(mappet.createMorph('{Name:"blockbuster.alex"}')).id("morph");
     *
     *     // Morph, Editing, Position, Rotation, Distance and Fov are serialized with the component
     *     morph.position(0, 1.5, 0).rotation(-11, 24).distance(4).fov(50);
     *     morph.rxy(0.5, 0.5).wh(160, 160).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var morph = ui.morph(mappet.createMorph('{Name:"blockbuster.alex"}')).id("morph");
     *
     *     // Morph, Editing, Position, Rotation, Distance and Fov are serialized with the component
     *     morph.position(0, 1.5, 0).rotation(-11, 24).distance(4).fov(50);
     *     morph.rxy(0.5, 0.5).wh(160, 160).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param tag NBT compound to write this component's data into
     */
    @Override
    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        if (this.morph != null)
        {
            tag.put("Morph", this.morph);
        }

        tag.putBoolean("Editing", this.editing);

        if (this.pos != null)
        {
            NbtList pos = new NbtList();

            NBTUtils.writeFloatList(pos, this.pos);
            tag.put("Position", pos);
        }

        if (this.rot != null)
        {
            NbtList rot = new NbtList();
            Vector3f rotation = new Vector3f(this.rot.x, this.rot.y, 0);

            NBTUtils.writeFloatList(rot, rotation);
            tag.put("Rotation", rot);
        }

        tag.putFloat("Distance", this.distance);
        tag.putFloat("Fov", this.fov);

        if (this.background != null)
        {
            tag.putInt("Background", this.background);
        }
        if (this.hoverBackground != null)
        {
            tag.putInt("HoverBackground", this.hoverBackground);
        }
        if (this.disabledBackground != null)
        {
            tag.putInt("DisabledBackground", this.disabledBackground);
        }
        if (this.borderColor != null)
        {
            tag.putInt("BorderColor", this.borderColor);
        }
        if (this.hoverBorderColor != null)
        {
            tag.putInt("HoverBorderColor", this.hoverBorderColor);
        }
        if (this.disabledBorderColor != null)
        {
            tag.putInt("DisabledBorderColor", this.disabledBorderColor);
        }

        tag.putInt("BorderThickness", this.borderThickness);
        tag.putInt("Radius", this.radius);
    }

    /**
     * Deserialize this morph component's properties from the given NBT
     * compound, restoring the morph from the {@code "Morph"} key and its
     * {@code "Editing"}, {@code "Position"}, {@code "Rotation"},
     * {@code "Distance"}, {@code "Fov"} and {@code "Radius"} settings when
     * those keys are present.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var morph = ui.morph(mappet.createMorph('{Name:"blockbuster.alex"}')).id("morph");
     *     var tag = mappet.createCompound();
     *
     *     tag.setFloat("Distance", 5);
     *     tag.setFloat("Fov", 40);
     *     morph.deserializeNBT(tag.getNbtCompound());
     *     morph.rxy(0.5, 0.5).wh(160, 160).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var morph = ui.morph(mappet.createMorph('{Name:"blockbuster.alex"}')).id("morph");
     *     var tag = mappet.createCompound();
     *
     *     tag.setFloat("Distance", 5);
     *     tag.setFloat("Fov", 40);
     *     morph.deserializeNBT(tag.getNbtCompound());
     *     morph.rxy(0.5, 0.5).wh(160, 160).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param tag NBT compound to read this component's data from
     */
    @Override
    @DiscardMethod
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        if (tag.contains("Morph"))
        {
            this.morph = tag.getCompound("Morph");
        }

        if (tag.contains("Editing"))
        {
            this.editing = tag.getBoolean("Editing");
        }

        if (tag.contains("Position"))
        {
            Vector3f position = new Vector3f();

            NBTUtils.readFloatList(tag.getList("Position", Constants.NBT.TAG_FLOAT), position);

            this.pos = position;
        }

        if (tag.contains("Rotation"))
        {
            Vector3f rotation = new Vector3f();

            NBTUtils.readFloatList(tag.getList("Rotation", Constants.NBT.TAG_FLOAT), rotation);

            this.rot = new Vector2f(rotation.x, rotation.y);
        }

        if (tag.contains("Distance"))
        {
            this.distance = tag.getFloat("Distance");
        }

        if (tag.contains("Fov"))
        {
            this.fov = tag.getFloat("Fov");
        }

        if (tag.contains("Background"))
        {
            this.background = tag.getInt("Background");
        }
        if (tag.contains("HoverBackground"))
        {
            this.hoverBackground = tag.getInt("HoverBackground");
        }
        if (tag.contains("DisabledBackground"))
        {
            this.disabledBackground = tag.getInt("DisabledBackground");
        }
        if (tag.contains("BorderColor"))
        {
            this.borderColor = tag.getInt("BorderColor");
        }
        if (tag.contains("HoverBorderColor"))
        {
            this.hoverBorderColor = tag.getInt("HoverBorderColor");
        }
        if (tag.contains("DisabledBorderColor"))
        {
            this.disabledBorderColor = tag.getInt("DisabledBorderColor");
        }
        if (tag.contains("BorderThickness"))
        {
            this.borderThickness = Math.max(1, tag.getInt("BorderThickness"));
        }
        if (tag.contains("Radius"))
        {
            this.radius = Math.max(0, Math.min(32, tag.getInt("Radius")));
        }
    }
}
