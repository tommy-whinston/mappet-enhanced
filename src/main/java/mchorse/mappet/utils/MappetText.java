package mchorse.mappet.utils;

import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

/**
 * Text helpers for values coming from scripts.
 *
 * <p>A Java {@code null} passed to {@link Text#literal(String)} produces an
 * empty component that Minecraft serializes as {@code {}}. Clients cannot
 * deserialize that and disconnect with {@code JsonParseException: Don't know
 * how to turn {} into a Component}. Script values are frequently null (for
 * example {@code c.getValue("missing")}), so script-facing text must always be
 * converted to a safe literal.</p>
 */
public final class MappetText
{
    private MappetText() {}

    public static MutableText literal(String text)
    {
        return Text.literal(text == null ? "" : text);
    }
}
