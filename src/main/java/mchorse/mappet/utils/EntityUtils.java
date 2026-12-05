package mchorse.mappet.utils;

import com.google.common.collect.ImmutableSet;
import mchorse.mappet.api.states.States;
import mchorse.mappet.capabilities.character.Character;
import mchorse.mappet.capabilities.character.ICharacter;
import mchorse.mappet.entities.EntityNpc;
import mchorse.metamorph.api.models.IMorphProvider;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

import java.util.Set;

public class EntityUtils
{
    public static final Set<String> ENTITY_PROPERTIES = ImmutableSet.of("xp", "xp_level", "hp", "hunger", "armor", "ticks", "light", "light_sky", "sneaking", "sprinting", "on_ground", "yaw", "pitch");

    public static States getStates(Entity entity)
    {
        if (entity instanceof PlayerEntity)
        {
            ICharacter character = Character.get((PlayerEntity) entity);

            if (character != null)
            {
                return character.getStates();
            }
        }
        else if (entity instanceof EntityNpc)
        {
            return ((EntityNpc) entity).getStates();
        }

        return null;
    }

    public static double getProperty(Entity entity, String property)
    {
        PlayerEntity player = entity instanceof PlayerEntity ? (PlayerEntity) entity : null;
        LivingEntity living = entity instanceof LivingEntity ? (LivingEntity) entity : null;

        switch (property)
        {
            case "xp":
                return player == null ? 0 : player.totalExperience;

            case "xp_level":
                return player == null ? 0 : player.experienceLevel;

            case "hp":
                return living == null ? 0 : living.getHealth();

            case "hunger":
                return player == null ? 0 : player.getHungerManager().getFoodLevel();

            case "armor":
                return player == null ? 0 : player.getArmor();

            case "ticks":
                return entity.age;

            case "light":
                return getCombinedLight(entity) % 65536F / 15F;

            case "light_sky":
                return getCombinedLight(entity) / 65536F / 15F;

            case "sneaking":
                return entity.isSneaking() ? 1 : 0;

            case "sprinting":
                return entity.isSprinting() ? 1 : 0;

            case "on_ground":
                return entity.isOnGround() ? 1 : 0;

            case "yaw":
                return MathHelper.wrapDegrees(entity.getYaw());

            case "pitch":
                return entity.getPitch();
        }

        return 0;
    }

    public static int getCombinedLight(Entity entity)
    {
        BlockPos.Mutable pos = new BlockPos.Mutable(MathHelper.floor(entity.getX()), 0, MathHelper.floor(entity.getZ()));

        if (entity.getWorld().isChunkLoaded(pos))
        {
            pos.setY(MathHelper.floor(entity.getY() + entity.getStandingEyeHeight()));

            return (entity.getWorld().getLightLevel(net.minecraft.world.LightType.BLOCK, pos) << 4 | entity.getWorld().getLightLevel(net.minecraft.world.LightType.SKY, pos) << 20);
        }

        return 0;
    }

    public static float getHeight(Entity entity)
    {
        if (entity instanceof IMorphProvider)
        {
            AbstractMorph morphProvider = ((IMorphProvider) entity).getMorph();

            if (entity instanceof PlayerEntity)
            {
                return entity.isSneaking() ? morphProvider.hitbox.sneakingHeight : morphProvider.hitbox.height;
            }
        }

        return entity.getHeight();
    }

    public static float getEyeHeight(Entity entity)
    {
        if (entity instanceof IMorphProvider)
        {
            AbstractMorph morphProvider = ((IMorphProvider) entity).getMorph();

            if (entity instanceof PlayerEntity)
            {
                float height = getHeight(entity);
                float eyeHeight = height * morphProvider.hitbox.eye;
                float minEyeToHeadDifference = 0.1F;
                if (eyeHeight + minEyeToHeadDifference > height)
                {
                    eyeHeight = height - minEyeToHeadDifference;
                }

                return eyeHeight;
            }
        }

        return entity.getStandingEyeHeight();
    }
}