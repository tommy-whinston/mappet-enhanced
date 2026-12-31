package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.data.ScriptBox;
import mchorse.mappet.api.scripts.user.data.ScriptVector;

import java.util.List;

/**
 * Local world-space overlay rendered without creating server entities.
 */
public interface IScriptWorldOverlay
{
    IScriptWorldShape line(ScriptVector from, ScriptVector to, int color, float width);

    IScriptWorldShape box(ScriptBox box, int color, float width);

    IScriptWorldShape filledBox(ScriptBox box, int fillColor, int outlineColor, float width);

    IScriptWorldShape beam(ScriptVector from, ScriptVector to, int color, float width);

    IScriptWorldShape polyline(List<ScriptVector> points, int color, float width);

    IScriptWorldShape sprite(ScriptVector pos, String texture, float width, float height, int color);

    IScriptWorldShape text(ScriptVector pos, String text, int color, float scale);

    /** Removes all world shapes created through this overlay. */
    void clear();
}
