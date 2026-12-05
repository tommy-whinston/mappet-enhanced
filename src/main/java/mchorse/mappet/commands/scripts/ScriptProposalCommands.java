package mchorse.mappet.commands.scripts;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.scripts.PacketOpenScriptProposal;
import mchorse.mappet.utils.ScriptProposalManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public final class ScriptProposalCommands
{
    private ScriptProposalCommands() {}

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher)
    {
        dispatcher.register(literal("mpscript")
            .then(literal("submit").executes(context -> {
                Dispatcher.sendTo(new PacketOpenScriptProposal(), context.getSource().getPlayerOrThrow());
                return 1;
            }))
            .then(literal("requests").requires(source -> source.hasPermissionLevel(2)).executes(context -> {
                var pending = ScriptProposalManager.list();
                if (pending.isEmpty()) context.getSource().sendFeedback(() -> Text.literal("[Mappet] No pending script requests."), false);
                else pending.values().forEach(p -> context.getSource().sendFeedback(() -> Text.literal("#" + p.id() + " " + p.author() + " -> " + p.name()), false));
                return pending.size();
            }))
            .then(literal("accept").requires(source -> source.hasPermissionLevel(2))
                .then(argument("id", IntegerArgumentType.integer(1)).executes(context -> {
                    String result = ScriptProposalManager.accept(IntegerArgumentType.getInteger(context, "id"));
                    context.getSource().sendFeedback(() -> Text.literal("[Mappet] " + result), true);
                    return 1;
                })))
            .then(literal("reject").requires(source -> source.hasPermissionLevel(2))
                .then(argument("id", IntegerArgumentType.integer(1)).executes(context -> {
                    String result = ScriptProposalManager.reject(IntegerArgumentType.getInteger(context, "id"));
                    context.getSource().sendFeedback(() -> Text.literal("[Mappet] " + result), true);
                    return 1;
                }))));
    }
}
