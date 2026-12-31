package mchorse.mappet.api.scripts.code.player;

import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;
import mchorse.mappet.utils.MappetText;
import net.minecraft.advancement.Advancement;
import net.minecraft.network.packet.s2c.play.ClearTitleS2CPacket;
import net.minecraft.network.packet.s2c.play.OverlayMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListHeaderS2CPacket;
import net.minecraft.network.packet.s2c.play.ResourcePackSendS2CPacket;
import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.recipe.Recipe;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Collections;

/**
 * Static helpers for player-only extensions. These are intended to be called
 * from {@code ScriptPlayer} / {@code IScriptPlayer} hooks (see the agent
 * report for exact delegating methods).
 */
public final class PlayerExtras
{
    private PlayerExtras()
    {}

    private static ServerPlayerEntity player(IScriptPlayer player)
    {
        return player == null ? null : player.getMinecraftPlayer();
    }

    private static Text parseJson(String json, String fallback)
    {
        if (json == null || json.isEmpty())
        {
            return MappetText.literal(fallback);
        }

        try
        {
            Text parsed = Text.Serializer.fromJson(json);

            return parsed == null ? MappetText.literal(fallback) : parsed;
        }
        catch (RuntimeException e)
        {
            return MappetText.literal(fallback);
        }
    }

    /* Titles, action bar, tab list, resource packs */

    public static void sendTitle(IScriptPlayer player, String title, String subtitle, int fadeIn, int idle, int fadeOut)
    {
        ServerPlayerEntity p = player(player);

        if (p == null)
        {
            return;
        }

        p.networkHandler.sendPacket(new TitleFadeS2CPacket(Math.max(0, fadeIn), Math.max(0, idle), Math.max(0, fadeOut)));
        p.networkHandler.sendPacket(new TitleS2CPacket(MappetText.literal(title)));
        p.networkHandler.sendPacket(new SubtitleS2CPacket(MappetText.literal(subtitle)));
    }

    public static void sendTitleRaw(IScriptPlayer player, String titleJson, String subtitleJson, int fadeIn, int idle, int fadeOut)
    {
        ServerPlayerEntity p = player(player);

        if (p == null)
        {
            return;
        }

        p.networkHandler.sendPacket(new TitleFadeS2CPacket(Math.max(0, fadeIn), Math.max(0, idle), Math.max(0, fadeOut)));
        p.networkHandler.sendPacket(new TitleS2CPacket(parseJson(titleJson, "")));
        p.networkHandler.sendPacket(new SubtitleS2CPacket(parseJson(subtitleJson, "")));
    }

    public static void clearTitle(IScriptPlayer player, boolean reset)
    {
        ServerPlayerEntity p = player(player);

        if (p != null)
        {
            p.networkHandler.sendPacket(new ClearTitleS2CPacket(reset));
        }
    }

    public static void sendActionBarRaw(IScriptPlayer player, String json)
    {
        ServerPlayerEntity p = player(player);

        if (p != null)
        {
            p.networkHandler.sendPacket(new OverlayMessageS2CPacket(parseJson(json, "")));
        }
    }

    public static void sendTabHeader(IScriptPlayer player, String header, String footer)
    {
        ServerPlayerEntity p = player(player);

        if (p != null)
        {
            p.networkHandler.sendPacket(new PlayerListHeaderS2CPacket(MappetText.literal(header), MappetText.literal(footer)));
        }
    }

    public static void loadResourcePack(IScriptPlayer player, String url, String hash, boolean required, String prompt)
    {
        ServerPlayerEntity p = player(player);

        if (p != null)
        {
            p.networkHandler.sendPacket(new ResourcePackSendS2CPacket(url == null ? "" : url, hash == null ? "" : hash, required, MappetText.literal(prompt)));
        }
    }

    /* Player state */

    public static int getAir(IScriptPlayer player)
    {
        ServerPlayerEntity p = player(player);

        return p == null ? 0 : p.getAir();
    }

    public static void setAir(IScriptPlayer player, int ticks)
    {
        ServerPlayerEntity p = player(player);

        if (p != null)
        {
            p.setAir(ticks);
        }
    }

    public static int getMaxAir(IScriptPlayer player)
    {
        ServerPlayerEntity p = player(player);

        return p == null ? 0 : p.getMaxAir();
    }

    public static float getExhaustion(IScriptPlayer player)
    {
        ServerPlayerEntity p = player(player);

        return p == null ? 0 : p.getHungerManager().getExhaustion();
    }

    public static void setExhaustion(IScriptPlayer player, float value)
    {
        ServerPlayerEntity p = player(player);

        if (p != null)
        {
            p.getHungerManager().setExhaustion(value);
        }
    }

    public static void setFlying(IScriptPlayer player, boolean flying)
    {
        ServerPlayerEntity p = player(player);

        if (p != null)
        {
            p.getAbilities().flying = flying;
            p.sendAbilitiesUpdate();
        }
    }

