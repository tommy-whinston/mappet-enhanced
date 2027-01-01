package mchorse.mappet.utils;

import mchorse.blockbuster.common.tileentity.TileEntityModel;
import mchorse.blockbuster.network.common.PacketModifyModelBlock;
import mchorse.mappet.network.common.blocks.PacketEditConditionModel;
import mchorse.mappet.network.common.blocks.PacketEditRegion;
import mchorse.mappet.tile.TileConditionModel;
import mchorse.mappet.tile.TileRegion;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import org.openjdk.nashorn.api.scripting.ClassFilter;
import org.openjdk.nashorn.api.scripting.NashornScriptEngineFactory;

import javax.script.Bindings;
import javax.script.ScriptContext;
import javax.script.ScriptEngine;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

import static mchorse.mappet.network.Dispatcher.DISPATCHER;

public class ScriptUtils
{
    private static final NashornScriptEngineFactory NASHORN = new NashornScriptEngineFactory();
    /* Compile every function when a script is loaded instead of lazily on the
       first call, so server UI scripts don't freeze on their first use. */
    private static final String[] NASHORN_OPTIONS = {"--language=es6", "-scripting", "--lazy-compilation=false"};
    private static final ThreadLocal<ScriptEngine> CURRENT_ENGINE = new ThreadLocal<ScriptEngine>();

    public static ScriptEngine currentEngine()
    {
        return CURRENT_ENGINE.get();
    }

    public static void setCurrentEngine(ScriptEngine engine)
    {
        if (engine == null)
        {
            CURRENT_ENGINE.remove();
        }
        else
        {
            CURRENT_ENGINE.set(engine);
        }
    }

    /** Creates the only script engine supported by Mappet: Nashorn JavaScript. */
    public static ScriptEngine createEngine()
    {
        return sanitize(NASHORN.getScriptEngine(NASHORN_OPTIONS));
    }

    /**
     * Creates an engine for client scripts. {@code Java.type()},
     * {@code Packages} and {@code JavaImporter} are restricted to Minecraft,
     * Mojang, mchorse, Fabric's public API and a safe subset of the JDK, so a
     * client script cannot reach arbitrary JDK internals, processes or
     * reflection through Java interop.
     */
    public static ScriptEngine createClientEngine()
    {
        return sanitize(NASHORN.getScriptEngine(NASHORN_OPTIONS, ScriptUtils.class.getClassLoader(), new MinecraftClassFilter()));
    }

    private static final class MinecraftClassFilter implements ClassFilter
    {
        private static final String[] PREFIXES = {
            "net.minecraft.",
            "com.mojang.",
            "mchorse.",
            "net.fabricmc.api.",
            "net.fabricmc.loader.api.",
            "net.fabricmc.fabric.api.",
            "org.joml.",
            "it.unimi.dsi.fastutil.",
            "com.google.common.base.",
            "com.google.common.collect.",
            "com.google.common.primitives.",
            "com.google.common.math.",
            "com.google.common.hash.",
            "com.google.common.escape.",
            "com.google.common.html.",
            "com.google.common.xml.",
            "java.time.",
            "java.math.",
            "java.text.",
            "java.util.regex.",
            "java.util.function.",
            "java.util.stream.",
            "java.nio.charset."
        };

