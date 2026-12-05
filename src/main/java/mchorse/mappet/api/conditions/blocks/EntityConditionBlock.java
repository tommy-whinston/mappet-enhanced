package mchorse.mappet.api.conditions.blocks;

import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.api.utils.TargetMode;
import mchorse.mappet.utils.EntityUtils;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.Entity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class EntityConditionBlock extends PropertyConditionBlock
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

        if (entity == null)
        {
            return false;
        }

        double value = EntityUtils.getProperty(entity, this.id);

        if (this.comparison.comparison.isString)
        {
            return this.compareString(String.valueOf(value));
        }

        return this.compare(value);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public String stringify()
    {
        String id = "";

        if (EntityUtils.ENTITY_PROPERTIES.contains(this.id))
        {
            id = I18n.translate("mappet.gui.entity_property." + this.id);
        }

        return this.comparison.stringify(id);
    }
}