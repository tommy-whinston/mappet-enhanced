package mchorse.mappet.api.blocks;

import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.client.renders.block.ConfigMeshParser;
import mchorse.mappet.api.utils.AbstractData;
import mchorse.mappet.utils.NBTUtils;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

/** Configuration of one custom block stored in config/mappet/blocks. */
public class CustomBlockData extends AbstractData
{
    public static final String DEFAULT_TEXTURE = "mappet:textures/block/facade.png";
    /** MCreator block material presets (first one is the editor default). */
    public static final String[] MATERIALS = {
        "NONE", "ROCK", "WOOD", "WATER", "LAVA", "LEAVES", "TALL_PLANTS", "CLOTH", "SAND", "CARPET",
        "GLASS", "TNT", "AIR", "STRUCTURE_VOID", "OCEAN_PLANT", "BUBBLE_COLUMN", "BAMBOO_SAPLING", "BAMBOO",
        "EARTH", "GRASS", "IRON", "ANVIL", "PLANTS", "SPONGE", "FIRE", "MISCELLANEOUS", "ICE", "PACKED_ICE",
        "SNOW", "CRAFTED_SNOW", "CACTUS", "CLAY", "GOURD", "DRAGON_EGG", "PORTAL", "CAKE", "WEB", "SEA_GRASS",
        "SHULKER", "BARRIER", "PISTON", "NETHER_WOOD", "NETHER_PLANTS", "SCULK", "MOSS_BLOCK", "AMETHYST",
        "POWDER_SNOW", "BUILDABLE_GLASS", "FROGSPAWN", "FROGLIGHT", "DECORATED_POT"
    };

    /** Stable registry slug assigned when the definition is created. */
    public String registryId = "";
    public String name = "Custom block";
    /** Creative tabs this block is shown in (custom tab registry ids or vanilla group ids). */
    public final List<String> creativeTabs = new ArrayList<String>();
    public String model = "";
    public final String[] textures = new String[6];
    public final String[] blocks = new String[6];
    public final int[] sourceFaces = new int[6];
    /** Upper door half face data; independent from the lower half when edited. */
    public final String[] upperTextures = new String[6];
    public final String[] upperBlocks = new String[6];
    public final int[] upperSourceFaces = new int[6];
    public boolean facesInitialized = false;
    public String form = "full";
    /** Number of growth stages for the plant form (1 = no growth stages). */
    public int plantStages = 1;
    /** Status effect id given by suspicious stew made with this plant flower. */
    public String plantSoupEffect = "";
    public int plantSoupDuration = 100;
    /** Optional list of block ids (or #tags) this plant can stand on. */
    public final List<String> plantSoils = new ArrayList<String>();
    /** Condition that must pass for bone meal to actually grow the plant. */
    public final Condition boneMealSuccessCondition = new Condition(true);
    public boolean locked = false;
    public boolean rotateByView = false;
    public double hardness = 1.5D;
    public double resistance = 6.0D;
    public double slipperiness = 0.6D;
    public double speedFactor = 1.0D;
    public double jumpFactor = 1.0D;
    public int luminance = 0;
    public int lightOpacity = 15;
    public boolean emitsRedstone = false;
    public int redstonePower = 15;
    public int tickRate = 0;
    public boolean randomTick = false;
    public boolean boneMeal = false;
    public String mapColor = "default";
    /** MCreator material; affects base block interaction sets (WOOD/IRON) live. */
    public String material = "ROCK";
    public String randomOffset = "NONE";
    public String rotationMode = "none";
    public boolean canTilt = false;
    public boolean gravity = false;
    public boolean replaceable = false;
    public boolean unbreakable = false;
    public String itemTexture = "";
    public String particleTexture = "";
    public String dropItem = "";
    public int dropCount = 1;
    /** Additional drops rolled independently of the legacy single drop fields. */
    public final List<BlockDropData> drops = new ArrayList<BlockDropData>();
    /** Experience orbs dropped when the block is broken. */
    public int dropExperience = 0;
    /** When true, breaking the block with a Silk Touch tool drops the block itself. */
    public boolean silkTouchDropsSelf = false;
    public String creativePickItem = "";
    /** Tags this block belongs to, e.g. {@code minecraft:mineable/pickaxe} or {@code c:ores}. */
    public final List<String> blockTags = new ArrayList<String>();
    public boolean requiresTool = false;
    public String tool = "Not specified";
    public String toolTier = "NONE";
    public String sound = "";
    public String soundBreak = "";
    public String soundStep = "";
    public String soundPlace = "";
    public String soundHit = "";
    public String soundFall = "";
    /** Door/trapdoor/gate open and close sounds; empty uses the material's default door sounds. */
    public String soundOpen = "";
    public String soundClose = "";
    public boolean waterlogged = false;
    public boolean bothSides = false;
    /** MCreator "has transparent parts" toggle; false renders with the solid layer. */
    public boolean transparent = false;
    /** SOLID, CUTOUT, CUTOUT_MIPPED or TRANSLUCENT (used when transparent is enabled). */
    public String renderType = "SOLID";
    /** Do not display the fluid overlay inside waterlogged/submerged blocks. */
    public boolean hideFluidTexture = false;
    /** Legacy toggle; migrated to Flammability/FireSpreadSpeed when reading old configs. */
    public boolean burnable = false;
    /** MCreator FlammableBlockRegistry burn chance (0..100). */
    public int flammability = 0;
    /** MCreator FlammableBlockRegistry fire spread speed (0..100). */
    public int fireSpreadSpeed = 0;
    public String pistonReaction = "NORMAL";
    /** Block id this block turns into when stripped with an axe; empty disables stripping. */
    public String stripBlock = "";
    /** MCreator disableOffset: do not move the custom shape by the random model offset. */
    public boolean disableOffset = false;
    public boolean emissiveRendering = false;
    public boolean plantsCanStay = false;
    public String tintType = "No tint";
    public boolean itemTint = false;
    public boolean collidable = true;
    public boolean dropsSelf = true;
    public boolean climbable = false;
    public final Condition placeCondition = new Condition(true);
    public final Condition boneMealCondition = new Condition(true);
    public final Condition dropCondition = new Condition(true);
    public boolean customHitbox = false;
    public Vec3d hitboxPos1 = Vec3d.ZERO;
    public Vec3d hitboxPos2 = new Vec3d(1, 1, 1);
    public final List<BoundingBoxData> boxes = new ArrayList<BoundingBoxData>();
    public final List<StatePropertyData> states = new ArrayList<StatePropertyData>();
    public final List<String> extraInfo = new ArrayList<String>();
    public boolean blockEntity = false;
    public boolean entityInventory = false;
    public int entitySlots = 27;
    public boolean entityComparator = false;
    public boolean entityDropInventory = true;
    /** MCreator openGUIOnRightClick for blocks with inventory. */
    public boolean entityOpenGui = false;
    /** MCreator inventoryStackSize. */
    public int entityStackSize = 64;
    /** Comma separated slot ids: output-only (insertion blocked) and input-only (extraction blocked). */
    public String entityOutSlots = "";
    public String entityInSlots = "";
    public final Trigger triggerPlace = new Trigger();
    public final Trigger triggerBreak = new Trigger();
    public final Trigger triggerInteract = new Trigger();
    public final Trigger triggerClick = new Trigger();
    public final Trigger triggerEdit = new Trigger();
    public final Trigger triggerNeighborChanged = new Trigger();
    public final Trigger triggerTickUpdate = new Trigger();
    public final Trigger triggerExplosion = new Trigger();
    public final Trigger triggerEntityCollision = new Trigger();
    public final Trigger triggerEntityWalk = new Trigger();
    public final Trigger triggerProjectileHit = new Trigger();
    public final Trigger triggerPlacedByEntity = new Trigger();
    public final Trigger triggerRedstoneOn = new Trigger();
    public final Trigger triggerRedstoneOff = new Trigger();
    public final Trigger triggerRandomTick = new Trigger();
    public final Trigger triggerBonemeal = new Trigger();

