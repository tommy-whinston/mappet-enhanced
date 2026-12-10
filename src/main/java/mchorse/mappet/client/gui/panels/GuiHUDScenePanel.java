package mchorse.mappet.client.gui.panels;

import mchorse.mappet.api.huds.HUDMorph;
import mchorse.mappet.api.huds.HUDScene;
import mchorse.mappet.api.huds.HUDStage;
import mchorse.mappet.api.utils.ContentType;
import mchorse.mappet.client.RenderingHandler;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.gui.huds.GuiHUDMorphTransformations;
import mchorse.mappet.client.gui.huds.GuiHUDMorphsOverlayPanel;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlay;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.IGuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiBaseTextElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTrackpadElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.GuiUtils;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.utils.ColorUtils;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.client.gui.creative.GuiNestedEdit;
import net.minecraft.client.MinecraftClient;

public class GuiHUDScenePanel extends GuiMappetDashboardPanel<HUDScene>
{
    public GuiIconElement morphs;
    public GuiElement column;
    public GuiNestedEdit morph;
    public GuiToggleElement followGuiScale;
    public GuiTrackpadElement expire;
    public GuiHUDMorphTransformations transformations;

    public GuiTrackpadElement fov;
    public GuiToggleElement hide;
    public GuiToggleElement global;

    private HUDStage stage = new HUDStage(true);
    private HUDMorph current;

    private boolean editing;
    private boolean editingColumn;
    private boolean editingSidebarWasVisible;

    public GuiHUDScenePanel(MinecraftClient mc, GuiMappetDashboard dashboard)
    {
        super(mc, dashboard);

        this.namesList.setFileIcon(Icons.POSE);

        this.morphs = new GuiIconElement(mc, Icons.MORE, (b) -> this.openMorphs());
        this.morph = new GuiNestedEdit(mc, this::openMorphMenu);
        this.followGuiScale = new GuiToggleElement(mc, IKey.lang("mappet.gui.huds.follow_gui_scale"), (b) ->
        {
            this.current.followGuiScale = b.isToggled();

            if (b.isToggled())
            {
                this.current.referenceGuiScale = (int) this.mc.getWindow().getScaleFactor();
            }
        });
        this.expire = new GuiTrackpadElement(mc, (v) -> this.current.expire = v.intValue());
        this.expire.limit(0).integer();
        this.transformations = new GuiHUDMorphTransformations(mc);
        this.column = Elements.column(mc, 5, 10);

        this.fov = new GuiTrackpadElement(mc, (v) -> this.data.fov = v.floatValue());
        this.fov.limit(0, 180);
        this.hide = new GuiToggleElement(mc, IKey.lang("mappet.gui.huds.hide"), (b) -> this.data.hide = b.isToggled());
        this.global = new GuiToggleElement(mc, IKey.lang("mappet.gui.huds.global"), (b) -> this.data.global = b.isToggled());

        this.morphs.flex().relative(this.editor);
        this.column.flex().relative(this).y(1F).w(130).anchorY(1F);
        this.transformations.flex().relative(dashboard.root).x(0.5F).y(1F, -10).wh(190, 70).anchor(0.5F, 1F);

        this.column.add(this.morph, this.followGuiScale, Elements.label(IKey.lang("mappet.gui.huds.expire")).marginTop(12), this.expire);
        this.column.add(Elements.label(IKey.lang("mappet.gui.huds.fov")).marginTop(12), this.fov, this.hide, this.global);
        this.add(this.column);
        this.editor.add(this.transformations, this.morphs);

        this.fill(null);
        this.layoutColumn();
    }

    @Override
    protected void applySidebarSide()
    {
        super.applySidebarSide();

        this.layoutColumn();
    }

    private void layoutColumn()
    {
        if (this.column == null)
        {
            return;
        }

        if (this.isSidebarLeft())
        {
            this.column.flex().relative(this).x(1F, -140).y(1F).w(130).anchorY(1F);
        }
        else
        {
            this.column.flex().relative(this).x(10).y(1F).w(130).anchorY(1F);
        }

        this.column.resize();
    }

