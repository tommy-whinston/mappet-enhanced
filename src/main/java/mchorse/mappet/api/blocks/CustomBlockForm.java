package mchorse.mappet.api.blocks;

import java.util.Locale;

/** Selectable block base (MCreator-style), which defines geometry and behavior. */
public enum CustomBlockForm
{
    FULL("full"),
    STAIRS("stairs"),
    SLAB("slab"),
    FENCE("fence"),
    WALL("wall"),
    LEAVES("leaves"),
    TRAPDOOR("trapdoor"),
    PANE("pane"),
    DOOR("door"),
    FENCE_GATE("fence_gate"),
    END_ROD("end_rod"),
    PRESSURE_PLATE("pressure_plate"),
    BUTTON("button"),
    PLANT("plant");

    public final String id;

    CustomBlockForm(String id)
    {
        this.id = id;
    }

    public boolean isSlab()
    {
        return this == SLAB;
    }

    public boolean isStairs()
    {
        return this == STAIRS;
    }

    public boolean isDoor()
    {
        return this == DOOR;
    }

    public boolean isTrapdoor()
    {
        return this == TRAPDOOR;
    }

    public boolean isFence()
    {
        return this == FENCE;
    }

    public boolean isWall()
    {
        return this == WALL;
    }

    public boolean isPane()
    {
        return this == PANE;
    }

    public boolean isLeaves()
    {
        return this == LEAVES;
    }

    public boolean isFenceGate()
    {
        return this == FENCE_GATE;
    }

    public boolean isEndRod()
    {
        return this == END_ROD;
    }

    public boolean isPressurePlate()
    {
        return this == PRESSURE_PLATE;
    }

    public boolean isButton()
    {
        return this == BUTTON;
    }

    public boolean isPlant()
    {
        return this == PLANT;
    }

    /** Shapes with north/east/south/west connection properties. */
    public boolean usesConnections()
    {
        return this == FENCE || this == WALL || this == PANE;
    }

    /** Shapes which always use the horizontal facing property. */
    public boolean usesHorizontalFacing()
    {
        return this == STAIRS || this == TRAPDOOR || this == DOOR || this == FENCE_GATE || this == BUTTON;
    }

    /** Vanilla-compatible waterloggable bases. */
    public boolean isWaterloggable()
    {
        return this == SLAB || this == STAIRS || this == FENCE || this == WALL
            || this == LEAVES || this == TRAPDOOR || this == PANE;
    }

    public static CustomBlockForm byName(String name)
    {
        if (name == null)
        {
            return FULL;
        }

        /* Fast path: canonical ids stored in definitions need no allocation. */
        CustomBlockForm direct = byExactName(name);

        if (direct != null)
        {
            return direct;
        }

        String value = name.trim().toLowerCase(Locale.ROOT);

        direct = byExactName(value);

        return direct == null ? FULL : direct;
    }

    private static CustomBlockForm byExactName(String value)
    {
        return switch (value)
        {
            case "full" -> FULL;
            case "stairs" -> STAIRS;
            case "slab", "slab_top", "slab_bottom", "slab_double" -> SLAB;
            case "fence" -> FENCE;
            case "wall" -> WALL;
            case "leaves" -> LEAVES;
            case "trapdoor" -> TRAPDOOR;
            case "pane" -> PANE;
            case "door" -> DOOR;
            case "fence_gate" -> FENCE_GATE;
            case "end_rod" -> END_ROD;
            case "pressure_plate" -> PRESSURE_PLATE;
            case "button" -> BUTTON;
            case "plant" -> PLANT;
            default -> null;
        };
    }
}
