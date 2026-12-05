package mchorse.mappet.entities;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;

public class CommandNpc
{
    public String command = "";

    public CommandNpc() {}
    public CommandNpc(String command) { this.command = command; }

    public void apply(EntityNpc npc)
    {
        MinecraftServer server = npc.getServer();

        if (server != null && !this.command.isEmpty())
        {
            server.getCommandManager().executeWithPrefix(getCommandSender(npc), this.command);
        }
    }

    public static ServerCommandSource getCommandSender(EntityNpc npc)
    {
        return npc.getCommandSource().withLevel(4);
    }
}
