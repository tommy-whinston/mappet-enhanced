package mchorse.mappet.network.common.huds;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.IMessage;

/**
 * One chunk of a compressed HUD scene snapshot. Large snapshots are split
 * into several packets and reassembled on the client.
 */
public class PacketHUDLibrary implements IMessage
{
    public static final int MAX_CHUNK_SIZE = 64 * 1024;

    public long version;
    public long transferId;
    public int index;
    public int total;
    public boolean compressed;
    public int size;
    public byte[] data;

    public PacketHUDLibrary()
    {}

    public PacketHUDLibrary(long version, long transferId, int index, int total, boolean compressed, int size, byte[] data)
    {
        this.version = version;
        this.transferId = transferId;
        this.index = index;
        this.total = total;
        this.compressed = compressed;
        this.size = size;
        this.data = data;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.version = buf.readLong();
        this.transferId = buf.readLong();
        this.index = buf.readInt();
        this.total = buf.readInt();
        this.compressed = buf.readBoolean();
        this.size = buf.readInt();

        int length = buf.readInt();

        if (length < 0 || length > MAX_CHUNK_SIZE)
        {
            this.data = new byte[0];

            return;
        }

        this.data = new byte[length];
        buf.readBytes(this.data);
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        byte[] chunk = this.data == null ? new byte[0] : this.data;

        buf.writeLong(this.version);
        buf.writeLong(this.transferId);
        buf.writeInt(this.index);
        buf.writeInt(this.total);
        buf.writeBoolean(this.compressed);
        buf.writeInt(this.size);
        buf.writeInt(chunk.length);
        buf.writeBytes(chunk);
    }
}
