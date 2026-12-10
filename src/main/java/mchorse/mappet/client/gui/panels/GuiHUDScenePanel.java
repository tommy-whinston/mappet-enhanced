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
import mchorse.mclib.client.gui.framework.elements.GuiCollapseSection;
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
    public GuiCollapseSection globalSection;
    public GuiNestedEdit morph;
    public GuiToggleElement followGuiScale;
    public GuiToggleElement followGuiScaleOverride;
    public GuiTrackpadElement expire;
    public GuiToggleElement expireOverride;
    public GuiHUDMorphTransformations transformations;

    public GuiTrackpadElement fov;
    public GuiToggleElement hide;
    public GuiToggleElement global;
    public GuiToggleElement globalFollowGuiScale;
    public GuiTrackpadElement globalExpire;
    public GuiTrackpadElement globalScale;
    public GuiTrackpadElement globalOffsetX;
    public GuiTrackpadElement globalOffsetY;
    public GuiTrackpadElement globalOffsetZ;

    private HUDStage stage = new HUDStage(true);
    private HUDMorph current;

    private boolean editing;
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
        this.followGuiScaleOverride = new GuiToggleElement(mc, IKey.lang("mappet.gui.huds.override"), (b) ->
        {
            this.current.followGuiScaleOverride = b.isToggled();

            if (b.isToggled() && this.current.followGuiScale && this.current.referenceGuiScale <= 0)
            {
                this.current.referenceGuiScale = (int) this.mc.getWindow().getScaleFactor();
            }

            this.updateFollowControl();
        });
        this.followGuiScaleOverride.tooltip(IKey.lang("mappet.gui.huds.override.tooltip"));
        this.expire = new GuiTrackpadElement(mc, (v) -> this.current.expire = v.intValue());
        this.expire.limit(0).integer();
        this.expireOverride = new GuiToggleElement(mc, IKey.lang("mappet.gui.huds.override"), (b) ->
        {
            this.current.expireOverride = b.isToggled();
            this.updateExpireControl();
        });
        this.expireOverride.tooltip(IKey.lang("mappet.gui.huds.override.tooltip"));
        this.transformations = new GuiHUDMorphTransformations(mc);
        this.column = Elements.column(mc, 5, 10);
        this.globalSection = new GuiCollapseSection(mc, IKey.lang("mappet.gui.huds.global_section"));

        this.fov = new GuiTrackpadElement(mc, (v) -> this.data.fov = v.floatValue());
        this.fov.limit(0, 180);
        this.hide = new GuiToggleElement(mc, IKey.lang("mappet.gui.huds.hide"), (b) -> this.data.hide = b.isToggled());
        this.global = new GuiToggleElement(mc, IKey.lang("mappet.gui.huds.global"), (b) -> this.data.global = b.isToggled());
        this.globalFollowGuiScale = new GuiToggleElement(mc, IKey.lang("mappet.gui.huds.follow_gui_scale_all"), (b) ->
        {
            this.data.globalFollowGuiScale = b.isToggled();

            if (b.isToggled())
            {
                this.data.globalReferenceGuiScale = (int) this.mc.getWindow().getScaleFactor();
            }

            this.updateFollowControl();
        });
        this.globalExpire = new GuiTrackpadElement(mc, (v) ->
        {
            this.data.globalExpire = v.intValue();
            this.updateExpireControl();
        });
        this.globalExpire.limit(0).integer();
        this.globalScale = new GuiTrackpadElement(mc, (v) -> this.data.globalScale = v.floatValue());
        this.globalScale.limit(0.1, 10);
        this.globalOffsetX = new GuiTrackpadElement(mc, (v) -> this.data.globalOffset.x = v.floatValue());
        this.globalOffsetX.limit(-10, 10);
        this.globalOffsetY = new GuiTrackpadElement(mc, (v) -> this.data.globalOffset.y = v.floatValue());
        this.globalOffsetY.limit(-10, 10);
        this.globalOffsetZ = new GuiTrackpadElement(mc, (v) -> this.data.globalOffset.z = v.floatValue());
        this.globalOffsetZ.limit(-10, 10);
        this.globalOffsetX.tooltip(IKey.str("X"));
        this.globalOffsetY.tooltip(IKey.str("Y"));
        this.globalOffsetZ.tooltip(IKey.str("Z"));

        this.morphs.flex().relative(this.editor);
        this.column.flex().relative(this).y(1F).w(130).anchorY(1F);
        this.globalSection.flex().relative(this).y(30).w(130);
        this.transformations.flex().relative(dashboard.root).x(0.5F).y(1F, -10).wh(190, 70).anchor(0.5F, 1F);

        this.column.add(this.morph, this.followGuiScale, this.followGuiScaleOverride, Elements.label(IKey.lang("mappet.gui.huds.expire")).marginTop(12), this.expire, this.expireOverride);
        this.globalSection.addFields(Elements.label(IKey.lang("mappet.gui.huds.fov")).marginTop(8), this.fov, this.hide, this.global, this.globalFollowGuiScale);
        this.globalSection.addFields(Elements.label(IKey.lang("mappet.gui.huds.expire_all")).marginTop(12), this.globalExpire);
        this.globalSection.addFields(Elements.label(IKey.lang("mappet.gui.huds.global_scale")).marginTop(12), this.globalScale);
        this.globalSection.addFields(Elements.label(IKey.lang("mappet.gui.huds.global_offset")).marginTop(12), Elements.row(mc, 3, this.globalOffsetX, this.globalOffsetY, this.globalOffsetZ));
        this.add(this.column, this.globalSection);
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
            this.globalSection.flex().relative(this).x(1F, -140).y(30).w(130);
        }
        else
        {
            this.column.flex().relative(this).x(10).y(1F).w(130).anchorY(1F);
            this.globalSection.flex().relative(this).x(10).y(30).w(130);
        }

        this.column.resize();
        this.globalSection.resize();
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
        this.column.setVisible(data != null);
        this.globalSection.setVisible(data != null);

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
            this.globalFollowGuiScale.toggled(data.globalFollowGuiScale);
            this.globalExpire.setValue(data.globalExpire);
            this.globalScale.setValue(data.globalScale);
            this.globalOffsetX.setValue(data.globalOffset.x);
            this.globalOffsetY.setValue(data.globalOffset.y);
            this.globalOffsetZ.setValue(data.globalOffset.z);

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

        if (this.column.isVisible())
        {
            this.column.resize();
        }

        if (current != null)
        {
            if (current.followGuiScaleOverride && current.followGuiScale && current.referenceGuiScale <= 0)
            {
                current.referenceGuiScale = (int) this.mc.getWindow().getScaleFactor();
            }

            this.morph.setMorph(current.morph.get());
            this.followGuiScaleOverride.toggled(current.followGuiScaleOverride);
            this.expireOverride.toggled(current.expireOverride);
            this.updateFollowControl();
            this.updateExpireControl();
            this.transformations.setMorph(current);
        }
    }

    private void updateFollowControl()
    {
        if (this.current == null || this.data == null)
        {
            return;
        }

        boolean override = this.current.followGuiScaleOverride;

        this.followGuiScale.setEnabled(override);
        this.followGuiScale.toggled(override ? this.current.followGuiScale : this.data.globalFollowGuiScale);
    }

    private void updateExpireControl()
    {
        if (this.current == null || this.data == null)
        {
            return;
        }

        boolean override = this.current.expireOverride;

        this.expire.setEnabled(override);
        this.expire.setValue(override ? this.current.expire : this.data.globalExpire);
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
            boolean global = this.globalSection.isVisible() && this.globalSection.area.isInside(context);
            boolean transformations = this.transformations.isVisible() && this.transformations.area.isInside(context);

            if (column || global || transformations)
            {
                this.beginEditing(column, global);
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
        return this.hasFocusedField(this.column) || this.hasFocusedField(this.globalSection) || this.hasFocusedField(this.transformations);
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
     * While a control is being dragged or typed into, hide the dashboard
     * panels so the whole screen (and all of its corners) is visible. The
     * active control group stays on screen until editing ends.
     */
    private void beginEditing(boolean keepColumn, boolean keepGlobal)
    {
        if (this.editing)
        {
            return;
        }

        this.editing = true;
        this.editingSidebarWasVisible = this.sidebar.isVisible();

        this.sidebar.setVisible(false);
        this.iconBar.setVisible(false);
        this.dashboard.panels.buttons.setVisible(false);
        this.morphs.setVisible(false);
        this.column.setVisible(keepColumn);
        this.globalSection.setVisible(keepGlobal);
        this.transformations.setVisible(!keepColumn && !keepGlobal && this.current != null);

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
        this.globalSection.setVisible(this.data != null);
        this.transformations.setVisible(this.current != null);

        if (this.column.isVisible())
        {
            this.column.resize();
        }

        if (this.globalSection.isVisible())
        {
            this.globalSection.resize();
        }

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
