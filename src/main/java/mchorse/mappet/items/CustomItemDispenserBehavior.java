package mchorse.mappet.items;

import mchorse.mappet.api.items.CustomItemData;
import mchorse.mappet.api.items.CustomItemEvents;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenserBehavior;
import net.minecraft.block.dispenser.ItemDispenserBehavior;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/**
 * Dispenser behavior for custom items. With custom interaction disabled it
 * falls back to vanilla dropping; otherwise it evaluates the success condition
 * and either runs the configured action or shrinks the dispensed stack by one.
 */
public final class CustomItemDispenserBehavior implements DispenserBehavior
{
    public static final CustomItemDispenserBehavior INSTANCE = new CustomItemDispenserBehavior();
    private static final ItemDispenserBehavior DEFAULT_BEHAVIOR = new ItemDispenserBehavior();

    private CustomItemDispenserBehavior()
    {}

    @Override
    public ItemStack dispense(BlockPointer pointer, ItemStack stack)
    {
        if (!(stack.getItem() instanceof ItemCustom item))
        {
            return DEFAULT_BEHAVIOR.dispense(pointer, stack);
        }

        CustomItemData data = item.getData();

        if (data == null || !data.dispenserEnabled)
        {
            return DEFAULT_BEHAVIOR.dispense(pointer, stack);
        }

        ServerWorld world = pointer.getWorld();
        BlockPos pos = pointer.getPos();
        Direction direction = pointer.getBlockState().get(DispenserBlock.FACING);
        DataContext context = CustomItemEvents.context(data, stack, world, null, null, pos,
            null, direction, null);

        boolean success = true;

        if (data.dispenseCondition != null && !data.dispenseCondition.blocks.isEmpty())
        {
            try
            {
                success = data.dispenseCondition.execute(context);
            }
            catch (Exception ignored)
            {
                success = false;
            }
        }

        context.set("success", success ? 1D : 0D);

        if (!success)
        {
            world.syncWorldEvent(1001, pos, 0);
            return stack;
        }

        int countBefore = stack.getCount();
        Item itemBefore = stack.getItem();
        boolean actionEmpty = data.triggerDispense == null || data.triggerDispense.blocks.isEmpty();

        if (!actionEmpty)
        {
            DataContext result = CustomItemEvents.fire(data.triggerDispense, context);

            if (result != null && result.isCanceled())
            {
                world.syncWorldEvent(1001, pos, 0);
                return stack;
            }
        }

        /* With no action, or when the action left the stack untouched, use the
           default MCreator behavior: consume one item from the dispensed stack. */
        if (!stack.isEmpty() && stack.getItem() == itemBefore && stack.getCount() == countBefore)
        {
            stack.decrement(1);
        }

        world.syncWorldEvent(1000, pos, 0);
        world.syncWorldEvent(2000, pos, direction.getId());

        return stack;
    }
}
