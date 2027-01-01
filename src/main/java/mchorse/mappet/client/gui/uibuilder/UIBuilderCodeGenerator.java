package mchorse.mappet.client.gui.uibuilder;

import mchorse.mappet.api.ui.UIProject;
import mchorse.mappet.api.ui.components.UIComponent;
import mchorse.mappet.api.ui.components.UIGraphicsComponent;
import mchorse.mappet.api.ui.components.UILayoutComponent;
import mchorse.mappet.api.ui.components.UIMorphComponent;
import mchorse.mappet.api.ui.components.UIParentComponent;
import mchorse.mappet.api.ui.components.UIStackComponent;
import mchorse.mappet.api.ui.components.UITabsComponent;
import mchorse.mappet.api.ui.utils.LayoutType;
import mchorse.mappet.api.ui.utils.UIContextItem;
import mchorse.mappet.api.ui.utils.UIKeybind;
import mchorse.mappet.client.gui.utils.graphics.EllipseGraphic;
import mchorse.mappet.client.gui.utils.graphics.GradientGraphic;
import mchorse.mappet.client.gui.utils.graphics.Graphic;
import mchorse.mappet.client.gui.utils.graphics.IconGraphic;
import mchorse.mappet.client.gui.utils.graphics.ImageGraphic;
import mchorse.mappet.client.gui.utils.graphics.LineGraphic;
import mchorse.mappet.client.gui.utils.graphics.OutlineGraphic;
import mchorse.mappet.client.gui.utils.graphics.RectGraphic;
import mchorse.mappet.client.gui.utils.graphics.RoundedRectGraphic;
import mchorse.mappet.client.gui.utils.graphics.ShadowGraphic;
import mchorse.mappet.client.gui.utils.graphics.TextGraphic;
import mchorse.mappet.client.gui.utils.graphics.VignetteGraphic;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Generates readable Mappet UI builder JavaScript code from a saved UI project.
 */
public final class UIBuilderCodeGenerator
{
    private static final Map<String, String> FIELD_ALIASES = new HashMap<String, String>();

    private static final Set<String> RESERVED_HANDLER_NAMES = new HashSet<String>(java.util.Arrays.asList(
        "break", "case", "catch", "class", "const", "continue", "debugger", "default", "delete", "do",
        "else", "enum", "export", "extends", "false", "finally", "for", "function", "if", "implements",
        "import", "in", "instanceof", "interface", "let", "new", "null", "package", "private", "protected",
        "public", "return", "static", "super", "switch", "this", "throw", "true", "try", "typeof", "var",
        "void", "while", "with", "yield", "await", "main", "mappet", "Java", "Packages"
    ));

    static
    {
        FIELD_ALIASES.put("textShadow", "shadow");
        FIELD_ALIASES.put("labelColor", "color");
        FIELD_ALIASES.put("counts", "itemCounts");
        FIELD_ALIASES.put("keyCode", "key");
    }

    private UIBuilderCodeGenerator()
    {}

    public static String generate(UIProject project)
    {
        return new Generator(project).generate();
    }

    private static class Generator
    {
        private final UIProject project;
        private final StringBuilder out = new StringBuilder();
        private int counter = 0;

        public Generator(UIProject project)
        {
            this.project = project;
        }

        public String generate()
        {
            String handler = this.handlerName();

            this.line("function main(c)");
            this.line("{");
            this.line("    var s = c.getSubject();");
            this.line("    var ui = mappet.createUI(c, " + UIBuilderCatalog.jsString(handler) + ");");
            this.emitUISettings();
            this.line("");

            if (this.project.ui != null && this.project.ui.root != null)
            {
                for (UIComponent component : this.project.ui.root.getChildComponents())
                {
                    this.emitComponent(component, "ui", "    ");
                }
            }

            this.line("");
            this.line("    s.openUI(ui);");
            this.line("}");
            this.line("");
            this.line("function " + handler + "(c)");
            this.line("{");
            this.line("    var s = c.getSubject();");
            this.line("    var cn = s.getUIContext();");
            this.line("");
            this.line("    cn.handleCallbacks(c);");
            this.line("}");

            return this.out.toString();
        }

        private String handlerName()
        {
            String name = this.project.handlerFunction;

            if (name == null || name.isEmpty() || !name.matches("[A-Za-z_$][A-Za-z0-9_$]*") || RESERVED_HANDLER_NAMES.contains(name))
            {
                return "handler";
            }

            return name;
        }

