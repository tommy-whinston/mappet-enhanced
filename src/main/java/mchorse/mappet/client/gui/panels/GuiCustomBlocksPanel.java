package mchorse.mappet.client.gui.panels;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.utils.ContentType;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.gui.triggers.GuiTriggerElement;
import mchorse.mappet.client.gui.utils.GuiVecPosElement;
import mchorse.mappet.client.gui.utils.overlays.GuiBlockTextureOverlayPanel;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlay;
import mchorse.mappet.client.gui.utils.overlays.GuiSoundOverlayPanel;
import mchorse.mappet.client.gui.utils.overlays.GuiStringOverlayPanel;
import mchorse.mappet.client.renders.block.CustomBlockTextures;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.GuiScrollElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTrackpadElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

/** Editor for custom block definitions stored in config/mappet/blocks. */
public class GuiCustomBlocksPanel extends GuiMappetDashboardPanel<CustomBlockData>
{
    public GuiTextElement name;
    public GuiButtonElement model;
    public GuiButtonElement[] textures = new GuiButtonElement[6];
    public GuiTrackpadElement hardness;
    public GuiTrackpadElement resistance;
    public GuiTrackpadElement luminance;
    public GuiButtonElement sound;
    public GuiToggleElement collidable;
    public GuiToggleElement dropsSelf;
    public GuiToggleElement customHitbox;
    public GuiVecPosElement hitboxPos1;
    public GuiVecPosElement hitboxPos2;
    public GuiTriggerElement triggerPlace;
    public GuiTriggerElement triggerBreak;
    public GuiTriggerElement triggerInteract;
    public GuiTriggerElement triggerClick;

