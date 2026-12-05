package mchorse.mappet.network.common.ui;

import io.netty.buffer.ByteBuf;
import mchorse.mappet.api.ui.UI;
import net.minecraft.nbt.NbtCompound;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;

public class PacketUI implements IMessage
{
    public UI ui;

    public PacketUI()
    {}

    public PacketUI(UI ui)
    {
        this.ui = ui;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.ui = new UI();
        this.ui.deserializeNBT(ForgeByteBufUtils.readTag(buf));
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        NbtCompound tag = this.ui == null ? new NbtCompound() : this.ui.serializeNBT();

        ForgeByteBufUtils.writeTag(buf, tag);
    }
}