    public CustomBlockData()
    {
        for (int i = 0; i < this.textures.length; i++)
        {
            this.textures[i] = DEFAULT_TEXTURE;
            this.blocks[i] = "";
            this.sourceFaces[i] = i;
            this.upperTextures[i] = DEFAULT_TEXTURE;
            this.upperBlocks[i] = "";
            this.upperSourceFaces[i] = i;
        }

        this.facesInitialized = true;
        this.creativeTabs.add(CustomContentHelper.DEFAULT_CREATIVE_TAB);
    }

    public static String normalizePistonReaction(String value)
    {
        if (value == null)
        {
            return "NORMAL";
        }

        String normalized = value.trim().toUpperCase(java.util.Locale.ROOT);

        return switch (normalized)
        {
            case "DESTROY", "BLOCK", "PUSH_ONLY", "IGNORE", "NORMAL" -> normalized;
            default -> "NORMAL";
        };
    }

    public static String normalizeMaterial(String value)
    {
        if (value == null || value.trim().isEmpty())
        {
            return "ROCK";
        }

        String normalized = value.trim().toUpperCase(java.util.Locale.ROOT);

        return normalized.matches("[A-Z0-9_]+") ? normalized : "ROCK";
    }

    public String getTexture(Direction side)
    {
        return this.getTexture(side, false);
    }

    public String getTexture(Direction side, boolean upper)
    {
        String texture = (upper ? this.upperTextures : this.textures)[side.getId()];

        return texture == null ? "" : texture;
    }

    public void setTexture(Direction side, String texture)
    {
        this.setTexture(side, texture, false);
    }

    public void setTexture(Direction side, String texture, boolean upper)
    {
        (upper ? this.upperTextures : this.textures)[side.getId()] = texture == null ? "" : texture;
    }

    /** Block id used as face material (when no direct texture is set). */
    public String getBlockMaterial(Direction side)
    {
        return this.getBlockMaterial(side, false);
    }

    public String getBlockMaterial(Direction side, boolean upper)
    {
        String block = (upper ? this.upperBlocks : this.blocks)[side.getId()];

        return block == null ? "" : block;
    }

    public void setBlockMaterial(Direction side, String block)
    {
        this.setBlockMaterial(side, block, false);
    }

