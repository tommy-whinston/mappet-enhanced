package mchorse.mappet.utils;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.npcs.NpcState;
import mchorse.mappet.capabilities.character.Character;
import mchorse.mappet.capabilities.character.ICharacter;
import mchorse.mappet.entities.EntityNpc;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.npc.PacketNpcStateChange;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.MetamorphEvents;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.Morphing;
import mchorse.metamorph.network.common.survival.PacketMorphPlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Keeps per-viewer morph overrides alive across tracking changes.
 *
 * <p>Overrides are stored on the server and reapplied when a viewer starts
 * tracking the target again (reconnect, respawn, dimension change or entering
 * view distance). A normal {@code setMorph()} invalidates overrides that were
 * created for the previous base morph.</p>
 */
public final class MorphVisibilityManager
{
    private static final Map<UUID, Map<UUID, Override>> OVERRIDES = new HashMap<>();

    private static final List<Pending> PENDING = new ArrayList<>();

    private static MorphVisibilityState state;

    private static boolean morphListenerRegistered;

    private static int trackingEvents;

    private static int reapplyEvents;

    private MorphVisibilityManager()
    {}

    public static void load(MinecraftServer server)
    {
        state = MorphVisibilityState.get(server);
        OVERRIDES.clear();
        PENDING.clear();
        trackingEvents = 0;
        reapplyEvents = 0;

        for (MorphVisibilityState.SavedOverride saved : state.overrides)
        {
            AbstractMorph morph;

            try
            {
                morph = MorphManager.INSTANCE.morphFromNBT(saved.morph);
            }
            catch (Exception e)
            {
                continue;
            }

            if (morph == null)
            {
                continue;
            }

            OVERRIDES.computeIfAbsent(saved.target, key -> new HashMap<>())
                .put(saved.viewer, new Override(morph, saved.baseMorph.copy()));
        }

        syncState();
    }

    public static void save(MinecraftServer server)
    {
        syncState();

        state = null;
        OVERRIDES.clear();
        PENDING.clear();
    }

    /**
     * Set a morph override for one viewer. Passing null removes the override
     * and restores the target's current base morph on that viewer.
     */
    public static void set(Entity target, ServerPlayerEntity viewer, AbstractMorph morph)
    {
        if (target == null || viewer == null)
        {
            return;
        }

        if (morph == null)
        {
            removeOverride(target.getUuid(), viewer.getUuid());
            sendMorph(viewer, target, getBaseMorph(target));
            syncState();

            return;
        }

        Map<UUID, Override> viewers = OVERRIDES.computeIfAbsent(target.getUuid(), key -> new HashMap<>());

        viewers.put(viewer.getUuid(), new Override(MorphUtils.copy(morph), morphNbt(getBaseMorph(target))));
        sendMorph(viewer, target, morph);
        syncState();
    }

    public static void set(Entity target, List<ServerPlayerEntity> viewers, AbstractMorph morph)
    {
        if (target == null || viewers == null)
        {
            return;
        }

        for (ServerPlayerEntity viewer : viewers)
        {
            set(target, viewer, morph);
        }
    }

    /**
     * Called after a viewer starts tracking an entity. At this point the
     * regular spawn/base morph packets have already been sent, so the stored
     * override has the final say.
     */
    public static void onStartedTracking(ServerPlayerEntity viewer, Entity target)
    {
        trackingEvents++;

        if (viewer == null || target == null)
        {
            return;
        }

        Map<UUID, Override> viewers = OVERRIDES.get(target.getUuid());

        if (viewers == null)
        {
            return;
        }

        Override override = viewers.get(viewer.getUuid());

        if (override == null)
        {
            return;
        }

        /* The spawn packet bundle may not have been processed by the client yet.
         * Defer the override by one server tick so the entity exists on the
         * viewer's client when PacketMorphPlayer arrives. */
        PENDING.add(new Pending(viewer, target));
    }

