package mchorse.mappet.api.scripts.code.client;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.api.scripts.user.client.IMinecraftArmRender;
import mchorse.mappet.utils.InterpolationUtils;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.data.ScriptVectorAngle;
import mchorse.mappet.utils.RunnableExecutionFork;
import mchorse.mclib.utils.Interpolation;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;

public class MinecraftArmRender implements IMinecraftArmRender
{
    private final ServerPlayerEntity player;
    private final int hand;

    public MinecraftArmRender(ServerPlayerEntity player, int hand)
    {
        this.player = player;
        this.hand = hand == 1 ? 1 : 0;
    }

    private NbtCompound state()
    {
        return ClientRenderStates.arm(this.player.getUuid(), this.hand);
    }

    private void send()
    {
        ClientRenderStates.send(this.player, "arm", this.state());
    }

    @Override
    public void setRotate(double angle, double x, double y, double z)
    {
        NbtCompound state = this.state();
        state.putDouble("angle", angle);
        state.putDouble("rotateX", x);
        state.putDouble("rotateY", y);
        state.putDouble("rotateZ", z);
        this.send();
    }

    @Override
    public void setRotations(float pitch, float yaw, float yawHead)
    {
        double p = Math.toRadians(pitch);
        double y = Math.toRadians(yaw);

        this.setRotate(yawHead, Math.cos(y) * Math.cos(p), Math.sin(p), Math.sin(y) * Math.cos(p));
    }

    @Override
    public ScriptVector getRotations()
    {
        ScriptVectorAngle rotate = this.getRotate();

        double y = Math.max(-1, Math.min(1, rotate.y));

        return new ScriptVector(
            Math.toDegrees(Math.asin(y)),
            Math.toDegrees(Math.atan2(rotate.z, rotate.x)),
            rotate.angle
        );
    }

    @Override
    public ScriptVectorAngle getRotate()
    {
        NbtCompound state = this.state();

        return new ScriptVectorAngle(state.getDouble("angle"), state.getDouble("rotateX"), state.getDouble("rotateY"), state.getDouble("rotateZ"));
    }

    @Override
    public void setPosition(double x, double y, double z)
    {
        NbtCompound state = this.state();
        state.putDouble("positionX", x);
        state.putDouble("positionY", y);
        state.putDouble("positionZ", z);
        this.send();
    }

    @Override
    public void setPosition(ScriptVector pos)
    {
        this.setPosition(pos.x, pos.y, pos.z);
    }

    @Override
    public ScriptVector getPosition()
    {
        NbtCompound state = this.state();

        return new ScriptVector(state.getDouble("positionX"), state.getDouble("positionY"), state.getDouble("positionZ"));
    }

    @Override
    public boolean isRender()
    {
        return this.state().getBoolean("render");
    }

    @Override
    public void setRender(boolean render)
    {
        this.state().putBoolean("render", render);
        this.send();
    }

    @Override
    public void moveTo(String interpolation, int durationTicks, double x, double y, double z)
    {
        Interpolation interp = InterpolationUtils.parse(interpolation);
        ScriptVector start = this.getPosition();

        if (durationTicks <= 0)
        {
            this.setPosition(x, y, z);

            return;
        }

        for (int i = 0; i <= durationTicks; i++)
        {
            float progress = (float) i / (float) durationTicks;
            double nextX = interp.interpolate(start.x, x, progress);
            double nextY = interp.interpolate(start.y, y, progress);
            double nextZ = interp.interpolate(start.z, z, progress);

            CommonProxy.eventHandler.addExecutable(new RunnableExecutionFork(i, () -> this.setPosition(nextX, nextY, nextZ)));
        }
    }

    @Override
    public void rotateTo(String interpolation, int durationTicks, double angle, double x, double y, double z)
    {
        Interpolation interp = InterpolationUtils.parse(interpolation);
        ScriptVectorAngle start = this.getRotate();

        if (durationTicks <= 0)
        {
            this.setRotate(angle, x, y, z);

            return;
        }

        for (int i = 0; i <= durationTicks; i++)
        {
            float progress = (float) i / (float) durationTicks;
            double nextAngle = interp.interpolate(start.angle, angle, progress);
            double nextX = interp.interpolate(start.x, x, progress);
            double nextY = interp.interpolate(start.y, y, progress);
            double nextZ = interp.interpolate(start.z, z, progress);

            CommonProxy.eventHandler.addExecutable(new RunnableExecutionFork(i, () -> this.setRotate(nextAngle, nextX, nextY, nextZ)));
        }
    }

    @Override
    public void reset()
    {
        this.setPosition(0, 0, 0);
        this.setRotate(0, 0, 0, 0);
        this.setRender(true);
    }
}