    public void setBlockMaterial(Direction side, String block, boolean upper)
    {
        (upper ? this.upperBlocks : this.blocks)[side.getId()] = block == null ? "" : block;
    }

    public Direction getSourceFace(Direction side)
    {
        return this.getSourceFace(side, false);
    }

    public Direction getSourceFace(Direction side, boolean upper)
    {
        Direction direction = Direction.byId((upper ? this.upperSourceFaces : this.sourceFaces)[side.getId()]);

        return direction == null ? side : direction;
    }

    public void setSourceFace(Direction side, Direction source)
    {
        this.setSourceFace(side, source, false);
    }

    public void setSourceFace(Direction side, Direction source, boolean upper)
    {
        (upper ? this.upperSourceFaces : this.sourceFaces)[side.getId()] = source == null ? side.getId() : source.getId();
    }

    /** Copies the current lower door half face materials onto the upper half. */
    public void copyLowerDoorFacesToUpper()
    {
        System.arraycopy(this.textures, 0, this.upperTextures, 0, this.textures.length);
        System.arraycopy(this.blocks, 0, this.upperBlocks, 0, this.blocks.length);
        System.arraycopy(this.sourceFaces, 0, this.upperSourceFaces, 0, this.sourceFaces.length);
    }

    public boolean hasCreativeTab(String id)
    {
        return id != null && this.creativeTabs.contains(id);
    }

    /**
     * Whether the selected mesh model extends outside one block cell. Such
     * blocks are treated as non-opaque for lighting so geometry high above the
     * block cell is not darkened by neighbouring full blocks.
     */
    public boolean isModelOversized()
    {
        return ConfigMeshParser.isModelOversized(this.model);
    }

    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        tag.putString("RegistryId", this.registryId == null ? "" : this.registryId);
        tag.putString("Name", this.name == null ? "" : this.name);
        tag.putString("CreativeTab", this.creativeTabs.isEmpty() ? "" : this.creativeTabs.get(0));
        NbtList creativeTabsTag = new NbtList();

        for (String tab : this.creativeTabs)
        {
            if (tab != null && !tab.isEmpty())
            {
                creativeTabsTag.add(NbtString.of(tab));
            }
        }

        tag.put("CreativeTabs", creativeTabsTag);
        tag.putString("Model", this.model == null ? "" : this.model);

        NbtCompound texturesTag = new NbtCompound();

        for (Direction side : Direction.values())
        {
            texturesTag.putString(side.getName(), this.getTexture(side));
        }

        tag.put("Textures", texturesTag);
        tag.putBoolean("FacesInitialized", true);

        NbtCompound blocksTag = new NbtCompound();

        for (Direction side : Direction.values())
        {
            blocksTag.putString(side.getName(), this.getBlockMaterial(side));
        }

        tag.put("Blocks", blocksTag);

        NbtCompound sourcesTag = new NbtCompound();

        for (Direction side : Direction.values())
        {
            Direction source = this.getSourceFace(side);

            if (source != side)
            {
                sourcesTag.putString(side.getName(), source.getName());
            }
        }

        tag.put("SourceFaces", sourcesTag);

        NbtCompound upperTexturesTag = new NbtCompound();
        NbtCompound upperBlocksTag = new NbtCompound();
        NbtCompound upperSourcesTag = new NbtCompound();

        for (Direction side : Direction.values())
        {
            upperTexturesTag.putString(side.getName(), this.getTexture(side, true));
            upperBlocksTag.putString(side.getName(), this.getBlockMaterial(side, true));

            Direction source = this.getSourceFace(side, true);

            if (source != side)
            {
                upperSourcesTag.putString(side.getName(), source.getName());
            }
        }

        tag.put("UpperTextures", upperTexturesTag);
        tag.put("UpperBlocks", upperBlocksTag);
        tag.put("UpperSourceFaces", upperSourcesTag);
        tag.putString("Form", this.form == null ? "full" : this.form);
        tag.putBoolean("Locked", this.locked);
        tag.putBoolean("RotateByView", this.rotateByView);
        tag.putDouble("Hardness", this.hardness);
        tag.putDouble("Resistance", this.resistance);
        tag.putDouble("Slipperiness", this.slipperiness);
        tag.putDouble("SpeedFactor", this.speedFactor);
        tag.putDouble("JumpFactor", this.jumpFactor);
        tag.putInt("Luminance", this.luminance);
        tag.putInt("LightOpacity", this.lightOpacity);
        tag.putBoolean("EmitsRedstone", this.emitsRedstone);
        tag.putInt("RedstonePower", this.redstonePower);
        tag.putInt("TickRate", this.tickRate);
        tag.putBoolean("RandomTick", this.randomTick);
        tag.putBoolean("BoneMeal", this.boneMeal);
        tag.putString("MapColor", this.mapColor == null ? "default" : this.mapColor);
        tag.putString("Material", normalizeMaterial(this.material));
        tag.putString("RandomOffset", this.randomOffset == null ? "NONE" : this.randomOffset);
        tag.putString("RotationMode", this.rotationMode == null ? "none" : this.rotationMode);
        tag.putBoolean("CanTilt", this.canTilt);
        tag.putBoolean("Gravity", this.gravity);
        tag.putBoolean("Replaceable", this.replaceable);
        tag.putBoolean("Unbreakable", this.unbreakable);
        tag.putString("ItemTexture", this.itemTexture == null ? "" : this.itemTexture);
        tag.putString("ParticleTexture", this.particleTexture == null ? "" : this.particleTexture);
        tag.putString("DropItem", this.dropItem == null ? "" : this.dropItem);
        tag.putInt("DropCount", this.dropCount);
        NbtList dropsTag = new NbtList();

