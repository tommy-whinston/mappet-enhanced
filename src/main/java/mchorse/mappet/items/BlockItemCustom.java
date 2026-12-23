package mchorse.mappet.items;

import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.blocks.CustomContentHelper;
import mchorse.mappet.blocks.BlockCustom;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

/** Item for a pool custom block; its display name comes from the config definition. */
public class BlockItemCustom extends BlockItem
{
    private final int slot;

    public BlockItemCustom(BlockCustom block, Settings settings)
    {
        super(block, settings);
        this.slot = block.getSlot();
    }

    public int getSlot()
    {
        return this.slot;
    }

    @Override
    public Text getName(ItemStack stack)
    {
        CustomBlockData data = CustomContentHelper.getBlock(this.slot);

        if (data != null && data.name != null && !data.name.isEmpty())
        {
            return Text.literal(data.name);
        }

        return super.getName(stack);
    }
}