        private void emitUISettings()
        {
            if (this.project.ui == null)
            {
                return;
            }

            if (this.project.ui.background)
            {
                boolean hasImage = this.project.ui.backgroundImage != null && !this.project.ui.backgroundImage.isEmpty();
                boolean hasColor = this.project.ui.backgroundTop != null || this.project.ui.backgroundBottom != null;

                if (hasColor)
                {
                    int top = this.project.ui.backgroundTop != null ? this.project.ui.backgroundTop : this.project.ui.backgroundBottom;
                    int bottom = this.project.ui.backgroundBottom != null ? this.project.ui.backgroundBottom : top;

                    if (top == bottom)
                    {
                        this.line("    ui.background(" + UIBuilderCatalog.colorToHex(top) + ");");
                    }
                    else
                    {
                        this.line("    ui.background(" + UIBuilderCatalog.colorToHex(top) + ", " + UIBuilderCatalog.colorToHex(bottom) + ");");
                    }
                }

                if (hasImage)
                {
                    this.line("    ui.backgroundImage(" + UIBuilderCatalog.jsString(this.project.ui.backgroundImage) + ", "
                        + this.project.ui.backgroundImageWidth + ", " + this.project.ui.backgroundImageHeight + ");");
                }

                if (!hasColor && !hasImage)
                {
                    this.line("    ui.background();");
                }
            }

            if (!this.project.ui.closable)
            {
                this.line("    ui.closable(false);");
            }

            if (this.project.ui.paused)
            {
                this.line("    ui.paused(true);");
            }
        }

        private void line(String text)
        {
            this.out.append(text).append('\n');
        }

        private String nextVar(String prefix)
        {
            this.counter++;

            return prefix + this.counter;
        }