        for (BlockDropData drop : this.drops)
        {
            if (drop != null)
            {
                dropsTag.add(drop.serializeNBT());
            }
        }

        tag.put("Drops", dropsTag);
        tag.putInt("DropExperience", Math.max(0, this.dropExperience));
        tag.putBoolean("SilkTouchDropsSelf", this.silkTouchDropsSelf);
        NbtList blockTagsTag = new NbtList();

        for (String blockTag : this.blockTags)
        {
            if (blockTag != null && !blockTag.isEmpty())
            {
                blockTagsTag.add(NbtString.of(blockTag));
            }
        }

        tag.put("BlockTags", blockTagsTag);
        tag.putString("CreativePickItem", this.creativePickItem == null ? "" : this.creativePickItem);
        tag.putBoolean("RequiresTool", this.requiresTool);
        tag.putString("Tool", this.tool == null ? "Not specified" : this.tool);
        tag.putString("ToolTier", this.toolTier == null ? "NONE" : this.toolTier);
        tag.putString("Sound", this.sound == null ? "" : this.sound);
        tag.putString("SoundBreak", this.soundBreak == null ? "" : this.soundBreak);
        tag.putString("SoundStep", this.soundStep == null ? "" : this.soundStep);
        tag.putString("SoundPlace", this.soundPlace == null ? "" : this.soundPlace);
        tag.putString("SoundHit", this.soundHit == null ? "" : this.soundHit);
        tag.putString("SoundFall", this.soundFall == null ? "" : this.soundFall);
        tag.putString("SoundOpen", this.soundOpen == null ? "" : this.soundOpen);
        tag.putString("SoundClose", this.soundClose == null ? "" : this.soundClose);
        tag.putBoolean("Waterlogged", this.waterlogged);
        tag.putBoolean("BothSides", this.bothSides);
        tag.putBoolean("Transparent", this.transparent);
        tag.putString("RenderType", this.renderType == null ? "CUTOUT" : this.renderType);
        tag.putBoolean("HideFluidTexture", this.hideFluidTexture);
        tag.putInt("Flammability", Math.max(0, Math.min(100, this.flammability)));
        tag.putInt("FireSpreadSpeed", Math.max(0, Math.min(100, this.fireSpreadSpeed)));
        tag.putString("PistonReaction", normalizePistonReaction(this.pistonReaction));
        tag.putString("StripBlock", this.stripBlock == null ? "" : this.stripBlock);
        tag.putInt("PlantStages", Math.max(1, Math.min(8, this.plantStages)));
        tag.putString("PlantSoupEffect", this.plantSoupEffect == null ? "" : this.plantSoupEffect);
        tag.putInt("PlantSoupDuration", Math.max(1, Math.min(100000, this.plantSoupDuration)));
        NbtList soils = new NbtList();

        for (String soil : this.plantSoils)
        {
            if (soil != null && !soil.isEmpty())
            {
                soils.add(NbtString.of(soil));
            }
        }

        tag.put("PlantSoils", soils);
        tag.put("ConditionBoneMealSuccess", this.boneMealSuccessCondition.serializeNBT());
        tag.putBoolean("DisableOffset", this.disableOffset);
        tag.putBoolean("EmissiveRendering", this.emissiveRendering);
        tag.putBoolean("PlantsCanStay", this.plantsCanStay);
        tag.putString("TintType", this.tintType == null ? "No tint" : this.tintType);
        tag.putBoolean("ItemTint", this.itemTint);
        tag.putBoolean("Collidable", this.collidable);
        tag.putBoolean("DropsSelf", this.dropsSelf);
        tag.putBoolean("Climbable", this.climbable);
        tag.put("ConditionPlace", this.placeCondition.serializeNBT());
        tag.put("ConditionBoneMeal", this.boneMealCondition.serializeNBT());
        tag.put("ConditionDrop", this.dropCondition.serializeNBT());
        tag.putBoolean("CustomHitbox", this.customHitbox);
        tag.put("HitboxPos1", NBTUtils.vec3dTo(this.hitboxPos1));
        tag.put("HitboxPos2", NBTUtils.vec3dTo(this.hitboxPos2));
        NbtList boxesTag = new NbtList();

        for (BoundingBoxData box : this.boxes)
        {
            boxesTag.add(box.serializeNBT());
        }

        tag.put("Boxes", boxesTag);

        NbtList statesTag = new NbtList();

        for (StatePropertyData property : this.states)
        {
            statesTag.add(property.serializeNBT());
        }

        tag.put("States", statesTag);
        NbtList extraInfoTag = new NbtList();

        for (String line : this.extraInfo)
        {
            extraInfoTag.add(net.minecraft.nbt.NbtString.of(line == null ? "" : line));
        }

