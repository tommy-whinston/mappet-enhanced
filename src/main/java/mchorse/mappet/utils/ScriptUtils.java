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

import mchorse.mappet.utils.rhino.MappetRhinoEngine;
import org.mozilla.javascript.Callable;
import org.mozilla.javascript.NativeArray;
import org.mozilla.javascript.NativeObject;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.ScriptableObject;
import org.mozilla.javascript.Undefined;

import javax.script.ScriptEngine;
import javax.script.ScriptException;
import java.util.function.Supplier;

import static mchorse.mappet.network.Dispatcher.DISPATCHER;

public class ScriptUtils
{
    /** Creates the JavaScript engine used by Mappet. */
    public static ScriptEngine createEngine()
    {
        return new MappetRhinoEngine(false);
    }

    /**
     * Creates an engine for client scripts. Java class lookup is restricted to
     * Minecraft, Mojang and mchorse classes plus the JDK types that regularly
     * cross the Mappet API boundary, so a client script cannot reach the JDK,
     * file system, processes or reflection through Java interop.
     */
    public static ScriptEngine createClientEngine()
    {
        return new MappetRhinoEngine(true);
    }

    /** Run a tiny script once during startup to warm up Rhino classes. */
    public static void initiateScriptEngine()
    {
        try
        {
            createEngine().eval("true");
        }
        catch (ScriptException e)
        {
            throw new IllegalStateException("Failed to initialize the Rhino script engine", e);
        }
    }

    public static MappetRhinoEngine getCurrentEngine()
    {
        return MappetRhinoEngine.getCurrentEngine();
    }

    public static MappetRhinoEngine getRhinoEngine(ScriptEngine engine)
    {
        if (engine instanceof MappetRhinoEngine)
        {
            return (MappetRhinoEngine) engine;
        }

        throw new IllegalStateException("Expected a Mappet Rhino script engine, got " + (engine == null ? "null" : engine.getClass().getName()));
    }

    public static boolean isFunction(Object object)
    {
        return object instanceof Callable;
    }

    public static boolean isUndefined(Object object)
    {
        return object == Undefined.instance;
    }

    public static boolean isJSObject(Object object)
    {
        return object instanceof NativeObject || object instanceof NativeArray;
    }

    public static boolean isJSArray(Object object)
    {
        return object instanceof NativeArray;
    }

    public static String[] getJSKeys(Object object)
    {
        Object[] ids = ((Scriptable) object).getIds();
        String[] keys = new String[ids.length];

        for (int i = 0; i < ids.length; i++)
        {
            keys[i] = String.valueOf(ids[i]);
        }

        return keys;
    }

    public static Object getJSProperty(Object object, String key)
    {
        return ScriptableObject.getProperty((Scriptable) object, key);
    }

    public static int getJSArrayLength(Object object)
    {
        return (int) ((NativeArray) object).getLength();
    }

    public static Object getJSArrayValue(Object object, int index)
    {
        return ScriptableObject.getProperty((Scriptable) object, index);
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