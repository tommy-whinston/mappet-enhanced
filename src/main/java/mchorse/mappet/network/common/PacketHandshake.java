package mchorse.mappet.network.common;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.IMessage;

import java.nio.charset.StandardCharsets;

/**
 * Sent by both sides right after joining a world. The protocol version is
 * bumped whenever the packet layout changes, so a client and a server running
 * incompatible Mappet builds disconnect with a clear message instead of
 * failing later with a cryptic decode error.
 */
public class PacketHandshake implements IMessage
{
    private static final int MAX_VERSION_LENGTH = 256;

    public int protocol;
    public String version = "";
    /** Client-side version of the client scripts preloaded during login. */
    public long scriptVersion = -1L;
    /** Sent by the server: whether Simple Voice Chat is installed on it. */
    public boolean voicechat;

    public PacketHandshake()
    {}

    public PacketHandshake(int protocol, String version)
    {
        this(protocol, version, -1L, false);
    }

    public PacketHandshake(int protocol, String version, long scriptVersion)
    {
        this(protocol, version, scriptVersion, false);
    }

    public PacketHandshake(int protocol, String version, long scriptVersion, boolean voicechat)
    {
        this.protocol = protocol;
        this.version = version == null ? "" : version;
        this.scriptVersion = scriptVersion;
        this.voicechat = voicechat;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.protocol = buf.readInt();

        int length = buf.readInt();

        if (length < 0 || length > MAX_VERSION_LENGTH)
        {
            throw new IllegalArgumentException("Invalid Mappet handshake version length: " + length);
        }

        byte[] bytes = new byte[length];

        buf.readBytes(bytes);
        this.version = new String(bytes, StandardCharsets.UTF_8);
        this.scriptVersion = buf.readLong();
        this.voicechat = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        byte[] bytes = this.version.getBytes(StandardCharsets.UTF_8);

        buf.writeInt(this.protocol);
        buf.writeInt(bytes.length);
        buf.writeBytes(bytes);
        buf.writeLong(this.scriptVersion);
        buf.writeBoolean(this.voicechat);
    }
}