        tag.put("ExtraInfo", extraInfoTag);
        tag.putBoolean("BlockEntity", this.blockEntity);
        tag.putBoolean("EntityInventory", this.entityInventory);
        tag.putInt("EntitySlots", this.entitySlots);
        tag.putBoolean("EntityComparator", this.entityComparator);
        tag.putBoolean("EntityDropInventory", this.entityDropInventory);
        tag.putBoolean("EntityOpenGui", this.entityOpenGui);
        tag.putInt("EntityStackSize", Math.max(1, Math.min(64, this.entityStackSize)));
        tag.putString("EntityOutSlots", this.entityOutSlots == null ? "" : this.entityOutSlots);
        tag.putString("EntityInSlots", this.entityInSlots == null ? "" : this.entityInSlots);
        tag.put("TriggerPlace", this.triggerPlace.serializeNBT());
        tag.put("TriggerBreak", this.triggerBreak.serializeNBT());
        tag.put("TriggerInteract", this.triggerInteract.serializeNBT());
        tag.put("TriggerClick", this.triggerClick.serializeNBT());
        tag.put("TriggerEdit", this.triggerEdit.serializeNBT());
        tag.put("TriggerNeighborChanged", this.triggerNeighborChanged.serializeNBT());
        tag.put("TriggerTickUpdate", this.triggerTickUpdate.serializeNBT());
        tag.put("TriggerExplosion", this.triggerExplosion.serializeNBT());
        tag.put("TriggerEntityCollision", this.triggerEntityCollision.serializeNBT());
        tag.put("TriggerEntityWalk", this.triggerEntityWalk.serializeNBT());
        tag.put("TriggerProjectileHit", this.triggerProjectileHit.serializeNBT());
        tag.put("TriggerPlacedByEntity", this.triggerPlacedByEntity.serializeNBT());
        tag.put("TriggerRedstoneOn", this.triggerRedstoneOn.serializeNBT());
        tag.put("TriggerRedstoneOff", this.triggerRedstoneOff.serializeNBT());
        tag.put("TriggerRandomTick", this.triggerRandomTick.serializeNBT());
        tag.put("TriggerBonemeal", this.triggerBonemeal.serializeNBT());

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        this.registryId = tag.getString("RegistryId");
        this.name = tag.contains("Name") ? tag.getString("Name") : "Custom block";
        this.creativeTabs.clear();

        if (tag.contains("CreativeTabs", 9))
        {
            NbtList tabsTag = tag.getList("CreativeTabs", 8);

            for (int i = 0; i < tabsTag.size(); i++)
            {
                String tab = tabsTag.getString(i);

                if (!tab.isEmpty() && !this.creativeTabs.contains(tab))
                {
                    this.creativeTabs.add(tab);
                }
            }
        }
        else if (tag.contains("CreativeTab"))
        {
            String tab = tag.getString("CreativeTab");

            if (!tab.isEmpty())
            {
                this.creativeTabs.add(tab);
            }
        }
        else
        {
            this.creativeTabs.add(CustomContentHelper.DEFAULT_CREATIVE_TAB);
        }

        this.model = tag.getString("Model");

        NbtCompound texturesTag = tag.getCompound("Textures");
        NbtCompound blocksTag = tag.getCompound("Blocks");
        NbtCompound sourcesTag = tag.getCompound("SourceFaces");
        boolean initialized = tag.getBoolean("FacesInitialized");
        Direction legacyFallback = null;

        /*
         * Older configs saved before faces had a default stored only non-empty
         * entries and filled missing sides from the first present material.
         * Recover that behavior for legacy configs; an all-empty legacy block
         * gets the texture block's default texture. New configs always store
         * all six sides explicitly, so "" there means a cleared transparent side.
         */
        if (!initialized)
        {
            for (Direction side : Direction.values())
            {
                if (!texturesTag.getString(side.getName()).isEmpty()
                    || !blocksTag.getString(side.getName()).isEmpty())
                {
                    legacyFallback = side;
                    break;
                }
            }
        }

        this.facesInitialized = true;

        for (Direction side : Direction.values())
        {
            String texture = texturesTag.getString(side.getName());
            String block = blocksTag.getString(side.getName());

            if (!initialized && texture.isEmpty() && block.isEmpty())
            {
                if (legacyFallback != null)
                {
                    texture = texturesTag.getString(legacyFallback.getName());
                    block = blocksTag.getString(legacyFallback.getName());
                }
                else
                {
                    texture = DEFAULT_TEXTURE;
                    block = "";
                }
            }

            this.textures[side.getId()] = texture;
            this.blocks[side.getId()] = block;
            Direction source = Direction.byId(side.getId());

            if (sourcesTag.contains(side.getName()))
            {
                String name = sourcesTag.getString(side.getName());

                for (Direction candidate : Direction.values())
                {
                    if (candidate.getName().equals(name))
                    {
                        source = candidate;
                        break;
                    }
                }
            }

            this.sourceFaces[side.getId()] = source.getId();
        }