        private static final Set<String> CLASSES = new HashSet<String>(Arrays.asList(
            "java.util.UUID",
            "java.util.ArrayList",
            "java.util.LinkedList",
            "java.util.HashMap",
            "java.util.LinkedHashMap",
            "java.util.TreeMap",
            "java.util.HashSet",
            "java.util.LinkedHashSet",
            "java.util.TreeSet",
            "java.util.ArrayDeque",
            "java.util.PriorityQueue",
            "java.util.List",
            "java.util.Map",
            "java.util.Set",
            "java.util.Collection",
            "java.util.Collections",
            "java.util.Arrays",
            "java.util.Optional",
            "java.util.Date",
            "java.util.Random",
            "java.util.Objects",
            "java.util.Comparator",
            "java.util.StringJoiner",
            "java.util.Locale",
            "java.util.Currency",
            "java.util.TimeZone",
            "java.util.Calendar",
            "java.util.GregorianCalendar",
            "java.util.Base64",
            "java.util.HexFormat",
            "java.util.BitSet",
            "java.util.EnumMap",
            "java.util.EnumSet",
            "java.util.IdentityHashMap",
            "java.util.WeakHashMap",
            "java.util.NavigableMap",
            "java.util.NavigableSet",
            "java.util.SortedMap",
            "java.util.SortedSet",
            "java.util.Deque",
            "java.util.Queue",
            "java.util.Iterator",
            "java.util.ListIterator",
            "java.util.Enumeration",
            "java.util.Map.Entry",
            "java.util.Map$Entry",
            "java.util.AbstractMap.SimpleEntry",
            "java.util.AbstractMap$SimpleEntry",
            "java.util.AbstractMap.SimpleImmutableEntry",
            "java.util.AbstractMap$SimpleImmutableEntry",
            "java.util.StringTokenizer",
            "java.util.Spliterator",
            "java.util.OptionalInt",
            "java.util.OptionalLong",
            "java.util.OptionalDouble",
            "java.util.concurrent.TimeUnit",
            "java.util.concurrent.ConcurrentHashMap",
            "java.util.concurrent.ConcurrentLinkedQueue",
            "java.util.concurrent.ConcurrentLinkedDeque",
            "java.util.concurrent.ConcurrentSkipListMap",
            "java.util.concurrent.ConcurrentSkipListSet",
            "java.util.concurrent.ConcurrentMap",
            "java.util.concurrent.ConcurrentNavigableMap",
            "java.util.concurrent.CopyOnWriteArrayList",
            "java.util.concurrent.atomic.AtomicInteger",
            "java.util.concurrent.atomic.AtomicLong",
            "java.util.concurrent.atomic.AtomicBoolean",
            "java.util.concurrent.atomic.AtomicReference",
            "java.util.concurrent.atomic.LongAdder",
            "java.util.concurrent.atomic.DoubleAdder",
            "java.util.concurrent.ThreadLocalRandom",
            "java.nio.Buffer",
            "java.nio.ByteBuffer",
            "java.nio.ByteOrder",
            "java.nio.IntBuffer",
            "java.nio.LongBuffer",
            "java.nio.FloatBuffer",
            "java.nio.DoubleBuffer",
            "java.nio.ShortBuffer",
            "java.nio.CharBuffer",
            "java.net.URLEncoder",
            "java.net.URLDecoder",
            "java.util.zip.CRC32",
            "java.util.zip.CRC32C",
            "java.util.zip.Adler32",
            "java.util.zip.Checksum",
            "java.util.zip.Deflater",
            "java.util.zip.Inflater",
            "java.util.zip.DataFormatException",
            "java.security.MessageDigest",
            "java.security.SecureRandom",
            "com.google.gson.JsonParser",
            "com.google.gson.JsonObject",
            "com.google.gson.JsonArray",
            "com.google.gson.JsonElement",
            "com.google.gson.JsonPrimitive",
            "com.google.gson.JsonNull",
            "com.google.gson.JsonParseException",
            "com.google.gson.JsonSyntaxException"
        ));

        @Override
        public boolean exposeToScripts(String className)
        {
            /* Keep library internals and the file-oriented fastutil package
             * closed even though their public parent packages are allowed. */
            if (className.startsWith("com.google.common.") && className.contains(".internal."))
            {
                return false;
            }

            if (className.startsWith("org.joml.internal."))
            {
                return false;
            }

            if (className.startsWith("it.unimi.dsi.fastutil.io."))
            {
                return false;
            }

            for (String prefix : PREFIXES)
            {
                if (className.startsWith(prefix))
                {
                    return true;
                }
            }

            return CLASSES.contains(className);
        }
    }

