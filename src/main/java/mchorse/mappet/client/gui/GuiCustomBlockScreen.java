package mchorse.mappet.client.gui;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.blocks.CustomContentHelper;
import mchorse.mappet.client.gui.elements.GuiFacadeCubeElement;
import mchorse.mappet.client.gui.elements.GuiFacadeTextureElement;
import mchorse.mappet.client.gui.elements.GuiFacadeUi;
import mchorse.mappet.client.gui.triggers.GuiTriggerElement;
import mchorse.mappet.client.gui.utils.GuiVecPosElement;
import mchorse.mappet.client.gui.utils.overlays.GuiBlockTextureOverlayPanel;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlay;
import mchorse.mappet.client.gui.utils.overlays.GuiSoundOverlayPanel;
import mchorse.mappet.client.gui.utils.overlays.GuiStringOverlayPanel;
import mchorse.mappet.client.renders.block.CustomBlockTextures;
import mchorse.mappet.tile.TileFacade;
import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTrackpadElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.framework.elements.utils.GuiLabel;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.List;

/**
 * Fullscreen custom block editor in the same style as the texture block menu:
 * draggable 3D preview on the left, material/settings in the middle and
 * events/hitbox on the right.
 */
public class GuiCustomBlockScreen extends GuiBase
{
    private static final String[] TRIGGER_LABELS = {
        "mappet.gui.facade.trigger_place", "mappet.gui.facade.trigger_break",
        "mappet.gui.facade.trigger_interact", "mappet.gui.facade.trigger_click"
    };

    private final CustomBlockData data;
    private final Runnable onClose;
    private boolean closed;

    private Direction targetSide = Direction.NORTH;
    private Identifier selectedTexture;
    private Identifier selectedSound;

    private final GuiFacadeCubeElement cube;
    private final GuiFacadeTextureElement materialPreview;

    private final GuiElement frame;
    private final GuiElement leftBox;
    private final GuiElement right;
    private final GuiElement eventsBox;
    private final GuiElement materialRow;
    private final GuiElement materialButtonsRow;

    private final GuiLabel titleLabel;
    private final GuiLabel nameLabel;
    private final GuiLabel modelLabel;
    private final GuiLabel materialHeader;
    private final GuiLabel materialNameLabel;
    private final GuiLabel propertiesHeader;
    private final GuiLabel hardnessLabel;
    private final GuiLabel resistanceLabel;
    private final GuiLabel luminanceLabel;
    private final GuiLabel soundHeader;
    private final GuiLabel eventsHeader;
    private final GuiLabel hitboxHeader;
    private final GuiLabel hitboxPos1Label;
    private final GuiLabel hitboxPos2Label;
    private final GuiLabel[] triggerLabels = new GuiLabel[TRIGGER_LABELS.length];

    private final GuiTextElement name;
    private final GuiButtonElement modelButton;
    private final GuiButtonElement textureButton;
    private final GuiButtonElement clearButton;
    private final GuiButtonElement soundButton;
    private final GuiIconElement playButton;
    private final GuiIconElement closeIcon;
    private final GuiTrackpadElement hardness;
    private final GuiTrackpadElement resistance;
    private final GuiTrackpadElement luminance;
    private final GuiToggleElement collidableToggle;
    private final GuiToggleElement dropsSelfToggle;
    private final GuiToggleElement hitboxToggle;
    private final GuiVecPosElement hitboxPos1;
    private final GuiVecPosElement hitboxPos2;
    private final GuiTriggerElement[] triggerElements = new GuiTriggerElement[TRIGGER_LABELS.length];
    private final GuiButtonElement applyButton;
    private final GuiButtonElement applyAllButton;
    private final GuiButtonElement doneButton;

