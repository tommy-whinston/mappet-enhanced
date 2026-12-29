package mchorse.mappet.utils;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Direction;

/**
 * Rotation modes for texture blocks. They mirror the custom block rotation
 * modes, but instead of a block model they rotate the six authored face
 * materials on placement.
 */
public final class FacadeRotation
{
    public static final String NONE = "none";
    public static final String Y_PLAYER = "y_player";
    public static final String Y_FACE = "y_face";
    public static final String DU_PLAYER = "du_player";
    public static final String DU_FACE = "du_face";
    public static final String LOG = "log";

    public static final String[] MODES = {NONE, Y_PLAYER, Y_FACE, DU_PLAYER, DU_FACE, LOG};

    private FacadeRotation() {}

    public static String normalize(String mode)
    {
        if (mode != null)
        {
            for (String value : MODES)
            {
                if (value.equals(mode))
                {
                    return value;
                }
            }
        }

        return NONE;
    }

    /**
     * Returns a copy of the facade tag with all six face entries rotated from
     * the tag's current orientation reference to the placement orientation.
     * The new reference is stored in {@code RotationFront}/{@code RotationUp},
     * so picking up and placing an already rotated block rotates relative to
     * how it currently looks.
     */
    public static NbtCompound rotateFaces(NbtCompound tag, String mode, Direction clickedSide,
        Direction horizontalPlayerFacing, Direction playerLookDirection)
    {
        Direction[] desired = mappingFor(mode, clickedSide, horizontalPlayerFacing, playerLookDirection);
        Direction[] current = referenceMapping(tag);
        Direction[] delta = new Direction[6];

        for (Direction canonical : Direction.values())
        {
            delta[current[canonical.getId()].getId()] = desired[canonical.getId()];
        }

        NbtCompound rotated = tag.copy();

        for (Direction side : Direction.values())
        {
            rotated.remove(side.getName());
        }

        for (Direction from : Direction.values())
        {
            if (tag.contains(from.getName()))
            {
                Direction to = delta[from.getId()];

                rotated.put(to.getName(), tag.getCompound(from.getName()).copy());
            }
        }

        rotated.putString("RotationFront", desired[Direction.NORTH.getId()].getName());
        rotated.putString("RotationUp", desired[Direction.UP.getId()].getName());

        return rotated;
    }

    /** Resets the orientation reference to the canonical north/front, up/top layout. */
    public static void resetReference(NbtCompound tag)
    {
        tag.putString("RotationFront", Direction.NORTH.getName());
        tag.putString("RotationUp", Direction.UP.getName());
    }

    /** Orientation reference stored in a tag, falling back to the legacy Facing value. */
    public static Direction[] referenceMapping(NbtCompound tag)
    {
        Direction front = directionByName(tag.getString("RotationFront"));
        Direction up = directionByName(tag.getString("RotationUp"));

        if (front == null || up == null || front.getAxis() == up.getAxis())
        {
            Direction legacy = directionByName(tag.getString("Facing"));

            front = legacy != null && legacy.getAxis().isHorizontal() ? legacy : Direction.NORTH;
            up = Direction.UP;
        }

        return mappingFromBasis(front, up);
    }

    public static Direction directionByName(String name)
    {
        if (name == null || name.isEmpty())
        {
            return null;
        }

        for (Direction side : Direction.values())
        {
            if (side.getName().equals(name))
            {
                return side;
            }
        }

        return null;
    }

    /** Rotation matrix defined by where the canonical north and up directions currently point. */
    public static Direction[] mappingFromBasis(Direction front, Direction up)
    {
        if (front == null || up == null || front.getAxis() == up.getAxis())
        {
            return identity();
        }

        Direction east = cross(front, up);
        Direction[] mapping = new Direction[6];

        mapping[Direction.NORTH.getId()] = front;
        mapping[Direction.SOUTH.getId()] = front.getOpposite();
        mapping[Direction.UP.getId()] = up;
        mapping[Direction.DOWN.getId()] = up.getOpposite();
        mapping[Direction.EAST.getId()] = east;
        mapping[Direction.WEST.getId()] = east.getOpposite();

        return mapping;
    }

