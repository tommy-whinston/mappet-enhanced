package mchorse.mappet.api.blocks;

import java.util.Locale;

/** Selectable block shape of a custom block. */
public enum CustomBlockForm
{
    FULL("full"),
    SLAB("slab"),
    SLAB_TOP("slab_top"),
    SLAB_DOUBLE("slab_double"),
    STAIRS("stairs"),
    FENCE("fence"),
    WALL("wall"),
    DOOR("door");

    public final String id;

    CustomBlockForm(String id)
    {
        this.id = id;
    }

    public boolean isSlab()
    {
        return this == SLAB || this == SLAB_TOP || this == SLAB_DOUBLE;
    }

    public boolean isStairs()
    {
        return this == STAIRS;
    }

    public boolean isDoor()
    {
        return this == DOOR;
    }

    /** Shapes that have north/east/south/west connection properties. */
    public boolean usesConnections()
    {
        return this == FENCE || this == WALL;
    }

    /** Shapes that need a horizontal facing property. */
    public boolean usesHorizontalFacing()
    {
        return this == STAIRS || this == DOOR;
    }

    public static CustomBlockForm byName(String name)
    {
        if (name == null)
        {
            return FULL;
        }

        String value = name.trim().toLowerCase(Locale.ROOT);

        for (CustomBlockForm form : values())
        {
            if (form.id.equals(value))
            {
                return form;
            }
        }

        return FULL;
    }
}
