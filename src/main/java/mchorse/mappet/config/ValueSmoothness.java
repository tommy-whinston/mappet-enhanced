package mchorse.mappet.config;

import mchorse.mclib.config.values.ValueFloat;

/**
 * Marker value so the client config screen can render it as a slider instead
 * of the default draggable number field.
 */
public class ValueSmoothness extends ValueFloat
{
    public ValueSmoothness(String name, float defaultValue, float min, float max)
    {
        super(name, defaultValue, min, max);
    }
}
