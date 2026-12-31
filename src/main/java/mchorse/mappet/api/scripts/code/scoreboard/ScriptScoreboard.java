package mchorse.mappet.api.scripts.code.scoreboard;

import mchorse.mappet.api.scripts.user.scoreboard.IScriptScoreboard;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardCriterion;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardPlayerScore;
import net.minecraft.scoreboard.ServerScoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Locale;

public class ScriptScoreboard implements IScriptScoreboard
{
    private final Scoreboard scoreboard;

    public ScriptScoreboard(MinecraftServer server)
    {
        this.scoreboard = server == null ? null : server.getScoreboard();
    }

    public ScriptScoreboard(Scoreboard scoreboard)
    {
        this.scoreboard = scoreboard;
    }

    private ScoreboardObjective objective(String name)
    {
        return this.scoreboard == null || name == null ? null : this.scoreboard.getNullableObjective(name);
    }

    private Team team(String name)
    {
        return this.scoreboard == null || name == null ? null : this.scoreboard.getTeam(name);
    }

    private static ScoreboardCriterion criterion(String criterion)
    {
        if (criterion == null)
        {
            return ScoreboardCriterion.DUMMY;
        }

        String key = criterion.trim().toLowerCase(Locale.ROOT).replace("_", "");

        return switch (key)
        {
            case "dummy" -> ScoreboardCriterion.DUMMY;
            case "trigger" -> ScoreboardCriterion.TRIGGER;
            case "deathcount" -> ScoreboardCriterion.DEATH_COUNT;
            case "playerkillcount" -> ScoreboardCriterion.PLAYER_KILL_COUNT;
            case "totalkillcount" -> ScoreboardCriterion.TOTAL_KILL_COUNT;
            case "health" -> ScoreboardCriterion.HEALTH;
            case "food" -> ScoreboardCriterion.FOOD;
            case "air" -> ScoreboardCriterion.AIR;
            case "armor" -> ScoreboardCriterion.ARMOR;
            case "xp" -> ScoreboardCriterion.XP;
            case "level" -> ScoreboardCriterion.LEVEL;
            default -> ScoreboardCriterion.getOrCreateStatCriterion(criterion).orElse(ScoreboardCriterion.DUMMY);
        };
    }

    @Override
    public boolean createObjective(String name, String criterion, String displayName)
    {
        if (this.scoreboard == null || name == null || name.isEmpty() || this.scoreboard.containsObjective(name))
        {
            return false;
        }

        ScoreboardCriterion scoreboardCriterion = criterion(criterion);
        ScoreboardObjective objective = this.scoreboard.addObjective(name, scoreboardCriterion,
            Text.literal(displayName == null ? name : displayName), scoreboardCriterion.getDefaultRenderType());

        if (objective != null)
        {
            this.scoreboard.updateObjective(objective);
            return true;
        }

        return false;
    }

    @Override
    public boolean removeObjective(String name)
    {
        ScoreboardObjective objective = this.objective(name);

        if (objective == null)
        {
            return false;
        }

        this.scoreboard.removeObjective(objective);

        return true;
    }

    @Override
    public boolean hasObjective(String name)
    {
        return this.scoreboard != null && name != null && this.scoreboard.containsObjective(name);
    }

    @Override
    public void setObjectiveDisplayName(String objective, String displayName)
    {
        ScoreboardObjective target = this.objective(objective);

        if (target == null)
        {
            return;
        }

        target.setDisplayName(Text.literal(displayName == null ? objective : displayName));
        this.scoreboard.updateObjective(target);
    }

    @Override
    public void displaySidebar(String objective)
    {
        if (this.scoreboard == null)
        {
            return;
        }

        if (objective == null || objective.isEmpty())
        {
            this.scoreboard.setObjectiveSlot(Scoreboard.SIDEBAR_DISPLAY_SLOT_ID, null);
            return;
        }

        ScoreboardObjective target = this.objective(objective);

        if (target != null)
        {
            this.scoreboard.setObjectiveSlot(Scoreboard.SIDEBAR_DISPLAY_SLOT_ID, target);
        }
    }

