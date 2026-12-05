package mchorse.mappet.api.expressions.functions.world;

import mchorse.mappet.Mappet;
import mchorse.mclib.math.IValue;
import mchorse.mclib.math.functions.NNFunction;
import net.minecraft.world.World;
import net.minecraft.world.World;

public abstract class WorldBaseFunction extends NNFunction
{
    public WorldBaseFunction(IValue[] values, String name) throws Exception
    {
        super(values, name);
    }

    protected World getWorld()
    {
        World world = Mappet.expressions.getWorld();

        if (this.args.length > 0)
        {
            int dimension = (int) this.getArg(0).doubleValue();

            if (Mappet.server != null)
            {
                world = Mappet.server.getWorld(dimension == -1 ? World.NETHER : dimension == 1 ? World.END : World.OVERWORLD);
            }
        }

        return world;
    }
}
