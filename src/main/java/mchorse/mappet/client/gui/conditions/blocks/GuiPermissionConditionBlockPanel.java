package mchorse.mappet.client.gui.conditions.blocks;

import mchorse.mappet.api.conditions.blocks.PermissionConditionBlock;
import mchorse.mappet.client.gui.conditions.GuiConditionOverlayPanel;
import mchorse.mappet.client.gui.utils.GuiComparisonElement;
import mchorse.mappet.client.gui.utils.GuiTargetElement;
import net.minecraft.client.MinecraftClient;

public class GuiPermissionConditionBlockPanel extends GuiAbstractConditionBlockPanel<PermissionConditionBlock>
{
    public GuiComparisonElement comparison;
    public GuiTargetElement target;

    public GuiPermissionConditionBlockPanel(MinecraftClient mc, GuiConditionOverlayPanel overlay, PermissionConditionBlock block)
    {
        super(mc, overlay, block);

        this.comparison = new GuiComparisonElement(mc, block.comparison);
        this.target = new GuiTargetElement(mc, block.target);

        this.add(this.target.marginTop(12));
        this.add(this.comparison.marginTop(12));
    }
}
