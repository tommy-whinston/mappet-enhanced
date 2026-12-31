package mchorse.mappet.api.scripts.code;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import org.openjdk.nashorn.api.scripting.ScriptObjectMirror;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.blocks.CustomBlockSync;
import mchorse.mappet.api.blocks.CustomContentHelper;
import mchorse.mappet.api.blocks.RuntimeCustomBlocks;
import mchorse.mappet.api.items.CustomItemData;
import mchorse.mappet.api.items.RuntimeCustomItems;
import mchorse.mappet.api.integration.GlobalTriggers;
import mchorse.mappet.api.npcs.Npc;
import mchorse.mappet.api.npcs.NpcState;
import mchorse.mappet.api.recipes.CustomRecipes;
import mchorse.mappet.api.scripts.code.blocks.ScriptBlockState;
import mchorse.mappet.api.scripts.code.blocks.ScriptTileEntity;
import mchorse.mappet.api.scripts.code.content.ScriptCommandManager;
import mchorse.mappet.api.scripts.code.content.ScriptCustomBlock;
import mchorse.mappet.api.scripts.code.content.ScriptCustomItem;
import mchorse.mappet.api.scripts.code.content.ScriptDataSlots;
import mchorse.mappet.api.scripts.code.content.ScriptFactions;
import mchorse.mappet.api.scripts.code.content.ScriptNpcTemplate;
import mchorse.mappet.api.scripts.code.content.ScriptPermissions;
import mchorse.mappet.api.scripts.code.content.ScriptQuestManager;
import mchorse.mappet.api.scripts.code.content.ScriptRecipeManager;
import mchorse.mappet.api.scripts.code.content.ScriptRegionSupport;
import mchorse.mappet.api.scripts.code.content.ScriptRegionTileEntity;
import mchorse.mappet.api.scripts.code.entities.ScriptEntity;
import mchorse.mappet.api.scripts.code.expressions.ScriptExpression;
import mchorse.mappet.api.scripts.user.data.ScriptBox;
import net.fabricmc.loader.api.FabricLoader;
import mchorse.mappet.api.scripts.code.items.ScriptInventory;
import mchorse.mappet.api.scripts.code.items.ScriptItemStack;
import mchorse.mappet.api.scripts.code.mappet.MappetUIBuilder;
import mchorse.mappet.api.scripts.code.nbt.ScriptNBTCompound;
import mchorse.mappet.api.scripts.code.nbt.ScriptNBTList;
import mchorse.mappet.api.scripts.user.content.IScriptCommandManager;
import mchorse.mappet.api.scripts.user.content.IScriptCustomBlock;
import mchorse.mappet.api.scripts.user.content.IScriptCustomCommand;
import mchorse.mappet.api.scripts.user.content.IScriptCustomItem;
import mchorse.mappet.api.scripts.user.content.IScriptDataSlots;
import mchorse.mappet.api.scripts.user.content.IScriptFaction;
import mchorse.mappet.api.scripts.user.content.IScriptFactions;
import mchorse.mappet.api.scripts.user.content.IScriptNpcTemplate;
import mchorse.mappet.api.scripts.user.content.IScriptPermissions;
import mchorse.mappet.api.scripts.user.content.IScriptQuest;
import mchorse.mappet.api.scripts.user.content.IScriptQuestManager;
import mchorse.mappet.api.scripts.user.content.IScriptRecipe;
import mchorse.mappet.api.scripts.user.content.IScriptRecipeManager;
import mchorse.mappet.api.scripts.user.content.IScriptRegionTileEntity;
import mchorse.mappet.api.scripts.user.nbt.INBT;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.blocks.BlockCustom;
import mchorse.mappet.tile.TileRegion;
import mchorse.mappet.utils.ScriptUtils;
import mchorse.mappet.api.scripts.user.factory.IScriptFactory;
import mchorse.mappet.api.scripts.user.IScriptEvent;
import mchorse.mappet.api.scripts.user.IScriptServer;
import mchorse.mappet.api.scripts.user.IScriptWorld;
import mchorse.mappet.api.scripts.user.blocks.IScriptBlockState;
import mchorse.mappet.api.scripts.user.blocks.IScriptTileEntity;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.util.IScriptFile;
import mchorse.mappet.api.scripts.user.util.IScriptMath;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.api.scripts.user.items.IScriptItemStack;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.scripts.user.nbt.INBTList;
import mchorse.mappet.api.ui.UI;
import mchorse.mappet.api.utils.logs.MappetLogger;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import javax.vecmath.Vector3d;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtByte;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;
import net.minecraft.util.WorldSavePath;
import net.minecraft.util.math.BlockPos;