    /**
     * Called when the target's base morph changes. Overrides created for the
     * previous base morph are removed and the new base morph is sent to their
     * viewers.
     */
    public static void onBaseMorphChanged(Entity target, AbstractMorph morph)
    {
        if (target == null)
        {
            return;
        }

        Map<UUID, Override> viewers = OVERRIDES.get(target.getUuid());

        if (viewers == null || viewers.isEmpty())
        {
            return;
        }

        NbtCompound base = morphNbt(morph);
        Iterator<Map.Entry<UUID, Override>> iterator = viewers.entrySet().iterator();
        boolean changed = false;

        while (iterator.hasNext())
        {
            Map.Entry<UUID, Override> entry = iterator.next();

            if (sameMorph(entry.getValue().baseMorph, base))
            {
                continue;
            }

            iterator.remove();
            changed = true;

            ServerPlayerEntity viewer = getViewer(entry.getKey());

            if (viewer != null)
            {
                sendMorph(viewer, target, morph);
            }
        }

        if (viewers.isEmpty())
        {
            OVERRIDES.remove(target.getUuid());
        }

        if (changed)
        {
            syncState();
        }
    }

    /**
     * Reapplies all overrides whose stored base morph still matches the
     * target's current base morph. Call this after a base state/morph packet
     * was broadcast, so the override has the final say.
     */
    public static void reapplyToViewers(Entity target)
    {
        if (target == null)
        {
            return;
        }

        Map<UUID, Override> viewers = OVERRIDES.get(target.getUuid());

        if (viewers == null || viewers.isEmpty())
        {
            return;
        }

        NbtCompound base = morphNbt(getBaseMorph(target));
        Iterator<Map.Entry<UUID, Override>> iterator = viewers.entrySet().iterator();
        boolean changed = false;

        while (iterator.hasNext())
        {
            Map.Entry<UUID, Override> entry = iterator.next();

            if (!sameMorph(entry.getValue().baseMorph, base))
            {
                iterator.remove();
                changed = true;
                continue;
            }

            ServerPlayerEntity viewer = getViewer(entry.getKey());

            if (viewer != null)
            {
                sendMorph(viewer, target, entry.getValue().morph);
            }
        }

        if (viewers.isEmpty())
        {
            OVERRIDES.remove(target.getUuid());
        }

        if (changed)
        {
            syncState();
        }
    }

    /**
     * Reapplies a self-override after join/respawn/dimension change. Players
     * don't track themselves through the entity tracker, so their own
     * overrides need to be sent explicitly.
     */
    public static void onViewerChanged(ServerPlayerEntity viewer)
    {
        if (viewer == null)
        {
            return;
        }

        Map<UUID, Override> viewers = OVERRIDES.get(viewer.getUuid());

        if (viewers == null)
        {
            return;
        }

        Override override = viewers.get(viewer.getUuid());

        if (override == null)
        {
            return;
        }

        PENDING.add(new Pending(viewer, viewer));
    }