        private void emitComponent(UIComponent component, String parentVar, String indent)
        {
            String type = UIBuilderCatalog.typeId(component);
            String var = this.nextVar("c");
            String childParent = null;
            UIComponent fresh = null;

            try
            {
                fresh = mchorse.mappet.api.ui.components.UIComponentRegistry.create(type);
            }
            catch (Exception e)
            {}

            if (component instanceof UILayoutComponent layout)
            {
                String node = this.nextVar("n");
                LayoutType lt = layout.layoutType;

                if (lt == LayoutType.COLUMN)
                {
                    this.line(indent + "var " + node + " = " + parentVar + ".column(" + layout.margin + ", " + layout.padding + ");");
                }
                else if (lt == LayoutType.ROW)
                {
                    this.line(indent + "var " + node + " = " + parentVar + ".row(" + layout.margin + ", " + layout.padding + ");");
                }
                else if (lt == LayoutType.GRID)
                {
                    this.line(indent + "var " + node + " = " + parentVar + ".grid(" + layout.margin + ", " + layout.padding + ");");
                }
                else
                {
                    this.line(indent + "var " + node + " = " + parentVar + ".layout();");
                }

                this.line(indent + "var " + var + " = " + node + ".getCurrent();");
                childParent = node;

                if (lt != LayoutType.COLUMN && lt != LayoutType.ROW && lt != LayoutType.GRID)
                {
                    if (layout.margin != 0)
                    {
                        this.line(indent + var + ".margin = " + layout.margin + ";");
                    }

                    if (layout.padding != 0)
                    {
                        this.line(indent + var + ".padding = " + layout.padding + ";");
                    }
                }
            }
            else if (component instanceof mchorse.mappet.api.ui.components.UIPanelComponent)
            {
                String node = this.nextVar("n");

                this.line(indent + "var " + node + " = " + parentVar + ".panel();");
                this.line(indent + "var " + var + " = " + node + ".getCurrent();");
                childParent = node;
            }
            else if (component instanceof mchorse.mappet.api.ui.components.UICollapseComponent)
            {
                String node = this.nextVar("n");

                this.line(indent + "var " + node + " = " + parentVar + ".collapse('');");
                this.line(indent + "var " + var + " = " + node + ".getCurrent();");
                childParent = node;
            }
            else if (component instanceof UITabsComponent)
            {
                String node = this.nextVar("n");

                this.line(indent + "var " + node + " = " + parentVar + ".tabs([]);");
                this.line(indent + "var " + var + " = " + node + ".getCurrent();");
                childParent = node;
            }
            else if (component instanceof UIGraphicsComponent)
            {
                this.line(indent + "var " + var + " = " + parentVar + ".graphics();");
            }
            else if (component instanceof UIStackComponent stack)
            {
                if (stack.stack != null && !stack.stack.isEmpty())
                {
                    this.line(indent + "var " + var + " = " + parentVar + ".item(mappet.createItemNBT(" + UIBuilderCatalog.jsString(nbtToString(stack.stack.writeNbt(new NbtCompound()))) + "));");
                }
                else
                {
                    this.line(indent + "var " + var + " = " + parentVar + ".item();");
                }
            }
            else if (component instanceof UIMorphComponent morph)
            {
                if (morph.morph != null && !morph.morph.isEmpty())
                {
                    this.line(indent + "var " + var + " = " + parentVar + ".morph(mappet.createMorph(" + UIBuilderCatalog.jsString(morph.morph.toString()) + "), false);");
                }
                else
                {
                    this.line(indent + "var " + var + " = " + parentVar + ".morph(null, false);");
                }
            }
            else
            {
                this.line(indent + "var " + var + " = " + this.creationExpression(type, parentVar, fresh) + ";");
            }

            if (component instanceof mchorse.mappet.api.ui.components.UITrackpadComponent trackpad && trackpad.value == null)
            {
                this.line(indent + var + ".value = null;");
            }

            this.emitBaseProperties(component, fresh, var, indent);
            this.emitFields(component, fresh, type, var, indent);

            if (component instanceof UIMorphComponent morph)
            {
                if (morph.pos != null)
                {
                    this.line(indent + var + ".position(" + UIBuilderCatalog.jsNumber(morph.pos.x) + ", " + UIBuilderCatalog.jsNumber(morph.pos.y) + ", " + UIBuilderCatalog.jsNumber(morph.pos.z) + ");");
                }

                if (morph.rot != null)
                {
                    this.line(indent + var + ".rotation(" + UIBuilderCatalog.jsNumber(morph.rot.x) + ", " + UIBuilderCatalog.jsNumber(morph.rot.y) + ");");
                }
            }

            String callback = component.id == null ? "" : this.project.getCallback(component.id);

            if (callback != null && !callback.trim().isEmpty())
            {
                this.line(indent + var + ".callback(" + this.callbackExpression(callback) + ");");
            }

            if (childParent != null && component instanceof UIParentComponent parent)
            {
                this.line(indent + "");

                for (UIComponent child : parent.getChildComponents())
                {
                    this.emitComponent(child, childParent, indent);
                }
            }

            if (component instanceof UIGraphicsComponent graphics)
            {
                for (Graphic graphic : graphics.graphics)
                {
                    this.emitGraphic(graphic, var, indent);
                }
            }
        }

        private String callbackExpression(String code)
        {
            String trimmed = code.trim();

            if (trimmed.startsWith("function") || trimmed.startsWith("(") || trimmed.matches("(?s)^async\\s+function\\b.*")
                || trimmed.matches("(?s)^async\\s*\\(.*") || trimmed.matches("(?s)^[A-Za-z_$][A-Za-z0-9_$]*\\s*=>.*"))
            {
                while (trimmed.endsWith(";"))
                {
                    trimmed = trimmed.substring(0, trimmed.length() - 1).trim();
                }

                return trimmed;
            }

            return "function (event, component, uiContext, id)\n{\n" + code + "\n}";
        }

