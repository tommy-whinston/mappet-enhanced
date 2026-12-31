package mchorse.mappet.api.scripts.code.bossbar;

import mchorse.mappet.api.scripts.user.bossbar.IScriptBossBar;
import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.Locale;

public class ScriptBossBar implements IScriptBossBar
{
    private final MinecraftServer server;
    private final String id;
    private final ServerBossBar bar;
    private boolean allPlayers;

    public ScriptBossBar(MinecraftServer server, String id)
    {
        this.server = server;
        this.id = id;
        this.bar = new ServerBossBar(Text.literal(id), BossBar.Color.WHITE, BossBar.Style.PROGRESS);
        this.bar.setVisible(true);
    }

    @Override
    public String getId()
    {
        return this.id;
    }

    @Override
    public void setTitle(String title)
    {
        this.bar.setName(Text.literal(title == null ? "" : title));
    }

    @Override
    public void setProgress(float progress)
    {
        this.bar.setPercent(Math.max(0F, Math.min(1F, progress)));
    }

    @Override
    public float getProgress()
    {
        return this.bar.getPercent();
    }

    @Override
    public void setColor(String color)
    {
        if (color == null)
        {
            return;
        }

        try
        {
            this.bar.setColor(BossBar.Color.valueOf(color.trim().toUpperCase(Locale.ROOT)));
        }
        catch (IllegalArgumentException ignored)
        {}
    }

    @Override
    public void setStyle(String style)
    {
        if (style == null)
        {
            return;
        }

        String value = style.trim().toLowerCase(Locale.ROOT);

        switch (value)
        {
            case "progress" -> this.bar.setStyle(BossBar.Style.PROGRESS);
            case "notched_6" -> this.bar.setStyle(BossBar.Style.NOTCHED_6);
            case "notched_10" -> this.bar.setStyle(BossBar.Style.NOTCHED_10);
            case "notched_12" -> this.bar.setStyle(BossBar.Style.NOTCHED_12);
            case "notched_20" -> this.bar.setStyle(BossBar.Style.NOTCHED_20);
            default -> {}
        }
    }

    @Override
    public void setDarkenSky(boolean darkenSky)
    {
        this.bar.setDarkenSky(darkenSky);
    }

    @Override
    public void setDragonMusic(boolean dragonMusic)
    {
        this.bar.setDragonMusic(dragonMusic);
    }

    @Override
    public void setThickenFog(boolean thickenFog)
    {
        this.bar.setThickenFog(thickenFog);
    }

    @Override
    public boolean isVisible()
    {
        return this.bar.isVisible();
    }

    @Override
    public void setVisible(boolean visible)
    {
        this.bar.setVisible(visible);
    }

    @Override
    public void addPlayer(IScriptPlayer player)
    {
        if (player != null && player.getMinecraftPlayer() != null)
        {
            this.bar.addPlayer(player.getMinecraftPlayer());
        }
    }

    @Override
    public void removePlayer(IScriptPlayer player)
    {
        if (player != null && player.getMinecraftPlayer() != null)
        {
            this.bar.removePlayer(player.getMinecraftPlayer());
        }
    }

    @Override
    public void addAllPlayers()
    {
        this.allPlayers = true;

        if (this.server == null)
        {
            return;
        }

        for (ServerPlayerEntity player : this.server.getPlayerManager().getPlayerList())
        {
            this.bar.addPlayer(player);
        }
    }

    @Override
    public void clearPlayers()
    {
        this.allPlayers = false;
        this.bar.clearPlayers();
    }

    @Override
    public void remove()
    {
        this.allPlayers = false;
        this.bar.clearPlayers();
        this.bar.setVisible(false);
        BossBarManager.remove(this.server, this.id);
    }

    /** Called when a player joins the server to reconnect them to all-player bars. */
    public void onPlayerJoin(ServerPlayerEntity player)
    {
        if (this.allPlayers && player != null)
        {
            this.bar.addPlayer(player);
        }
    }
}