    @Override
    public void displayList(String objective)
    {
        if (this.scoreboard == null)
        {
            return;
        }

        if (objective == null || objective.isEmpty())
        {
            this.scoreboard.setObjectiveSlot(Scoreboard.LIST_DISPLAY_SLOT_ID, null);
            return;
        }

        ScoreboardObjective target = this.objective(objective);

        if (target != null)
        {
            this.scoreboard.setObjectiveSlot(Scoreboard.LIST_DISPLAY_SLOT_ID, target);
        }
    }

    @Override
    public int getScore(String objective, String holder)
    {
        ScoreboardObjective target = this.objective(objective);

        if (target == null || holder == null || !this.scoreboard.playerHasObjective(holder, target))
        {
            return 0;
        }

        return this.scoreboard.getPlayerScore(holder, target).getScore();
    }

    @Override
    public void setScore(String objective, String holder, int score)
    {
        ScoreboardObjective target = this.objective(objective);

        if (target == null || holder == null)
        {
            return;
        }

        ScoreboardPlayerScore entry = this.scoreboard.getPlayerScore(holder, target);

        entry.setScore(score);
        this.scoreboard.updateScore(entry);
    }

    @Override
    public void addScore(String objective, String holder, int delta)
    {
        ScoreboardObjective target = this.objective(objective);

        if (target == null || holder == null)
        {
            return;
        }

        ScoreboardPlayerScore entry = this.scoreboard.getPlayerScore(holder, target);

        entry.incrementScore(delta);
        this.scoreboard.updateScore(entry);
    }

    @Override
    public void resetScore(String objective, String holder)
    {
        ScoreboardObjective target = this.objective(objective);

        if (target == null || holder == null)
        {
            return;
        }

        if (this.scoreboard.playerHasObjective(holder, target))
        {
            this.scoreboard.resetPlayerScore(holder, target);
        }
    }

    @Override
    public boolean createTeam(String name)
    {
        if (this.scoreboard == null || name == null || name.isEmpty() || this.scoreboard.getTeam(name) != null)
        {
            return false;
        }

        return this.scoreboard.addTeam(name) != null;
    }

    @Override
    public boolean removeTeam(String name)
    {
        Team target = this.team(name);

        if (target == null)
        {
            return false;
        }

        this.scoreboard.removeTeam(target);

        return true;
    }

    @Override
    public boolean addToTeam(String team, String holder)
    {
        Team target = this.team(team);

        if (target == null || holder == null)
        {
            return false;
        }

        Team current = this.scoreboard.getPlayerTeam(holder);

        if (current == target)
        {
            return false;
        }

        if (current != null)
        {
            this.scoreboard.clearPlayerTeam(holder);
        }

        return this.scoreboard.addPlayerToTeam(holder, target);
    }

    @Override
    public boolean removeFromTeam(String team, String holder)
    {
        Team target = this.team(team);

        if (target == null || holder == null || this.scoreboard.getPlayerTeam(holder) != target)
        {
            return false;
        }

        this.scoreboard.removePlayerFromTeam(holder, target);

        return true;
    }

    @Override
    public void setTeamPrefix(String team, String prefix)
    {
        Team target = this.team(team);

        if (target == null)
        {
            return;
        }

        target.setPrefix(Text.literal(prefix == null ? "" : prefix));
        this.scoreboard.updateScoreboardTeamAndPlayers(target);
    }

    @Override
    public void setTeamSuffix(String team, String suffix)
    {
        Team target = this.team(team);

        if (target == null)
        {
            return;
        }

        target.setSuffix(Text.literal(suffix == null ? "" : suffix));
        this.scoreboard.updateScoreboardTeamAndPlayers(target);
    }

    @Override
    public void setTeamColor(String team, String color)
    {
        Team target = this.team(team);

        if (target == null || color == null)
        {
            return;
        }

        Formatting formatting = Formatting.byName(color.trim().toLowerCase(Locale.ROOT).replace(' ', '_'));

        if (formatting == null || !formatting.isColor())
        {
            return;
        }

        target.setColor(formatting);
        this.scoreboard.updateScoreboardTeamAndPlayers(target);
    }

    @Override
    public void setTeamFriendlyFire(String team, boolean enabled)
    {
        Team target = this.team(team);

        if (target == null)
        {
            return;
        }

        target.setFriendlyFireAllowed(enabled);
        this.scoreboard.updateScoreboardTeamAndPlayers(target);
    }
}
