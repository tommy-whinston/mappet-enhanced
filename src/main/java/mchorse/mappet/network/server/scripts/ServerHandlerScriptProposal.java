package mchorse.mappet.network.server.scripts;

import mchorse.mappet.network.common.scripts.PacketScriptProposal;
import mchorse.mappet.utils.ScriptProposalManager;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class ServerHandlerScriptProposal extends ServerMessageHandler<PacketScriptProposal>
{
    @Override
    public void run(ServerPlayerEntity player, PacketScriptProposal message)
    {
        ScriptProposalManager.Proposal proposal = ScriptProposalManager.submit(player, message.name, message.code);
        if (proposal == null) player.sendMessage(Text.literal("[Mappet] Invalid script name or content."));
        else
        {
            player.sendMessage(Text.literal("[Mappet] Script request #" + proposal.id() + " sent to operators."));
            ScriptProposalManager.notifyOperators(proposal);
        }
    }
}