    public static boolean isFlyingAllowed(IScriptPlayer player)
    {
        ServerPlayerEntity p = player(player);

        return p != null && p.getAbilities().allowFlying;
    }

    public static boolean isInvulnerable(IScriptPlayer player)
    {
        ServerPlayerEntity p = player(player);

        return p != null && p.isInvulnerable();
    }

    public static void setInvulnerable(IScriptPlayer player, boolean invulnerable)
    {
        ServerPlayerEntity p = player(player);

        if (p != null)
        {
            p.setInvulnerable(invulnerable);
        }
    }

    public static int getFireTicks(IScriptPlayer player)
    {
        ServerPlayerEntity p = player(player);

        return p == null ? 0 : p.getFireTicks();
    }

    public static void setFireTicks(IScriptPlayer player, int ticks)
    {
        ServerPlayerEntity p = player(player);

        if (p != null)
        {
            p.setFireTicks(ticks);
        }
    }

    public static String getSpawnPointDimension(IScriptPlayer player)
    {
        ServerPlayerEntity p = player(player);

        if (p == null)
        {
            return "";
        }

        RegistryKey<World> key = p.getSpawnPointDimension();

        return key == null ? "" : key.getValue().toString();
    }

    public static void setSpawnPoint(IScriptPlayer player, double x, double y, double z, float angle, String dimensionKey)
    {
        ServerPlayerEntity p = player(player);

        if (p == null)
        {
            return;
        }

        RegistryKey<World> key = p.getWorld().getRegistryKey();

        if (dimensionKey != null && !dimensionKey.isEmpty())
        {
            Identifier id = Identifier.tryParse(dimensionKey);

            if (id != null)
            {
                key = RegistryKey.of(RegistryKeys.WORLD, id);
            }
        }

        p.setSpawnPoint(key, BlockPos.ofFloored(x, y, z), angle, true, false);
    }

    /* Permissions */

    public static boolean isOp(IScriptPlayer player)
    {
        ServerPlayerEntity p = player(player);

        return p != null && p.hasPermissionLevel(4);
    }

    public static int getPermissionLevel(IScriptPlayer player)
    {
        ServerPlayerEntity p = player(player);

        if (p == null)
        {
            return 0;
        }

        for (int level = 4; level >= 0; level--)
        {
            if (p.hasPermissionLevel(level))
            {
                return level;
            }
        }

        return 0;
    }

    public static boolean hasPermissionLevel(IScriptPlayer player, int level)
    {
        ServerPlayerEntity p = player(player);

        return p != null && p.hasPermissionLevel(level);
    }

    /* Advancements and recipes */

    public static boolean grantAdvancement(IScriptPlayer player, String advancementId, String criterion)
    {
        ServerPlayerEntity p = player(player);
        Advancement advancement = getAdvancement(p, advancementId);

        if (p == null || advancement == null)
        {
            return false;
        }

        boolean changed = false;
        var tracker = p.getAdvancementTracker();

        if (criterion == null || criterion.isEmpty())
        {
            for (String key : advancement.getCriteria().keySet())
            {
                changed |= tracker.grantCriterion(advancement, key);
            }
        }
        else
        {
            changed = tracker.grantCriterion(advancement, criterion);
        }

        return changed;
    }

    public static boolean grantAdvancement(IScriptPlayer player, String advancementId)
    {
        return grantAdvancement(player, advancementId, null);
    }

    public static boolean revokeAdvancement(IScriptPlayer player, String advancementId, String criterion)
    {
        ServerPlayerEntity p = player(player);
        Advancement advancement = getAdvancement(p, advancementId);

        if (p == null || advancement == null)
        {
            return false;
        }

        boolean changed = false;
        var tracker = p.getAdvancementTracker();

        if (criterion == null || criterion.isEmpty())
        {
            for (String key : advancement.getCriteria().keySet())
            {
                changed |= tracker.revokeCriterion(advancement, key);
            }
        }
        else
        {
            changed = tracker.revokeCriterion(advancement, criterion);
        }

        return changed;
    }

    public static boolean revokeAdvancement(IScriptPlayer player, String advancementId)
    {
        return revokeAdvancement(player, advancementId, null);
    }

    private static Advancement getAdvancement(ServerPlayerEntity player, String id)
    {
        if (player == null || player.server == null || id == null)
        {
            return null;
        }

        Identifier identifier = Identifier.tryParse(id);

        return identifier == null ? null : player.server.getAdvancementLoader().get(identifier);
    }

    public static int unlockRecipe(IScriptPlayer player, String recipeId)
    {
        ServerPlayerEntity p = player(player);

        if (p == null || p.server == null || recipeId == null)
        {
            return 0;
        }

        Identifier id = Identifier.tryParse(recipeId);

        if (id == null)
        {
            return 0;
        }

        Recipe<?> recipe = p.server.getRecipeManager().get(id).orElse(null);

        if (recipe == null)
        {
            return 0;
        }

        return p.unlockRecipes(Collections.singletonList(recipe));
    }
}
