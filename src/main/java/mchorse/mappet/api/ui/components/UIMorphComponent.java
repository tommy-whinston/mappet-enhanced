package mchorse.mappet.api.ui.components;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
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
            tag.put(this.id, this.morph.copy());
        }
    }

    /**
     * Serialize this morph component's properties into the given NBT compound,
     * writing the morph under the {@code "Morph"} key along with the
     * {@code "Editing"} flag and optional camera {@code "Position"},
     * {@code "Rotation"}, {@code "Distance"} and {@code "Fov"} settings. Used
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
    }

    /**
     * Deserialize this morph component's properties from the given NBT
     * compound, restoring the morph from the {@code "Morph"} key and its
     * {@code "Editing"}, {@code "Position"}, {@code "Rotation"},
     * {@code "Distance"} and {@code "Fov"} settings when those keys are present.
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
    }
}
