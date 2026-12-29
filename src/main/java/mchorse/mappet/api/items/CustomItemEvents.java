package mchorse.mappet.api.items;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.StatePropertyData;
import mchorse.mappet.api.scripts.code.items.ScriptItemStack;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.registry.Registries;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** Builds script contexts for custom item events and triggers. */
public final class CustomItemEvents
{
    private CustomItemEvents() {}

    public static DataContext context(CustomItemData data, ItemStack stack, World world, Entity actor, Entity target,
        BlockPos pos, Hand hand, Direction face, BlockState block)
    {
        DataContext context;

        if (actor != null)
        {
            context = target != null ? new DataContext(actor, target) : new DataContext(actor);
        }
        else if (world != null)
        {
            context = new DataContext(world);

            if (target != null)
            {
                context.object = target;
            }
        }
        else
        {
            context = new DataContext(Mappet.server);
        }

        if (world != null)
        {
            context.world = world;
        }

        if (pos != null)
        {
            context.pos = pos;
            context.set("x", pos.getX()).set("y", pos.getY()).set("z", pos.getZ());
        }

        if (stack != null)
        {
            context.set("item", Registries.ITEM.getId(stack.getItem()).toString());
            context.set("count", stack.getCount());
            Object itemStack = ScriptItemStack.create(stack);

            context.getValues().put("item_stack", itemStack);
            context.getValues().put("itemstack", itemStack);
        }

        if (data != null)
        {
            if (data.getId() != null)
            {
                context.set("custom_id", data.getId());
            }

            if (stack != null)
            {
                NbtCompound states = stack.getNbt() == null ? null : stack.getNbt().getCompound(CustomItemData.STATE_TAG);

                for (StatePropertyData property : data.stateProperties)
                {
                    if (property == null)
                    {
                        continue;
                    }

                    property.normalize();
                    String raw = data.getStateValueRaw(property.name, stack);
                    String key = "state_" + property.name;

                    if (raw == null)
                    {
                        continue;
                    }

                    if ("logic".equals(property.type))
                    {
                        context.set(key, "true".equalsIgnoreCase(raw.trim()) ? 1D : 0D);
                    }
                    else if ("integer".equals(property.type))
                    {
                        try
                        {
                            context.set(key, Double.parseDouble(raw.trim()));
                        }
                        catch (Exception ignored)
                        {
                            context.set(key, raw);
                        }
                    }
                    else
                    {
                        context.set(key, raw);
                    }
                }
            }
        }

        if (hand != null)
        {
            context.set("hand", hand == Hand.MAIN_HAND ? "main" : "off");
        }

        if (face != null)
        {
            context.set("face", face.getName());
            context.set("direction", face.getName());
        }

        if (block != null)
        {
            context.set("block", Registries.BLOCK.getId(block.getBlock()).toString());
        }

        return context;
    }

    public static DataContext fire(Trigger trigger, DataContext context)
    {
        if (trigger != null && !trigger.isEmpty())
        {
            trigger.trigger(context);
        }

        return context;
    }

    /** Adds a numeric value if it is non-negative. */
    public static DataContext setOptional(DataContext context, String key, double value)
    {
        if (context != null && value >= 0)
        {
            context.set(key, value);
        }

        return context;
    }

    /** State NBT compound helper for scripts and item code. */
    public static NbtCompound stateTag(ItemStack stack, boolean create)
    {
        if (stack == null)
        {
            return null;
        }

        NbtCompound tag = stack.getNbt();

        if (tag == null)
        {
            if (!create)
            {
                return null;
            }

            tag = stack.getOrCreateNbt();
        }

        if (!tag.contains(CustomItemData.STATE_TAG, NbtElement.COMPOUND_TYPE))
        {
            if (!create)
            {
                return null;
            }

            tag.put(CustomItemData.STATE_TAG, new NbtCompound());
        }

        return tag.getCompound(CustomItemData.STATE_TAG);
    }
}