        private String creationExpression(String type, String parentVar, UIComponent fresh)
        {
            switch (type)
            {
                case "button": return parentVar + ".button('')";
                case "icon": return parentVar + ".icon('')";
                case "label": return parentVar + ".label('')";
                case "text": return parentVar + ".text('')";
                case "textbox": return parentVar + ".textbox('', 32)";
                case "textarea": return parentVar + ".textarea('')";
                case "toggle": return parentVar + ".toggle('', false)";
                case "switch": return parentVar + ".switchControl('', false)";
                case "trackpad": return parentVar + ".trackpad(0)";
                case "slider": return parentVar + ".slider(0, 1, 0)";
                case "range": return parentVar + ".range(0, 1)";
                case "stepper": return parentVar + ".stepper(0)";
                case "keybind": return parentVar + ".keybind(0)";
                case "strings": return parentVar + ".stringList([], -1)";
                case "searchlist": return parentVar + ".searchList([])";
                case "multilist": return parentVar + ".multiList([])";
                case "dropdown": return parentVar + ".dropdown([])";
                case "cycle": return parentVar + ".cycle([])";
                case "segmented": return parentVar + ".segmented([])";
                case "radiogroup": return parentVar + ".radioGroup([])";
                case "pagination": return parentVar + ".pagination()";
                case "progressbar": return parentVar + ".progressBar(0)";
                case "progresssteps": return parentVar + ".progressSteps([])";
                case "circularprogress": return parentVar + ".circularProgress()";
                case "spinner": return parentVar + ".spinner()";
                case "statusdot": return parentVar + ".statusDot()";
                case "starrating": return parentVar + ".starRating(0)";
                case "palette": return parentVar + ".palette([])";
                case "knob": return parentVar + ".knob(0, 1, 0)";
                case "avatar": return parentVar + ".avatar('')";
                case "codeblock": return parentVar + ".codeBlock('')";
                case "marquee": return parentVar + ".marquee('')";
                case "timeline": return parentVar + ".timeline([])";
                case "breadcrumb": return parentVar + ".breadcrumb([])";
                case "table": return parentVar + ".table()";
                case "infocard": return parentVar + ".infoCard()";
                case "itemgrid": return parentVar + ".itemGrid([])";
                case "linechart": return parentVar + ".lineChart([])";
                case "barchart": return parentVar + ".barChart([])";
                case "badge": return parentVar + ".badge('')";
                case "alert": return parentVar + ".alert()";
                case "image": return parentVar + ".image('', 256, 256)";
                case "texture": return parentVar + ".texture('', 256, 256)";
                case "color":
                    return parentVar + ".color(" + (fresh instanceof mchorse.mappet.api.ui.components.UIColorComponent color
                        ? UIBuilderCatalog.colorToHex(color.color) : "0xffffffff") + ")";
                case "clickarea": return parentVar + ".click()";
                case "separator":
                    if (fresh instanceof mchorse.mappet.api.ui.components.UISeparatorComponent separator)
                    {
                        return parentVar + ".separator(" + UIBuilderCatalog.colorToHex(separator.color) + ", " + separator.thickness + ")";
                    }

                    return parentVar + ".separator(0)";
                default: return parentVar + ".label('')";
            }
        }

        private void emitBaseProperties(UIComponent component, UIComponent fresh, String var, String indent)
        {
            if (component.id != null && !component.id.isEmpty())
            {
                this.line(indent + var + ".id(" + UIBuilderCatalog.jsString(component.id) + ");");
            }

            if ((component.tooltip != null && !component.tooltip.isEmpty()) || component.tooltipDirection != 0)
            {
                this.line(indent + var + ".tooltip(" + UIBuilderCatalog.jsString(component.tooltip == null ? "" : component.tooltip)
                    + ", " + component.tooltipDirection + ");");
            }

            if (!component.visible)
            {
                this.line(indent + var + ".visible(false);");
            }

            if (!component.enabled)
            {
                this.line(indent + var + ".enabled(false);");
            }

            int defaultDelay = fresh == null ? UIComponent.DELAY : fresh.updateDelay;

            if (component.updateDelay != defaultDelay)
            {
                this.line(indent + var + ".updateDelay(" + component.updateDelay + ");");
            }

            if (component.keybinds != null)
            {
                for (UIKeybind keybind : component.keybinds)
                {
                    this.line(indent + var + ".keybind(" + keybind.keyCode + ", "
                        + UIBuilderCatalog.jsString(keybind.action == null ? "" : keybind.action) + ", "
                        + UIBuilderCatalog.jsString(keybind.label == null ? "" : keybind.label) + ", "
                        + keybind.isCtrl() + ", " + keybind.isShift() + ", " + keybind.isAlt() + ");");
                }
            }

            if (component.context != null)
            {
                for (UIContextItem item : component.context)
                {
                    this.line(indent + var + ".context("
                        + UIBuilderCatalog.jsString(item.icon == null ? "" : item.icon) + ", "
                        + UIBuilderCatalog.jsString(item.action == null ? "" : item.action) + ", "
                        + UIBuilderCatalog.jsString(item.label == null ? "" : item.label) + ", "
                        + UIBuilderCatalog.colorToHex(item.color) + ");");
                }
            }

            if (component.marginTop != 0) this.line(indent + var + ".marginTop(" + component.marginTop + ");");
            if (component.marginBottom != 0) this.line(indent + var + ".marginBottom(" + component.marginBottom + ");");
            if (component.marginLeft != 0) this.line(indent + var + ".marginLeft(" + component.marginLeft + ");");
            if (component.marginRight != 0) this.line(indent + var + ".marginRight(" + component.marginRight + ");");

            this.emitAxis(var, "x", component.x.value, component.x.offset, indent);
            this.emitAxis(var, "y", component.y.value, component.y.offset, indent);
            this.emitAxis(var, "w", component.w.value, component.w.offset, indent);
            this.emitAxis(var, "h", component.h.value, component.h.offset, indent);

            if (component.x.anchor != 0 || component.y.anchor != 0)
            {
                this.line(indent + var + ".anchor(" + UIBuilderCatalog.jsNumber(component.x.anchor) + ", " + UIBuilderCatalog.jsNumber(component.y.anchor) + ");");
            }
        }

