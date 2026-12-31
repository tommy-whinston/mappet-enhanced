package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.data.ScriptBox;
import mchorse.mappet.api.scripts.user.data.ScriptVector;

import java.util.List;

/**
 * Local world-space overlay rendered without creating server entities.
 *
 * <p>Obtain it with {@code c.getClient().getWorldOverlay()}. Every method adds
 * a shape and returns an {@link IScriptWorldShape} handle that can be used to
 * set duration, render through walls, attach to an entity or remove the shape.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var overlay = c.getClient().getWorldOverlay();
 *     var player = c.getPlayer();
 *
 *     if (player === null)
 *     {
 *         return;
 *     }
 *
 *     var pos = player.getPosition();
 *     var marker = overlay.filledBox(
 *         mappet.box(pos.x - 2, pos.y, pos.z - 2, pos.x + 2, pos.y + 3, pos.z + 2),
 *         0x3333ff33, 0xff33ff33, 2);
 *     var line = overlay.line(
 *         mappet.vector(pos.x, pos.y, pos.z),
 *         mappet.vector(pos.x + 10, pos.y + 2, pos.z), 0xffffaa00, 2);
 *
 *     marker.setDuration(100).setThroughWalls(true);
 *     line.setDuration(100).setThroughWalls(true).setMaxDistance(64);
 *     overlay.text(mappet.vector(pos.x, pos.y + 4, pos.z), "Objective marker", 0xffffff00, 1.5);
 * }
 * }</pre>
 */
public interface IScriptWorldOverlay
{
    /**
     * Draws a straight line between two world positions with the given ARGB
     * color and width (width is clamped to at least {@code 0.5}).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var overlay = c.getClient().getWorldOverlay();
     *     var shape = overlay.line(mappet.vector(0, 64, 0), mappet.vector(10, 64, 0), 0xffff3333, 2);
     *
     *     shape.setDuration(100);
     * }
     * }</pre>
     *
     * @param from start position
     * @param to end position
     * @param color ARGB color
     * @param width line width
     * @return created shape handle
     */
    IScriptWorldShape line(ScriptVector from, ScriptVector to, int color, float width);

    /**
     * Draws a wireframe box with the given ARGB outline color and width (width
     * is clamped to at least {@code 0.5}).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var overlay = c.getClient().getWorldOverlay();
     *     var box = mappet.box(-5, 60, -5, 5, 70, 5);
     *     var shape = overlay.box(box, 0xff33ff33, 2);
     *
     *     shape.setDuration(100);
     * }
     * }</pre>
     *
     * @param box box to outline
     * @param color ARGB outline color
     * @param width outline width
     * @return created shape handle
     */
    IScriptWorldShape box(ScriptBox box, int color, float width);

    /**
     * Draws a box with filled faces using the given fill color and a wireframe
     * outline using the given outline color and width.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var overlay = c.getClient().getWorldOverlay();
     *     var box = mappet.box(-5, 60, -5, 5, 70, 5);
     *     var shape = overlay.filledBox(box, 0x3333ff33, 0xff33ff33, 2);
     *
     *     shape.setDuration(100);
     * }
     * }</pre>
     *
     * @param box box to draw
     * @param fillColor ARGB color of filled faces
     * @param outlineColor ARGB color of the outline
     * @param width outline width
     * @return created shape handle
     */
    IScriptWorldShape filledBox(ScriptBox box, int fillColor, int outlineColor, float width);

    /**
     * Draws a thick beam between two world positions with the given ARGB color
     * and width (width is clamped to at least {@code 1}).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var overlay = c.getClient().getWorldOverlay();
     *     var from = mappet.vector(0, 64, 0);
     *     var to = mappet.vector(0, 80, 0);
     *     var shape = overlay.beam(from, to, 0xff00ffff, 4);
     *
     *     shape.setDuration(60);
     * }
     * }</pre>
     *
     * @param from beam start position
     * @param to beam end position
     * @param color ARGB color
     * @param width beam width
     * @return created shape handle
     */
    IScriptWorldShape beam(ScriptVector from, ScriptVector to, int color, float width);

    /**
     * Draws a connected polyline through the given list of points with the
     * given ARGB color and width (width is clamped to at least {@code 0.5}).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var overlay = c.getClient().getWorldOverlay();
     *     var ArrayList = Java.type("java.util.ArrayList");
     *     var points = new ArrayList();
     *
     *     points.add(mappet.vector(0, 64, 0));
     *     points.add(mappet.vector(5, 66, 0));
     *     points.add(mappet.vector(10, 64, 5));
     *
     *     var shape = overlay.polyline(points, 0xffffaa00, 2);
     *
     *     shape.setDuration(100);
     * }
     * }</pre>
     *
     * @param points list of points to connect in order
     * @param color ARGB color
     * @param width line width
     * @return created shape handle
     */
    IScriptWorldShape polyline(List<ScriptVector> points, int color, float width);

    /**
     * Draws a camera-facing textured sprite centered at the given position.
     * The texture is a resource location such as
     * {@code "mappet:textures/block/region.png"} and is tinted with the given
     * ARGB color; width and height are in blocks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var overlay = c.getClient().getWorldOverlay();
     *     var shape = overlay.sprite(mappet.vector(0, 65, 0), "mappet:textures/block/region.png", 1, 1, 0xffffffff);
     *
     *     shape.setDuration(100);
     * }
     * }</pre>
     *
     * @param pos sprite center position
     * @param texture resource location of the sprite texture
     * @param width sprite width in blocks
     * @param height sprite height in blocks
     * @param color ARGB tint color
     * @return created shape handle
     */
    IScriptWorldShape sprite(ScriptVector pos, String texture, float width, float height, int color);

    /**
     * Draws floating text in world space at the given position with the given
     * ARGB color and scale (scale values {@code <= 0} default to {@code 1}).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var overlay = c.getClient().getWorldOverlay();
     *     var shape = overlay.text(mappet.vector(0, 66, 0), "Objective marker", 0xffffff00, 1.5);
     *
     *     shape.setDuration(100);
     * }
     * }</pre>
     *
     * @param pos text position
     * @param text text to display
     * @param color ARGB text color
     * @param scale text scale
     * @return created shape handle
     */
    IScriptWorldShape text(ScriptVector pos, String text, int color, float scale);

    /**
     * Removes all world shapes created through this overlay.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getClient().getWorldOverlay().clear();
     *     c.send("Removed all world overlay shapes");
     * }
     * }</pre>
     */
    void clear();
}