    /** Run a tiny script once during startup to warm up Nashorn classes. */
    public static void initiateScriptEngine()
    {
        try
        {
            createEngine().eval("true");
        }
        catch (Exception e)
        {
            throw new IllegalStateException("Failed to initialize the Nashorn script engine", e);
        }
    }

    public static ScriptEngine sanitize(ScriptEngine engine)
    {
        /* Remove */
        Bindings bindings = engine.getBindings(ScriptContext.ENGINE_SCOPE);

        bindings.remove("load");
        bindings.remove("loadWithNewGlobal");
        bindings.remove("exit");
        bindings.remove("quit");

        return engine;
    }


    /* MappetBlock- */

    /**
     * This method sends the packet informing about the model block update
     */
    public static <T> void sendTileUpdatePacket(T tile)
    {
        try
        {
            if (tile instanceof TileEntityModel)
            {
                TileEntityModel bbModelBlock = (TileEntityModel) tile;
                PacketModifyModelBlock message = new PacketModifyModelBlock(bbModelBlock.getPos(), bbModelBlock, true);
                DISPATCHER.sendToAll(message);
            }
            else if (tile instanceof TileConditionModel)
            {
                TileConditionModel conditionModelBlock = (TileConditionModel) tile;
                NbtCompound tag = new NbtCompound();
                PacketEditConditionModel message = new PacketEditConditionModel(conditionModelBlock.getPos(), conditionModelBlock.toNBT(tag));
                DISPATCHER.sendToAll(message);
            }
            else if (tile instanceof TileRegion)
            {
                TileRegion region = (TileRegion) tile;
                NbtCompound tag = new NbtCompound();
                PacketEditRegion message = new PacketEditRegion(region.getPos(), region.region.serializeNBT());
                DISPATCHER.sendToAll(message);
            }
            else
            {
                throw new IllegalArgumentException("Invalid tile type");
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    /**
     * This interface provides a mechanism to perform post-placement operations on a BlockEntity.
     *
     * @param <T> The type of BlockEntity on which to perform operations.
     */
    public interface PostPlace<T extends BlockEntity> {
        /**
         * Apply operation to the given BlockEntity.
         *
         * @param tileEntity The BlockEntity on which to perform operations.
         */
        void apply(T tileEntity);
    }

    /**
     * Places a block of type T at a given position and performs post-placement operations on the associated BlockEntity.
     *
     * @param <T> The type of Block to be placed.
     * @param <U> The type of BlockEntity associated with the block.
     * @param <V> The return type of the method.
     * @param mcWorld The MinecraftClient world where the block is to be placed.
     * @param pos The position where the block is to be placed.
     * @param blockType The type of block to place.
     * @param tileEntityType The type of BlockEntity associated with the block.
     * @param postPlace An instance of the PostPlace interface to perform operations on the BlockEntity after the block is placed.
     * @param returnVal A Supplier functional interface instance that supplies the return value of the method.
     * @return Returns a value of type V, supplied by the returnVal parameter.
     */
    public static <T extends Block, U extends BlockEntity, V> V place(World mcWorld, BlockPos pos, T blockType, Class<U> tileEntityType, PostPlace<U> postPlace, Supplier<V> returnVal) {
        if (mcWorld.getBlockState(pos).getBlock() != Blocks.AIR) {
            mcWorld.setBlockState(pos, Blocks.AIR.getDefaultState(), 2 | 4);
        }

        mcWorld.setBlockState(pos, blockType.getDefaultState(), 2 | 4);

        if (mcWorld.getBlockState(pos).getBlock() == blockType) {
            U tileEntity = tileEntityType.cast(mcWorld.getBlockEntity(pos));
            if (tileEntity != null) {
                postPlace.apply(tileEntity);
                tileEntity.markDirty();
            }
        }

        return returnVal.get();
    }
}