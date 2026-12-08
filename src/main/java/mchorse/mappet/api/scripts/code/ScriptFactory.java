package mchorse.mappet.api.scripts.code;

import mchorse.mappet.Mappet;
import mchorse.mappet.utils.ScriptUtils;
import mchorse.mappet.api.conditions.Checker;
import mchorse.mappet.api.scripts.code.blocks.ScriptBlockState;
import mchorse.mappet.api.scripts.code.blocks.ScriptTileEntity;
import mchorse.mappet.api.scripts.code.entities.ScriptEntity;
import mchorse.mappet.api.scripts.code.items.ScriptInventory;
import mchorse.mappet.api.scripts.code.items.ScriptItemStack;
import mchorse.mappet.api.scripts.code.mappet.MappetUIBuilder;
import mchorse.mappet.api.scripts.code.nbt.ScriptNBTCompound;
import mchorse.mappet.api.scripts.code.nbt.ScriptNBTList;
import mchorse.mappet.api.scripts.user.factory.IScriptFactory;
import mchorse.mappet.api.scripts.user.IScriptServer;
import mchorse.mappet.api.scripts.user.IScriptWorld;
import mchorse.mappet.api.scripts.user.blocks.IScriptBlockState;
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
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.nbt.NbtByte;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtLong;
import net.minecraft.nbt.NbtString;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;
import net.minecraft.util.WorldSavePath;

import javax.vecmath.Vector2d;
import javax.vecmath.Vector4d;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class ScriptFactory implements IScriptFactory
{
    private static final Map<String, String> formattingCodes = new HashMap<String, String>();

    private Random random = new Random();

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
        return createBlockState(blockId, 0);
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

    private static NbtElement convertToNBT(Object object)
    {
        if (object instanceof String)
        {
            return NbtString.of((String) object);
        }
        else if (object instanceof Boolean)
        {
            return NbtByte.of((byte) ((Boolean) object ? 1 : 0));
        }
        else if (object instanceof Double)
        {
            return NbtDouble.of((Double) object);
        }
        else if (object instanceof Float)
        {
            return NbtFloat.of((Float) object);
        }
        else if (object instanceof Long)
        {
            long value = (Long) object;

            if (value >= Integer.MIN_VALUE && value <= Integer.MAX_VALUE)
            {
                return NbtInt.of((int) value);
            }

            return NbtLong.of(value);
        }
        else if (object instanceof Integer)
        {
            return NbtInt.of((Integer) object);
        }
        else if (object instanceof Short)
        {
            return NbtInt.of(((Short) object).intValue());
        }
        else if (object instanceof Byte)
        {
            return NbtByte.of((Byte) object);
        }
        else if (object instanceof Character)
        {
            return NbtString.of(String.valueOf(object));
        }
        else if (object instanceof Number)
        {
            return NbtDouble.of(((Number) object).doubleValue());
        }
        else if (ScriptUtils.isJSArray(object))
        {
            NbtList list = new NbtList();
            int length = ScriptUtils.getJSArrayLength(object);

            for (int i = 0; i < length; i++)
            {
                NbtElement base = convertToNBT(ScriptUtils.getJSArrayValue(object, i));

                if (base != null)
                {
                    list.add(base);
                }
            }

            return list;
        }
        else if (ScriptUtils.isJSObject(object))
        {
            NbtCompound tag = new NbtCompound();

            for (String key : ScriptUtils.getJSKeys(object))
            {
                NbtElement base = convertToNBT(ScriptUtils.getJSProperty(object, key));

                if (base != null)
                {
                    tag.put(key, base);
                }
            }

            return tag;
        }

        return null;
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
        if (ScriptUtils.isJSObject(object))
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
        if (point instanceof Vector2d)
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
            throw new IllegalArgumentException("Invalid vector type: " + point.getClass().getName());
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

        return null;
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

        return new ScriptFile(Paths.get("."));
    }

    @Override
    public IScriptFile getMinecraftDir()
    {
        return new ScriptFile(Paths.get("."));
    }

    @Override
    public IScriptFile createPath(String path)
    {
        return new ScriptFile(Paths.get(path));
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
}
