package mchorse.mappet.commands.morphs;

import joptsimple.internal.Strings;
import mchorse.mappet.client.morphs.WorldMorph;
import mchorse.mappet.commands.MappetCommandBase;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.scripts.PacketWorldMorph;
import mchorse.mclib.commands.SubCommandBase;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.mappet.compat.CommandBase;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.Vec3d;

public class CommandMorphAddWorld extends MappetCommandBase
{
    @Override
    public String getName()
    {
        return "world";
    }

    @Override
    public String getUsage(ServerCommandSource sender)
    {
        return "mappet.commands.mp.morph.add.world";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}mp {8}morph add world{r} {7}<expiration> <x> <y> <z> <yaw> <pitch> <morph>{r}";
    }

    @Override
    public int getRequiredArgs()
    {
        return 7;
    }

    public boolean isUsernameIndex(String[] args, int index)
    {
        return index == 0;
    }

    @Override
    public void executeCommand(MinecraftServer server, ServerCommandSource sender, String[] args) throws CommandException
    {
        Vec3d pos = sender.getPosition();
        double baseYaw = 0;
        double basePitch = 0;

        if (sender.getEntity() instanceof LivingEntity)
        {
            LivingEntity entity = (LivingEntity) sender.getEntity();

            baseYaw = entity.getYaw();
            basePitch = entity.getPitch();
        }

        int expiration = CommandBase.parseInt(args[0]);
        double x = CommandBase.parseDouble(pos.x, args[1], false);
        double y = CommandBase.parseDouble(pos.y, args[2], false);
        double z = CommandBase.parseDouble(pos.z, args[3], false);
        float yaw = (float) CommandBase.parseDouble(baseYaw, args[4], false);
        float pitch = (float) CommandBase.parseDouble(basePitch, args[5], false);
        String nbt = Strings.join(SubCommandBase.dropFirstArguments(args, 6), " ");
        AbstractMorph morph;

        try
        {
            morph = MorphManager.INSTANCE.morphFromNBT(StringNbtReader.parse(nbt));
        }
        catch (Exception e)
        {
            throw new CommandException("morph.nbt");
        }

        if (morph == null)
        {
            throw new CommandException("morph.unrecognized", nbt);
        }

        WorldMorph worldMorph = new WorldMorph();

        worldMorph.expiration = expiration;
        worldMorph.x = x;
        worldMorph.y = y;
        worldMorph.z = z;
        worldMorph.yaw = yaw;
        worldMorph.pitch = pitch;
        worldMorph.morph = morph;

        PacketWorldMorph message = new PacketWorldMorph(worldMorph);

        for (net.minecraft.server.network.ServerPlayerEntity player : server.getPlayerManager().getPlayerList())
        {
            if (player.getWorld() == sender.getWorld() && player.squaredDistanceTo(x, y, z) <= 4096D)
                Dispatcher.sendTo(message, player);
        }
    }
}
