package mchorse.mappet.api.scripts.code.entities;

import mchorse.mappet.api.scripts.user.entities.IScriptPotionEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

public class ScriptPotionEffect implements IScriptPotionEffect
{
    private final StatusEffectInstance effect;

    public ScriptPotionEffect(StatusEffectInstance effect)
    {
        this.effect = effect;
    }

    @Override
    public String getId()
    {
        Identifier id = Registries.STATUS_EFFECT.getId(this.effect.getEffectType());

        return id == null ? "" : id.toString();
    }

    @Override
    public int getDuration()
    {
        return this.effect.getDuration();
    }

    @Override
    public int getAmplifier()
    {
        return this.effect.getAmplifier();
    }

    @Override
    public boolean isAmbient()
    {
        return this.effect.isAmbient();
    }

    @Override
    public boolean isShowParticles()
    {
        return this.effect.shouldShowParticles();
    }

    @Override
    public boolean isShowIcon()
    {
        return this.effect.shouldShowIcon();
    }
}