        private void emitAxis(String var, String axis, float value, int offset, String indent)
        {
            if (value == 0 && offset == 0)
            {
                return;
            }

            if (value != 0)
            {
                this.line(indent + var + ".r" + axis + "(" + UIBuilderCatalog.jsNumber(value) + ", " + offset + ");");
            }
            else
            {
                this.line(indent + var + "." + axis + "(" + offset + ");");
            }
        }

        private void emitFields(UIComponent component, UIComponent fresh, String type, String var, String indent)
        {
            for (Field field : UIBuilderCatalog.editableFields(component))
            {
                String name = field.getName();

                if (component instanceof UILayoutComponent && (name.equals("layoutType") || name.equals("margin") || name.equals("padding")))
                {
                    continue;
                }

                Object value = UIBuilderCatalog.getFieldValue(field, component);
                Object defaultValue = fresh == null ? null : UIBuilderCatalog.getFieldValue(field, fresh);

                if (fresh == null)
                {
                    if (value == null || field.getType().isPrimitive() && isZeroValue(value))
                    {
                        continue;
                    }
                }
                else if (fieldEqualsValue(value, defaultValue))
                {
                    continue;
                }

                if (component instanceof UILayoutComponent)
                {
                    if (name.equals("scroll"))
                    {
                        if (Boolean.TRUE.equals(value))
                        {
                            this.line(indent + var + ".scroll();");
                        }

                        continue;
                    }

                    if (name.equals("horizontal"))
                    {
                        if (Boolean.TRUE.equals(value))
                        {
                            this.line(indent + var + ".horizontal();");
                        }

                        continue;
                    }
                }

                Method setter = this.findSetter(component, field);

                if (value == null)
                {
                    this.line(indent + var + "." + name + " = null;");

                    continue;
                }

                String jsValue = this.formatValue(field, value);

                if (setter != null && !this.setterPreservesValue(component, field, setter, value))
                {
                    setter = null;
                }

                if (setter != null)
                {
                    Class<?> param = setter.getParameterTypes()[0];

                    if (param.isArray() && value instanceof List<?> list)
                    {
                        StringBuilder args = new StringBuilder();

                        for (int i = 0; i < list.size(); i++)
                        {
                            if (i > 0)
                            {
                                args.append(", ");
                            }

                            args.append(this.formatListItem(UIBuilderCatalog.listItemType(field), list.get(i)));
                        }

                        this.line(indent + var + "." + setter.getName() + "(" + args + ");");
                    }
                    else
                    {
                        this.line(indent + var + "." + setter.getName() + "(" + jsValue + ");");
                    }
                }
                else
                {
                    this.line(indent + var + "." + name + " = " + jsValue + ";");
                }
            }
        }

        private static final Object NO_SETTER_ARGUMENT = new Object();

        private boolean setterPreservesValue(UIComponent component, Field field, Method setter, Object value)
        {
            try
            {
                Object probe = mchorse.mappet.api.ui.components.UIComponentRegistry.create(UIBuilderCatalog.typeId(component));

                if (probe == null || !component.getClass().isInstance(probe))
                {
                    return false;
                }

                Object argument = this.convertSetterArgument(setter.getParameterTypes()[0], value);

                if (argument == NO_SETTER_ARGUMENT)
                {
                    return false;
                }

                setter.invoke(probe, argument);

                return fieldEqualsValue(UIBuilderCatalog.getFieldValue(field, probe), value);
            }
            catch (Throwable e)
            {
                return false;
            }
        }