    private void openMorphs()
    {
        GuiHUDMorphsOverlayPanel overlay = new GuiHUDMorphsOverlayPanel(this.mc, this.data, this::pickMorph);

        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay.set(this.current), 0.4F, 0.6F);
    }

    private void openMorphMenu(boolean editing)
    {
        GuiMappetDashboard.get(this.mc).openMorphMenu(this.getParentContainer(), editing, this.current.morph.get(), this::setMorph);
    }

    private void setMorph(AbstractMorph morph)
    {
        morph = MorphUtils.copy(morph);

        this.current.morph.setDirect(morph);
        this.morph.setMorph(morph);
    }

    @Override
    public boolean needsBackground()
    {
        return false;
    }

    @Override
    protected boolean drawsPanelBackground()
    {
        return false;
    }

    @Override
    public ContentType getType()
    {
        return ContentType.HUDS;
    }

    @Override
    public String getTitle()
    {
        return "mappet.gui.panels.huds";
    }

    @Override
    public void fill(HUDScene data, boolean allowed)
    {
        super.fill(data, allowed);

        this.editor.setVisible(data != null);

        if (data != null)
        {
            /* Keep the virtual canvas the scene was authored on. Re-authoring
             * it on every open moved 3D morphs when the window aspect or GUI
             * scale changed. Only brand new (or pre-1.4) scenes capture it. */
            if (data.referenceWidth <= 0 || data.referenceHeight <= 0)
            {
                data.referenceWidth = this.mc.getWindow().getScaledWidth();
                data.referenceHeight = this.mc.getWindow().getScaledHeight();
            }

            this.stage.reset();
            this.stage.scenes.put(data.getId(), data);

            this.fov.setValue(data.fov);
            this.hide.toggled(data.hide);
            this.global.toggled(data.global);

            this.pickMorph(this.data.morphs.isEmpty() ? null : this.data.morphs.get(0));
        }
        else
        {
            this.pickMorph(null);
        }
    }

    private void pickMorph(HUDMorph current)
    {
        this.current = current;

        this.column.setVisible(current != null);
        this.transformations.setVisible(current != null);

        if (current != null)
        {
            if (current.followGuiScale && current.referenceGuiScale <= 0)
            {
                current.referenceGuiScale = (int) this.mc.getWindow().getScaleFactor();
            }

            this.morph.setMorph(current.morph.get());
            this.followGuiScale.toggled(current.followGuiScale);
            this.expire.setValue(current.expire);
            this.transformations.setMorph(current);
        }
    }

    public boolean isEditing()
    {
        return this.editing;
    }

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        boolean handled = super.mouseClicked(context);

        if (!this.editing && context.mouseButton == 0)
        {
            boolean column = this.column.isVisible() && this.column.area.isInside(context);
            boolean transformations = this.transformations.isVisible() && this.transformations.area.isInside(context);

            if (column || transformations)
            {
                this.beginEditing(column);
            }
        }

        return handled;
    }

    @Override
    public void mouseReleased(GuiContext context)
    {
        super.mouseReleased(context);

        if (this.editing && !this.hasFocusedField())
        {
            this.endEditing();
        }
    }

    @Override
    public boolean keyTyped(GuiContext context)
    {
        boolean handled = super.keyTyped(context);

        if (this.editing)
        {
            if (context.keyCode == 28 && !GuiUtils.isAltKeyDown())
            {
                context.unfocus();
                this.endEditing();
            }
            else if (!this.hasFocusedField())
            {
                this.endEditing();
            }
        }

        return handled;
    }

    /**
     * Whether one of the editor's trackpad fields is focused. While a field is
     * focused the dashboard panels stay hidden, so the user can type a value
     * and still see the whole screen, not only while dragging.
     */
    private boolean hasFocusedField()
    {
        return this.hasFocusedField(this.column) || this.hasFocusedField(this.transformations);
    }

    private boolean hasFocusedField(GuiElement element)
    {
        for (IGuiElement child : element.getChildren())
        {
            if (child instanceof GuiBaseTextElement && ((GuiBaseTextElement) child).isFocused())
            {
                return true;
            }

            if (child instanceof GuiElement && this.hasFocusedField((GuiElement) child))
            {
                return true;
            }
        }

        return false;
    }

    /**
     * While a control is being dragged, hide the dashboard panels so the whole
     * screen (and all of its corners) is visible. The active control group
     * stays on screen until the mouse is released.
     */
    private void beginEditing(boolean keepColumn)
    {
        if (this.editing)
        {
            return;
        }

        this.editing = true;
        this.editingColumn = keepColumn;
        this.editingSidebarWasVisible = this.sidebar.isVisible();

        this.sidebar.setVisible(false);
        this.iconBar.setVisible(false);
        this.dashboard.panels.buttons.setVisible(false);
        this.morphs.setVisible(false);
        this.column.setVisible(keepColumn);
        this.transformations.setVisible(!keepColumn && this.current != null);

        this.applySidebarSide();
    }

    private void endEditing()
    {
        if (!this.editing)
        {
            return;
        }

        this.editing = false;
        this.sidebar.setVisible(this.editingSidebarWasVisible);
        this.iconBar.setVisible(true);
        this.dashboard.panels.buttons.setVisible(true);
        this.morphs.setVisible(true);
        this.column.setVisible(this.current != null);
        this.transformations.setVisible(this.current != null);

        this.applySidebarSide();
    }

    @Override
    public void appear()
    {
        super.appear();

        RenderingHandler.currentStage = this.stage;
    }

    @Override
    public void disappear()
    {
        this.endEditing();

        super.disappear();

        RenderingHandler.currentStage = null;
    }

    @Override
    public void draw(GuiContext context)
    {
        if (this.editor.isVisible() && this.current != null && !this.current.morph.isEmpty() && !this.editing)
        {
            GuiDraw.drawTextBackground(this.font, this.current.morph.get().getDisplayName(), this.morphs.area.ex() + 3, this.morphs.area.my() - 4, 0xffffff, ColorUtils.HALF_BLACK, 2);
        }

        super.draw(context);
    }
}