import javax.vecmath.Vector2d;
import javax.vecmath.Vector4d;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class ScriptFactory implements IScriptFactory
{
    private static final Map<String, String> formattingCodes = new HashMap<String, String>();

    private Random random = new Random();

    private final ScriptRecipeManager recipeManager = new ScriptRecipeManager();
    private final ScriptCommandManager commandManager = new ScriptCommandManager();
    private final ScriptFactions factionManager = new ScriptFactions();
    private final ScriptQuestManager questManager = new ScriptQuestManager();
    private final ScriptDataSlots dataSlots = new ScriptDataSlots();
    private final ScriptPermissions permissions = new ScriptPermissions();

    public ScriptFactory()
    {
        GlobalTriggers.ensureRegistered();
    }

    static
    {
        formattingCodes.put("black", "0");
        formattingCodes.put("dark_blue", "1");
        formattingCodes.put("dark_green", "2");
        formattingCodes.put("dark_aqua", "3");
        formattingCodes.put("dark_red", "4");
        formattingCodes.put("dark_purple", "5");
        formattingCodes.put("gold", "6");
        formattingCodes.put("gray", "7");
        formattingCodes.put("dark_gray", "8");
        formattingCodes.put("blue", "9");
        formattingCodes.put("green", "a");
        formattingCodes.put("aqua", "b");
        formattingCodes.put("red", "c");
        formattingCodes.put("light_purple", "d");
        formattingCodes.put("yellow", "e");
        formattingCodes.put("white", "f");
        formattingCodes.put("obfuscated", "k");
        formattingCodes.put("bold", "l");
        formattingCodes.put("strikethrough", "m");
        formattingCodes.put("underline", "n");
        formattingCodes.put("italic", "o");
        formattingCodes.put("reset", "r");
    }

    @Override
    public IScriptBlockState createBlockState(String blockId, int meta)
    {
        Identifier location = new Identifier(blockId);
        Block block = Registries.BLOCK.get(location);

        if (block != null)
        {
            java.util.List<BlockState> states = block.getStateManager().getStates();
            BlockState state = meta >= 0 && meta < states.size() ? states.get(meta) : block.getDefaultState();

            return ScriptBlockState.create(state);
        }

        return ScriptBlockState.create(null);
    }

    @Override
    public IScriptBlockState createBlockState(String blockId)
    {
        return ScriptBlockState.parse(blockId);
    }

    @Override
    public INBTCompound createCompound(String nbt)
    {
        NbtCompound tag = new NbtCompound();

        if (nbt != null)
        {
            try
            {
                tag = StringNbtReader.parse(nbt);
            }
            catch (Exception e)
            {
            }
        }

        return new ScriptNBTCompound(tag);
    }

    @Override
    public INBTCompound createCompoundFromJS(Object jsObject)
    {
        NbtElement base = convertToNBT(jsObject);

        return base instanceof NbtCompound ? new ScriptNBTCompound((NbtCompound) base) : null;
    }

    /**
     * Converts a JS object (or an existing NBT compound) into a raw NBT
     * compound. Returns null for unsupported values.
     */
    public static NbtCompound toNbtCompound(Object object)
    {
        if (object == null)
        {
            return null;
        }
        else if (object instanceof INBTCompound)
        {
            return ((INBTCompound) object).getNbtCompound();
        }
        else if (object instanceof NbtCompound)
        {
            return (NbtCompound) object;
        }

        NbtElement element = convertToNBT(object);

        return element instanceof NbtCompound ? (NbtCompound) element : null;
    }

    /**
     * Converts the payload to NBT and stores a channel in it without mutating
     * an NBT compound passed by the script.
     */
    public static NbtCompound toNbtCompound(Object object, String channel)
    {
        NbtCompound tag = toNbtCompound(object);

        tag = tag == null ? new NbtCompound() : tag.copy();

        if (channel != null && !channel.isEmpty())
        {
            tag.putString("_channel", channel);
        }

        return tag;
    }

    @Override
    public INBTList createList(String nbt)
    {
        NbtList list = new NbtList();

        if (nbt != null)
        {
            try
            {
                list = (NbtList) StringNbtReader.parse("{List:" + nbt + "}").get("List");
            }
            catch (Exception e)
            {
            }
        }

        return new ScriptNBTList(list);
    }

    @Override
    public INBTList createListFromJS(Object jsObject)
    {
        NbtElement base = convertToNBT(jsObject);

        return base instanceof NbtList ? new ScriptNBTList((NbtList) base) : null;
    }

    @Override
    public INBTCompound fromJS(Object object)
    {
        NbtElement base = convertToNBT(object);

        return base instanceof NbtCompound ? new ScriptNBTCompound((NbtCompound) base) : null;
    }

    @Override
    public INBTList listFromJS(Object object)
    {
        NbtElement base = convertToNBT(object);

        return base instanceof NbtList ? new ScriptNBTList((NbtList) base) : null;
    }

    @Override
    public Object fromNBT(INBT nbt)
    {
        if (nbt == null)
        {
            return null;
        }

        NbtElement element = null;

        if (nbt instanceof INBTCompound)
        {
            element = ((INBTCompound) nbt).getNbtCompound();
        }
        else if (nbt instanceof INBTList)
        {
            element = ((INBTList) nbt).getNbtList();
        }

        if (element == null)
        {
            return null;
        }

        javax.script.ScriptEngine engine = ScriptUtils.currentEngine();

        return ScriptNbtJS.toJSOrPlain(engine, element);
    }

    @Override
    public INBTCompound createCompoundFromJson(String json)
    {
        try
        {
            JsonElement parsed = JsonParser.parseString(json);

            if (parsed != null && parsed.isJsonObject())
            {
                NbtElement element = jsonToNbt(parsed);

                if (element instanceof NbtCompound)
                {
                    return new ScriptNBTCompound((NbtCompound) element);
                }
            }
        }
        catch (Exception ignored)
        {
        }

        return null;
    }

    @Override
    public INBTList createListFromJson(String json)
    {
        try
        {
            JsonElement parsed = JsonParser.parseString(json);

            if (parsed != null && parsed.isJsonArray())
            {
                NbtElement element = jsonToNbt(parsed);

                if (element instanceof NbtList)
                {
                    return new ScriptNBTList((NbtList) element);
                }
            }
        }
        catch (Exception ignored)
        {
        }

        return null;
    }

    @Override
    public Object parseJson(String json)
    {
        try
        {
            JsonElement parsed = JsonParser.parseString(json);
            Object value = jsonToJava(parsed);

            return ScriptNbtJS.toJSValue(ScriptUtils.currentEngine(), value);
        }
        catch (Exception ignored)
        {
            return null;
        }
    }

    private static Object jsonToJava(JsonElement element)
    {
        if (element == null || element.isJsonNull())
        {
            return null;
        }
        else if (element.isJsonArray())
        {
            JsonArray array = element.getAsJsonArray();
            java.util.List<Object> list = new java.util.ArrayList<Object>(array.size());

            for (JsonElement item : array)
            {
                list.add(jsonToJava(item));
            }

            return list;
        }
        else if (element.isJsonObject())
        {
            JsonObject object = element.getAsJsonObject();
            Map<String, Object> map = new java.util.LinkedHashMap<String, Object>();

            for (String key : object.keySet())
            {
                map.put(key, jsonToJava(object.get(key)));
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

    private static NbtElement jsonToNbt(JsonElement element)
    {
        if (element == null || element.isJsonNull())
        {
            return null;
        }
        else if (element.isJsonObject())
        {
            JsonObject object = element.getAsJsonObject();
            NbtCompound tag = new NbtCompound();

            for (String key : object.keySet())
            {
                NbtElement child = jsonToNbt(object.get(key));

                if (child != null)
                {
                    tag.put(key, child);
                }
            }

            return tag;
        }
        else if (element.isJsonArray())
        {
            JsonArray array = element.getAsJsonArray();
            java.util.List<NbtElement> elements = new java.util.ArrayList<NbtElement>();

            for (JsonElement item : array)
            {
                NbtElement child = jsonToNbt(item);

                if (child != null)
                {
                    elements.add(child);
                }
            }

            return toNbtList(elements);
        }

        JsonPrimitive primitive = element.getAsJsonPrimitive();

        if (primitive.isBoolean())
        {
            return NbtByte.of(primitive.getAsBoolean() ? (byte) 1 : (byte) 0);
        }
        else if (primitive.isString())
        {
            return NbtString.of(primitive.getAsString());
        }

        String raw = primitive.getAsString();

        if (raw.indexOf('.') >= 0 || raw.indexOf('e') >= 0 || raw.indexOf('E') >= 0)
        {
            return NbtDouble.of(primitive.getAsDouble());
        }

        try
        {
            long number = Long.parseLong(raw);

            if (number >= Integer.MIN_VALUE && number <= Integer.MAX_VALUE)
            {
                return NbtInt.of((int) number);
            }

            return net.minecraft.nbt.NbtLong.of(number);
        }
        catch (NumberFormatException e)
        {
            return NbtDouble.of(primitive.getAsDouble());
        }
    }

    @Override
    public INBTCompound parseCompound(String snbt)
    {
        NbtElement element = parseSnbtStrict(snbt);

        return element instanceof NbtCompound ? new ScriptNBTCompound((NbtCompound) element) : null;
    }

    @Override
    public INBTList parseList(String snbt)
    {
        NbtElement element = parseSnbtStrict(snbt);

        return element instanceof NbtList ? new ScriptNBTList((NbtList) element) : null;
    }

    @Override
    public boolean isValidNbt(String snbt)
    {
        return parseSnbtStrict(snbt) != null;
    }

    private static NbtElement parseSnbtStrict(String snbt)
    {
        if (snbt == null || snbt.trim().isEmpty())
        {
            return null;
        }

        String trimmed = snbt.trim();

        try
        {
            if (trimmed.startsWith("{"))
            {
                return StringNbtReader.parse(trimmed);
            }

            NbtCompound wrapper = StringNbtReader.parse("{data:" + trimmed + "}");

            return wrapper.get("data");
        }
        catch (Exception e)
        {
            return null;
        }
    }

    public static NbtElement toNbtElement(Object object)
    {
        return convertToNBT(object);
    }

    private static NbtElement convertToNBT(Object object)
    {
        if (object == null)
        {
            return null;
        }
        else if (object instanceof NbtElement)
        {
            return ((NbtElement) object).copy();
        }
        else if (object instanceof INBTCompound)
        {
            return ((INBTCompound) object).getNbtCompound().copy();
        }
        else if (object instanceof INBTList)
        {
            return ((INBTList) object).getNbtList().copy();
        }
        else if (object instanceof String)
        {
            return NbtString.of((String) object);
        }
        else if (object instanceof Boolean)
        {
            return NbtByte.of((Boolean) object ? (byte) 1 : (byte) 0);
        }
        else if (object instanceof Byte)
        {
            return NbtByte.of((Byte) object);
        }
        else if (object instanceof Short)
        {
            return net.minecraft.nbt.NbtShort.of((Short) object);
        }
        else if (object instanceof Integer)
        {
            return NbtInt.of((Integer) object);
        }
        else if (object instanceof Long)
        {
            return net.minecraft.nbt.NbtLong.of((Long) object);
        }
        else if (object instanceof Float)
        {
            return net.minecraft.nbt.NbtFloat.of((Float) object);
        }
        else if (object instanceof Double)
        {
            return NbtDouble.of((Double) object);
        }
        else if (object instanceof Map && !(object instanceof ScriptObjectMirror))
        {
            NbtCompound tag = new NbtCompound();

            for (Map.Entry<?, ?> entry : ((Map<?, ?>) object).entrySet())
            {
                NbtElement base = convertToNBT(entry.getValue());

                if (base != null)
                {
                    tag.put(String.valueOf(entry.getKey()), base);
                }
            }

            return tag;
        }
        else if ((object instanceof Iterable && !(object instanceof ScriptObjectMirror)) || object.getClass().isArray())
        {
            java.util.List<NbtElement> elements = new java.util.ArrayList<NbtElement>();

            if (object instanceof Iterable)
            {
                for (Object item : (Iterable<?>) object)
                {
                    NbtElement base = convertToNBT(item);

                    if (base != null)
                    {
                        elements.add(base);
                    }
                }
            }
            else
            {
                int length = java.lang.reflect.Array.getLength(object);

                for (int i = 0; i < length; i++)
                {
                    NbtElement base = convertToNBT(java.lang.reflect.Array.get(object, i));

                    if (base != null)
                    {
                        elements.add(base);
                    }
                }
            }

            return toNbtList(elements);
        }
        else if (object instanceof ScriptObjectMirror)
        {
            ScriptObjectMirror mirror = (ScriptObjectMirror) object;

            if (mirror.isArray())
            {
                java.util.List<NbtElement> elements = new java.util.ArrayList<NbtElement>();

                for (int i = 0, c = mirror.size(); i < c; i++)
                {
                    NbtElement base = convertToNBT(mirror.getSlot(i));

                    if (base != null)
                    {
                        elements.add(base);
                    }
                }

                return toNbtList(elements);
            }
            else
            {
                NbtCompound tag = new NbtCompound();

                for (String key : mirror.keySet())
                {
                    NbtElement base = convertToNBT(mirror.get(key));

                    if (base != null)
                    {
                        tag.put(key, base);
                    }
                }

                return tag;
            }
        }

        return null;
    }

    /**
     * Builds a homogeneous NBT list following the documented conversion rules:
     * the first element determines the list type, all following numeric values
     * are promoted to the widest numeric type (or to double when necessary),
     * values of other types are skipped.
     */
    private static NbtList toNbtList(java.util.List<NbtElement> elements)
    {
        NbtList list = new NbtList();

        if (elements.isEmpty())
        {
            return list;
        }

        NbtElement first = elements.get(0);
        int firstType = first.getType();
        boolean numeric = firstType >= 1 && firstType <= 6;
        int targetType = firstType;

        if (numeric)
        {
            for (NbtElement element : elements)
            {
                int type = element.getType();

                if (type == 5 || type == 6 || type == 0)
                {
                    targetType = 6;
                    break;
                }
                else if (type == 4 && targetType != 6)
                {
                    targetType = 4;
                }
            }
        }

        for (NbtElement element : elements)
        {
            if (numeric)
            {
                if (element.getType() < 1 || element.getType() > 6)
                {
                    continue;
                }

                list.add(convertNumberElement(element, targetType));
            }
            else if (element.getType() == firstType)
            {
                list.add(element.copy());
            }
        }

        return list;
    }

    private static NbtElement convertNumberElement(NbtElement element, int type)
    {
        net.minecraft.nbt.AbstractNbtNumber number = (net.minecraft.nbt.AbstractNbtNumber) element;

        if (type == 6)
        {
            return NbtDouble.of(number.doubleValue());
        }
        else if (type == 4)
        {
            return net.minecraft.nbt.NbtLong.of(number.longValue());
        }
        else if (type == 3)
        {
            return NbtInt.of(number.intValue());
        }
        else if (type == 2)
        {
            return net.minecraft.nbt.NbtShort.of(number.shortValue());
        }
        else if (type == 5)
        {
            return net.minecraft.nbt.NbtFloat.of(number.floatValue());
        }

        return NbtByte.of(number.byteValue());
    }

    @Override
    public IScriptItemStack createItem(INBTCompound compound)
    {
        if (compound != null)
        {
            return ScriptItemStack.create(ItemStack.fromNbt(compound.getNbtCompound()));
        }

        return ScriptItemStack.EMPTY;
    }

    @Override
    public IScriptItemStack createItem(String itemId, int count, int meta)
    {
        Item item = Registries.ITEM.get(new Identifier(itemId));

        ItemStack stack = new ItemStack(item, count);
        if (stack.isDamageable()) stack.setDamage(meta);
        return ScriptItemStack.create(stack);
    }

    @Override
    public IScriptItemStack createBlockItem(String blockId, int count, int meta)
    {
        Block item = Registries.BLOCK.get(new Identifier(blockId));

        ItemStack stack = new ItemStack(item.asItem(), count);
        if (stack.isDamageable()) stack.setDamage(meta);
        return ScriptItemStack.create(stack);
    }

    @Override
    public ParticleType getParticleType(String type)
    {
        return Registries.PARTICLE_TYPE.get(Identifier.tryParse(type));
    }

    @Override
    public StatusEffect getPotion(String type)
    {
        return Registries.STATUS_EFFECT.get(Identifier.tryParse(type));
    }

    @Override
    public AbstractMorph createMorph(INBTCompound compound)
    {
        if (compound == null)
        {
            return null;
        }

        return MorphManager.INSTANCE.morphFromNBT(compound.getNbtCompound());
    }

    @Override
    public IMappetUIBuilder createUI(String script, String function)
    {
        script = script == null ? "" : script;
        function = function == null ? "" : function;

        return new MappetUIBuilder(new UI(), script, function);
    }

    @Override
    public Object get(String key)
    {
        return Mappet.scripts.objects.get(key);
    }

    @Override
    public void set(String key, Object object)
    {
        Mappet.scripts.objects.put(key, object);
    }

    @Override
    public String dump(Object object, boolean simple)
    {
        if (object instanceof ScriptObjectMirror)
        {
            return object.toString();
        }

        Class<?> clazz = object.getClass();
        StringBuilder output = new StringBuilder(simple ? clazz.getSimpleName() : clazz.getTypeName());

        output.append(" {\n");

        for (Field field : clazz.getDeclaredFields())
        {
            if (Modifier.isStatic(field.getModifiers()))
            {
                continue;
            }

            output.append("    ");

            if (!simple)
            {
                output.append(this.getModifier(field.getModifiers()));
            }

            output.append(field.getName());

            if (!simple)
            {
                output.append(" (");
                output.append(simple ? field.getType().getSimpleName() : field.getType().getTypeName());
                output.append(")");
            }

            String value = "";

            try
            {
                field.setAccessible(true);
                Object o = field.get(object);

                value = o == null ? "null" : o.toString();
            }
            catch (Exception e)
            {
            }

            output.append(": ").append(value).append("\n");
        }

        output.append("\n");

        for (Method method : clazz.getDeclaredMethods())
        {
            if (Modifier.isStatic(method.getModifiers()))
            {
                continue;
            }

            output.append("    ");

            if (!simple)
            {
                output.append(this.getModifier(method.getModifiers()));
            }

            output.append(simple ? method.getReturnType().getSimpleName() : method.getReturnType().getTypeName());
            output.append(" ");
            output.append(method.getName()).append("(");

            int size = method.getParameterCount();

            for (int i = 0; i < size; i++)
            {
                Class<?> arg = method.getParameterTypes()[i];

                output.append(simple ? arg.getSimpleName() : arg.getTypeName());

                if (i < size - 1)
                {
                    output.append(", ");
                }
            }

            output.append(")").append("\n");
        }

        output.append("}");

        return output.toString();
    }

    private String getModifier(int m)
    {
        String modifier = Modifier.isFinal(m) ? "final " : "";

        if (Modifier.isPublic(m))
        {
            modifier += "public ";
        }
        else if (Modifier.isProtected(m))
        {
            modifier += "protected ";
        }
        else if (Modifier.isPrivate(m))
        {
            modifier += "private ";
        }

        return modifier;
    }

    @Override
    public double random(double max)
    {
        return Math.random() * max;
    }

    @Override
    public double random(double min, double max)
    {
        return min + Math.random() * (max - min);
    }

    @Override
    public double random(double min, double max, long seed)
    {
        this.random.setSeed(seed);

        return min + this.random.nextDouble() * (max - min);
    }

    @Override
    public String style(String... styles)
    {
        StringBuilder builder = new StringBuilder();

        for (String style : styles)
        {
            String code = formattingCodes.get(style);

            if (code != null)
            {
                builder.append('\u00A7');
                builder.append(code);
            }
        }

        return builder.toString();
    }

    @Override
    public boolean isPointInBounds(Object point, Object bound1, Object bound2)
    {
        if (point instanceof ScriptVector)
        {
            if (!(bound1 instanceof ScriptVector) || !(bound2 instanceof ScriptVector))
            {
                throw new IllegalArgumentException("Bounds must be ScriptVector instances");
            }

            ScriptVector p = (ScriptVector) point;
            ScriptVector a = (ScriptVector) bound1;
            ScriptVector b = (ScriptVector) bound2;

            return p.x >= Math.min(a.x, b.x) && p.x <= Math.max(a.x, b.x)
                && p.y >= Math.min(a.y, b.y) && p.y <= Math.max(a.y, b.y)
                && p.z >= Math.min(a.z, b.z) && p.z <= Math.max(a.z, b.z);
        }
        else if (point instanceof Vector2d)
        {
            return this.isPointInBounds2D((Vector2d) point, (Vector2d) bound1, (Vector2d) bound2);
        }
        else if (point instanceof Vector3d)
        {
            return this.isPointInBounds3D((Vector3d) point, (Vector3d) bound1, (Vector3d) bound2);
        }
        else if (point instanceof Vector4d)
        {
            return this.isPointInBounds4D((Vector4d) point, (Vector4d) bound1, (Vector4d) bound2);
        }
        else
        {
            throw new IllegalArgumentException("Invalid vector type: " + (point == null ? "null" : point.getClass().getName()));
        }
    }

    private boolean isPointInBounds2D(Vector2d point, Vector2d bound1, Vector2d bound2)
    {
        return point.x >= Math.min(bound1.x, bound2.x) && point.x <= Math.max(bound1.x, bound2.x)
                && point.y >= Math.min(bound1.y, bound2.y) && point.y <= Math.max(bound1.y, bound2.y);
    }

    private boolean isPointInBounds3D(Vector3d point, Vector3d bound1, Vector3d bound2)
    {
        return point.x >= Math.min(bound1.x, bound2.x) && point.x <= Math.max(bound1.x, bound2.x)
                && point.y >= Math.min(bound1.y, bound2.y) && point.y <= Math.max(bound1.y, bound2.y)
                && point.z >= Math.min(bound1.z, bound2.z) && point.z <= Math.max(bound1.z, bound2.z);
    }

    private boolean isPointInBounds4D(Vector4d point, Vector4d bound1, Vector4d bound2)
    {
        return point.x >= Math.min(bound1.x, bound2.x) && point.x <= Math.max(bound1.x, bound2.x)
                && point.y >= Math.min(bound1.y, bound2.y) && point.y <= Math.max(bound1.y, bound2.y)
                && point.z >= Math.min(bound1.z, bound2.z) && point.z <= Math.max(bound1.z, bound2.z)
                && point.w >= Math.min(bound1.w, bound2.w) && point.w <= Math.max(bound1.w, bound2.w);
    }

    @Override
    public INBTCompound toNBT(Object object)
    {
        if (object instanceof INBTCompound)
        {
            return (INBTCompound) object;
        }

        if (object instanceof NbtCompound)
        {
            return new ScriptNBTCompound((NbtCompound) object);
        }

        if (object instanceof AbstractMorph)
        {
            return new ScriptNBTCompound(((AbstractMorph) object).toNBT());
        }

        NbtElement element = convertToNBT(object);

        return element instanceof NbtCompound ? new ScriptNBTCompound((NbtCompound) element) : null;
    }

    public MappetLogger getLogger()
    {
        return Mappet.logger;
    }

    private final IScriptMath math = new ScriptMath();

    private final mchorse.mappet.api.scripts.user.triggers.IScriptTriggerFactory triggerFactory = new mchorse.mappet.api.scripts.code.triggers.ScriptTriggerFactory();

    private final mchorse.mappet.api.scripts.user.conditions.IScriptConditionFactory conditionFactory = new mchorse.mappet.api.scripts.code.conditions.ScriptConditionFactory();

    @Override
    public IScriptMath getMath()
    {
        return this.math;
    }

    @Override
    public mchorse.mappet.api.scripts.user.triggers.IScriptTriggerFactory getTriggerFactory()
    {
        return this.triggerFactory;
    }

    @Override
    public mchorse.mappet.api.scripts.user.conditions.IScriptConditionFactory getConditionFactory()
    {
        return this.conditionFactory;
    }

    @Override
    public mchorse.mappet.api.scripts.user.expressions.IScriptExpression createExpression(String expression)
    {
        return new ScriptExpression(expression);
    }

    @Override
    public IScriptWorld getMappetWorld(net.minecraft.world.World world)
    {
        return new ScriptWorld(world);
    }

    @Override
    public IScriptServer getMappetServer(net.minecraft.server.MinecraftServer server)
    {
        return new ScriptServer(server);
    }

    @Override
    public mchorse.mappet.api.scripts.user.blocks.IScriptTileEntity getMappetTileEntity(net.minecraft.block.entity.BlockEntity tileEntity)
    {
        if (tileEntity instanceof TileRegion region)
        {
            return new ScriptRegionTileEntity(region);
        }

        return ScriptTileEntity.create(tileEntity);
    }

    @Override
    public mchorse.mappet.api.scripts.user.items.IScriptInventory getMappetInventory(net.minecraft.inventory.Inventory inventory)
    {
        return new ScriptInventory(inventory);
    }

    @Override
    public IScriptFile getWorldDir()
    {
        if (Mappet.server != null)
        {
            return new ScriptFile(Mappet.server.getSavePath(WorldSavePath.ROOT));
        }

        throw new IllegalStateException("World directory is not available on the client");
    }

    @Override
    public IScriptFile getMinecraftDir()
    {
        return new ScriptFile(Paths.get("."));
    }

    @Override
    public IScriptFile getScriptsDir()
    {
        if (Mappet.server == null)
        {
            throw new IllegalStateException("Scripts directory is not available on the client");
        }

        return new ScriptFile(Mappet.server.getSavePath(WorldSavePath.ROOT).resolve("mappet").resolve("scripts_server"));
    }

    @Override
    public IScriptFile getConfigDir()
    {
        return new ScriptFile(FabricLoader.getInstance().getConfigDir().resolve("mappet"));
    }

    @Override
    public IScriptFile getSchematicsDir()
    {
        if (Mappet.server == null)
        {
            throw new IllegalStateException("Schematics directory is not available on the client");
        }

        return new ScriptFile(Mappet.server.getSavePath(WorldSavePath.ROOT).resolve("mappet").resolve("schematics"));
    }

    @Override
    public boolean isPointInBounds(ScriptVector point, ScriptBox box)
    {
        return point != null && box != null && box.contains(point);
    }

    @Override
    public ScriptVector vectorFromRotation(double pitch, double yaw)
    {
        return ScriptVector.fromRotation(pitch, yaw);
    }

    @Override
    public List<String> getSchematicIds()
    {
        if (Mappet.schematics == null)
        {
            return new ArrayList<String>();
        }

        return new ArrayList<String>(Mappet.schematics.getKeys());
    }

    @Override
    public boolean schematicExists(String name)
    {
        return name != null && !name.trim().isEmpty() && !name.contains("..")
            && Mappet.schematics != null && Mappet.schematics.exists(name);
    }

    @Override
    public boolean deleteSchematic(String name)
    {
        return name != null && !name.trim().isEmpty() && !name.contains("..")
            && Mappet.schematics != null && Mappet.schematics.delete(name);
    }

    @Override
    public IScriptFile createPath(String path)
    {
        if (path == null)
        {
            throw new IllegalArgumentException("Path cannot be null");
        }

        Path base = Paths.get(".").toAbsolutePath().normalize();
        Path raw = Paths.get(path);

        if (raw.isAbsolute())
        {
            throw new IllegalArgumentException("Absolute paths are not allowed: " + path);
        }

        Path target = base.resolve(raw).normalize();

        if (!target.startsWith(base))
        {
            throw new IllegalArgumentException("Path escapes the game directory: " + path);
        }

        return new ScriptFile(target);
    }

    @Override
    public String getClassName(Object value)
    {
        if (value == null)
        {
            return "null";
        }

        String name = value.getClass().toString();

        return name.substring(name.lastIndexOf('.') + 1);
    }

    @Override
    public String createUniqueId()
    {
        return UUID.randomUUID().toString();
    }

    @Override
    public Constants getConstants()
    {
        return new Constants();
    }

    @Override
    public java.util.Set<String> getAllMinecraftHUDs()
    {
        return new Constants().getHuds();
    }

    public IScriptEntity getMappetEntity(Entity minecraftEntity)
    {
        return ScriptEntity.create(minecraftEntity);
    }

    @Override
    public String format(String format, Object... args) {
        return String.format(format, args);
    }

    /* Custom content */

    @Override
    public List<String> getCustomBlockIds()
    {
        return Mappet.customBlocks == null ? new ArrayList<String>() : Mappet.customBlocks.getDefinitionIds();
    }

    @Override
    public List<String> getCustomItemIds()
    {
        return Mappet.customItems == null ? new ArrayList<String>() : Mappet.customItems.getDefinitionIds();
    }

    @Override
    public IScriptCustomBlock getCustomBlock(String id)
    {
        if (Mappet.customBlocks == null || id == null || id.isEmpty())
        {
            return null;
        }

        CustomBlockData data = Mappet.customBlocks.getDefinition(id);

        if (data == null)
        {
            data = Mappet.customBlocks.getByRegistryId(id);
        }

        return data == null ? null : new ScriptCustomBlock(data);
    }

    @Override
    public IScriptCustomItem getCustomItem(String id)
    {
        if (Mappet.customItems == null || id == null || id.isEmpty())
        {
            return null;
        }

        CustomItemData data = Mappet.customItems.getDefinition(id);

        if (data == null)
        {
            data = Mappet.customItems.getByRegistryId(id);
        }

        return data == null ? null : new ScriptCustomItem(data);
    }

    @Override
    public IScriptItemStack createCustomItem(String id)
    {
        return this.createCustomItem(id, 1);
    }

    @Override
    public IScriptItemStack createCustomItem(String id, int count)
    {
        IScriptCustomItem item = this.getCustomItem(id);

        return item == null ? ScriptItemStack.EMPTY : item.createStack(count);
    }

    @Override
    public IScriptBlockState createCustomBlockState(String id)
    {
        IScriptCustomBlock block = this.getCustomBlock(id);

        return block == null ? ScriptBlockState.AIR : block.getDefaultState();
    }

    @Override
    public IScriptBlockState createCustomBlockState(String id, Map<String, Object> states)
    {
        IScriptCustomBlock block = this.getCustomBlock(id);

        return block == null ? ScriptBlockState.AIR
            : (states == null ? block.getDefaultState() : block.createState(states));
    }

    @Override
    public void reloadCustomContent()
    {
        this.reloadCustomBlocks();
        this.reloadCustomItems();

        if (Mappet.customRecipes != null)
        {
            Mappet.customRecipes.reloadCatalog();
        }

        if (Mappet.server != null)
        {
            CustomRecipes.applyAndSync(Mappet.server);
        }

        CustomBlockSync.broadcast();
    }

    @Override
    public void reloadCustomBlocks()
    {
        if (Mappet.customBlocks != null)
        {
            Mappet.customBlocks.reloadCatalog();
        }

        RuntimeCustomBlocks.ensureActiveBlocks();
        CustomBlockSync.broadcast();
    }

    @Override
    public void reloadCustomItems()
    {
        if (Mappet.customItems != null)
        {
            Mappet.customItems.reloadCatalog();
        }

        RuntimeCustomItems.ensureActiveItems();
        RuntimeCustomItems.refreshAll();
        CustomBlockSync.broadcast();
    }

    @Override
    public boolean triggerCustomBlock(IScriptWorld world, int x, int y, int z, String type, IScriptEvent event)
    {
        if (world == null || type == null)
        {
            return false;
        }

        net.minecraft.world.World minecraftWorld = world.getMinecraftWorld();

        if (minecraftWorld == null || minecraftWorld.isClient)
        {
            return false;
        }

        BlockPos pos = new BlockPos(x, y, z);

        if (!minecraftWorld.isChunkLoaded(pos))
        {
            return false;
        }

        BlockState state = minecraftWorld.getBlockState(pos);

        if (!(state.getBlock() instanceof BlockCustom custom))
        {
            return false;
        }

        CustomBlockData data = custom.getDefinition();
        Trigger trigger = ScriptCustomBlock.getTrigger(data, type);

        if (data == null || trigger == null || trigger.isEmpty())
        {
            return false;
        }

        Entity subject = null;
        Entity object = null;
        Entity projectile = null;
        PlayerEntity player = null;

        if (event != null)
        {
            if (event.getSubject() != null)
            {
                subject = event.getSubject().getMinecraftEntity();
            }

            if (event.getObject() != null)
            {
                object = event.getObject().getMinecraftEntity();
            }

            if (event.getProjectile() != null)
            {
                projectile = event.getProjectile().getMinecraftEntity();
            }

            if (event.getPlayer() != null)
            {
                player = event.getPlayer().getMinecraftPlayer();
            }
        }

        if (player == null && subject instanceof PlayerEntity subjectPlayer)
        {
            player = subjectPlayer;
        }

        DataContext context = CustomContentHelper.createContext(minecraftWorld, pos, player, state, data);

        if (subject != null)
        {
            context.subject = subject;
        }

        if (object != null)
        {
            context.object = object;
        }

        if (projectile != null)
        {
            context.projectile = projectile;
        }

        context.world = minecraftWorld;
        context.pos = pos;

        if (event != null)
        {
            for (Map.Entry<String, Object> entry : event.getValues().entrySet())
            {
                context.getValues().putIfAbsent(entry.getKey(), entry.getValue());
            }
        }

        trigger.trigger(context);

        return true;
    }

    @Override
    public String getCustomItemId(IScriptItemStack stack)
    {
        return ScriptCustomItem.getCustomItemId(stack);
    }

    @Override
    public Map<String, String> getItemStates(IScriptItemStack stack)
    {
        return ScriptCustomItem.getItemStates(stack);
    }

    @Override
    public boolean hasItemState(IScriptItemStack stack, String property)
    {
        return ScriptCustomItem.hasItemState(stack, property);
    }

    @Override
    public void resetItemState(IScriptItemStack stack, String property)
    {
        ScriptCustomItem.resetItemState(stack, property);
    }

    /* Recipes */

    @Override
    public List<String> getRecipeIds()
    {
        return this.recipeManager.getIds();
    }

    @Override
    public IScriptRecipe getRecipe(String id)
    {
        return this.recipeManager.get(id);
    }

    @Override
    public IScriptRecipe createRecipe(String id)
    {
        return this.recipeManager.create(id);
    }

    @Override
    public boolean removeRecipe(String id)
    {
        return this.recipeManager.remove(id);
    }

    @Override
    public IScriptRecipeManager getRecipes()
    {
        return this.recipeManager;
    }

    /* Custom commands */

    @Override
    public List<IScriptCustomCommand> getCustomCommands()
    {
        return this.commandManager.getAll();
    }

    @Override
    public IScriptCustomCommand getCustomCommand(String label)
    {
        return this.commandManager.get(label);
    }

    @Override
    public IScriptCustomCommand createCustomCommand(String name)
    {
        return this.commandManager.create(name);
    }

    @Override
    public boolean removeCustomCommand(String name)
    {
        return this.commandManager.remove(name);
    }

    @Override
    public void applyCustomCommands()
    {
        this.commandManager.apply();
    }

    @Override
    public IScriptCommandManager getCommands()
    {
        return this.commandManager;
    }

    /* Permissions */

    @Override
    public IScriptPermissions getPermissions()
    {
        return this.permissions;
    }

    /* Factions */

    @Override
    public List<String> getFactionIds()
    {
        return this.factionManager.getIds();
    }

    @Override
    public IScriptFaction getFaction(String id)
    {
        return this.factionManager.get(id);
    }

    @Override
    public IScriptFactions getFactions()
    {
        return this.factionManager;
    }

    /* Regions */

    @Override
    public IScriptRegionTileEntity getRegion(IScriptWorld world, int x, int y, int z)
    {
        return world == null ? null : ScriptRegionSupport.findRegion(world.getMinecraftWorld(), x, y, z);
    }

    @Override
    public List<IScriptRegionTileEntity> getRegions(IScriptWorld world)
    {
        return world == null ? new ArrayList<IScriptRegionTileEntity>()
            : ScriptRegionSupport.findRegions(world.getMinecraftWorld());
    }

    @Override
    public List<IScriptRegionTileEntity> getRegions(IScriptWorld world, String regionName)
    {
        return world == null ? new ArrayList<IScriptRegionTileEntity>()
            : ScriptRegionSupport.findRegions(world.getMinecraftWorld(), regionName);
    }

    @Override
    public IScriptRegionTileEntity getRegion(IScriptTileEntity tile)
    {
        if (tile == null)
        {
            return null;
        }

        if (tile instanceof IScriptRegionTileEntity region)
        {
            return region;
        }

        return ScriptRegionSupport.wrap(tile.getMinecraftBlockEntity());
    }

    /* NPC templates */

    @Override
    public List<String> getNpcIds()
    {
        List<String> ids = new ArrayList<String>();

        if (Mappet.npcs != null)
        {
            for (String id : Mappet.npcs.getKeys())
            {
                if (id != null && !id.endsWith("/"))
                {
                    ids.add(id);
                }
            }
        }

        ids.sort(String::compareTo);

        return ids;
    }

    @Override
    public boolean hasNpc(String id)
    {
        return Mappet.npcs != null && id != null && Mappet.npcs.exists(id);
    }

    @Override
    public IScriptNpcTemplate getNpc(String id)
    {
        if (Mappet.npcs == null || id == null || id.isEmpty())
        {
            return null;
        }

        Npc npc = Mappet.npcs.load(id);

        if (npc == null)
        {
            return null;
        }

        npc.setId(id);

        return new ScriptNpcTemplate(id, npc);
    }

    @Override
    public IScriptNpcTemplate createNpc(String id)
    {
        if (Mappet.npcs == null || id == null)
        {
            return null;
        }

        String trimmed = id.trim();

        if (trimmed.isEmpty() || Mappet.npcs.exists(trimmed))
        {
            return null;
        }

        Npc npc = new Npc();

        npc.setId(trimmed);
        npc.states.put("default", new NpcState());

        if (!Mappet.npcs.save(trimmed, npc))
        {
            return null;
        }

        return new ScriptNpcTemplate(trimmed, npc);
    }

    /* Quests */

    @Override
    public IScriptQuestManager getQuests()
    {
        return this.questManager;
    }

    @Override
    public IScriptQuest getQuest(IScriptEntity target, String questId)
    {
        return this.questManager.getQuest(target, questId);
    }

    /* Data save slots */

    @Override
    public IScriptDataSlots getDataSlots()
    {
        return this.dataSlots;
    }

    @Override
    public boolean saveDataSlot(String id, mchorse.mappet.api.scripts.user.entities.IScriptPlayer player)
    {
        return this.dataSlots.save(id, player);
    }

    @Override
    public boolean loadDataSlot(String id, mchorse.mappet.api.scripts.user.entities.IScriptPlayer player, boolean global)
    {
        return this.dataSlots.load(id, player, global);
    }

    @Override
    public boolean hasDataSlot(String id)
    {
        return this.dataSlots.has(id);
    }

    @Override
    public List<String> getDataSlotIds()
    {
        return this.dataSlots.getIds();
    }

    @Override
    public boolean deleteDataSlot(String id)
    {
        return this.dataSlots.delete(id);
    }
}
