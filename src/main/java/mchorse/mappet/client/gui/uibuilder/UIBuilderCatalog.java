package mchorse.mappet.client.gui.uibuilder;

import mchorse.mappet.api.ui.components.UIComponent;
import mchorse.mappet.api.ui.components.UIComponentRegistry;
import mchorse.mappet.api.ui.components.UIGraphicsComponent;
import mchorse.mappet.api.ui.components.UILayoutComponent;
import mchorse.mappet.api.ui.components.UIMorphComponent;
import mchorse.mappet.api.ui.components.UIStackComponent;
import mchorse.mappet.api.ui.components.UITabsComponent;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Catalog of all UI components available in the visual UI builder, plus
 * reflection helpers shared by the inspector and the code generator.
 */
public final class UIBuilderCatalog
{
    public static class TypeDef
    {
        public final String id;
        public final String label;
        public final String method;
        public final int defaultWidth;
        public final int defaultHeight;

        public TypeDef(String id, String label, String method, int defaultWidth, int defaultHeight)
        {
            this.id = id;
            this.label = label;
            this.method = method;
            this.defaultWidth = defaultWidth;
            this.defaultHeight = defaultHeight;
        }
    }

    public static final List<TypeDef> TYPES = new ArrayList<TypeDef>();
    public static final Map<String, TypeDef> BY_ID = new LinkedHashMap<String, TypeDef>();
    public static final Map<String, TypeDef> BY_LABEL = new LinkedHashMap<String, TypeDef>();

    private UIBuilderCatalog()
    {}

    private static void add(String id, String label, String method, int w, int h)
    {
        TypeDef def = new TypeDef(id, label, method, w, h);

        TYPES.add(def);
        BY_ID.put(id, def);
        BY_LABEL.put(label, def);
    }

    static
    {
        add("button", "Button", "button", 100, 20);
        add("icon", "Icon Button", "icon", 20, 20);
        add("label", "Label", "label", 100, 12);
        add("text", "Text", "text", 120, 20);
        add("textbox", "Textbox", "textbox", 120, 20);
        add("textarea", "Textarea", "textarea", 140, 60);
        add("toggle", "Toggle", "toggle", 120, 16);
        add("switch", "Switch", "switchControl", 130, 20);
        add("trackpad", "Trackpad", "trackpad", 100, 20);
        add("slider", "Slider", "slider", 120, 20);
        add("range", "Range", "range", 120, 20);
        add("stepper", "Stepper", "stepper", 90, 20);
        add("knob", "Knob", "knob", 64, 64);
        add("starrating", "Star Rating", "starRating", 110, 20);
        add("palette", "Palette", "palette", 100, 60);
        add("color", "Color Picker", "color", 80, 22);
        add("keybind", "Keybind", "keybind", 110, 20);
        add("dropdown", "Dropdown", "dropdown", 120, 20);
        add("cycle", "Cycle", "cycle", 120, 20);
        add("segmented", "Segmented", "segmented", 180, 24);
        add("radiogroup", "Radio Group", "radioGroup", 140, 80);
        add("multilist", "Multi Select", "multiList", 150, 100);
        add("strings", "String List", "stringList", 140, 100);
        add("searchlist", "Search List", "searchList", 140, 100);
        add("pagination", "Pagination", "pagination", 180, 22);
        add("progressbar", "Progress Bar", "progressBar", 140, 16);
        add("progresssteps", "Progress Steps", "progressSteps", 220, 40);
        add("circularprogress", "Circular Progress", "circularProgress", 64, 64);
        add("spinner", "Spinner", "spinner", 32, 32);
        add("statusdot", "Status Dot", "statusDot", 120, 16);
        add("avatar", "Avatar", "avatar", 36, 36);
        add("codeblock", "Code Block", "codeBlock", 200, 80);
        add("marquee", "Marquee", "marquee", 200, 18);
        add("timeline", "Timeline", "timeline", 200, 100);
        add("breadcrumb", "Breadcrumb", "breadcrumb", 200, 20);
        add("tabs", "Tabs", "tabs", 240, 140);
        add("collapse", "Collapse", "collapse", 200, 90);
        add("panel", "Panel", "panel", 200, 120);
        add("layout", "Layout / Column / Row / Grid", "layout", 200, 120);
        add("table", "Table", "table", 240, 120);
        add("infocard", "Info Card", "infoCard", 180, 54);
        add("itemgrid", "Item Grid", "itemGrid", 130, 90);
        add("linechart", "Line Chart", "lineChart", 200, 100);
        add("barchart", "Bar Chart", "barChart", 200, 100);
        add("badge", "Badge", "badge", 90, 16);
        add("alert", "Alert", "alert", 220, 54);
        add("image", "Image", "image", 64, 64);
        add("texture", "Texture", "texture", 64, 64);
        add("morph", "Morph", "morph", 80, 80);
        add("item", "Item Stack", "item", 22, 22);
        add("clickarea", "Click Area", "click", 100, 100);
        add("separator", "Separator", "separator", 140, 2);
        add("graphics", "Graphics Canvas", "graphics", 220, 130);
    }

