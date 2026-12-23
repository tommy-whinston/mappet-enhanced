package mchorse.mappet.api.blocks;

import java.util.ArrayList;
import java.util.List;

/** Vanilla blockstate property presets mirrored from MCreator's blockstateproperties data list. */
public final class StatePropertyPresets
{
    private static final List<StatePropertyData> PRESETS = new ArrayList<StatePropertyData>();

    static
    {
        add("attached", "ATTACHED", "logic", 0, 1, "");
        add("berries", "BERRIES", "logic", 0, 1, "");
        add("bloom", "BLOOM", "logic", 0, 1, "");
        add("bottom", "BOTTOM", "logic", 0, 1, "");
        add("can_summon", "CAN_SUMMON", "logic", 0, 1, "");
        add("slot_0_occupied", "CHISELED_BOOKSHELF_SLOT_0_OCCUPIED", "logic", 0, 1, "");
        add("slot_1_occupied", "CHISELED_BOOKSHELF_SLOT_1_OCCUPIED", "logic", 0, 1, "");
        add("slot_2_occupied", "CHISELED_BOOKSHELF_SLOT_2_OCCUPIED", "logic", 0, 1, "");
        add("slot_3_occupied", "CHISELED_BOOKSHELF_SLOT_3_OCCUPIED", "logic", 0, 1, "");
        add("slot_4_occupied", "CHISELED_BOOKSHELF_SLOT_4_OCCUPIED", "logic", 0, 1, "");
        add("slot_5_occupied", "CHISELED_BOOKSHELF_SLOT_5_OCCUPIED", "logic", 0, 1, "");
        add("conditional", "CONDITIONAL", "logic", 0, 1, "");
        add("cracked", "CRACKED", "logic", 0, 1, "");
        add("crafting", "CRAFTING", "logic", 0, 1, "");
        add("disarmed", "DISARMED", "logic", 0, 1, "");
        add("drag", "DRAG", "logic", 0, 1, "");
        add("enabled", "ENABLED", "logic", 0, 1, "");
        add("extended", "EXTENDED", "logic", 0, 1, "");
        add("eye", "EYE", "logic", 0, 1, "");
        add("falling", "FALLING", "logic", 0, 1, "");
        add("hanging", "HANGING", "logic", 0, 1, "");
        add("has_book", "HAS_BOOK", "logic", 0, 1, "");
        add("has_bottle_0", "HAS_BOTTLE_0", "logic", 0, 1, "");
        add("has_bottle_1", "HAS_BOTTLE_1", "logic", 0, 1, "");
        add("has_bottle_2", "HAS_BOTTLE_2", "logic", 0, 1, "");
        add("has_record", "HAS_RECORD", "logic", 0, 1, "");
        add("inverted", "INVERTED", "logic", 0, 1, "");
        add("in_wall", "IN_WALL", "logic", 0, 1, "");
        add("lit", "LIT", "logic", 0, 1, "");
        add("locked", "LOCKED", "logic", 0, 1, "");
        add("occupied", "OCCUPIED", "logic", 0, 1, "");
        add("ominous", "OMINOUS", "logic", 0, 1, "");
        add("open", "OPEN", "logic", 0, 1, "");
        add("persistent", "PERSISTENT", "logic", 0, 1, "");
        add("powered", "POWERED", "logic", 0, 1, "");
        add("short", "SHORT", "logic", 0, 1, "");
        add("shrieking", "SHRIEKING", "logic", 0, 1, "");
        add("signal_fire", "SIGNAL_FIRE", "logic", 0, 1, "");
        add("snowy", "SNOWY", "logic", 0, 1, "");
        add("triggered", "TRIGGERED", "logic", 0, 1, "");
        add("unstable", "UNSTABLE", "logic", 0, 1, "");
        add("waterlogged", "WATERLOGGED", "logic", 0, 1, "");
        add("up", "UP", "logic", 0, 1, "");
        add("down", "DOWN", "logic", 0, 1, "");
        add("north", "NORTH", "logic", 0, 1, "");
        add("east", "EAST", "logic", 0, 1, "");
        add("south", "SOUTH", "logic", 0, 1, "");
        add("west", "WEST", "logic", 0, 1, "");
        add("age", "AGE_1", "integer", 0, 1, "");
        add("age", "AGE_2", "integer", 0, 2, "");
        add("age", "AGE_3", "integer", 0, 3, "");
        add("age", "AGE_4", "integer", 0, 4, "");
        add("age", "AGE_5", "integer", 0, 5, "");
        add("age", "AGE_7", "integer", 0, 7, "");
        add("age", "AGE_15", "integer", 0, 15, "");
        add("age", "AGE_25", "integer", 0, 25, "");
        add("bites", "BITES", "integer", 0, 6, "");
        add("candles", "CANDLES", "integer", 1, 4, "");
        add("delay", "DELAY", "integer", 1, 4, "");
        add("distance", "DISTANCE", "integer", 1, 7, "");
        add("dusted", "DUSTED", "integer", 0, 3, "");
        add("eggs", "EGGS", "integer", 1, 4, "");
        add("flower_amount", "FLOWER_AMOUNT", "integer", 1, 4, "");
        add("hatch", "HATCH", "integer", 0, 2, "");
        add("layers", "LAYERS", "integer", 1, 8, "");
        add("level", "LEVEL_CAULDRON", "integer", 1, 3, "");
        add("level", "LEVEL_COMPOSTER", "integer", 0, 8, "");
        add("level", "LEVEL_FLOWING", "integer", 1, 8, "");
        add("honey_level", "LEVEL_HONEY", "integer", 0, 5, "");
        add("level", "LEVEL", "integer", 0, 15, "");
        add("moisture", "MOISTURE", "integer", 0, 7, "");
        add("note", "NOTE", "integer", 0, 24, "");
        add("pickles", "PICKLES", "integer", 1, 4, "");
        add("power", "POWER", "integer", 0, 15, "");
        add("charges", "RESPAWN_ANCHOR_CHARGES", "integer", 0, 4, "");
        add("rotation", "ROTATION_16", "integer", 0, 15, "");
        add("distance", "STABILITY_DISTANCE", "integer", 0, 7, "");
        add("stage", "STAGE", "integer", 0, 1, "");
        add("facing", "FACING", "enum", 0, 0, "down,up,north,south,west,east");
        add("facing", "FACING_HOPPER", "enum", 0, 0, "down,north,south,west,east");
        add("facing", "HORIZONTAL_FACING", "enum", 0, 0, "north,south,west,east");
        add("facing", "VERTICAL_DIRECTION", "enum", 0, 0, "down,up");
        add("axis", "AXIS", "enum", 0, 0, "x,y,z");
        add("axis", "HORIZONTAL_AXIS", "enum", 0, 0, "x,z");
        add("face", "ATTACH_FACE", "enum", 0, 0, "floor,wall,ceiling");
        add("leaves", "BAMBOO_LEAVES", "enum", 0, 0, "none,small,large");
        add("part", "BED_PART", "enum", 0, 0, "head,foot");
        add("attachment", "BELL_ATTACHMENT", "enum", 0, 0, "floor,ceiling,single_wall,double_wall");
        add("type", "CHEST_TYPE", "enum", 0, 0, "single,left,right");
        add("hinge", "DOOR_HINGE", "enum", 0, 0, "left,right");
        add("half", "DOUBLE_BLOCK_HALF", "enum", 0, 0, "upper,lower");
        add("thickness", "DRIPSTONE_THICKNESS", "enum", 0, 0, "tip_merge,tip,frustum,middle,base");
        add("half", "HALF", "enum", 0, 0, "top,bottom");
        add("mode", "MODE_COMPARATOR", "enum", 0, 0, "compare,subtract");
        add("instrument", "NOTEBLOCK_INSTRUMENT", "enum", 0, 0, "harp,basedrum,snare,hat,bass,flute,bell,guitar,chime,xylophone,iron_xylophone,cow_bell,didgeridoo,bit,banjo,pling,zombie,skeleton,creeper,dragon,wither_skeleton,piglin,custom_head");
        add("orientation", "ORIENTATION", "enum", 0, 0, "down_east,down_north,down_south,down_west,up_east,up_north,up_south,up_west,west_up,east_up,north_up,south_up");
        add("type", "PISTON_TYPE", "enum", 0, 0, "normal,sticky");
        add("shape", "RAIL_SHAPE", "enum", 0, 0, "north_south,east_west,ascending_east,ascending_west,ascending_north,ascending_south,south_east,south_west,north_west,north_east");
        add("shape", "RAIL_SHAPE_STRAIGHT", "enum", 0, 0, "north_south,east_west,ascending_east,ascending_west,ascending_north,ascending_south");
        add("sculk_sensor_phase", "SCULK_SENSOR_PHASE", "enum", 0, 0, "inactive,active,cooldown");
        add("type", "SLAB_TYPE", "enum", 0, 0, "top,bottom,double");
        add("shape", "STAIRS_SHAPE", "enum", 0, 0, "straight,inner_left,inner_right,outer_left,outer_right");
        add("mode", "STRUCTUREBLOCK_MODE", "enum", 0, 0, "save,load,corner,data");
        add("tilt", "TILT", "enum", 0, 0, "none,unstable,partial,full");
        add("trial_spawner_state", "TRIAL_SPAWNER_STATE", "enum", 0, 0, "inactive,waiting_for_players,active,waiting_for_reward_ejection,ejecting_reward,cooldown");
        add("vault_state", "VAULT_STATE", "enum", 0, 0, "inactive,active,unlocking,ejecting");
        add("north", "NORTH_WALL", "enum", 0, 0, "none,low,tall");
        add("south", "SOUTH_WALL", "enum", 0, 0, "none,low,tall");
        add("west", "WEST_WALL", "enum", 0, 0, "none,low,tall");
        add("east", "EAST_WALL", "enum", 0, 0, "none,low,tall");
        add("north", "NORTH_REDSTONE", "enum", 0, 0, "up,side,none");
        add("south", "SOUTH_REDSTONE", "enum", 0, 0, "up,side,none");
        add("west", "WEST_REDSTONE", "enum", 0, 0, "up,side,none");
        add("east", "EAST_REDSTONE", "enum", 0, 0, "up,side,none");
    }

    private StatePropertyPresets() {}

    private static void add(String name, String label, String type, int min, int max, String values)
    {
        StatePropertyData data = new StatePropertyData();
        data.name = name;
        data.label = label;
        data.type = type;
        data.min = min;
        data.max = max;
        data.values = values;
        data.normalize();
        PRESETS.add(data);
    }

    public static List<StatePropertyData> get()
    {
        List<StatePropertyData> result = new ArrayList<StatePropertyData>();
        for (StatePropertyData preset : PRESETS)
        {
            result.add(preset.copy());
        }
        return result;
    }
}
