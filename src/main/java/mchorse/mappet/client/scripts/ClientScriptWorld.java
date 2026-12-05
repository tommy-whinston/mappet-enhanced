package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.client.user.IScriptWorld;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ClientScriptWorld implements IScriptWorld
{
    private final ClientWorld world;

    public ClientScriptWorld(ClientWorld world)
    {
        this.world = world;
    }

    @Override
    public int getDimensionId()
    {
        if (this.world.getRegistryKey() == World.NETHER)
        {
            return -1;
        }

        if (this.world.getRegistryKey() == World.END)
        {
            return 1;
        }

        return 0;
    }

    @Override
    public long getTime()
    {
        return this.world.getTimeOfDay();
    }

    @Override
    public boolean isRaining()
    {
        return this.world.isRaining();
    }

    @Override
    public String getBlock(int x, int y, int z)
    {
        return Registries.BLOCK.getId(this.world.getBlockState(new BlockPos(x, y, z)).getBlock()).toString();
    }
}
