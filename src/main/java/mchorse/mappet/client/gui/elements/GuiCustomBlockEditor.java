package mchorse.mappet.client.gui.elements;

import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.blocks.IFacadeBlock;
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
import mchorse.mclib.client.gui.framework.elements.buttons.GuiSlotElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTrackpadElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.framework.elements.utils.GuiInventoryElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiLabel;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

/**
 * Texture-block style custom block editor embedded in the dashboard panel.
 * Left: draggable 3D preview. Middle: name/model/face material/settings.
 * Right: events and hitbox. The footer applies face materials and closes the dashboard.
 */
public class GuiCustomBlockEditor extends GuiElement
{
    private static final String[] TRIGGER_LABELS = {
        "mappet.gui.facade.trigger_place", "mappet.gui.facade.trigger_break",
        "mappet.gui.facade.trigger_interact", "mappet.gui.facade.trigger_click"
    };

    private CustomBlockData data;
    private boolean loading;
    private Direction targetSide = Direction.NORTH;
    private Identifier selectedTexture;
    private BlockState selectedState = Blocks.AIR.getDefaultState();
    private String selectedBlockId = "";
    private Identifier selectedSound;

    private final GuiFacadeCubeElement cube;
    private final GuiFacadeTextureElement materialPreview;
    private final GuiSlotElement blockSlot;
    private final GuiInventoryElement inventory;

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
    private final GuiLabel materialIdLabel;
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

    public GuiCustomBlockEditor(MinecraftClient mc)
    {
        super(mc);

        int headerBackground = 0x88000000 | (McLib.primaryColor.get() & 0xffffff);

        this.cube = new GuiFacadeCubeElement(mc, (side, part) -> this.selectFace(side), this::previewParts);
        this.cube.focusInitial(this.targetSide);

        this.materialPreview = new GuiFacadeTextureElement(mc,
            () -> this.selectedState, () -> this.selectedTexture, () -> this.targetSide);

        this.blockSlot = new GuiSlotElement(mc, 0, this::selectStack);
        this.inventory = this.blockSlot.inventory;
        this.inventory.flex().wh(220, 150);
        this.blockSlot.tooltip(IKey.lang("mappet.gui.facade.block_tooltip"));

        this.name = new GuiTextElement(mc, 1000, text -> {
            if (this.data != null)
            {
                this.data.name = text;
                this.updateTitle();
            }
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

        this.hardness = new GuiTrackpadElement(mc, v -> {
            if (this.data != null)
            {
                this.data.hardness = Math.max(0D, v);
            }
        });
        this.hardness.limit(0);

        this.resistance = new GuiTrackpadElement(mc, v -> {
            if (this.data != null)
            {
                this.data.resistance = Math.max(0D, v);
            }
        });
        this.resistance.limit(0);

        this.luminance = new GuiTrackpadElement(mc, v -> {
            if (this.data != null)
            {
                this.data.luminance = Math.max(0, Math.min(15, v.intValue()));
            }
        });
        this.luminance.limit(0, 15).integer();

        this.collidableToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.collidable"),
            b -> {
                if (this.data != null)
                {
                    this.data.collidable = b.isToggled();
                }
            });

        this.dropsSelfToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.drops_self"),
            b -> {
                if (this.data != null)
                {
                    this.data.dropsSelf = b.isToggled();
                }
            });

        this.hitboxToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.facade.hitbox_custom"),
            b -> {
                if (this.data != null)
                {
                    this.data.customHitbox = b.isToggled();
                }
            });
        this.hitboxToggle.tooltip(IKey.lang("mappet.gui.facade.hitbox_custom_tooltip"));

        this.hitboxPos1 = new GuiVecPosElement(mc, pos -> {
            if (!this.loading && this.data != null)
            {
                this.data.hitboxPos1 = clamp(pos);
            }
        });
        this.hitboxPos2 = new GuiVecPosElement(mc, pos -> {
            if (!this.loading && this.data != null)
            {
                this.data.hitboxPos2 = clamp(pos);
            }
        });
        this.sanitizeHitbox(this.hitboxPos1);
        this.sanitizeHitbox(this.hitboxPos2);

