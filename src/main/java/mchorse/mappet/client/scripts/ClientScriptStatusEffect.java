package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.client.user.IScriptStatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

/**
 * Client-side wrapper around a status effect instance.
 */
public class ClientScriptStatusEffect implements IScriptStatusEffect
{
    private final StatusEffectInstance effect;

    public ClientScriptStatusEffect(StatusEffectInstance effect)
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
    public int getAmplifier()
    {
        return this.effect.getAmplifier();
    }

    @Override
    public int getDuration()
    {
        return this.effect.isInfinite() ? -1 : this.effect.getDuration();
    }

    @Override
    public boolean isAmbient()
    {
        return this.effect.isAmbient();
    }

    @Override
    public boolean showParticles()
    {
        return this.effect.shouldShowParticles();
    }

    @Override
    public boolean showIcon()
    {
        return this.effect.shouldShowIcon();
    }
}