    public GuiCustomBlockScreen(CustomBlockData data, boolean canEdit, Runnable onClose)
    {
        super();
        this.data = data;
        this.onClose = onClose;

        MinecraftClient mc = MinecraftClient.getInstance();
        int headerBackground = 0x88000000 | (McLib.primaryColor.get() & 0xffffff);

        this.selectedTexture = this.getFaceTexture(this.targetSide);
        this.selectedSound = this.data.sound == null || this.data.sound.isEmpty()
            ? null : Identifier.tryParse(this.data.sound);

        this.cube = new GuiFacadeCubeElement(mc, (side, part) -> this.selectFace(side),
            this::previewParts);
        this.cube.focusInitial(this.targetSide);

        this.materialPreview = new GuiFacadeTextureElement(mc,
            () -> Blocks.AIR.getDefaultState(), () -> this.selectedTexture, () -> this.targetSide);

        this.name = new GuiTextElement(mc, 1000, text -> {
            this.data.name = text;
            this.updateTitle();
        });

        this.modelButton = new GuiButtonElement(mc, IKey.str(""), b -> this.openModelPicker());
        this.modelButton.tooltip(IKey.lang("mappet.gui.blocks.model_tooltip"));

        this.textureButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.texture"),
            b -> this.openTexturePicker());
        this.textureButton.tooltip(IKey.lang("mappet.gui.facade.texture_tooltip"));

