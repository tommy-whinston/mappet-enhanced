package mchorse.mappet.network.common.ui;

import io.netty.buffer.ByteBuf;
import mchorse.mappet.api.ui.UI;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtTagSizeTracker;
import net.minecraft.network.PacketByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;

public class PacketUI implements IMessage
{
    private static final long MAX_UI_TAG_BYTES = 32L * 1024L * 1024L;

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

        if (!buf.isReadable())
        {
            return;
        }

        /* PacketByteBuf.readNbt() refuses tags larger than 2 MB, which is too
           small for rich interfaces. Read the same NBT payload with a larger
           safety limit instead of dropping the connection. */
        PacketByteBuf packet = new PacketByteBuf(buf);
        NbtCompound tag = packet.readNbt(new NbtTagSizeTracker(MAX_UI_TAG_BYTES));

        if (tag != null)
        {
            this.ui.deserializeNBT(tag);
        }
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        NbtCompound tag = this.ui == null ? new NbtCompound() : this.ui.serializeNBT();

        ForgeByteBufUtils.writeTag(buf, tag);
    }
}
