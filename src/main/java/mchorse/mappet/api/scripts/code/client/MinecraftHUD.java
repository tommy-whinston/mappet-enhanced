package mchorse.mappet.api.scripts.code.client;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.api.scripts.user.client.IMinecraftHUD;
import mchorse.mappet.utils.InterpolationUtils;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.data.ScriptVectorAngle;
import mchorse.mappet.utils.RunnableExecutionFork;
import mchorse.mclib.utils.Interpolation;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;

public class MinecraftHUD implements IMinecraftHUD
{
    private final ServerPlayerEntity player;
    private final String name;

    public MinecraftHUD(ServerPlayerEntity player, String name)
    {
        this.player = player;
        this.name = name == null ? "ALL" : name.toUpperCase();
    }

    private NbtCompound state()
    {
        return ClientRenderStates.hud(this.player.getUuid(), this.name);
    }

    private void send()
    {
        ClientRenderStates.send(this.player, "hud", this.state());
    }

    @Override
    public void setPosition(double x, double y)
    {
        NbtCompound state = this.state();
        state.putDouble("positionX", x);
        state.putDouble("positionY", y);
        this.send();
    }

    @Override
    public void setScale(double x, double y)
    {
        NbtCompound state = this.state();
        state.putDouble("scaleX", x);
        state.putDouble("scaleY", y);
        this.send();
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
    public ScriptVector getPosition()
    {
        NbtCompound state = this.state();

        return new ScriptVector(state.getDouble("positionX"), state.getDouble("positionY"), 0);
    }

    @Override
    public ScriptVector getScale()
    {
        NbtCompound state = this.state();

        return new ScriptVector(state.getDouble("scaleX"), state.getDouble("scaleY"), 0);
    }

    @Override
    public ScriptVectorAngle getRotate()
    {
        NbtCompound state = this.state();

        return new ScriptVectorAngle(state.getDouble("angle"), state.getDouble("rotateX"), state.getDouble("rotateY"), state.getDouble("rotateZ"));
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
    public void moveTo(String interpolation, int durationTicks, double x, double y)
    {
        Interpolation interp = InterpolationUtils.parse(interpolation);
        ScriptVector start = this.getPosition();

        if (durationTicks <= 0)
        {
            this.setPosition(x, y);

            return;
        }

        for (int i = 0; i <= durationTicks; i++)
        {
            float progress = (float) i / (float) durationTicks;
            double nextX = interp.interpolate(start.x, x, progress);
            double nextY = interp.interpolate(start.y, y, progress);

            CommonProxy.eventHandler.addExecutable(new RunnableExecutionFork(i, () -> this.setPosition(nextX, nextY)));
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
        this.setPosition(0, 0);
        this.setScale(1, 1);
        this.setRotate(0, 0, 0, 0);
        this.setRender(true);
    }
}
