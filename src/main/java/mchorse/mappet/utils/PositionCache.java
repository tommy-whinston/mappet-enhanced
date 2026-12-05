package mchorse.mappet.utils;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public class PositionCache
{
    public Vec3d lastPosition;
    public Vec3d lastLastPosition;
    private int timer;

    public void setLastPosition(PlayerEntity player)
    {
        this.lastLastPosition = this.lastPosition;
        this.lastPosition = new Vec3d(player.getX(), player.getY(), player.getZ());
    }

    public void resetLastPositionTimer()
    {
        this.timer = 0;
    }

    public boolean updatePlayer(PlayerEntity player)
    {
        this.timer += 1;

        if (this.timer >= 10)
        {
            this.setLastPosition(player);
            this.timer = 0;

            return true;
        }

        return false;
    }
}