        private Object convertSetterArgument(Class<?> param, Object value)
        {
            if (param.isArray() && value instanceof List<?> list)
            {
                Class<?> itemType = param.getComponentType();
                Object array = java.lang.reflect.Array.newInstance(itemType, list.size());

                for (int i = 0; i < list.size(); i++)
                {
                    Object item = this.convertSetterScalar(itemType, list.get(i));

                    if (item == NO_SETTER_ARGUMENT)
                    {
                        return NO_SETTER_ARGUMENT;
                    }

                    java.lang.reflect.Array.set(array, i, item);
                }

                return array;
            }

            if (param == List.class && value instanceof List<?> list)
            {
                return new java.util.ArrayList<Object>(list);
            }

            return this.convertSetterScalar(param, value);
        }

        private Object convertSetterScalar(Class<?> param, Object value)
        {
            if (value == null)
            {
                return param.isPrimitive() ? NO_SETTER_ARGUMENT : null;
            }

            if (param == int.class || param == Integer.class)
            {
                return value instanceof Number ? ((Number) value).intValue() : NO_SETTER_ARGUMENT;
            }

            if (param == double.class || param == Double.class)
            {
                return value instanceof Number ? ((Number) value).doubleValue() : NO_SETTER_ARGUMENT;
            }

            if (param == float.class || param == Float.class)
            {
                return value instanceof Number ? ((Number) value).floatValue() : NO_SETTER_ARGUMENT;
            }

            if (param == boolean.class || param == Boolean.class)
            {
                return value instanceof Boolean ? value : NO_SETTER_ARGUMENT;
            }

            if (param == String.class)
            {
                return value instanceof String ? value : NO_SETTER_ARGUMENT;
            }

            return param.isInstance(value) ? value : NO_SETTER_ARGUMENT;
        }

        private static boolean isZeroValue(Object value)
        {
            if (value instanceof Number)
            {
                return ((Number) value).doubleValue() == 0;
            }

            return false;
        }

        private static boolean fieldEqualsValue(Object a, Object b)
        {
            if (a instanceof List<?> la && b instanceof List<?> lb)
            {
                if (la.size() != lb.size())
                {
                    return false;
                }

                for (int i = 0; i < la.size(); i++)
                {
                    if (!fieldEqualsValue(la.get(i), lb.get(i)))
                    {
                        return false;
                    }
                }

                return true;
            }

            if (a instanceof Number na && b instanceof Number nb)
            {
                return na.doubleValue() == nb.doubleValue();
            }

            return java.util.Objects.equals(a, b);
        }

        private String formatValue(Field field, Object value)
        {
            Class<?> type = field.getType();

            if (type == String.class)
            {
                return UIBuilderCatalog.jsString(String.valueOf(value));
            }

            if (type == boolean.class || type == Boolean.class)
            {
                return Boolean.TRUE.equals(value) ? "true" : "false";
            }

            if (value instanceof Enum<?> en)
            {
                return "Java.type('" + en.getDeclaringClass().getName() + "')." + en.name();
            }

            if (value instanceof Number num)
            {
                if (UIBuilderCatalog.isColorField(field) && (type == int.class || type == Integer.class))
                {
                    return UIBuilderCatalog.colorToHex(num.intValue());
                }

                return UIBuilderCatalog.jsNumber(num.doubleValue());
            }

            if (value instanceof List<?> list)
            {
                if (isNestedStringListField(field))
                {
                    return this.formatNestedStringList(list);
                }

                return UIBuilderCatalog.jsList(list, UIBuilderCatalog.listItemType(field));
            }

            if (value instanceof NbtCompound tag)
            {
                return UIBuilderCatalog.jsString(tag.toString());
            }

            if (value instanceof ItemStack stack)
            {
                return UIBuilderCatalog.jsString(nbtToString(stack.writeNbt(new NbtCompound())));
            }

            return UIBuilderCatalog.jsString(String.valueOf(value));
        }

