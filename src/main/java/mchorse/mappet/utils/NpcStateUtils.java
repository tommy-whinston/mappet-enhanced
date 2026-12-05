package mchorse.mappet.utils;

import io.netty.buffer.ByteBuf;
import mchorse.mappet.api.npcs.NpcState;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.NbtCompound;
import mchorse.mclib.network.ForgeByteBufUtils;

public class NpcStateUtils
{

    public NpcStateUtils()
    {
    }

    public static void stateToBuf(ByteBuf buffer, NpcState state)
    {
        NbtCompound tag = state.serializeNBT();

        ForgeByteBufUtils.writeTag(buffer, tag);
    }

    public static NpcState stateFromBuf(ByteBuf buffer)
    {
        NbtCompound tag = NBTUtils.readInfiniteTag(buffer);

        NpcState state = new NpcState();
        state.deserializeNBT(tag);

        return state;
    }
}
