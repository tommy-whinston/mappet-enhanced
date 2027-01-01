package mchorse.mappet.client.gui.states;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import mchorse.mappet.api.states.States;
import mchorse.mappet.utils.Colors;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTrackpadElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GuiState extends GuiElement
{
    public GuiTextElement id;
    public GuiIconElement convert;
    public GuiElement value;
    public GuiIconElement remove;

    private String key;
    private States states;

    public GuiState(MinecraftClient mc, String key, States states)
    {
        super(mc);

        this.key = key;
        this.states = states;

        this.id = new GuiTextElement(mc, 1000, this::rename);
        this.id.flex().w(120);
        this.id.setText(key);
        this.convert = new GuiIconElement(mc, Icons.REFRESH, this::convert);
        this.remove = new GuiIconElement(mc, Icons.REMOVE, this::removeState);

        this.flex().row(0).preferred(2);
        this.updateValue();
    }

    public String getKey()
    {
        return this.key;
    }

    private void rename(String key)
    {
        if (this.states.values.containsKey(key) || key.isEmpty())
        {
            this.id.field.setTextColor(Colors.NEGATIVE);

            return;
        }

        this.id.field.setTextColor(0xffffff);

        Object value = this.states.values.remove(this.key);

        this.states.values.put(key, value);
        this.key = key;
    }

    private void convert(GuiIconElement element)
    {
        Object object = this.states.values.get(this.key);

        if (object instanceof String)
        {
            this.states.values.put(this.key, new ArrayList<Object>());
        }
        else if (object instanceof List)
        {
            this.states.values.put(this.key, new LinkedHashMap<String, Object>());
        }
        else if (object instanceof Map)
        {
            this.states.values.put(this.key, 0D);
        }
        else
        {
            this.states.values.put(this.key, "");
        }

        this.updateValue();
    }

    private void removeState(GuiIconElement element)
    {
        this.states.values.remove(this.key);

        GuiElement parent = this.getParentContainer();

        this.removeFromParent();
        parent.resize();
    }

    private void updateValue()
    {
        Object object = this.states.values.get(this.key);

        if (object instanceof String)
        {
            GuiTextElement element = new GuiTextElement(this.mc, 10000, this::updateString);

            element.setText((String) object);
            this.value = element;
        }
        else if (object instanceof List || object instanceof Map)
        {
            GuiTextElement element = new GuiTextElement(this.mc, 10000, this::updateStructured);

            element.setText(new Gson().toJson(object));
            this.value = element;
        }
        else if (object instanceof Boolean)
        {
            GuiToggleElement element = new GuiToggleElement(this.mc, IKey.str(""), (Boolean) object, (b) -> this.updateBoolean(b.isToggled()));

            this.value = element;
        }
        else if (object instanceof Number)
        {
            GuiTrackpadElement element = new GuiTrackpadElement(this.mc, this::updateNumber);

            element.setValue(((Number) object).doubleValue());
            this.value = element;
        }
        else
        {
            GuiTextElement element = new GuiTextElement(this.mc, 10000, this::updateString);

            element.setText(object == null ? "" : String.valueOf(object));
            this.value = element;
        }

        this.removeAll();
        this.add(this.id, this.convert, this.value, this.remove);

        if (this.hasParent())
        {
            this.getParentContainer().resize();
        }
    }

    private void updateStructured(String text)
    {
        try
        {
            JsonElement parsed = JsonParser.parseString(text);
            Object value = fromJson(parsed);

            if (value instanceof List || value instanceof Map)
            {
                this.states.values.put(this.key, value);
            }
        }
        catch (Exception ignored)
        {
        }
    }

    private static Object fromJson(JsonElement element)
    {
        if (element == null || element.isJsonNull())
        {
            return null;
        }

        if (element.isJsonArray())
        {
            JsonArray array = element.getAsJsonArray();
            List<Object> list = new ArrayList<Object>(array.size());

            for (JsonElement item : array)
            {
                list.add(fromJson(item));
            }

            return list;
        }

        if (element.isJsonObject())
        {
            JsonObject object = element.getAsJsonObject();
            Map<String, Object> map = new LinkedHashMap<String, Object>();

            for (String key : object.keySet())
            {
                map.put(key, fromJson(object.get(key)));
            }

            return map;
        }

        JsonPrimitive primitive = element.getAsJsonPrimitive();

        if (primitive.isBoolean())
        {
            return primitive.getAsBoolean();
        }
        else if (primitive.isNumber())
        {
            return primitive.getAsDouble();
        }

        return primitive.getAsString();
    }

    @Override
    public void draw(GuiContext context)
    {
        int x = this.area.x - 2;
        int y = this.area.y - 2;
        int right = this.area.ex() + 2;
        int bottom = this.area.ey() + 2;

        if (this.area.w > 0 && this.area.h > 0)
        {
            GuiDraw.drawRect(x, y, right, bottom, 0xFF14181D);
            GuiDraw.drawRect(x, y, right, y + 1, 0xFF2E353F);
            GuiDraw.drawRect(x, bottom - 1, right, bottom, 0xFF2E353F);
            GuiDraw.drawRect(x, y, x + 1, bottom, 0xFF2E353F);
            GuiDraw.drawRect(right - 1, y, right, bottom, 0xFF2E353F);
        }

        super.draw(context);
    }

    private void updateString(String s)
    {
        this.states.values.put(this.key, s);
    }

    private void updateNumber(double v)
    {
        this.states.values.put(this.key, v);
    }

    private void updateBoolean(boolean v)
    {
        this.states.values.put(this.key, v);
    }
}