package mchorse.mappet.blocks;

import mchorse.mappet.api.blocks.CustomBlockData;
import net.minecraft.block.SuspiciousStewIngredient;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;

/** Custom plant form block; also acts as a suspicious stew ingredient. */
public class BlockCustomPlant extends BlockCustom implements SuspiciousStewIngredient
{
    public BlockCustomPlant(String registryId, Settings settings)
    {
        super(registryId, settings);
    }

    @Override
    public StatusEffect getEffectInStew()
    {
        CustomBlockData data = this.getDefinition();

        if (data != null && data.plantSoupEffect != null && !data.plantSoupEffect.isEmpty())
        {
            Identifier id = Identifier.tryParse(data.plantSoupEffect);

            if (id != null)
            {
                StatusEffect effect = Registries.STATUS_EFFECT.get(id);

                if (effect != null)
                {
                    return effect;
                }
            }
        }

        return StatusEffects.SATURATION;
    }

    @Override
    public int getEffectInStewDuration()
    {
        CustomBlockData data = this.getDefinition();

        return data == null ? 100 : Math.max(1, Math.min(100000, data.plantSoupDuration));
    }
}
