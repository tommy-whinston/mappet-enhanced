package mchorse.mappet.network.client.scripts;

import mchorse.chameleon.animation.ActionConfig;
import mchorse.chameleon.animation.Animator;
import mchorse.chameleon.metamorph.ChameleonMorph;
import mchorse.mappet.network.common.scripts.PacketPlayAnimation;
import mchorse.mclib.network.ClientMessageHandler;
import mchorse.metamorph.api.models.IMorphProvider;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;

import java.util.UUID;

@Environment(EnvType.CLIENT)
public class ClientHandlerPlayAnimation extends ClientMessageHandler<PacketPlayAnimation>
{
    @Override
    public void run(ClientPlayerEntity player, PacketPlayAnimation message)
    {
        UUID uuid;

        try
        {
            uuid = UUID.fromString(message.uuid);
        }
        catch (IllegalArgumentException e)
        {
            return;
        }

        for (Entity entity : player.getWorld().getEntitiesByClass(Entity.class, new net.minecraft.util.math.Box(-3.0E7, -3.0E7, -3.0E7, 3.0E7, 3.0E7, 3.0E7), (e) -> true))
        {
            if (!entity.getUuid().equals(uuid) || !(entity instanceof IMorphProvider provider))
            {
                continue;
            }

            AbstractMorph morph = provider.getMorph();

            if (!(morph instanceof ChameleonMorph chameleon))
            {
                continue;
            }

            ActionConfig config = chameleon.actions == null ? null : chameleon.actions.getConfig(message.animation);
            Animator animator = chameleon.getAnimator();

            if (config != null && animator != null)
            {
                animator.addAction(animator.createAction(animator.animation, config, false));
            }
        }
    }
}