    public GuiCustomBlocksPanel(MinecraftClient mc, GuiMappetDashboard dashboard)
    {
        super(mc, dashboard);

        this.namesList.setFileIcon(Icons.BLOCK);

        this.name = new GuiTextElement(mc, 1000, (text) -> {
            if (this.data != null)
            {
                this.data.name = text;
            }
        });
        this.model = new GuiButtonElement(mc, IKey.str(""), (b) -> this.openModelPicker());
        this.model.tooltip(IKey.lang("mappet.gui.blocks.model_tooltip"));

        for (Direction side : Direction.values())
        {
            final Direction face = side;
            GuiButtonElement button = new GuiButtonElement(mc, IKey.str(""), (b) -> this.openTexturePicker(face));

            this.textures[side.getId()] = button;
        }

        this.hardness = new GuiTrackpadElement(mc, (v) -> {
            if (this.data != null)
            {
                this.data.hardness = Math.max(0D, v);
            }
        });
        this.hardness.limit(0);
        this.resistance = new GuiTrackpadElement(mc, (v) -> {
            if (this.data != null)
            {
                this.data.resistance = Math.max(0D, v);
            }
        });
        this.resistance.limit(0);
        this.luminance = new GuiTrackpadElement(mc, (v) -> {
            if (this.data != null)
            {
                this.data.luminance = Math.max(0, Math.min(15, v.intValue()));
            }
        });
        this.luminance.limit(0, 15).integer();

        this.sound = new GuiButtonElement(mc, IKey.str(""), (b) -> this.openSoundPicker());
        this.collidable = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.collidable"), (b) -> {
            if (this.data != null)
            {
                this.data.collidable = b.isToggled();
            }
        });
        this.dropsSelf = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.drops_self"), (b) -> {
            if (this.data != null)
            {
                this.data.dropsSelf = b.isToggled();
            }
        });
        this.customHitbox = new GuiToggleElement(mc, IKey.lang("mappet.gui.facade.hitbox_custom"), (b) -> {
            if (this.data != null)
            {
                this.data.customHitbox = b.isToggled();
            }
        });
        this.hitboxPos1 = new GuiVecPosElement(mc, (pos) -> {
            if (this.data != null)
            {
                this.data.hitboxPos1 = clamp(pos);
            }
        });
        this.hitboxPos2 = new GuiVecPosElement(mc, (pos) -> {
            if (this.data != null)
            {
                this.data.hitboxPos2 = clamp(pos);
            }
        });
        this.sanitizeHitbox(this.hitboxPos1);
        this.sanitizeHitbox(this.hitboxPos2);

        this.triggerPlace = new GuiTriggerElement(mc);
        this.triggerBreak = new GuiTriggerElement(mc);
        this.triggerInteract = new GuiTriggerElement(mc);
        this.triggerClick = new GuiTriggerElement(mc);

        GuiElement left = new GuiElement(mc);
        left.flex().w(0.5F, -5).column(4).vertical().stretch();
        left.add(Elements.label(IKey.lang("mappet.gui.blocks.name")), this.name);
        left.add(Elements.label(IKey.lang("mappet.gui.blocks.model")).marginTop(10), this.model);

        GuiElement properties = new GuiElement(mc);
        properties.flex().column(4).vertical().stretch();
        properties.add(Elements.label(IKey.lang("mappet.gui.blocks.properties")).background());
        properties.add(Elements.label(IKey.lang("mappet.gui.blocks.hardness")).marginTop(6), this.hardness);
        properties.add(Elements.label(IKey.lang("mappet.gui.blocks.resistance")).marginTop(6), this.resistance);
        properties.add(Elements.label(IKey.lang("mappet.gui.blocks.luminance")).marginTop(6), this.luminance);
        properties.add(Elements.label(IKey.lang("mappet.gui.blocks.sound")).marginTop(6), this.sound);
        properties.add(this.collidable.marginTop(2), this.dropsSelf);

        GuiElement hitbox = new GuiElement(mc);
        hitbox.flex().column(4).vertical().stretch();
        hitbox.add(Elements.label(IKey.lang("mappet.gui.facade.hitbox_section")).background());
        hitbox.add(this.customHitbox.marginTop(4));
        hitbox.add(Elements.label(IKey.lang("mappet.gui.facade.hitbox_pos1")), this.hitboxPos1);
        hitbox.add(Elements.label(IKey.lang("mappet.gui.facade.hitbox_pos2")), this.hitboxPos2);

        GuiElement events = new GuiElement(mc);
        events.flex().column(4).vertical().stretch();
        events.add(Elements.label(IKey.lang("mappet.gui.facade.events_section")).background());
        events.add(Elements.label(IKey.lang("mappet.gui.facade.trigger_place")).marginTop(4), this.triggerPlace);
        events.add(Elements.label(IKey.lang("mappet.gui.facade.trigger_break")).marginTop(4), this.triggerBreak);
        events.add(Elements.label(IKey.lang("mappet.gui.facade.trigger_interact")).marginTop(4), this.triggerInteract);
        events.add(Elements.label(IKey.lang("mappet.gui.facade.trigger_click")).marginTop(4), this.triggerClick);

        GuiElement textures = new GuiElement(mc);
        textures.flex().w(0.5F, -5).column(4).vertical().stretch();
        textures.add(Elements.label(IKey.lang("mappet.gui.blocks.textures")).background());

        for (Direction side : Direction.values())
        {
            textures.add(this.textures[side.getId()]);
        }

        GuiElement columns = new GuiElement(mc);
        columns.flex().row(10);
        columns.add(left, textures);

        GuiScrollElement scroll = this.createScrollEditor();
        scroll.add(columns);
        scroll.add(properties.marginTop(10));
        scroll.add(hitbox.marginTop(10));
        scroll.add(events.marginTop(10));

        this.editor.add(scroll);

        this.fill(null);
    }

    private static Vec3d clamp(Vec3d pos)
    {
        return new Vec3d(clamp01(pos.x), clamp01(pos.y), clamp01(pos.z));
    }

    private static double clamp01(double value)
    {
        return Math.max(0D, Math.min(1D, value));
    }

    private void sanitizeHitbox(GuiVecPosElement element)
    {
        element.clamp(Vec3d.ZERO, new Vec3d(1, 1, 1));
        element.x.normal = 0.05;
        element.x.increment = 0.05;
        element.y.normal = 0.05;
        element.y.increment = 0.05;
        element.z.normal = 0.05;
        element.z.increment = 0.05;
        element.context(null);
    }

    private void openModelPicker()
    {
        if (this.data == null)
        {
            return;
        }

        GuiStringOverlayPanel overlay = new GuiStringOverlayPanel(this.mc, IKey.lang("mappet.gui.blocks.model_picker"),
            true, CustomBlockTextures.getModels(), (value) -> {
                this.data.model = value == null ? "" : value;
                this.updateModelButton();
            });

        overlay.set(this.data.model);
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.7F);
    }

    private void openTexturePicker(Direction side)
    {
        if (this.data == null)
        {
            return;
        }

        String current = this.data.getTexture(side);
        Identifier selected = current == null || current.isEmpty() ? null : Identifier.tryParse(current);
        GuiBlockTextureOverlayPanel overlay = new GuiBlockTextureOverlayPanel(this.mc, (texture) -> {
            this.data.setTexture(side, texture == null ? "" : texture.toString());
            this.updateTextureButton(side);
        });

        overlay.set(selected);
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.8F);
    }

    private void openSoundPicker()
    {
        if (this.data == null)
        {
            return;
        }

        Identifier selected = this.data.sound == null || this.data.sound.isEmpty() ? null : Identifier.tryParse(this.data.sound);
        GuiSoundOverlayPanel overlay = new GuiSoundOverlayPanel(this.mc, (sound) -> {
            this.data.sound = sound == null ? "" : sound.toString();
            this.updateSoundButton();
        });

        overlay.set(selected);
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.85F);
    }

    private void updateModelButton()
    {
        String model = this.data == null ? "" : this.data.model;

        this.model.label = IKey.format("mappet.gui.blocks.model_button",
            model == null || model.isEmpty() ? I18n.translate("mappet.gui.blocks.no_model") : model);
    }

    private void updateTextureButton(Direction side)
    {
        String texture = this.data == null ? "" : this.data.getTexture(side);
        String value = texture == null || texture.isEmpty() ? I18n.translate("mappet.gui.blocks.texture_none") : texture;

        this.textures[side.getId()].label = IKey.format("mappet.gui.blocks.texture_button",
            I18n.translate("mappet.direction." + side.getName()), value);
    }

    private void updateSoundButton()
    {
        String sound = this.data == null ? "" : this.data.sound;

        this.sound.label = IKey.format("mappet.gui.blocks.sound_button",
            sound == null || sound.isEmpty() ? I18n.translate("mappet.gui.blocks.sound_auto") : sound);
    }

    @Override
    public ContentType getType()
    {
        return ContentType.BLOCKS;
    }

    @Override
    public String getTitle()
    {
        return "mappet.gui.panels.blocks";
    }

    @Override
    protected void fillDefaultData(CustomBlockData data)
    {
        String id = data.getId();
        int slash = id.lastIndexOf('/');

        data.name = slash >= 0 ? id.substring(slash + 1) : id;
    }

    @Override
    public void fill(CustomBlockData data, boolean allowed)
    {
        super.fill(data, allowed);

        this.editor.setVisible(data != null);

        if (data != null)
        {
            this.name.setText(data.name == null ? "" : data.name);
            this.hardness.setValue(data.hardness);
            this.resistance.setValue(data.resistance);
            this.luminance.setValue(data.luminance);
            this.collidable.toggled(data.collidable);
            this.dropsSelf.toggled(data.dropsSelf);
            this.customHitbox.toggled(data.customHitbox);
            this.hitboxPos1.set(data.hitboxPos1);
            this.hitboxPos2.set(data.hitboxPos2);
            this.triggerPlace.set(data.triggerPlace);
            this.triggerBreak.set(data.triggerBreak);
            this.triggerInteract.set(data.triggerInteract);
            this.triggerClick.set(data.triggerClick);
            this.updateModelButton();
            this.updateSoundButton();

            for (Direction side : Direction.values())
            {
                this.updateTextureButton(side);
            }
        }

        this.resize();
    }

    @Override
    public void draw(GuiContext context)
    {
        super.draw(context);

        if (!this.editor.isVisible())
        {
            int w = this.editor.area.w / 2;
            int x = this.editor.area.mx() - w / 2;

            GuiDraw.drawMultiText(this.font, I18n.translate("mappet.gui.blocks.info.empty"), x, this.area.my(),
                0xffffff, w, 12, 0.5F, 0.5F);
        }
    }
}
