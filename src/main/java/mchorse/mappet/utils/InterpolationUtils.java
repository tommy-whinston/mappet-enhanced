package mchorse.mappet.utils;

import mchorse.mclib.utils.Interpolation;

import java.util.Locale;

public final class InterpolationUtils
{
    private InterpolationUtils() {}

    /**
     * Parses an interpolation name case-insensitively and falls back to linear
     * interpolation for unknown or missing names.
     */
    public static Interpolation parse(String name)
    {
        if (name == null)
        {
            return Interpolation.LINEAR;
        }

        try
        {
            return Interpolation.valueOf(name.trim().toUpperCase(Locale.ROOT));
        }
        catch (IllegalArgumentException ignored)
        {
            return Interpolation.LINEAR;
        }
    }
}
