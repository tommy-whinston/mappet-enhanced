package mchorse.mappet.tile;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.blocks.BlockCustom;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.text.Text;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * Block entity for custom blocks: stores an item inventory that works with
 * hoppers and comparators. Its capacity and behavior are read live from the
 * block definition.
 */
public class TileCustomBlock extends BlockEntity implements Inventory, SidedInventory, NamedScreenHandlerFactory
{
    private static final int MAX_SLOTS = 54;

    private final DefaultedList<ItemStack> items = DefaultedList.ofSize(MAX_SLOTS, ItemStack.EMPTY);

    public TileCustomBlock(BlockPos pos, BlockState state)
    {
        super(Mappet.customBlockTile, pos, state);
    }

    public CustomBlockData getDefinition()
    {
        Block block = this.getCachedState().getBlock();

        return block instanceof BlockCustom custom ? custom.getDefinition() : null;
    }

    /** Active capacity exposed to hoppers, comparators and drops. */
    public int getActiveSize()
    {
        CustomBlockData data = this.getDefinition();

        if (data == null || !data.blockEntity || !data.entityInventory)
        {
            return 0;
        }

        return Math.max(1, Math.min(MAX_SLOTS, data.entitySlots));
    }

    @Override
    public int size()
    {
        return this.getActiveSize();
    }

    @Override
    public boolean isEmpty()
    {
        int size = this.size();

        for (int i = 0; i < size; i++)
        {
            if (!this.items.get(i).isEmpty())
            {
                return false;
            }
        }

        return true;
    }

    @Override
    public ItemStack getStack(int slot)
    {
        int size = this.getActiveSize();

        return slot < 0 || slot >= size || slot >= this.items.size() ? ItemStack.EMPTY : this.items.get(slot);
    }

    @Override
    public ItemStack removeStack(int slot, int amount)
    {
        if (slot < 0 || slot >= this.getActiveSize())
        {
            return ItemStack.EMPTY;
        }

        ItemStack result = Inventories.splitStack(this.items, slot, amount);

        if (!result.isEmpty())
        {
            this.changed();
        }

        return result;
    }

    @Override
    public ItemStack removeStack(int slot)
    {
        if (slot < 0 || slot >= this.getActiveSize())
        {
            return ItemStack.EMPTY;
        }

        ItemStack result = Inventories.removeStack(this.items, slot);

        if (!result.isEmpty())
        {
            this.changed();
        }

        return result;
    }

    @Override
    public void setStack(int slot, ItemStack stack)
    {
        if (slot < 0 || slot >= this.getActiveSize() || slot >= this.items.size())
        {
            return;
        }

        this.items.set(slot, stack == null ? ItemStack.EMPTY : stack);

        if (!this.items.get(slot).isEmpty() && this.items.get(slot).getCount() > this.getMaxCountPerStack())
        {
            this.items.get(slot).setCount(this.getMaxCountPerStack());
        }

        this.changed();
    }

    @Override
    public void clear()
    {
        for (int i = 0; i < this.items.size(); i++)
        {
            this.items.set(i, ItemStack.EMPTY);
        }

        this.changed();
    }

    @Override
    public int getMaxCountPerStack()
    {
        CustomBlockData data = this.getDefinition();

        return data == null ? 64 : Math.max(1, Math.min(64, data.entityStackSize));
    }

    @Override
    public boolean isValid(int slot, ItemStack stack)
    {
        if (slot < 0 || slot >= this.getActiveSize() || this.isListedSlot(this.getDefinition() == null
            ? "" : this.getDefinition().entityOutSlots, slot))
        {
            return false;
        }

        return SidedInventory.super.isValid(slot, stack);
    }

    @Override
    public int[] getAvailableSlots(Direction side)
    {
        int size = this.getActiveSize();
        int[] slots = new int[size];

        for (int i = 0; i < size; i++)
        {
            slots[i] = i;
        }

        return slots;
    }

    @Override
    public boolean canInsert(int slot, ItemStack stack, Direction dir)
    {
        if (slot < 0 || slot >= this.getActiveSize())
        {
            return false;
        }

        CustomBlockData data = this.getDefinition();

        if (data != null && this.isListedSlot(data.entityOutSlots, slot))
        {
            return false;
        }

        return SidedInventory.super.isValid(slot, stack);
    }

    @Override
    public boolean canExtract(int slot, ItemStack stack, Direction dir)
    {
        if (slot < 0 || slot >= this.getActiveSize())
        {
            return false;
        }

        CustomBlockData data = this.getDefinition();

        return data == null || !this.isListedSlot(data.entityInSlots, slot);
    }

    private boolean isListedSlot(String list, int slot)
    {
        if (list == null || list.isEmpty())
        {
            return false;
        }

        String[] parts = list.split("[,;\\s]+");

        for (String part : parts)
        {
            if (part.isEmpty())
            {
                continue;
            }

            try
            {
                if (Integer.parseInt(part) == slot)
                {
                    return true;
                }
            }
            catch (NumberFormatException ignored)
            {
            }
        }

        return false;
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player)
    {
        return Inventory.canPlayerUse(this, player);
    }

    @Override
    public Text getDisplayName()
    {
        CustomBlockData data = this.getDefinition();

        return Text.literal(data != null && data.name != null && !data.name.isEmpty() ? data.name : "Custom block");
    }

    @Override
    public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player)
    {
        int rows = Math.max(1, Math.min(6, (this.getActiveSize() + 8) / 9));
        ScreenHandlerType<GenericContainerScreenHandler> type = switch (rows)
        {
            case 1 -> ScreenHandlerType.GENERIC_9X1;
            case 2 -> ScreenHandlerType.GENERIC_9X2;
            case 4 -> ScreenHandlerType.GENERIC_9X4;
            case 5 -> ScreenHandlerType.GENERIC_9X5;
            case 6 -> ScreenHandlerType.GENERIC_9X6;
            default -> ScreenHandlerType.GENERIC_9X3;
        };

        return new GenericContainerScreenHandler(type, syncId, playerInventory, this, rows);
    }

    private void changed()
    {
        this.markDirty();

        if (this.world != null)
        {
            this.world.updateComparators(this.pos, this.getCachedState().getBlock());
        }
    }

    public void dropInventory(World world, BlockPos pos)
    {
        if (world == null || world.isClient)
        {
            return;
        }

        boolean dropped = false;

        for (int i = 0; i < this.items.size(); i++)
        {
            ItemStack stack = this.items.get(i);

            if (!stack.isEmpty())
            {
                ItemScatterer.spawn(world, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, stack);
                this.items.set(i, ItemStack.EMPTY);
                dropped = true;
            }
        }

        if (dropped)
        {
            this.markDirty();
        }
    }

    @Override
    protected void writeNbt(NbtCompound tag)
    {
        super.writeNbt(tag);
        Inventories.writeNbt(tag, this.items);
    }

    @Override
    public void readNbt(NbtCompound tag)
    {
        super.readNbt(tag);
        Inventories.readNbt(tag, this.items);
    }

    @Override
    public NbtCompound toInitialChunkDataNbt()
    {
        NbtCompound tag = new NbtCompound();

        Inventories.writeNbt(tag, this.items);

        return tag;
    }

    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket()
    {
        return BlockEntityUpdateS2CPacket.create(this);
    }
}