    public static void registerMorphListener()
    {
        if (morphListenerRegistered)
        {
            return;
        }

        morphListenerRegistered = true;

        MetamorphEvents.MORPH_POST.register(event ->
        {
            if (event.player.getWorld() != null && !event.player.getWorld().isClient)
            {
                if (event.player instanceof ServerPlayerEntity player)
                {
                    ICharacter character = Character.get(player);

                    if (character != null)
                    {
                        character.setLocalMorph(null);
                    }
                }

                onBaseMorphChanged(event.player, event.morph);
                reapplyToViewers(event.player);
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> processPending());
    }

    public static void clear()
    {
        OVERRIDES.clear();
        PENDING.clear();
        state = null;
    }

    public static String debugInfo()
    {
        int overrides = 0;

        for (Map<UUID, Override> viewers : OVERRIDES.values())
        {
            overrides += viewers.size();
        }

        return "overrides=" + overrides
            + " tracking=" + trackingEvents
            + " applied=" + reapplyEvents
            + " pending=" + PENDING.size();
    }

    private static void processPending()
    {
        if (PENDING.isEmpty())
        {
            return;
        }

        List<Pending> pending = new ArrayList<>(PENDING);

        PENDING.clear();

        for (Pending entry : pending)
        {
            if (entry.viewer.isRemoved() || entry.target.isRemoved())
            {
                continue;
            }

            apply(entry.viewer, entry.target);
        }
    }

    private static void apply(ServerPlayerEntity viewer, Entity target)
    {
        Map<UUID, Override> viewers = OVERRIDES.get(target.getUuid());

        if (viewers == null)
        {
            return;
        }

        Override override = viewers.get(viewer.getUuid());

        if (override == null)
        {
            return;
        }

        AbstractMorph base = getBaseMorph(target);

        if (!sameMorph(override.baseMorph, morphNbt(base)))
        {
            viewers.remove(viewer.getUuid());

            if (viewers.isEmpty())
            {
                OVERRIDES.remove(target.getUuid());
            }

            sendMorph(viewer, target, base);
            syncState();

            return;
        }

        reapplyEvents++;
        sendMorph(viewer, target, override.morph);
    }

    private static void syncState()
    {
        if (state == null)
        {
            return;
        }

        List<MorphVisibilityState.SavedOverride> saved = new ArrayList<>();

        for (Map.Entry<UUID, Map<UUID, Override>> targetEntry : OVERRIDES.entrySet())
        {
            for (Map.Entry<UUID, Override> viewerEntry : targetEntry.getValue().entrySet())
            {
                Override override = viewerEntry.getValue();

                saved.add(new MorphVisibilityState.SavedOverride(
                    targetEntry.getKey(),
                    viewerEntry.getKey(),
                    override.morph.toNBT(),
                    override.baseMorph.copy()
                ));
            }
        }

        state.setOverrides(saved);
    }

    private static void removeOverride(UUID target, UUID viewer)
    {
        Map<UUID, Override> viewers = OVERRIDES.get(target);

        if (viewers == null)
        {
            return;
        }

        viewers.remove(viewer);

        if (viewers.isEmpty())
        {
            OVERRIDES.remove(target);
        }
    }

    private static AbstractMorph getBaseMorph(Entity target)
    {
        if (target instanceof PlayerEntity player)
        {
            IMorphing morphing = Morphing.get(player);

            return morphing == null ? null : morphing.getCurrentMorph();
        }

        if (target instanceof EntityNpc npc)
        {
            return npc.getMorph();
        }

        return null;
    }

    private static void sendMorph(ServerPlayerEntity viewer, Entity target, AbstractMorph morph)
    {
        if (target instanceof PlayerEntity)
        {
            mchorse.metamorph.network.Dispatcher.sendTo(new PacketMorphPlayer(target.getId(), morph), viewer);
        }
        else if (target instanceof EntityNpc npc)
        {
            NpcState state = new NpcState();

            state.deserializeNBT(npc.getState().serializeNBT());
            state.morph = MorphUtils.copy(morph);

            Dispatcher.sendTo(new PacketNpcStateChange(npc.getId(), state), viewer);
        }
    }

    private static ServerPlayerEntity getViewer(UUID uuid)
    {
        return Mappet.server == null ? null : Mappet.server.getPlayerManager().getPlayer(uuid);
    }

    private static NbtCompound morphNbt(AbstractMorph morph)
    {
        return morph == null ? new NbtCompound() : morph.toNBT();
    }

    private static boolean sameMorph(NbtCompound a, NbtCompound b)
    {
        return Objects.equals(a, b);
    }

    private static final class Pending
    {
        private final ServerPlayerEntity viewer;
        private final Entity target;

        private Pending(ServerPlayerEntity viewer, Entity target)
        {
            this.viewer = viewer;
            this.target = target;
        }
    }

    private static final class Override
    {
        private final AbstractMorph morph;
        private final NbtCompound baseMorph;

        private Override(AbstractMorph morph, NbtCompound baseMorph)
        {
            this.morph = morph;
            this.baseMorph = baseMorph;
        }
    }
}