    private static Direction cross(Direction a, Direction b)
    {
        int ax = a.getOffsetX();
        int ay = a.getOffsetY();
        int az = a.getOffsetZ();
        int bx = b.getOffsetX();
        int by = b.getOffsetY();
        int bz = b.getOffsetZ();
        int x = ay * bz - az * by;
        int y = az * bx - ax * bz;
        int z = ax * by - ay * bx;

        if (x > 0) return Direction.EAST;
        if (x < 0) return Direction.WEST;
        if (y > 0) return Direction.UP;
        if (y < 0) return Direction.DOWN;
        if (z > 0) return Direction.SOUTH;

        return Direction.NORTH;
    }

    /** Mapping from the authored face direction to the placed face direction. */
    public static Direction[] mappingFor(String mode, Direction clickedSide, Direction horizontalPlayerFacing,
        Direction playerLookDirection)
    {
        String normalized = normalize(mode);

        switch (normalized)
        {
            case Y_PLAYER:
            {
                Direction look = horizontalPlayerFacing == null ? Direction.NORTH : horizontalPlayerFacing;

                return frontMapping(look.getOpposite());
            }

            case Y_FACE:
                return frontMapping(clickedSide != null && clickedSide.getAxis().isHorizontal()
                    ? clickedSide : Direction.NORTH);

            case DU_PLAYER:
            {
                Direction look = playerLookDirection == null ? Direction.NORTH : playerLookDirection;

                return frontMapping(look.getOpposite());
            }

            case DU_FACE:
                return frontMapping(clickedSide == null ? Direction.NORTH : clickedSide);

            case LOG:
                return logMapping(clickedSide == null ? Direction.Axis.Y : clickedSide.getAxis());

            default:
                return identity();
        }
    }

    private static Direction[] identity()
    {
        Direction[] mapping = new Direction[6];

        for (Direction side : Direction.values())
        {
            mapping[side.getId()] = side;
        }

        return mapping;
    }

    /** Rotation that points the authored north/front face towards the given direction. */
    private static Direction[] frontMapping(Direction front)
    {
        Direction[] mapping = identity();

        switch (front)
        {
            case EAST:
                return yawMapping(1);
            case SOUTH:
                return yawMapping(2);
            case WEST:
                return yawMapping(3);
            case UP:
                return pitchMapping(270);
            case DOWN:
                return pitchMapping(90);
            default:
                return mapping;
        }
    }

    /** JSON y rotation in 90 degree clockwise steps: north -> east -> south -> west. */
    private static Direction[] yawMapping(int quarterTurns)
    {
        Direction[] mapping = new Direction[6];

        for (Direction side : Direction.values())
        {
            Direction result = side;

            for (int i = 0; i < quarterTurns; i++)
            {
                result = rotateYClockwise(result);
            }

            mapping[side.getId()] = result;
        }

        return mapping;
    }

    private static Direction rotateYClockwise(Direction side)
    {
        return switch (side)
        {
            case NORTH -> Direction.EAST;
            case EAST -> Direction.SOUTH;
            case SOUTH -> Direction.WEST;
            case WEST -> Direction.NORTH;
            default -> side;
        };
    }

    /** JSON x rotation in degrees (90, 180, 270). */
    private static Direction[] pitchMapping(int degrees)
    {
        int steps = Math.floorMod(degrees, 360) / 90;
        Direction[] mapping = new Direction[6];

        for (Direction side : Direction.values())
        {
            Direction result = side;

            for (int i = 0; i < steps; i++)
            {
                result = rotateX90(result);
            }

            mapping[side.getId()] = result;
        }

        return mapping;
    }

    /** JSON x=90: the north face tips down (observer facing=down). */
    private static Direction rotateX90(Direction side)
    {
        return switch (side)
        {
            case NORTH -> Direction.DOWN;
            case DOWN -> Direction.SOUTH;
            case SOUTH -> Direction.UP;
            case UP -> Direction.NORTH;
            default -> side;
        };
    }

    /** Log/pillar placement: the authored top-bottom axis follows the clicked side axis. */
    private static Direction[] logMapping(Direction.Axis axis)
    {
        if (axis == Direction.Axis.X)
        {
            Direction[] pitch = pitchMapping(90);
            Direction[] yaw = yawMapping(1);
            Direction[] mapping = new Direction[6];

            for (Direction side : Direction.values())
            {
                mapping[side.getId()] = yaw[pitch[side.getId()].getId()];
            }

            return mapping;
        }

        if (axis == Direction.Axis.Z)
        {
            return pitchMapping(90);
        }

        return identity();
    }
}
