package mchorse.mappet.api.utils;

import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandOutput;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Builds the all-permissions command context used by Mappet triggers. */
public class TriggerSender
{
    private MinecraftServer server;
    private World world;
    private BlockPos pos;
    private Entity entity;

    public TriggerSender set(MinecraftServer server, World world, BlockPos pos)
    {
        this.server = server;
        this.world = world;
        this.pos = pos;
        this.entity = null;

        return this;
    }

    public TriggerSender set(Entity entity)
    {
        this.entity = entity;
        this.server = entity.getServer();
        this.world = entity.getWorld();
        this.pos = entity.getBlockPos();

        return this;
    }

    public ServerCommandSource getSource()
    {
        ServerWorld commandWorld = this.world instanceof ServerWorld
            ? (ServerWorld) this.world
            : this.server.getOverworld();
        Vec3d position = this.entity == null
            ? Vec3d.ofBottomCenter(this.pos == null ? BlockPos.ORIGIN : this.pos)
            : this.entity.getPos();

        return new ServerCommandSource(
            CommandOutput.DUMMY,
            position,
            Vec2f.ZERO,
            commandWorld,
            4,
            "Mappet",
            Text.literal("Mappet"),
            this.server,
            this.entity
        );
    }
}