    public static UIComponent create(TypeDef def)
    {
        UIComponent component = UIComponentRegistry.create(def.id);

        if (component == null)
        {
            component = UIComponentRegistry.create("label");
        }

        if (component != null)
        {
            component.x.value = 0.5F;
            component.x.anchor = 0.5F;
            component.y.value = 0.5F;
            component.y.anchor = 0.5F;
            component.w.value = 0F;
            component.w.offset = def.defaultWidth;
            component.h.value = 0F;
            component.h.offset = def.defaultHeight;
            UIBuilderDefaults.apply(component);
        }

        return component;
    }

    public static String typeId(UIComponent component)
    {
        return UIComponentRegistry.getType(component);
    }

    public static TypeDef typeDef(UIComponent component)
    {
        String id = typeId(component);
        TypeDef def = id == null ? null : BY_ID.get(id);

        if (def == null)
        {
            def = new TypeDef(id == null ? "component" : id, id == null ? "Component" : id, "label", 100, 20);
        }

        return def;
    }

    public static String localizedLabel(TypeDef def)
    {
        if (def == null)
        {
            return "";
        }

        String key = "mappet.gui.ui_builder.type." + def.id;
        String translated = I18n.translate(key);

        return translated.equals(key) ? def.label : translated;
    }

    public static String describe(UIComponent component)
    {
        TypeDef def = typeDef(component);
        String label = localizedLabel(def);
        String extra = component.id == null ? "" : component.id;

        if (extra.isEmpty())
        {
            extra = fieldString(component, "label");

            if (extra.isEmpty())
            {
                extra = fieldString(component, "text");
            }
        }

        if (!extra.isEmpty())
        {
            return label + "  ·  " + shorten(extra, 22);
        }

        return label;
    }

    private static String fieldString(UIComponent component, String name)
    {
        try
        {
            Field field = findField(component.getClass(), name);

            if (field != null)
            {
                Object value = field.get(component);

                return value == null ? "" : String.valueOf(value);
            }
        }
        catch (Exception e)
        {}

        return "";
    }

    public static String shorten(String text, int max)
    {
        if (text == null)
        {
            return "";
        }

        text = text.replace("\n", " ").replace("\r", " ");

        if (text.length() <= max)
        {
            return text;
        }

        return text.substring(0, max - 3) + "...";
    }

    /* Editable fields */

    private static final List<String> BASE_SKIP = Arrays.asList(
        "id", "tooltip", "visible", "enabled", "tooltipDirection",
        "marginTop", "marginBottom", "marginLeft", "marginRight",
        "x", "y", "w", "h", "updateDelay", "keybinds", "context",
        "children", "changedProperties", "graphics", "stack", "morph",
        "pos", "rot"
    );

    public static List<Field> editableFields(UIComponent component)
    {
        LinkedHashMap<String, Field> fields = new LinkedHashMap<String, Field>();
        Class<?> cls = component.getClass();

        while (cls != null && cls != UIComponent.class && cls != Object.class)
        {
            for (Field field : cls.getDeclaredFields())
            {
                String name = field.getName();

                if (fields.containsKey(name) || BASE_SKIP.contains(name))
                {
                    continue;
                }

                int mod = field.getModifiers();

                if (Modifier.isStatic(mod) || Modifier.isTransient(mod) || Modifier.isFinal(mod) || field.isSynthetic())
                {
                    continue;
                }

                if (!Modifier.isPublic(mod))
                {
                    continue;
                }

                if (!isSupportedField(component, field))
                {
                    continue;
                }

                fields.put(name, field);
            }

            cls = cls.getSuperclass();
        }

        return new ArrayList<Field>(fields.values());
    }

    public static boolean isSupportedField(UIComponent owner, Field field)
    {
        if (owner instanceof UIGraphicsComponent && "graphics".equals(field.getName()))
        {
            return false;
        }

        Class<?> type = field.getType();

        if (type == String.class || type == boolean.class || type == Boolean.class
            || type == int.class || type == Integer.class
            || type == double.class || type == Double.class
            || type == float.class || type == Float.class
            || type.isEnum())
        {
            return true;
        }

        if (type == List.class)
        {
            if (isNestedStringListField(field))
            {
                return true;
            }

            Class<?> item = listItemType(field);

            return item == String.class || item == Double.class || item == Float.class || item == Integer.class || item == Number.class;
        }

        if (type == NbtCompound.class)
        {
            return owner instanceof UIMorphComponent;
        }

        if (type == ItemStack.class)
        {
            return owner instanceof UIStackComponent;
        }

        return false;
    }

    public static Class<?> listItemType(Field field)
    {
        Type generic = field.getGenericType();

        if (generic instanceof ParameterizedType)
        {
            Type[] args = ((ParameterizedType) generic).getActualTypeArguments();

            if (args.length > 0 && args[0] instanceof Class<?>)
            {
                return (Class<?>) args[0];
            }

            if (args.length > 0 && args[0] instanceof ParameterizedType nested && nested.getRawType() == List.class)
            {
                return List.class;
            }
        }

        return String.class;
    }

