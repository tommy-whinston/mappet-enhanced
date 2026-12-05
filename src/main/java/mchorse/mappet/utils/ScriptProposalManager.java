package mchorse.mappet.utils;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.Script;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public final class ScriptProposalManager
{
    public record Proposal(int id, java.util.UUID authorId, String author, String name, String code) {}
    private static final AtomicInteger NEXT_ID = new AtomicInteger(1);
    private static final Map<Integer, Proposal> PENDING = new LinkedHashMap<>();
    private ScriptProposalManager() {}

    public static synchronized Proposal submit(ServerPlayerEntity player, String rawName, String code)
    {
        String name = rawName == null ? "" : rawName.trim().replace('\\', '/');
        if (!name.endsWith(".js")) name += ".js";
        if (name.length() > 160 || name.startsWith("/") || name.contains("..") || !name.matches("[A-Za-z0-9_./-]+")) return null;
        if (code == null || code.isBlank() || code.length() > 1_000_000) return null;
        if (PENDING.size() >= 100 || PENDING.values().stream().filter(p -> p.authorId().equals(player.getUuid())).count() >= 5) return null;

        Proposal proposal = new Proposal(NEXT_ID.getAndIncrement(), player.getUuid(), player.getName().getString(), name, code);
        PENDING.put(proposal.id(), proposal);
        return proposal;
    }

    public static synchronized Map<Integer, Proposal> list() { return new LinkedHashMap<>(PENDING); }

    public static synchronized String accept(int id)
    {
        Proposal proposal = PENDING.get(id);
        if (proposal == null) return "Request not found: " + id;
        if (Mappet.server == null || Mappet.scripts == null) return "No active server world.";

        boolean updating = Mappet.scripts.exists(proposal.name());

        Script script = new Script();
        script.setId(proposal.name());
        script.code = proposal.code();
        if (!Mappet.scripts.save(proposal.name(), script.serializeNBT()))
        {
            return "Could not save script: " + proposal.name();
        }

        PENDING.remove(id);
        notifyAuthor(proposal, "Your script request #" + id + " was accepted and " +
            (updating ? "updated" : "added") + " on the " + storageTarget() + ": " + proposal.name());

        return "Accepted #" + id + " and " + (updating ? "updated " : "added ") +
            proposal.name() + " on the " + storageTarget() + ".";
    }

    public static synchronized String reject(int id)
    {
        Proposal proposal = PENDING.remove(id);
        if (proposal == null) return "Request not found: " + id;

        notifyAuthor(proposal, "Your script request #" + id + " was rejected: " + proposal.name());

        return "Rejected #" + id;
    }

    public static void notifyOperators(Proposal proposal)
    {
        for (ServerPlayerEntity player : Mappet.server.getPlayerManager().getPlayerList())
        {
            if (Mappet.server.getPlayerManager().isOperator(player.getGameProfile()))
                player.sendMessage(Text.literal("[Mappet] Script request #" + proposal.id() + " from " + proposal.author() + ": " + proposal.name()));
        }
    }

    private static void notifyAuthor(Proposal proposal, String message)
    {
        if (Mappet.server == null) return;

        ServerPlayerEntity player = Mappet.server.getPlayerManager().getPlayer(proposal.authorId());
        if (player != null) player.sendMessage(Text.literal("[Mappet] " + message));
    }

    private static String storageTarget()
    {
        return Mappet.server != null && Mappet.server.isDedicated() ? "dedicated server" : "LAN host world";
    }

    public static synchronized void clear() { PENDING.clear(); }
}
