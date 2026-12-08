package mchorse.mappet.network.common.events;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;

/**
 * Client notification about opening or closing a GUI screen. It is only used
 * to run the server-side {@code player_gui_open}/{@code player_gui_close}
 * triggers; the server never opens or closes screens itself.
 */
public class PacketPlayerGUI implements IMessage
{
    public boolean open;
    public String gui = "";

    public PacketPlayerGUI()
    {}

    public PacketPlayerGUI(boolean open, String gui)
    {
        this.open = open;
        this.gui = gui == null ? "" : gui;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.open = buf.readBoolean();
        this.gui = ForgeByteBufUtils.readUTF8String(buf);
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        buf.writeBoolean(this.open);
        ForgeByteBufUtils.writeUTF8String(buf, this.gui);
    }
}
