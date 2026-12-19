package mchorse.mappet.api.integration;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.triggers.blocks.AbstractTriggerBlock;
import net.minecraft.nbt.NbtCompound;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registry for client-only trigger blocks provided by other mods.
 *
 * <p>Register the block itself through
 * {@code RegisterTriggerBlockEvent}, then call
 * {@link #register(String, Class, Executor)} to allow it in client triggers
 * and provide its client-side execution handler.</p>
 */
public final class ClientTriggerBlocks
{
    @FunctionalInterface
    public interface Executor
    {
        void execute(AbstractTriggerBlock block, NbtCompound data);
    }

    private static final Map<String, Class<? extends AbstractTriggerBlock>> TYPES = new ConcurrentHashMap<String, Class<? extends AbstractTriggerBlock>>();
    private static final Map<Class<? extends AbstractTriggerBlock>, Executor> EXECUTORS = new ConcurrentHashMap<Class<? extends AbstractTriggerBlock>, Executor>();

    private ClientTriggerBlocks()
    {}

    public static void register(String type, Class<? extends AbstractTriggerBlock> blockClass, Executor executor)
    {
        if (type == null || type.isEmpty() || blockClass == null || executor == null)
        {
            return;
        }

        TYPES.put(type, blockClass);
        EXECUTORS.put(blockClass, executor);
    }

    public static boolean isClientBlock(String type)
    {
        return type != null && TYPES.containsKey(type);
    }

    public static boolean isClientBlock(AbstractTriggerBlock block)
    {
        return block != null && EXECUTORS.containsKey(block.getClass());
    }

    public static boolean execute(AbstractTriggerBlock block, NbtCompound data)
    {
        if (block == null)
        {
            return false;
        }

        Executor executor = EXECUTORS.get(block.getClass());

        if (executor == null)
        {
            return false;
        }

        try
        {
            executor.execute(block, data);
        }
        catch (Throwable e)
        {
            Mappet.LOGGER.error("Client trigger block {} failed", block.getClass().getName(), e);
        }

        return true;
    }
}
