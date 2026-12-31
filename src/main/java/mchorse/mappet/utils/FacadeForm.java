package mchorse.mappet.utils;

import mchorse.mappet.Mappet;
import net.minecraft.block.BlockState;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.enums.SlabType;
import net.minecraft.util.StringIdentifiable;

/** Selectable shape of the single texture block. */
public enum FacadeForm implements StringIdentifiable
{
    FULL("full"),
    SLAB("slab"),
    SLAB_TOP("slab_top"),
    SLAB_DOUBLE("slab_double"),
    STAIRS("stairs"),
    FENCE("fence"),
    FENCE_GATE("fence_gate"),
    WALL("wall"),
    CHAIN("chain"),
    BARS("bars"),
    TRAPDOOR("trapdoor"),
    PRESSURE_PLATE("pressure_plate"),
    BUTTON("button"),
    DOOR("door");

    private final String id;

    FacadeForm(String id)
    {
        this.id = id;
    }

    @Override
    public String asString()
    {
        return this.id;
    }

    public boolean isSlab()
    {
        return this == SLAB || this == SLAB_TOP || this == SLAB_DOUBLE;
    }

    public boolean isStairs()
    {
        return this == STAIRS;
    }

    /** Shapes whose orientation depends on the horizontal facing. */
    public boolean usesFacing()
    {
        return this == STAIRS || this == FENCE_GATE || this == TRAPDOOR || this == BUTTON || this == DOOR;
    }

    /** Shapes whose item icon is pre-rotated to match the cube item transform. */
    public boolean rotatesItem()
    {
        return this == STAIRS || this == FENCE || this == WALL;
    }

    public static FacadeForm of(BlockState state)
    {
        if (state.isOf(Mappet.facadeBlock))
        {
            return FULL;
        }

        if (state.isOf(Mappet.facadeSlabBlock))
        {
            SlabType type = state.get(SlabBlock.TYPE);

            return type == SlabType.TOP ? SLAB_TOP : type == SlabType.DOUBLE ? SLAB_DOUBLE : SLAB;
        }

        if (state.isOf(Mappet.facadeStairsBlock))
        {
            return STAIRS;
        }

        if (state.isOf(Mappet.facadeFenceBlock))
        {
            return FENCE;
        }

        if (state.isOf(Mappet.facadeFenceGateBlock))
        {
            return FENCE_GATE;
        }

        if (state.isOf(Mappet.facadeWallBlock))
        {
            return WALL;
        }

        if (state.isOf(Mappet.facadeChainBlock))
        {
            return CHAIN;
        }

        if (state.isOf(Mappet.facadeBarsBlock))
        {
            return BARS;
        }

        if (state.isOf(Mappet.facadeTrapdoorBlock))
        {
            return TRAPDOOR;
        }

        if (state.isOf(Mappet.facadePressurePlateBlock))
        {
            return PRESSURE_PLATE;
        }

        if (state.isOf(Mappet.facadeButtonBlock))
        {
            return BUTTON;
        }

        if (state.isOf(Mappet.facadeDoorBlock))
        {
            return DOOR;
        }

        return FULL;
    }

    public static FacadeForm byName(String name)
    {
        for (FacadeForm form : values())
        {
            if (form.id.equals(name))
            {
                return form;
            }
        }

        return FULL;
    }
}