        for (int i = 0; i < TRIGGER_LABELS.length; i++)
        {
            this.triggerElements[i] = new GuiTriggerElement(mc);
        }

        this.closeIcon = new GuiIconElement(mc, Icons.CLOSE, b -> this.closeDashboard());
        this.closeIcon.tooltip(IKey.lang("mappet.gui.facade.close_tooltip"));

        this.applyButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.apply"),
            b -> this.applyFace(false));
        this.applyAllButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.apply_all"),
            b -> this.applyFace(true));
        this.doneButton = new GuiButtonElement(mc, IKey.lang("gui.done"), b -> this.closeDashboard());

        this.titleLabel = Elements.label(IKey.lang("mappet.gui.blocks.editor_title")).color(0xffffff);
        this.nameLabel = Elements.label(IKey.lang("mappet.gui.blocks.name")).color(0xcccccc);
        this.modelLabel = Elements.label(IKey.lang("mappet.gui.blocks.model")).color(0xcccccc);
        this.materialHeader = Elements.label(IKey.str(""));
        this.materialHeader.background(headerBackground);
        this.materialNameLabel = Elements.label(IKey.str("")).color(0xffffff);
        this.materialIdLabel = Elements.label(IKey.str("")).color(0x999999);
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

        this.frame = new GuiElement(mc);
        this.leftBox = new GuiElement(mc);
        this.right = new GuiElement(mc);
        this.eventsBox = new GuiElement(mc);
        this.materialRow = new GuiElement(mc);
        this.materialButtonsRow = new GuiElement(mc);

        this.materialRow.add(this.blockSlot, this.materialPreview, this.materialNameLabel, this.materialIdLabel);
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
        this.add(this.frame);
        this.setVisible(false);
    }

    public CustomBlockData getData()
    {
        return this.data;
    }

    public void setData(CustomBlockData data, boolean allowed)
    {
        this.data = data;
        this.setVisible(data != null);
        this.setEnabled(data != null && allowed);

        if (data == null)
        {
            return;
        }

        this.loading = true;
        this.targetSide = Direction.NORTH;
        this.selectedSound = data.sound == null || data.sound.isEmpty() ? null : Identifier.tryParse(data.sound);

        this.name.setText(data.name == null ? "" : data.name);
        this.hardness.setValue(data.hardness);
        this.resistance.setValue(data.resistance);
        this.luminance.setValue(data.luminance);
        this.collidableToggle.toggled(data.collidable);
        this.dropsSelfToggle.toggled(data.dropsSelf);
        this.hitboxToggle.toggled(data.customHitbox);
        this.hitboxPos1.set(this.clamp(data.hitboxPos1));
        this.hitboxPos2.set(this.clamp(data.hitboxPos2));

        this.triggerElements[0].set(data.triggerPlace);
        this.triggerElements[1].set(data.triggerBreak);
        this.triggerElements[2].set(data.triggerInteract);
        this.triggerElements[3].set(data.triggerClick);

        this.cube.setSelected(this.targetSide);
        this.cube.invalidate();
        this.loadFaceBuffer(this.targetSide);
        this.updateTitle();
        this.updateModelButton();
        this.updateSoundButton();
        this.updateMaterialHeader();
        this.updateMaterialInfo();
        this.loading = false;

        if (this.area.w > 0 && this.area.h > 0)
        {
            this.layout();
            this.frame.resize();
        }
    }

    private void closeDashboard()
    {
        if (this.mc.currentScreen != null)
        {
            if (this.mc.currentScreen instanceof mchorse.mclib.client.gui.framework.GuiBase)
            {
                ((mchorse.mclib.client.gui.framework.GuiBase) this.mc.currentScreen).closeThisScreen();
            }
            else
            {
                this.mc.currentScreen.close();
            }
        }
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
        String value = this.data == null ? "" : this.data.getTexture(side);

        return value == null || value.isEmpty() ? null : Identifier.tryParse(value);
    }

    private BlockState getFaceBlockState(Direction side)
    {
        String value = this.data == null ? "" : this.data.getBlockMaterial(side);

        return resolveBlockState(value);
    }

    private static BlockState resolveBlockState(String blockId)
    {
        if (blockId == null || blockId.isEmpty())
        {
            return Blocks.AIR.getDefaultState();
        }

        Identifier id = Identifier.tryParse(blockId);

        if (id == null)
        {
            return Blocks.AIR.getDefaultState();
        }

        Block block = Registries.BLOCK.get(id);

        return block == null ? Blocks.AIR.getDefaultState() : block.getDefaultState();
    }

    private List<GuiFacadeCubeElement.PreviewPart> previewParts()
    {
        return List.of(new GuiFacadeCubeElement.PreviewPart(Blocks.STONE.getDefaultState(), 0F,
            side -> {
                Identifier texture = this.getFaceTexture(side);

                if (texture != null)
                {
                    return new TileFacade.FaceRenderData(Blocks.AIR.getDefaultState(), texture, side);
                }

                BlockState state = this.getFaceBlockState(side);

                if (state != null && !state.isAir())
                {
                    return new TileFacade.FaceRenderData(state, null, side);
                }

                return new TileFacade.FaceRenderData(Blocks.STONE.getDefaultState(), null, side);
            }, false, true));
    }

    private void loadFaceBuffer(Direction side)
    {
        String texture = this.data == null ? "" : this.data.getTexture(side);

        if (texture != null && !texture.isEmpty())
        {
            this.selectedTexture = Identifier.tryParse(texture);
            this.selectedState = Blocks.AIR.getDefaultState();
            this.selectedBlockId = "";
        }
        else
        {
            String block = this.data == null ? "" : this.data.getBlockMaterial(side);

            this.selectedTexture = null;
            this.selectedBlockId = block == null ? "" : block;
            this.selectedState = resolveBlockState(this.selectedBlockId);
        }

        this.updateBlockSlot();
        this.materialPreview.invalidate();
    }

    private void updateBlockSlot()
    {
        boolean previous = this.loading;
        this.loading = true;

        ItemStack stack = ItemStack.EMPTY;

        if (this.selectedTexture == null && this.selectedState != null && !this.selectedState.isAir())
        {
            ItemStack candidate = new ItemStack(this.selectedState.getBlock().asItem());

            if (!candidate.isEmpty())
            {
                stack = candidate;
            }
            else
            {
                Identifier id = Registries.BLOCK.getId(this.selectedState.getBlock());
                net.minecraft.item.Item item = id == null ? null : Registries.ITEM.get(id);

                if (item != null && item != net.minecraft.item.Items.AIR)
                {
                    stack = new ItemStack(item);
                }
            }
        }

        this.blockSlot.setStack(stack);
        this.loading = previous;
    }

    private void selectFace(Direction side)
    {
        this.targetSide = side;
        this.cube.setSelected(side);
        this.loadFaceBuffer(side);
        this.updateMaterialHeader();
        this.updateMaterialInfo();
    }

    private void updateTitle()
    {
        String name = this.data == null || this.data.name == null || this.data.name.isEmpty()
            ? (this.data == null ? "" : this.data.getId()) : this.data.name;

        this.titleLabel.label = IKey.format("mappet.gui.blocks.editor_title_named", name);
    }

    private void updateMaterialHeader()
    {
        String face = this.faceName(this.targetSide);
        String capitalized = face.isEmpty() ? face
            : Character.toUpperCase(face.charAt(0)) + face.substring(1);

        this.materialHeader.label = IKey.str(I18n.translate("mappet.gui.facade.material_face", capitalized));
    }

    private void updateMaterialInfo()
    {
        if (this.selectedTexture != null)
        {
            String path = this.selectedTexture.getPath();
            int slash = path.lastIndexOf('/');

            this.materialNameLabel.label = IKey.str(slash >= 0 ? path.substring(slash + 1) : path);
            this.materialIdLabel.label = IKey.str(this.selectedTexture.toString());
            return;
        }

        if (this.selectedState != null && !this.selectedState.isAir())
        {
            String name = this.selectedState.getBlock().getName().getString();
            Identifier id = Registries.BLOCK.getId(this.selectedState.getBlock());

            if (name == null || name.isEmpty())
            {
                name = id == null ? "" : id.toString();
            }

            this.materialNameLabel.label = IKey.str(name);
            this.materialIdLabel.label = IKey.str(id == null ? "" : id.toString());
            return;
        }

        this.materialNameLabel.label = IKey.str(I18n.translate("mappet.gui.facade.empty"));
        this.materialIdLabel.label = IKey.str("");
    }

    private void openTexturePicker()
    {
        GuiBlockTextureOverlayPanel overlay = new GuiBlockTextureOverlayPanel(MinecraftClient.getInstance(),
            texture -> {
                if (texture == null)
                {
                    this.selectedTexture = null;
                    this.selectedState = Blocks.AIR.getDefaultState();
                    this.selectedBlockId = "";
                }
                else
                {
                    this.selectedTexture = texture;
                    this.selectedState = Blocks.AIR.getDefaultState();
                    this.selectedBlockId = "";
                }

                this.updateBlockSlot();
                this.materialPreview.invalidate();
                this.updateMaterialInfo();
            });

        overlay.set(this.selectedTexture);
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.8F);
    }

    private void selectStack(ItemStack stack)
    {
        if (this.loading || stack == null)
        {
            return;
        }

        if (stack.isEmpty())
        {
            this.selectedTexture = null;
            this.selectedState = Blocks.AIR.getDefaultState();
            this.selectedBlockId = "";
            this.materialPreview.invalidate();
            this.updateMaterialInfo();
            return;
        }

        if (!(stack.getItem() instanceof BlockItem blockItem))
        {
            this.updateBlockSlot();
            return;
        }

        Block block = blockItem.getBlock();

        if (block == Blocks.AIR || block instanceof IFacadeBlock)
        {
            this.updateBlockSlot();
            return;
        }

        Identifier id = Registries.BLOCK.getId(block);

        this.selectedTexture = null;
        this.selectedState = block.getDefaultState();
        this.selectedBlockId = id == null ? "" : id.toString();
        this.materialPreview.invalidate();
        this.updateMaterialInfo();
        this.updateBlockSlot();
    }

    private void applyFace(boolean all)
    {
        if (this.data == null)
        {
            return;
        }

        List<Direction> sides = new ArrayList<Direction>();

        if (all)
        {
            for (Direction side : Direction.values())
            {
                sides.add(side);
            }
        }
        else
        {
            sides.add(this.targetSide);
        }

        for (Direction side : sides)
        {
            if (this.selectedTexture != null)
            {
                this.data.setTexture(side, this.selectedTexture.toString());
                this.data.setBlockMaterial(side, "");
            }
            else if (this.selectedState != null && !this.selectedState.isAir())
            {
                this.data.setTexture(side, "");
                this.data.setBlockMaterial(side, this.selectedBlockId);
            }
            else
            {
                this.data.setTexture(side, "");
                this.data.setBlockMaterial(side, "");
            }
        }

        this.cube.invalidate();
    }

    private void clearFace()
    {
        if (this.data == null)
        {
            return;
        }

        this.selectedTexture = null;
        this.selectedState = Blocks.AIR.getDefaultState();
        this.selectedBlockId = "";
        this.data.setTexture(this.targetSide, "");
        this.data.setBlockMaterial(this.targetSide, "");
        this.updateBlockSlot();
        this.materialPreview.invalidate();
        this.updateMaterialInfo();
        this.cube.invalidate();
    }

    private void updateModelButton()
    {
        String model = this.data == null || this.data.model == null ? "" : this.data.model;

        this.modelButton.label = IKey.format("mappet.gui.blocks.model_button",
            model.isEmpty() ? I18n.translate("mappet.gui.blocks.no_model") : model);
    }

    private void openModelPicker()
    {
        GuiStringOverlayPanel overlay = new GuiStringOverlayPanel(MinecraftClient.getInstance(),
            IKey.lang("mappet.gui.blocks.model_picker"), true, CustomBlockTextures.getModels(),
            value -> {
                if (this.data != null)
                {
                    this.data.model = value == null ? "" : value;
                    this.updateModelButton();
                }
            });

        overlay.set(this.data == null || this.data.model == null ? "" : this.data.model);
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

            if (this.data != null)
            {
                this.data.sound = sound == null ? "" : sound.toString();
            }

            this.updateSoundButton();
        });

        overlay.set(this.selectedSound);
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.85F);
    }

    private void playSound()
    {
        if (this.mc.player == null)
        {
            return;
        }

        if (this.selectedSound != null)
        {
            this.mc.getSoundManager().play(PositionedSoundInstance.master(SoundEvent.of(this.selectedSound), 1F, 1F));
            return;
        }

        this.mc.getSoundManager().play(PositionedSoundInstance.master(
            Blocks.STONE.getDefaultState().getSoundGroup().getStepSound(), 1F, 1F));
    }

    @Override
    public void resize()
    {
        super.resize();

        if (this.frame != null)
        {
            this.layout();
            this.frame.resize();
        }
    }

    private void layout()
    {
        int panelW = Math.max(320, this.area.w);
        int panelH = Math.max(220, this.area.h);
        int pad = 10;
        int gap = 8;
        int bodyY = 22;
        int footerY = panelH - 25;
        int bodyH = Math.max(120, footerY - bodyY - 6);
        int innerW = Math.max(80, panelW - pad * 2);
        int columnsW = Math.max(100, innerW - gap * 2);
        int leftW = Math.max(100, Math.round(columnsW * 0.26F));
        int rightW = Math.max(180, Math.round(columnsW * 0.40F));

        if (leftW + rightW > columnsW - 110)
        {
            leftW = Math.max(90, Math.round(columnsW * 0.24F));
            rightW = Math.max(160, Math.round(columnsW * 0.38F));
        }

        int eventsW = Math.max(100, columnsW - leftW - rightW);

        this.frame.flex().relative(this).xy(0, 0).wh(1F, 1F);
        this.titleLabel.flex().relative(this.frame).xy(pad, 6).w(panelW - 50).h(9);
        this.closeIcon.flex().relative(this.frame).x(1F, -pad - 14).y(4).wh(14, 14);

        this.leftBox.flex().relative(this.frame).xy(pad, bodyY).wh(leftW, bodyH);
        this.right.flex().relative(this.frame).xy(pad + leftW + gap, bodyY).wh(rightW, bodyH);
        this.eventsBox.flex().relative(this.frame).xy(pad + leftW + rightW + gap * 2, bodyY).wh(eventsW, bodyH);

        this.cube.flex().relative(this.leftBox).xy(4, 4).w(1F, -8).h(1F, -8);

        int y = 0;
        this.nameLabel.flex().relative(this.right).xy(0, y).w(1F).h(9);
        y += 10;
        this.name.flex().relative(this.right).xy(0, y).w(1F).h(18);
        y += 21;
        this.modelLabel.flex().relative(this.right).xy(0, y).w(1F).h(9);
        y += 10;
        this.modelButton.flex().relative(this.right).xy(0, y).w(1F).h(18);
        y += 22;
        this.materialHeader.flex().relative(this.right).xy(0, y).w(1F).h(10);
        y += 13;
        this.materialRow.flex().relative(this.right).xy(0, y).w(1F).h(22);
        this.blockSlot.flex().relative(this.materialRow).xy(0, 0).wh(22, 22);
        this.materialPreview.flex().relative(this.materialRow).xy(25, 0).wh(22, 22);
        this.materialNameLabel.flex().relative(this.materialRow).xy(51, 2).w(1F, -51).h(9);
        this.materialIdLabel.flex().relative(this.materialRow).xy(51, 12).w(1F, -51).h(9);
        y += 25;
        this.materialButtonsRow.flex().relative(this.right).xy(0, y).w(1F).h(18);
        this.textureButton.flex().relative(this.materialButtonsRow).xy(0, 0).w(0.56F, -2).h(18);
        this.clearButton.flex().relative(this.materialButtonsRow).x(0.56F, 2).y(0).w(0.44F, -2).h(18);
        y += 24;
        this.propertiesHeader.flex().relative(this.right).xy(0, y).w(1F).h(10);
        y += 13;
        this.hardnessLabel.flex().relative(this.right).xy(0, y).w(1F).h(9);
        y += 10;
        this.hardness.flex().relative(this.right).xy(0, y).w(1F).h(18);
        y += 21;
        this.resistanceLabel.flex().relative(this.right).xy(0, y).w(1F).h(9);
        y += 10;
        this.resistance.flex().relative(this.right).xy(0, y).w(1F).h(18);
        y += 21;
        this.luminanceLabel.flex().relative(this.right).xy(0, y).w(1F).h(9);
        y += 10;
        this.luminance.flex().relative(this.right).xy(0, y).w(1F).h(18);
        y += 21;
        this.soundHeader.flex().relative(this.right).xy(0, y).w(1F).h(9);
        y += 10;
        this.soundButton.flex().relative(this.right).xy(0, y).w(1F, -20).h(18);
        this.playButton.flex().relative(this.right).x(1F, -18).y(y).wh(18, 18);
        y += 21;
        this.collidableToggle.flex().relative(this.right).xy(0, y).w(1F).h(12);
        y += 15;
        this.dropsSelfToggle.flex().relative(this.right).xy(0, y).w(1F).h(12);

        this.eventsHeader.flex().relative(this.eventsBox).xy(0, 0).w(1F).h(10);
        y = 14;

        for (int i = 0; i < TRIGGER_LABELS.length; i++)
        {
            this.triggerLabels[i].flex().relative(this.eventsBox).xy(0, y).w(1F).h(9);
            this.triggerElements[i].flex().relative(this.eventsBox).xy(0, y + 10).w(1F).h(18);
            y += 28;
        }

        y += 2;
        this.hitboxHeader.flex().relative(this.eventsBox).xy(0, y).w(1F).h(10);
        this.hitboxToggle.flex().relative(this.eventsBox).xy(0, y + 12).w(1F).h(12);
        this.hitboxPos1Label.flex().relative(this.eventsBox).xy(0, y + 27).w(1F).h(9);
        this.hitboxPos1.flex().relative(this.eventsBox).xy(0, y + 37).w(1F).h(18);
        this.hitboxPos2Label.flex().relative(this.eventsBox).xy(0, y + 57).w(1F).h(9);
        this.hitboxPos2.flex().relative(this.eventsBox).xy(0, y + 67).w(1F).h(18);

        int doneW = Math.max(60, Math.min(90, Math.round(innerW * 0.16F)));
        int footerGap = 6;
        int applyW = Math.max(45, (innerW - doneW - footerGap * 2) / 2);

        this.applyButton.flex().relative(this.frame).xy(pad, footerY).wh(applyW, 18);
        this.applyAllButton.flex().relative(this.frame).xy(pad + applyW + footerGap, footerY).wh(applyW, 18);
        this.doneButton.flex().relative(this.frame).xy(pad + innerW - doneW, footerY).wh(doneW, 18);
    }

    @Override
    public void draw(GuiContext context)
    {
        if (this.data == null)
        {
            return;
        }

        if (this.cube.isDragging())
        {
            GuiContext current = GuiBase.getCurrent();

            if (current != null)
            {
                this.cube.drag(current.mouseX, current.mouseY);
            }
        }

        this.drawPanel(context);
        super.draw(context);
    }

    private void drawPanel(GuiContext context)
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

        GuiDraw.drawDropShadow(x, y, x + w, y + h, 8, (0x44 << 24) | primary, primary);
        context.drawContext.fill(x, y, x + w, y + h, 0xff000000);

        int lx = this.leftBox.area.x;
        int ly = this.leftBox.area.y;
        int lw = this.leftBox.area.w;
        int lh = this.leftBox.area.h;

        if (lw > 0 && lh > 0)
        {
            context.drawContext.fill(lx, ly, lx + lw, ly + lh, 0xff080808);
            GuiFacadeUi.border(context.drawContext, lx, ly, lw, lh, 1, 0xff262626);
        }
    }
}