        if (tag.contains("UpperTextures") || tag.contains("UpperBlocks") || tag.contains("UpperSourceFaces"))
        {
            NbtCompound upperTexturesTag = tag.getCompound("UpperTextures");
            NbtCompound upperBlocksTag = tag.getCompound("UpperBlocks");
            NbtCompound upperSourcesTag = tag.getCompound("UpperSourceFaces");

            for (Direction side : Direction.values())
            {
                this.upperTextures[side.getId()] = upperTexturesTag.contains(side.getName())
                    ? upperTexturesTag.getString(side.getName()) : this.textures[side.getId()];
                this.upperBlocks[side.getId()] = upperBlocksTag.contains(side.getName())
                    ? upperBlocksTag.getString(side.getName()) : this.blocks[side.getId()];
                Direction source = side;

                if (upperSourcesTag.contains(side.getName()))
                {
                    String name = upperSourcesTag.getString(side.getName());

                    for (Direction candidate : Direction.values())
                    {
                        if (candidate.getName().equals(name))
                        {
                            source = candidate;
                            break;
                        }
                    }
                }
                else
                {
                    Direction lowerSource = Direction.byId(this.sourceFaces[side.getId()]);
                    source = lowerSource == null ? side : lowerSource;
                }

                this.upperSourceFaces[side.getId()] = source.getId();
            }
        }
        else
        {
            this.copyLowerDoorFacesToUpper();
        }

        this.form = tag.contains("Form") ? tag.getString("Form") : "full";

        /* Legacy split slab forms from earlier 1.4.2 builds map to the unified slab base. */
        if ("slab_top".equals(this.form) || "slab_bottom".equals(this.form) || "slab_double".equals(this.form))
        {
            this.form = "slab";
        }
        this.locked = tag.getBoolean("Locked");
        this.rotateByView = tag.getBoolean("RotateByView");
        this.hardness = tag.contains("Hardness") ? tag.getDouble("Hardness") : 1.5D;
        this.resistance = tag.contains("Resistance") ? tag.getDouble("Resistance") : 6.0D;
        this.slipperiness = tag.contains("Slipperiness") ? tag.getDouble("Slipperiness") : 0.6D;
        this.speedFactor = tag.contains("SpeedFactor") ? tag.getDouble("SpeedFactor") : 1.0D;
        this.jumpFactor = tag.contains("JumpFactor") ? tag.getDouble("JumpFactor") : 1.0D;
        this.luminance = Math.max(0, Math.min(15, tag.getInt("Luminance")));
        this.lightOpacity = tag.contains("LightOpacity") ? Math.max(0, Math.min(15, tag.getInt("LightOpacity"))) : 15;
        this.emitsRedstone = tag.getBoolean("EmitsRedstone");
        this.redstonePower = tag.contains("RedstonePower") ? Math.max(0, Math.min(15, tag.getInt("RedstonePower"))) : 15;
        this.tickRate = tag.contains("TickRate") ? Math.max(0, Math.min(100000, tag.getInt("TickRate"))) : 0;
        this.randomTick = tag.getBoolean("RandomTick");
        this.boneMeal = tag.getBoolean("BoneMeal");
        this.mapColor = tag.contains("MapColor") ? tag.getString("MapColor") : "default";
        this.material = normalizeMaterial(tag.contains("Material") ? tag.getString("Material") : "ROCK");
        this.randomOffset = tag.contains("RandomOffset") ? tag.getString("RandomOffset") : "NONE";
        this.rotationMode = tag.contains("RotationMode") ? tag.getString("RotationMode") : "none";
        this.canTilt = tag.getBoolean("CanTilt");
        this.gravity = tag.getBoolean("Gravity");
        this.replaceable = tag.getBoolean("Replaceable");
        this.unbreakable = tag.getBoolean("Unbreakable");
        this.itemTexture = tag.getString("ItemTexture");
        this.particleTexture = tag.getString("ParticleTexture");
        this.dropItem = tag.getString("DropItem");
        this.dropCount = tag.contains("DropCount") ? Math.max(0, Math.min(64, tag.getInt("DropCount"))) : 1;
        this.drops.clear();
        NbtList dropsTag = tag.getList("Drops", 10);

        for (int i = 0; i < dropsTag.size(); i++)
        {
            this.drops.add(BlockDropData.deserialize(dropsTag.getCompound(i)));
        }

        this.dropExperience = tag.contains("DropExperience")
            ? Math.max(0, Math.min(1000000, tag.getInt("DropExperience"))) : 0;
        this.silkTouchDropsSelf = tag.getBoolean("SilkTouchDropsSelf");
        this.blockTags.clear();
        NbtList blockTagsTag = tag.getList("BlockTags", 8);

        for (int i = 0; i < blockTagsTag.size(); i++)
        {
            String blockTag = blockTagsTag.getString(i);

            if (blockTag != null && !blockTag.isEmpty() && !this.blockTags.contains(blockTag))
            {
                this.blockTags.add(blockTag);
            }
        }

