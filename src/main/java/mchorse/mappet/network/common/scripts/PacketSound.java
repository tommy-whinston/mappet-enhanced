package mchorse.mappet.network.common.scripts;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;

public class PacketSound implements IMessage
{
    public String sound = "";
    public String soundCategory = "";
    public float volume = 1F;
    public float pitch = 1F;

    public PacketSound()
    {}

    public PacketSound(String sound, String soundCategory, float volume, float pitch)
    {
        this.sound = sound;
        this.soundCategory = soundCategory;
        this.volume = volume;
        this.pitch = pitch;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.sound = ForgeByteBufUtils.readUTF8String(buf);
        this.soundCategory = ForgeByteBufUtils.readUTF8String(buf);
        this.volume = buf.readFloat();
        this.pitch = buf.readFloat();
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        ForgeByteBufUtils.writeUTF8String(buf, this.sound);
        ForgeByteBufUtils.writeUTF8String(buf, this.soundCategory);
        buf.writeFloat(this.volume);
        buf.writeFloat(this.pitch);
    }
}