package mchorse.mappet.api.conditions.blocks;

import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.api.utils.TargetMode;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Condition block that compares the permission level (0-4) of the target
 * player with the configured comparison.
 */
public class PermissionConditionBlock extends PropertyConditionBlock
{
    @Override
    protected TargetMode getDefaultTarget()
    {
        return TargetMode.SUBJECT;
    }

    @Override
    protected boolean evaluateBlock(DataContext context)
    {
        Entity entity = this.target.getEntity(context);

        if (!(entity instanceof ServerPlayerEntity player))
        {
            return false;
        }

        ServerCommandSource source = player.getCommandSource();
        int level = 0;

        for (int i = 4; i >= 0; i--)
        {
            if (source.hasPermissionLevel(i))
            {
                level = i;
                break;
            }
        }

        if (this.comparison.comparison.isString)
        {
            return this.compareString(String.valueOf(level));
        }

        return this.compare(level);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public String stringify()
    {
        return this.comparison.stringify(I18n.translate("mappet.gui.conditions.permission.check"));
    }
}