        this.creativePickItem = tag.getString("CreativePickItem");
        this.requiresTool = tag.getBoolean("RequiresTool");
        this.tool = tag.contains("Tool") ? tag.getString("Tool") : "Not specified";
        this.toolTier = tag.contains("ToolTier") ? tag.getString("ToolTier") : "NONE";
        this.sound = tag.getString("Sound");
        this.soundBreak = tag.getString("SoundBreak");
        this.soundStep = tag.getString("SoundStep");
        this.soundPlace = tag.getString("SoundPlace");
        this.soundHit = tag.getString("SoundHit");
        this.soundFall = tag.getString("SoundFall");
        this.soundOpen = tag.getString("SoundOpen");
        this.soundClose = tag.getString("SoundClose");
        this.waterlogged = tag.getBoolean("Waterlogged");
        this.bothSides = tag.getBoolean("BothSides");
        this.transparent = tag.contains("Transparent") && tag.getBoolean("Transparent");
        this.renderType = tag.contains("RenderType") ? tag.getString("RenderType") : "SOLID";

        if (!"SOLID".equals(this.renderType) && !"CUTOUT".equals(this.renderType)
            && !"CUTOUT_MIPPED".equals(this.renderType) && !"TRANSLUCENT".equals(this.renderType))
        {
            this.renderType = "CUTOUT";
        }

        this.hideFluidTexture = tag.getBoolean("HideFluidTexture");

        if (tag.contains("Flammability") || tag.contains("FireSpreadSpeed"))
        {
            this.flammability = Math.max(0, Math.min(100, tag.getInt("Flammability")));
            this.fireSpreadSpeed = Math.max(0, Math.min(100, tag.getInt("FireSpreadSpeed")));
        }
        else if (tag.getBoolean("Burnable"))
        {
            /* Old single "Burnable" toggle: keep its previous 5/20 fire values. */
            this.flammability = 5;
            this.fireSpreadSpeed = 20;
        }
        else
        {
            this.flammability = 0;
            this.fireSpreadSpeed = 0;
        }

        this.burnable = false;
        this.pistonReaction = normalizePistonReaction(tag.contains("PistonReaction") ? tag.getString("PistonReaction") : "NORMAL");
        this.stripBlock = tag.contains("StripBlock") ? tag.getString("StripBlock") : "";
        this.plantStages = tag.contains("PlantStages") ? Math.max(1, Math.min(8, tag.getInt("PlantStages"))) : 1;
        this.plantSoupEffect = tag.contains("PlantSoupEffect") ? tag.getString("PlantSoupEffect") : "";
        this.plantSoupDuration = tag.contains("PlantSoupDuration")
            ? Math.max(1, Math.min(100000, tag.getInt("PlantSoupDuration"))) : 100;
        this.plantSoils.clear();
        NbtList soils = tag.getList("PlantSoils", 8);

        for (int i = 0; i < soils.size(); i++)
        {
            String soil = soils.getString(i);

            if (!soil.isEmpty())
            {
                this.plantSoils.add(soil);
            }
        }
        this.disableOffset = tag.getBoolean("DisableOffset");
        this.emissiveRendering = tag.getBoolean("EmissiveRendering");
        this.plantsCanStay = tag.getBoolean("PlantsCanStay");
        this.tintType = tag.contains("TintType") ? tag.getString("TintType") : "No tint";
        this.itemTint = tag.getBoolean("ItemTint");
        this.collidable = !tag.contains("Collidable") || tag.getBoolean("Collidable");
        this.dropsSelf = !tag.contains("DropsSelf") || tag.getBoolean("DropsSelf");
        this.climbable = tag.getBoolean("Climbable");
        this.customHitbox = tag.getBoolean("CustomHitbox");
        this.hardness = Math.max(0D, this.hardness);
        this.resistance = Math.max(0D, this.resistance);
        this.slipperiness = Math.max(0.01D, Math.min(5.0D, this.slipperiness));
        this.speedFactor = Math.max(-1000D, Math.min(1000D, this.speedFactor));
        this.jumpFactor = Math.max(-1000D, Math.min(1000D, this.jumpFactor));

        this.states.clear();

        NbtList statesTag = tag.getList("States", 10);
        int combinations = 1;

        for (int i = 0; i < statesTag.size() && this.states.size() < StatePropertyData.MAX_PROPERTIES; i++)
        {
            StatePropertyData state = StatePropertyData.deserializeNBT(statesTag.getCompound(i));
            boolean duplicate = false;

            for (StatePropertyData existing : this.states)
            {
                if (existing.name.equals(state.name))
                {
                    duplicate = true;
                    break;
                }
            }

            if (!duplicate && !"waterlogged".equals(state.name)
                && combinations * state.getValueCount() <= StatePropertyData.MAX_COMBINATIONS)
            {
                this.states.add(state);
                combinations *= state.getValueCount();
            }
        }

        this.extraInfo.clear();
        NbtList extraInfoTag = tag.getList("ExtraInfo", 8);

        for (int i = 0; i < extraInfoTag.size(); i++)
        {
            this.extraInfo.add(extraInfoTag.getString(i));
        }

