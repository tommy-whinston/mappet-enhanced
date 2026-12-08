package mchorse.mappet.client.gui.utils;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.components.UIMorphComponent;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.gui.utils.GuiMorphRenderer;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTrackpadElement;
import mchorse.mclib.client.gui.utils.GuiUtils;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.client.gui.creative.GuiNestedEdit;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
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
        GuiMorphRenderer renderer = new GuiMorphRenderer(mc);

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

        if (key.equals("Morph"))
        {
            renderer.morph.set(MorphManager.INSTANCE.morphFromNBT(component.morph));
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
}