        this.clearButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.clear_face"),
            b -> this.clearFace());

        this.soundButton = new GuiButtonElement(mc, this.soundButtonLabel(), b -> this.openSoundPicker());
        this.soundButton.tooltip(IKey.lang("mappet.gui.blocks.sound"));

        this.playButton = new GuiIconElement(mc, Icons.PLAY, b -> this.playSound());
        this.playButton.tooltip(IKey.lang("mappet.gui.facade.sound_play_tooltip"));

        this.hardness = new GuiTrackpadElement(mc, v -> this.data.hardness = Math.max(0D, v));
        this.hardness.limit(0);
        this.hardness.setValue(this.data.hardness);

        this.resistance = new GuiTrackpadElement(mc, v -> this.data.resistance = Math.max(0D, v));
        this.resistance.limit(0);
        this.resistance.setValue(this.data.resistance);

        this.luminance = new GuiTrackpadElement(mc, v -> this.data.luminance = Math.max(0, Math.min(15, v.intValue())));
        this.luminance.limit(0, 15).integer();
        this.luminance.setValue(this.data.luminance);

        this.collidableToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.collidable"),
            b -> this.data.collidable = b.isToggled());
        this.collidableToggle.toggled(this.data.collidable);

        this.dropsSelfToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.drops_self"),
            b -> this.data.dropsSelf = b.isToggled());
        this.dropsSelfToggle.toggled(this.data.dropsSelf);

        this.hitboxToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.facade.hitbox_custom"),
            b -> this.data.customHitbox = b.isToggled());
        this.hitboxToggle.tooltip(IKey.lang("mappet.gui.facade.hitbox_custom_tooltip"));
        this.hitboxToggle.toggled(this.data.customHitbox);

        this.hitboxPos1 = new GuiVecPosElement(mc, pos -> this.data.hitboxPos1 = clamp(pos));
        this.hitboxPos2 = new GuiVecPosElement(mc, pos -> this.data.hitboxPos2 = clamp(pos));
        this.sanitizeHitbox(this.hitboxPos1);
        this.sanitizeHitbox(this.hitboxPos2);
        this.hitboxPos1.set(this.data.hitboxPos1);
        this.hitboxPos2.set(this.data.hitboxPos2);

        this.triggerElements[0] = new GuiTriggerElement(mc, this.data.triggerPlace);
        this.triggerElements[1] = new GuiTriggerElement(mc, this.data.triggerBreak);
        this.triggerElements[2] = new GuiTriggerElement(mc, this.data.triggerInteract);
        this.triggerElements[3] = new GuiTriggerElement(mc, this.data.triggerClick);

        this.closeIcon = new GuiIconElement(mc, Icons.CLOSE, b -> this.closeScreen());
        this.closeIcon.tooltip(IKey.lang("mappet.gui.facade.close_tooltip"));

        this.applyButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.apply"),
            b -> this.applyFace(false));
        this.applyAllButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.apply_all"),
            b -> this.applyFace(true));
        this.doneButton = new GuiButtonElement(mc, IKey.lang("gui.done"), b -> this.closeScreen());

        this.titleLabel = Elements.label(IKey.lang("mappet.gui.blocks.editor_title")).color(0xffffff);
        this.nameLabel = Elements.label(IKey.lang("mappet.gui.blocks.name")).color(0xcccccc);
        this.modelLabel = Elements.label(IKey.lang("mappet.gui.blocks.model")).color(0xcccccc);
        this.materialHeader = Elements.label(IKey.str(""));
        this.materialHeader.background(headerBackground);
        this.materialNameLabel = Elements.label(IKey.str("")).color(0xffffff);
        this.propertiesHeader = Elements.label(IKey.lang("mappet.gui.blocks.properties"));
        this.propertiesHeader.background(headerBackground);
        this.hardnessLabel = Elements.label(IKey.lang("mappet.gui.blocks.hardness")).color(0xcccccc);
        this.resistanceLabel = Elements.label(IKey.lang("mappet.gui.blocks.resistance")).color(0xcccccc);
        this.luminanceLabel = Elements.label(IKey.lang("mappet.gui.blocks.luminance")).color(0xcccccc);
        this.soundHeader = Elements.label(IKey.lang("mappet.gui.blocks.sound")).color(0xcccccc);
        this.eventsHeader = Elements.label(IKey.lang("mappet.gui.facade.events_section"));
        this.eventsHeader.background(headerBackground);
        this.hitboxHeader = Elements.label(IKey.lang("mappet.gui.facade.hitbox_section"));
        this.hitboxHeader.background(headerBackground);
        this.hitboxPos1Label = Elements.label(IKey.lang("mappet.gui.facade.hitbox_pos1")).color(0xcccccc);
        this.hitboxPos2Label = Elements.label(IKey.lang("mappet.gui.facade.hitbox_pos2")).color(0xcccccc);

        for (int i = 0; i < TRIGGER_LABELS.length; i++)
        {
            this.triggerLabels[i] = Elements.label(IKey.lang(TRIGGER_LABELS[i])).color(0xcccccc);
        }

        this.name.setText(this.data.name == null ? "" : this.data.name);
        this.updateTitle();
        this.updateModelButton();
        this.updateSoundButton();
        this.updateMaterialHeader();
        this.updateMaterialInfo();

        this.frame = new GuiElement(mc);
        this.leftBox = new GuiElement(mc);
        this.right = new GuiElement(mc);
        this.eventsBox = new GuiElement(mc);
        this.materialRow = new GuiElement(mc);
        this.materialButtonsRow = new GuiElement(mc);

        this.materialRow.add(this.materialPreview, this.materialNameLabel);
        this.materialButtonsRow.add(this.textureButton, this.clearButton);

        this.right.add(this.nameLabel, this.name, this.modelLabel, this.modelButton,
            this.materialHeader, this.materialRow, this.materialButtonsRow,
            this.propertiesHeader, this.hardnessLabel, this.hardness, this.resistanceLabel, this.resistance,
            this.luminanceLabel, this.luminance, this.soundHeader, this.soundButton, this.playButton,
            this.collidableToggle, this.dropsSelfToggle);

        this.eventsBox.add(this.eventsHeader);

        for (int i = 0; i < TRIGGER_LABELS.length; i++)
        {
            this.eventsBox.add(this.triggerLabels[i], this.triggerElements[i]);
        }

        this.eventsBox.add(this.hitboxHeader, this.hitboxToggle, this.hitboxPos1Label, this.hitboxPos1,
            this.hitboxPos2Label, this.hitboxPos2);

        this.leftBox.add(this.cube);
        this.frame.add(this.titleLabel, this.closeIcon, this.leftBox, this.right, this.eventsBox,
            this.applyButton, this.applyAllButton, this.doneButton);
        this.root.add(this.frame);

        this.layout();
    }

    private static Vec3d clamp(Vec3d pos)
    {
        return new Vec3d(Math.max(0D, Math.min(1D, pos.x)),
            Math.max(0D, Math.min(1D, pos.y)),
            Math.max(0D, Math.min(1D, pos.z)));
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

    private String faceName(Direction side)
    {
        return I18n.translate("mappet.direction." + side.getName());
    }

    private Identifier getFaceTexture(Direction side)
    {
        String value = this.data.getTexture(side);

        return value == null || value.isEmpty() ? null : Identifier.tryParse(value);
    }

    private List<GuiFacadeCubeElement.PreviewPart> previewParts()
    {
        return List.of(new GuiFacadeCubeElement.PreviewPart(Blocks.STONE.getDefaultState(), 0F,
            side -> {
                Identifier texture = this.getFaceTexture(side);

                return texture != null
                    ? new TileFacade.FaceRenderData(Blocks.AIR.getDefaultState(), texture, side)
                    : new TileFacade.FaceRenderData(Blocks.STONE.getDefaultState(), null, side);
            }, false, true));
    }

    private void selectFace(Direction side)
    {
        this.targetSide = side;
        this.cube.setSelected(side);
        this.selectedTexture = this.getFaceTexture(side);
        this.materialPreview.invalidate();
        this.updateMaterialHeader();
        this.updateMaterialInfo();
    }

    private void updateTitle()
    {
        String name = this.data.name == null || this.data.name.isEmpty() ? this.data.getId() : this.data.name;

        this.titleLabel.label = IKey.format("mappet.gui.blocks.editor_title_named", name);
    }

    private void updateMaterialHeader()
    {
        this.materialHeader.label = IKey.str(I18n.translate("mappet.gui.facade.material_face",
            Character.toUpperCase(this.faceName(this.targetSide).charAt(0)) + this.faceName(this.targetSide).substring(1)));
    }

    private void updateMaterialInfo()
    {
        if (this.selectedTexture == null)
        {
            this.materialNameLabel.label = IKey.str(I18n.translate("mappet.gui.blocks.texture_none"));
        }
        else
        {
            String path = this.selectedTexture.getPath();
            int slash = path.lastIndexOf('/');

            this.materialNameLabel.label = IKey.str(slash >= 0 ? path.substring(slash + 1) : path);
        }
    }

    private void openTexturePicker()
    {
        GuiBlockTextureOverlayPanel overlay = new GuiBlockTextureOverlayPanel(MinecraftClient.getInstance(),
            texture -> {
                this.selectedTexture = texture;
                this.materialPreview.invalidate();
                this.updateMaterialInfo();
            });

        overlay.set(this.selectedTexture);
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.8F);
    }

    private void applyFace(boolean all)
    {
        String value = this.selectedTexture == null ? "" : this.selectedTexture.toString();

        if (all)
        {
            for (Direction side : Direction.values())
            {
                this.data.setTexture(side, value);
            }
        }
        else
        {
            this.data.setTexture(this.targetSide, value);
        }

        this.cube.invalidate();
    }

    private void clearFace()
    {
        this.selectedTexture = null;
        this.data.setTexture(this.targetSide, "");
        this.materialPreview.invalidate();
        this.updateMaterialInfo();
        this.cube.invalidate();
    }

    private void updateModelButton()
    {
        String model = this.data.model == null ? "" : this.data.model;

        this.modelButton.label = IKey.format("mappet.gui.blocks.model_button",
            model.isEmpty() ? I18n.translate("mappet.gui.blocks.no_model") : model);
    }

    private void openModelPicker()
    {
        GuiStringOverlayPanel overlay = new GuiStringOverlayPanel(MinecraftClient.getInstance(),
            IKey.lang("mappet.gui.blocks.model_picker"), true, CustomBlockTextures.getModels(),
            value -> {
                this.data.model = value == null ? "" : value;
                this.updateModelButton();
            });

        overlay.set(this.data.model == null ? "" : this.data.model);
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.7F);
    }

    private IKey soundButtonLabel()
    {
        return IKey.format("mappet.gui.blocks.sound_button",
            this.selectedSound == null ? I18n.translate("mappet.gui.blocks.sound_auto")
                : this.selectedSound.toString());
    }

    private void updateSoundButton()
    {
        this.soundButton.label = this.soundButtonLabel();
    }

    private void openSoundPicker()
    {
        GuiSoundOverlayPanel overlay = new GuiSoundOverlayPanel(MinecraftClient.getInstance(), sound -> {
            this.selectedSound = sound;
            this.data.sound = sound == null ? "" : sound.toString();
            this.updateSoundButton();
        });

        overlay.set(this.selectedSound);
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.85F);
    }

    private void playSound()
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player == null)
        {
            return;
        }

        if (this.selectedSound != null)
        {
            mc.getSoundManager().play(PositionedSoundInstance.master(SoundEvent.of(this.selectedSound), 1F, 1F));
            return;
        }

        mc.getSoundManager().play(PositionedSoundInstance.master(
            Blocks.STONE.getDefaultState().getSoundGroup().getStepSound(), 1F, 1F));
    }

    @Override
    protected void viewportSet()
    {
        super.viewportSet();
        this.layout();
    }

    private void layout()
    {
        float vw = this.viewport.w > 0 ? this.viewport.w : 960F;
        float vh = this.viewport.h > 0 ? this.viewport.h : 540F;
        int panelW = Math.max(320, Math.round(vw));
        int panelH = Math.max(220, Math.round(vh));
        int pad = 10;
        int gap = 10;
        int bodyY = 24;
        int footerY = panelH - 27;
        int bodyH = Math.max(120, footerY - bodyY - 6);
        int innerW = panelW - pad * 2;
        int columnsW = innerW - gap * 2;
        int leftW = Math.max(110, Math.round(columnsW * 0.28F));
        int rightW = Math.max(190, Math.round(columnsW * 0.40F));
        int eventsW = Math.max(140, columnsW - leftW - rightW);

        this.frame.flex().relative(this.viewport).xy(0, 0).wh(panelW, panelH);
        this.titleLabel.flex().relative(this.frame).xy(pad, 7).w(panelW - 60).h(9);
        this.closeIcon.flex().relative(this.frame).x(1F, -pad - 16).y(5).wh(16, 16);

        this.leftBox.flex().relative(this.frame).xy(pad, bodyY).wh(leftW, bodyH);
        this.right.flex().relative(this.frame).xy(pad + leftW + gap, bodyY).wh(rightW, bodyH);
        this.eventsBox.flex().relative(this.frame).xy(pad + leftW + rightW + gap * 2, bodyY).wh(eventsW, bodyH);

        this.cube.flex().relative(this.leftBox).xy(8, 8).w(1F, -16).h(1F, -16);

        int y = 0;
        this.nameLabel.flex().relative(this.right).xy(0, y).w(1F).h(9);
        y += 10;
        this.name.flex().relative(this.right).xy(0, y).w(1F).h(18);
        y += 22;
        this.modelLabel.flex().relative(this.right).xy(0, y).w(1F).h(9);
        y += 10;
        this.modelButton.flex().relative(this.right).xy(0, y).w(1F).h(18);
        y += 23;
        this.materialHeader.flex().relative(this.right).xy(0, y).w(1F).h(10);
        y += 13;
        this.materialRow.flex().relative(this.right).xy(0, y).w(1F).h(22);
        this.materialPreview.flex().relative(this.materialRow).xy(0, 0).wh(22, 22);
        this.materialNameLabel.flex().relative(this.materialRow).xy(27, 6).w(1F, -27).h(9);
        y += 25;
        this.materialButtonsRow.flex().relative(this.right).xy(0, y).w(1F).h(18);
        this.textureButton.flex().relative(this.materialButtonsRow).xy(0, 0).w(0.56F, -2).h(18);
        this.clearButton.flex().relative(this.materialButtonsRow).x(0.56F, 2).y(0).w(0.44F, -2).h(18);
        y += 25;
        this.propertiesHeader.flex().relative(this.right).xy(0, y).w(1F).h(10);
        y += 14;
        this.hardnessLabel.flex().relative(this.right).xy(0, y).w(1F).h(9);
        y += 10;
        this.hardness.flex().relative(this.right).xy(0, y).w(1F).h(18);
        y += 23;
        this.resistanceLabel.flex().relative(this.right).xy(0, y).w(1F).h(9);
        y += 10;
        this.resistance.flex().relative(this.right).xy(0, y).w(1F).h(18);
        y += 23;
        this.luminanceLabel.flex().relative(this.right).xy(0, y).w(1F).h(9);
        y += 10;
        this.luminance.flex().relative(this.right).xy(0, y).w(1F).h(18);
        y += 23;
        this.soundHeader.flex().relative(this.right).xy(0, y).w(1F).h(9);
        y += 10;
        this.soundButton.flex().relative(this.right).xy(0, y).w(1F, -22).h(18);
        this.playButton.flex().relative(this.right).x(1F, -18).y(y).wh(18, 18);
        y += 23;
        this.collidableToggle.flex().relative(this.right).xy(0, y).w(1F).h(14);
        y += 17;
        this.dropsSelfToggle.flex().relative(this.right).xy(0, y).w(1F).h(14);

        this.eventsHeader.flex().relative(this.eventsBox).xy(0, 0).w(1F).h(10);
        y = 14;

        for (int i = 0; i < TRIGGER_LABELS.length; i++)
        {
            this.triggerLabels[i].flex().relative(this.eventsBox).xy(0, y).w(1F).h(9);
            this.triggerElements[i].flex().relative(this.eventsBox).xy(0, y + 10).w(1F).h(20);
            y += 30;
        }

        y += 2;
        this.hitboxHeader.flex().relative(this.eventsBox).xy(0, y).w(1F).h(10);
        this.hitboxToggle.flex().relative(this.eventsBox).xy(0, y + 12).w(1F).h(14);
        this.hitboxPos1Label.flex().relative(this.eventsBox).xy(0, y + 29).w(1F).h(9);
        this.hitboxPos1.flex().relative(this.eventsBox).xy(0, y + 39).w(1F).h(18);
        this.hitboxPos2Label.flex().relative(this.eventsBox).xy(0, y + 61).w(1F).h(9);
        this.hitboxPos2.flex().relative(this.eventsBox).xy(0, y + 71).w(1F).h(18);

        int doneW = Math.max(70, Math.min(100, Math.round(innerW * 0.18F)));
        int footerGap = 6;
        int applyW = Math.max(50, (innerW - doneW - footerGap * 2) / 2);

        this.applyButton.flex().relative(this.frame).xy(pad, footerY).wh(applyW, 20);
        this.applyAllButton.flex().relative(this.frame).xy(pad + applyW + footerGap, footerY).wh(applyW, 20);
        this.doneButton.flex().relative(this.frame).xy(pad + innerW - doneW, footerY).wh(doneW, 20);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY)
    {
        boolean result = super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);

        if (button == 0 && this.cube != null)
        {
            this.cube.drag((int) mouseX, (int) mouseY);
        }

        return result || (this.cube != null && this.cube.isDragging());
    }

    @Override
    public boolean shouldPause()
    {
        return false;
    }

    @Override
    protected void closeScreen()
    {
        if (this.closed)
        {
            return;
        }

        this.closed = true;

        if (this.onClose != null)
        {
            this.onClose.run();
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float partialTicks)
    {
        this.renderBackground(context);
        GuiDraw.bindDrawContext(context);
        this.drawPanel(context);
        super.render(context, mouseX, mouseY, partialTicks);
    }

    private void drawPanel(DrawContext context)
    {
        int x = this.frame.area.x;
        int y = this.frame.area.y;
        int w = this.frame.area.w;
        int h = this.frame.area.h;

        if (w <= 0 || h <= 0)
        {
            return;
        }

        int primary = McLib.primaryColor.get() & 0xffffff;

        GuiDraw.drawDropShadow(x, y, x + w, y + h, 10, (0x44 << 24) | primary, primary);
        context.fill(x, y, x + w, y + h, 0xff000000);

        int lx = this.leftBox.area.x;
        int ly = this.leftBox.area.y;
        int lw = this.leftBox.area.w;
        int lh = this.leftBox.area.h;

        if (lw > 0 && lh > 0)
        {
            context.fill(lx, ly, lx + lw, ly + lh, 0xff080808);
            GuiFacadeUi.border(context, lx, ly, lw, lh, 1, 0xff262626);
        }

        int ex = this.eventsBox.area.x;
        int ey = this.eventsBox.area.y + 224;
        int ew = this.eventsBox.area.w;

        if (ew > 0 && ey + 20 < y + h)
        {
            GuiDraw.drawMultiText(MinecraftClient.getInstance().textRenderer, I18n.translate("mappet.gui.blocks.restart_note"), ex, ey,
                0x888888, ew, 10, 0F, 0F);
        }
    }
}