        this.blockEntity = tag.getBoolean("BlockEntity");
        this.entityInventory = tag.getBoolean("EntityInventory");
        this.entitySlots = tag.contains("EntitySlots") ? Math.max(1, Math.min(54, tag.getInt("EntitySlots"))) : 27;
        this.entityComparator = tag.getBoolean("EntityComparator");
        this.entityDropInventory = !tag.contains("EntityDropInventory") || tag.getBoolean("EntityDropInventory");
        this.entityOpenGui = tag.getBoolean("EntityOpenGui");
        this.entityStackSize = tag.contains("EntityStackSize")
            ? Math.max(1, Math.min(64, tag.getInt("EntityStackSize"))) : 64;
        this.entityOutSlots = tag.getString("EntityOutSlots");
        this.entityInSlots = tag.getString("EntityInSlots");

        this.boxes.clear();
        NbtList boxesTag = tag.getList("Boxes", 10);

        for (int i = 0; i < boxesTag.size(); i++)
        {
            this.boxes.add(BoundingBoxData.deserializeNBT(boxesTag.getCompound(i)));
        }

        Vec3d pos1 = tag.contains("HitboxPos1") ? NBTUtils.vec3dFrom(tag.get("HitboxPos1")) : null;
        Vec3d pos2 = tag.contains("HitboxPos2") ? NBTUtils.vec3dFrom(tag.get("HitboxPos2")) : null;

        this.hitboxPos1 = pos1 == null ? Vec3d.ZERO : clamp(pos1);
        this.hitboxPos2 = pos2 == null ? new Vec3d(1, 1, 1) : clamp(pos2);

        /* Older configs stored the main hitbox as two points; the editor now
           edits all hitboxes through the boxes list, so migrate it there. */
        if (this.customHitbox && this.boxes.isEmpty())
        {
            double minX = Math.min(this.hitboxPos1.x, this.hitboxPos2.x);
            double minY = Math.min(this.hitboxPos1.y, this.hitboxPos2.y);
            double minZ = Math.min(this.hitboxPos1.z, this.hitboxPos2.z);
            double maxX = Math.max(this.hitboxPos1.x, this.hitboxPos2.x);
            double maxY = Math.max(this.hitboxPos1.y, this.hitboxPos2.y);
            double maxZ = Math.max(this.hitboxPos1.z, this.hitboxPos2.z);

            if (maxX > minX && maxY > minY && maxZ > minZ)
            {
                BoundingBoxData box = new BoundingBoxData();

                box.minX = minX;
                box.minY = minY;
                box.minZ = minZ;
                box.maxX = maxX;
                box.maxY = maxY;
                box.maxZ = maxZ;
                this.boxes.add(box);
            }
        }

        /* The legacy pair is no longer edited; an empty box list falls back
           to a full cube instead of resurrecting an old hidden hitbox. */
        this.hitboxPos1 = Vec3d.ZERO;
        this.hitboxPos2 = new Vec3d(1, 1, 1);

        deserializeTrigger(tag, "TriggerPlace", this.triggerPlace);
        deserializeTrigger(tag, "TriggerBreak", this.triggerBreak);
        deserializeTrigger(tag, "TriggerInteract", this.triggerInteract);
        deserializeTrigger(tag, "TriggerClick", this.triggerClick);
        deserializeTrigger(tag, "TriggerEdit", this.triggerEdit);
        deserializeTrigger(tag, "TriggerNeighborChanged", this.triggerNeighborChanged);
        deserializeTrigger(tag, "TriggerTickUpdate", this.triggerTickUpdate);
        deserializeTrigger(tag, "TriggerExplosion", this.triggerExplosion);
        deserializeTrigger(tag, "TriggerEntityCollision", this.triggerEntityCollision);
        deserializeTrigger(tag, "TriggerEntityWalk", this.triggerEntityWalk);
        deserializeTrigger(tag, "TriggerProjectileHit", this.triggerProjectileHit);
        deserializeTrigger(tag, "TriggerPlacedByEntity", this.triggerPlacedByEntity);
        deserializeTrigger(tag, "TriggerRedstoneOn", this.triggerRedstoneOn);
        deserializeTrigger(tag, "TriggerRedstoneOff", this.triggerRedstoneOff);
        deserializeTrigger(tag, "TriggerRandomTick", this.triggerRandomTick);
        deserializeTrigger(tag, "TriggerBonemeal", this.triggerBonemeal);
        deserializeCondition(tag, "ConditionPlace", this.placeCondition);
        deserializeCondition(tag, "ConditionBoneMeal", this.boneMealCondition);
        deserializeCondition(tag, "ConditionBoneMealSuccess", this.boneMealSuccessCondition);
        deserializeCondition(tag, "ConditionDrop", this.dropCondition);
    }

    private static void deserializeCondition(NbtCompound tag, String key, Condition condition)
    {
        NbtElement element = tag.get(key);
        condition.deserializeNBT(element instanceof NbtCompound compound ? compound : new NbtCompound());
    }

    private static void deserializeTrigger(NbtCompound tag, String key, Trigger trigger)
    {
        NbtElement element = tag.get(key);
        trigger.deserializeNBT(element instanceof NbtCompound compound ? compound : new NbtCompound());
    }

    private static Vec3d clamp(Vec3d value)
    {
        return new Vec3d(clampRange(value.x), clampRange(value.y), clampRange(value.z));
    }

    private static double clampRange(double value)
    {
        return Math.max(-1D, Math.min(2D, value));
    }
}
