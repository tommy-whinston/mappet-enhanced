package mchorse.mappet.entities.utils;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;

/** Mob damage that keeps its raw amount on peaceful difficulty, matching 1.12 Mappet. */
public class NpcDamageSource extends DamageSource
{
    public NpcDamageSource(LivingEntity source)
    {
        super(source.getDamageSources().mobAttack(source).getTypeRegistryEntry(), source);
    }

    @Override
    public boolean isScaledWithDifficulty()
    {
        return false;
    }
}
