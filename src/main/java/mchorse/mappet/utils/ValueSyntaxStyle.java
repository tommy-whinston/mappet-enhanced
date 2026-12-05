package mchorse.mappet.utils;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import mchorse.mappet.client.gui.scripts.themes.Themes;
import mchorse.mappet.client.gui.scripts.utils.SyntaxStyle;
import mchorse.mclib.config.values.Value;

public class ValueSyntaxStyle extends Value
{
    private SyntaxStyle style = new SyntaxStyle();
    private String file = "monokai.json";

    public ValueSyntaxStyle(String id)
    {
        super(id);

        this.clientSide();
    }

    public SyntaxStyle get()
    {
        return this.style;
    }

    public String getFile()
    {
        return this.file;
    }

    public void set(String file, SyntaxStyle style)
    {
        this.file = file;
        this.style = new SyntaxStyle(style.toNBT());

        this.saveLater();
    }

    /** Reload the selected theme after the client theme folder is initialized. */
    public void reloadStyle()
    {
        SyntaxStyle style = Themes.readTheme(Themes.themeFile(this.file));

        if (style != null)
        {
            this.style = style;
        }
    }

    @Override
    public void valueFromJSON(JsonElement element)
    {
        /* Config is loaded before the client theme directory is initialized.
         * Keep the selected filename even when the style cannot be read yet;
         * Themes.initiate() reloads it once the directory is ready. */
        this.file = element.getAsString();

        if (Themes.isInitiated())
        {
            this.reloadStyle();
        }
    }

    @Override
    public JsonElement valueToJSON()
    {
        return new JsonPrimitive(this.file);
    }

    @Override
    public void copy(Value value)
    {
        if (value instanceof ValueSyntaxStyle)
        {
            ValueSyntaxStyle config = (ValueSyntaxStyle) value;

            this.file = config.file;
            this.style = new SyntaxStyle(config.style.toNBT());
        }
    }
}
