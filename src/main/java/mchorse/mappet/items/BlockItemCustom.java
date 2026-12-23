package mchorse.mappet.items;

import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.blocks.CustomContentHelper;
import mchorse.mappet.blocks.BlockCustom;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Item for a configured custom block; its display name comes from the definition. */
public class BlockItemCustom extends BlockItem
{
    private final String registryId;

    public BlockItemCustom(BlockCustom block, Settings settings)
    {
        super(block, settings);
        this.registryId = block.getRegistryId();
    }

    public String getRegistryId()
    {
        return this.registryId;
    }

    @Override
    public Text getName(ItemStack stack)
    {
        CustomBlockData data = CustomContentHelper.getBlockByRegistryId(this.registryId);

        if (data != null && data.name != null && !data.name.isEmpty())
        {
            return Text.literal(data.name);
        }

        return super.getName(stack);
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext options)
    {
        super.appendTooltip(stack, world, tooltip, options);

        CustomBlockData data = CustomContentHelper.getBlockByRegistryId(this.registryId);

        if (data != null)
        {
            for (String line : data.extraInfo)
            {
                if (line != null && !line.isEmpty())
                {
                    tooltip.add(Text.literal(line).formatted(Formatting.GRAY));
                }
            }
        }
    }
}
