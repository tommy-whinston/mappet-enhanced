package mchorse.mappet.utils;

import mchorse.mappet.tile.TileFacade;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Coalesces facade NBT updates into one packet per block per server tick.
 *
 * <p>Editing one face already sends a packet, but scripts and bulk edits can
 * change several faces of the same block in a row. Without this queue every
 * change would broadcast a full block-entity packet to every tracking player.</p>
 */
public final class FacadeSyncQueue
{
    private static final Set<TileFacade> PENDING = new LinkedHashSet<>();

    private FacadeSyncQueue() {}

    public static void schedule(TileFacade tile)
    {
        if (tile == null || tile.isRemoved() || tile.getWorld() == null || tile.getWorld().isClient())
        {
            return;
        }

        PENDING.add(tile);
    }

    public static void flush()
    {
        if (PENDING.isEmpty())
        {
            return;
        }

        List<TileFacade> tiles = new ArrayList<>(PENDING);

        PENDING.clear();

        for (TileFacade tile : tiles)
        {
            if (tile.isRemoved() || !(tile.getWorld() instanceof ServerWorld world))
            {
                continue;
            }

            BlockEntityUpdateS2CPacket packet = BlockEntityUpdateS2CPacket.create(tile);

            for (ServerPlayerEntity player : PlayerLookup.tracking(world, tile.getPos()))
            {
                player.networkHandler.sendPacket(packet);
            }
        }
    }

    public static void clear()
    {
        PENDING.clear();
    }
}