    private static boolean isNestedStringListField(Field field)
    {
        Type generic = field.getGenericType();

        if (!(generic instanceof ParameterizedType outer))
        {
            return false;
        }

        Type[] args = outer.getActualTypeArguments();

        if (args.length == 0 || !(args[0] instanceof ParameterizedType inner))
        {
            return false;
        }

        if (inner.getRawType() != List.class)
        {
            return false;
        }

        Type[] innerArgs = inner.getActualTypeArguments();

        return innerArgs.length > 0 && innerArgs[0] == String.class;
    }

    public static Field findField(Class<?> cls, String name)
    {
        while (cls != null && cls != Object.class)
        {
            try
            {
                Field field = cls.getDeclaredField(name);

                if (Modifier.isPublic(field.getModifiers()))
                {
                    return field;
                }
            }
            catch (Exception e)
            {}

            cls = cls.getSuperclass();
        }

        return null;
    }

    public static boolean isColorField(Field field)
    {
        Class<?> type = field.getType();

        if (type != int.class && type != Integer.class)
        {
            return false;
        }

        String name = field.getName();
        String lower = name.toLowerCase();

        return lower.contains("color") || lower.equals("background") || lower.endsWith("background")
            || lower.equals("primary") || lower.equals("secondary")
            || lower.equals("fillcolor") || lower.equals("fillcolor2");
    }

    public static boolean isColorName(String name)
    {
        String lower = name.toLowerCase();

        return lower.contains("color") || lower.equals("background") || lower.endsWith("background")
            || lower.equals("primary") || lower.equals("secondary");
    }

    /* Serialization helpers */

    public static String colorToHex(int color)
    {
        return String.format("0x%08x", color);
    }

    public static Integer parseColor(String text, boolean nullable)
    {
        if (text == null)
        {
            return null;
        }

        String value = text.trim();

        if (value.isEmpty())
        {
            return nullable ? null : 0;
        }

        if (value.startsWith("0x") || value.startsWith("0X"))
        {
            value = value.substring(2);
        }

        if (value.startsWith("#"))
        {
            value = value.substring(1);
        }

        value = value.replace("_", "");

        if (value.isEmpty())
        {
            return nullable ? null : 0;
        }

        try
        {
            long parsed = Long.parseLong(value, 16);

            if (value.length() <= 6)
            {
                parsed |= 0xff000000L;
            }

            return (int) parsed;
        }
        catch (NumberFormatException e)
        {
            return null;
        }
    }

    public static String jsString(String text)
    {
        if (text == null)
        {
            return "''";
        }

        StringBuilder sb = new StringBuilder("'");

        for (int i = 0; i < text.length(); i++)
        {
            char c = text.charAt(i);

            switch (c)
            {
                case '\\': sb.append("\\\\"); break;
                case '\'': sb.append("\\'"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 32 || c == 127 || c == '\u2028' || c == '\u2029' || (c >= 0xD800 && c <= 0xDFFF))
                    {
                        sb.append(String.format("\\u%04x", (int) c));
                    }
                    else
                    {
                        sb.append(c);
                    }
            }
        }

        sb.append('\'');

        return sb.toString();
    }

    public static String jsNumber(double value)
    {
        if (Double.isNaN(value) || Double.isInfinite(value))
        {
            return "0";
        }

        if (value == Math.rint(value) && Math.abs(value) < 1.0e12)
        {
            return Long.toString((long) value);
        }

        String text = Double.toString(value);

        if (text.endsWith(".0"))
        {
            text = text.substring(0, text.length() - 2);
        }

        return text;
    }

    public static String jsList(List<?> list, Class<?> itemType)
    {
        StringBuilder sb = new StringBuilder("[");

        for (int i = 0; i < list.size(); i++)
        {
            Object item = list.get(i);

            if (i > 0)
            {
                sb.append(", ");
            }

            if (itemType == String.class)
            {
                sb.append(jsString(String.valueOf(item)));
            }
            else if (item instanceof Number)
            {
                sb.append(jsNumber(((Number) item).doubleValue()));
            }
            else
            {
                sb.append(jsString(String.valueOf(item)));
            }
        }

        sb.append(']');

        return sb.toString();
    }

    /* Reflection access */

    public static Object getFieldValue(Field field, Object owner)
    {
        try
        {
            return field.get(owner);
        }
        catch (Exception e)
        {
            return null;
        }
    }

    public static boolean setFieldValue(Field field, Object owner, Object value)
    {
        try
        {
            field.setAccessible(true);
            field.set(owner, value);

            return true;
        }
        catch (Exception e)
        {
            return false;
        }
    }

    public static List<String> listToStrings(List<?> list)
    {
        List<String> out = new ArrayList<String>();

        for (Object item : list)
        {
            out.add(String.valueOf(item));
        }

        return out;
    }

    public static boolean fieldEquals(Field field, Object owner, Object defaultValue)
    {
        Object value = getFieldValue(field, owner);

        return Objects.equals(value, defaultValue);
    }
}
