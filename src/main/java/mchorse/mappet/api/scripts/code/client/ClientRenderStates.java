package mchorse.mappet.api.scripts.code.client;

import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.scripts.PacketClientControl;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Server-side render state stored per player and mirrored to their client. */
public final class ClientRenderStates
{
    private static final Map<UUID, NbtCompound> CAMERAS = new HashMap<UUID, NbtCompound>();
    private static final Map<UUID, NbtCompound> SHAKES = new HashMap<UUID, NbtCompound>();

    private ClientRenderStates() {}

    public static NbtCompound camera(UUID uuid)
    {
        return CAMERAS.computeIfAbsent(uuid, (key) -> {
            NbtCompound tag = new NbtCompound();
            tag.putBoolean("enabled", false);
            tag.putFloat("yaw", 0);
            tag.putFloat("pitch", 0);
            tag.putFloat("roll", 0);
            return tag;
        });
    }

    public static NbtCompound shake(UUID uuid)
    {
        return SHAKES.computeIfAbsent(uuid, (key) -> {
            NbtCompound tag = new NbtCompound();
            tag.putBoolean("active", false);
            tag.putDouble("angle", 0);
            tag.putDouble("x", 0);
            tag.putDouble("y", 0);
            tag.putDouble("z", 0);
            tag.putDouble("rotation", 0);
            tag.putDouble("zoom", 0);
            tag.putDouble("minus", 0);
            tag.putDouble("plus", 0);
            return tag;
        });
    }

    public static void send(ServerPlayerEntity player, String type, NbtCompound state)
    {
        NbtCompound data = new NbtCompound();
        data.putString("type", type);
        data.put("state", state.copy());
        Dispatcher.sendTo(new PacketClientControl("render_state", null, data), player);
    }
}
