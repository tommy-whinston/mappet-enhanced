package mchorse.mappet.network.common.scripts;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.IMessage;

/**
 * One chunk of a compressed client-script snapshot or delta. Large payloads
 * are split into several packets and reassembled on the client.
 */
public class PacketClientScripts implements IMessage
{
    public static final int MAX_CHUNK_SIZE = 64 * 1024;
    public static final int KIND_FULL = 0;
    public static final int KIND_DELTA = 1;

    public int kind;
    public long version;
    public long baseVersion;
    public long transferId;
    public int index;
    public int total;
    public boolean compressed;
    public int size;
    public byte[] data;

    public PacketClientScripts()
    {}

    public PacketClientScripts(int kind, long version, long baseVersion, long transferId, int index, int total, boolean compressed, int size, byte[] data)
    {
        this.kind = kind;
        this.version = version;
        this.baseVersion = baseVersion;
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
        this.kind = buf.readInt();
        this.version = buf.readLong();
        this.baseVersion = buf.readLong();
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

        buf.writeInt(this.kind);
        buf.writeLong(this.version);
        buf.writeLong(this.baseVersion);
        buf.writeLong(this.transferId);
        buf.writeInt(this.index);
        buf.writeInt(this.total);
        buf.writeBoolean(this.compressed);
        buf.writeInt(this.size);
        buf.writeInt(chunk.length);
        buf.writeBytes(chunk);
    }
}