        private String formatListItem(Class<?> itemType, Object item)
        {
            if (itemType == String.class)
            {
                return UIBuilderCatalog.jsString(String.valueOf(item));
            }

            if (item instanceof Number num)
            {
                return UIBuilderCatalog.jsNumber(num.doubleValue());
            }

            return UIBuilderCatalog.jsString(String.valueOf(item));
        }

        private String formatNestedStringList(List<?> rows)
        {
            StringBuilder sb = new StringBuilder("Java.type('java.util.Arrays').asList(");

            for (int i = 0; i < rows.size(); i++)
            {
                if (i > 0)
                {
                    sb.append(", ");
                }

                Object row = rows.get(i);
                sb.append("Java.type('java.util.Arrays').asList(");

                if (row instanceof List<?> cells)
                {
                    for (int j = 0; j < cells.size(); j++)
                    {
                        if (j > 0)
                        {
                            sb.append(", ");
                        }

                        Object cell = cells.get(j);
                        sb.append(UIBuilderCatalog.jsString(cell == null ? "" : String.valueOf(cell)));
                    }
                }

                sb.append(')');
            }

            sb.append(')');

            return sb.toString();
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

        private Method findSetter(UIComponent component, Field field)
        {
            Class<?> cls = component.getClass();
            String name = field.getName();
            Method method = findMethod(cls, name, field.getType());

            if (method != null && !(method.getDeclaringClass() == UIComponent.class && field.getDeclaringClass() != UIComponent.class))
            {
                return method;
            }

            String alias = FIELD_ALIASES.get(name);

            if (alias != null)
            {
                method = findMethod(cls, alias, field.getType());

                if (method != null)
                {
                    return method;
                }
            }

            /* A couple of component-specific aliases. */
            if (name.equals("tabIcons"))
            {
                method = findMethod(cls, "tabIcons", String[].class);

                if (method != null)
                {
                    return method;
                }
            }

            return null;
        }

        private static Method findMethod(Class<?> cls, String name, Class<?> fieldType)
        {
            Method arrayMatch = null;

            for (Method method : cls.getMethods())
            {
                if (method.getParameterCount() != 1 || !method.getName().equals(name) || Modifier.isStatic(method.getModifiers()))
                {
                    continue;
                }

                Class<?> param = method.getParameterTypes()[0];

                if (compatible(param, fieldType))
                {
                    return method;
                }

                if (fieldType == List.class && param.isArray() && arrayMatch == null)
                {
                    arrayMatch = method;
                }
            }

            return arrayMatch;
        }

        private static boolean compatible(Class<?> a, Class<?> b)
        {
            if (a == b)
            {
                return true;
            }

            if ((a == int.class && b == Integer.class) || (a == Integer.class && b == int.class)) return true;
            if ((a == boolean.class && b == Boolean.class) || (a == Boolean.class && b == boolean.class)) return true;
            if ((a == double.class && b == Double.class) || (a == Double.class && b == double.class)) return true;
            if ((a == float.class && b == Float.class) || (a == Float.class && b == float.class)) return true;
            if (a == List.class && b == List.class) return true;

            return false;
        }

        private void emitGraphic(Graphic graphic, String canvas, String indent)
        {
            float baseAnchorX = ((Graphic) graphic).anchorX;
            float baseAnchorY = ((Graphic) graphic).anchorY;
            String call;

            if (graphic instanceof GradientGraphic g)
            {
                call = canvas + ".gradient(" + UIBuilderCatalog.colorToHex(g.primary) + ", " + UIBuilderCatalog.colorToHex(g.secondary) + ", " + g.horizontal + ")";
            }
            else if (graphic instanceof ShadowGraphic g)
            {
                call = canvas + ".shadow(" + UIBuilderCatalog.colorToHex(g.primary) + ", " + UIBuilderCatalog.colorToHex(g.secondary) + ", " + g.offset + ")";
            }
            else if (graphic instanceof TextGraphic g)
            {
                call = canvas + ".text(" + UIBuilderCatalog.jsString(g.text == null ? "" : g.text) + ", 0, 0, " + UIBuilderCatalog.colorToHex(g.primary) + ", " + UIBuilderCatalog.jsNumber(g.anchorX) + ", " + UIBuilderCatalog.jsNumber(g.anchorY) + ")";

                if (!g.shadow)
                {
                    call += ".shadow(false)";
                }
            }
            else if (graphic instanceof IconGraphic g)
            {
                call = canvas + ".icon(" + UIBuilderCatalog.jsString(g.id == null ? "" : g.id) + ", " + (g.pixels.x + 8) + ", " + (g.pixels.y + 8) + ", " + UIBuilderCatalog.colorToHex(g.primary) + ", " + UIBuilderCatalog.jsNumber(g.anchorX) + ", " + UIBuilderCatalog.jsNumber(g.anchorY) + ")";
            }
            else if (graphic instanceof ImageGraphic g)
            {
                if (g.picture == null)
                {
                    return;
                }

                call = canvas + ".image(" + UIBuilderCatalog.jsString(g.picture.toString()) + ", 0, 0, 0, 0, " + g.width + ", " + g.height + ", " + UIBuilderCatalog.colorToHex(g.primary) + ")";
            }
            else if (graphic instanceof OutlineGraphic g)
            {
                call = canvas + ".outline(0, 0, 0, 0, " + UIBuilderCatalog.colorToHex(g.primary) + ", " + g.thickness + ")";
            }
            else if (graphic instanceof LineGraphic g)
            {
                call = canvas + ".line(" + g.pixels.x + ", " + g.pixels.y + ", " + (g.pixels.x + g.dx) + ", " + (g.pixels.y + g.dy) + ", " + UIBuilderCatalog.colorToHex(g.primary) + ", " + g.thickness + ")";
            }
            else if (graphic instanceof EllipseGraphic g)
            {
                call = canvas + ".ellipse(0, 0, 0, 0, " + UIBuilderCatalog.colorToHex(g.primary) + ", " + g.thickness + ")";
            }
            else if (graphic instanceof RoundedRectGraphic g)
            {
                call = canvas + ".roundedRect(0, 0, 0, 0, " + g.radius + ", " + UIBuilderCatalog.colorToHex(g.primary) + ", " + g.thickness + ")";
            }
            else if (graphic instanceof VignetteGraphic g)
            {
                call = canvas + ".vignette(0, 0, 0, 0, " + UIBuilderCatalog.colorToHex(g.primary) + ", " + g.size + ")";
            }
            else
            {
                call = canvas + ".rect(" + UIBuilderCatalog.colorToHex(graphic.primary) + ")";
            }

            StringBuilder sb = new StringBuilder(call);

            if (graphic.relativeX != 0 || graphic.pixels.x != 0)
            {
                sb.append(graphic.relativeX != 0
                    ? ".rx(" + UIBuilderCatalog.jsNumber(graphic.relativeX) + ", " + graphic.pixels.x + ")"
                    : ".x(" + graphic.pixels.x + ")");
            }

            if (graphic.relativeY != 0 || graphic.pixels.y != 0)
            {
                sb.append(graphic.relativeY != 0
                    ? ".ry(" + UIBuilderCatalog.jsNumber(graphic.relativeY) + ", " + graphic.pixels.y + ")"
                    : ".y(" + graphic.pixels.y + ")");
            }

            int defaultW = graphic instanceof IconGraphic ? 16 : 0;
            int defaultH = graphic instanceof IconGraphic ? 16 : 0;

            if (graphic.relativeW != 0 || graphic.pixels.w != defaultW)
            {
                sb.append(graphic.relativeW != 0
                    ? ".rw(" + UIBuilderCatalog.jsNumber(graphic.relativeW) + ", " + graphic.pixels.w + ")"
                    : ".w(" + graphic.pixels.w + ")");
            }

            if (graphic.relativeH != 0 || graphic.pixels.h != defaultH)
            {
                sb.append(graphic.relativeH != 0
                    ? ".rh(" + UIBuilderCatalog.jsNumber(graphic.relativeH) + ", " + graphic.pixels.h + ")"
                    : ".h(" + graphic.pixels.h + ")");
            }

            if (baseAnchorX != 0 || baseAnchorY != 0)
            {
                sb.append(".anchor(" + UIBuilderCatalog.jsNumber(baseAnchorX) + ", " + UIBuilderCatalog.jsNumber(baseAnchorY) + ")");
            }

            if (graphic.hover)
            {
                sb.append(".hoverOnly()");
            }

            this.line(indent + sb + ";");
        }
    }

    public static String nbtToString(NbtCompound tag)
    {
        if (tag == null)
        {
            return "{}";
        }

        return tag.toString();
    }
}
