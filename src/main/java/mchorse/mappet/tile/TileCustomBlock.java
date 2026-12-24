package mchorse.mappet.tile;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.blocks.BlockCustom;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Block entity for custom blocks: stores an item inventory that works with
 * hoppers and comparators. Its capacity and behavior are read live from the
 * block definition.
 */
public class TileCustomBlock extends BlockEntity implements Inventory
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
        return slot < 0 || slot >= this.items.size() ? ItemStack.EMPTY : this.items.get(slot);
    }

    @Override
    public ItemStack removeStack(int slot, int amount)
    {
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
        if (slot < 0 || slot >= this.items.size())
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
    public boolean canPlayerUse(PlayerEntity player)
    {
        return Inventory.canPlayerUse(this, player);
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
