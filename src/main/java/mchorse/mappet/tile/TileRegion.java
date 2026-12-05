package mchorse.mappet.tile;

import mchorse.mappet.api.regions.Region;
import mchorse.mappet.Mappet;
import mchorse.mappet.capabilities.character.Character;
import mchorse.mappet.capabilities.character.ICharacter;
import mchorse.mappet.utils.PositionCache;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.mutable.MutableInt;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class TileRegion extends BlockEntity
{
    /**
     * How far past its own bounds a region still looks for entities.
     *
     * The extra room means an entity that has just stepped out is still
     * returned by the query, so its exit trigger fires with a real entity
     * instead of having to be recovered by UUID.
     */
    private static final double QUERY_MARGIN = 8D;

    public Region region = new Region();


    private Set<UUID> entities = new HashSet<UUID>(10);
    private Map<UUID, MutableInt> delays = new HashMap<UUID, MutableInt>();

    /** Reused every check so a pass doesn't allocate a fresh set. */
    private final Set<UUID> seen = new HashSet<UUID>(10);

    private int tick;

    /** Stable per position offset, see {@link #getPhase()}. */
    private int phase = -1;

    public TileRegion(BlockPos pos, BlockState state)
    {
        super(Mappet.regionTile, pos, state);
    }

    public void set(NbtCompound tag)
    {
        this.region = new Region();
        this.region.deserializeNBT(tag);

        this.markDirty();
    }

    /**
     * Offset that spreads regions across ticks.
     *
     * Without it every loaded region with the same update interval checks
     * itself on the same tick, which turns their combined cost into one spike
     * instead of an even load.
     */
    private int getPhase()
    {
        if (this.phase < 0)
        {
            this.phase = Math.floorMod(this.getPos().hashCode(), 997);
        }

        return this.phase;
    }

    public void tick()
    {
        if (this.world.isClient)
        {
            return;
        }

        if (!this.delays.isEmpty())
        {
            this.checkDelays();
        }

        int frequency = Math.max(this.region.update, 1);

        if (Math.floorMod(this.tick + this.getPhase(), frequency) == 0)
        {
            this.checkRegion();
        }

        this.tick += 1;
    }

    private void checkDelays()
    {
        Iterator<Map.Entry<UUID, MutableInt>> it = this.delays.entrySet().iterator();

        while (it.hasNext())
        {
            Map.Entry<UUID, MutableInt> trigger = it.next();
            int delay = trigger.getValue().intValue();

            if (delay <= 0)
            {
                UUID id = trigger.getKey();
                PlayerEntity player = this.world.getPlayerByUuid(id);

                if (player != null)
                {
                    this.region.triggerEnter(player, this.getPos());
                }

                it.remove();
            }

            trigger.getValue().setValue(delay - 1);
        }
    }

    private void checkRegion()
    {
        Box box = this.region.getBoundingBox(this.getPos());

        if (box == null)
        {
            return;
        }

        box = box.expand(QUERY_MARGIN);

        /* Ask the world only for entities that are actually near this region.
         * The previous version copied every entity (or every player) of the
         * world into a new list on every single check, which grew with the
         * size of the server rather than with the size of the region. */
        List<? extends Entity> candidates;

        if (this.region.checkEntities)
        {
            candidates = this.world.getOtherEntities(null, box);
        }
        else
        {
            candidates = this.world.getEntitiesByClass(PlayerEntity.class, box, TileRegion::any);
        }

        this.seen.clear();

        for (Entity entity : candidates)
        {
            UUID id = entity.getUuid();

            this.seen.add(id);

            /* Spectators are ignored exactly like before: they are marked as
             * seen so their previous inside/outside state is left untouched. */
            if (entity instanceof PlayerEntity && ((PlayerEntity) entity).isSpectator())
            {
                continue;
            }

            boolean wasInside = this.entities.contains(id);

            if (this.region.isPlayerInside(entity, this.getPos()))
            {
                /* Geometry is cheap, the enabled condition is not: it builds a
                 * DataContext and evaluates a whole condition tree. Only pay
                 * for it once we know the entity is actually inside. */
                if (!this.region.isEnabled(entity))
                {
                    if (!this.region.passable && entity instanceof PlayerEntity)
                    {
                        this.handlePassing((PlayerEntity) entity);
                    }

                    continue;
                }

                this.region.triggerTick(entity, this.getPos());

                if (!wasInside)
                {
                    if (this.region.delay > 0)
                    {
                        this.delays.put(id, new MutableInt(this.region.delay));
                    }
                    else
                    {
                        this.region.triggerEnter(entity, this.getPos());
                    }

                    this.entities.add(id);
                }
            }
            else if (wasInside)
            {
                if (this.delays.remove(id) == null)
                {
                    this.region.triggerExit(entity, this.getPos());
                }

                this.entities.remove(id);
            }
        }

        if (!this.entities.isEmpty())
        {
            this.checkVanished();
        }
    }

    /**
     * Releases entities that were inside but did not show up in the query at
     * all, because they teleported far away, died or got unloaded.
     *
     * Only entities currently marked as inside are walked here, so this stays
     * cheap no matter how many entities the world holds.
     */
    private void checkVanished()
    {
        Iterator<UUID> it = this.entities.iterator();

        while (it.hasNext())
        {
            UUID id = it.next();

            if (this.seen.contains(id))
            {
                continue;
            }

            Entity entity = this.world instanceof ServerWorld
                ? ((ServerWorld) this.world).getEntity(id)
                : null;

            if (this.delays.remove(id) == null && entity != null)
            {
                this.region.triggerExit(entity, this.getPos());
            }

            it.remove();
        }
    }

    /**
     * The class filtered query overload requires a predicate; the region does
     * its own filtering inside the loop so that behaviour stays identical.
     */
    private static boolean any(Entity entity)
    {
        return true;
    }

    private void handlePassing(PlayerEntity player)
    {
        ICharacter character = Character.get(player);
        Vec3d last = player.getPos();

        if (character == null)
        {
            return;
        }

        PositionCache cache = character.getPositionCache();
        Vec3d vec = cache.lastPosition;

        if (vec != null && !this.region.isPlayerInside(vec.x, vec.y + player.getHeight() / 2, vec.z, this.getPos()))
        {
            this.teleportEntity(player, vec, last);

            cache.resetLastPositionTimer();

            return;
        }

        vec = cache.lastLastPosition;

        if (vec != null && !this.region.isPlayerInside(vec.x, vec.y + player.getHeight() / 2, vec.z, this.getPos()))
        {
            this.teleportEntity(player, vec, last);

            cache.resetLastPositionTimer();

            return;
        }

        if (vec == null)
        {
            return;
        }

        vec = vec.subtract(player.getX(), player.getY(), player.getZ());

        if (vec.lengthSquared() > 0)
        {
            vec = vec.normalize();
            vec = vec.multiply(-0.5D);

            double x = player.getX();
            double y = player.getY();
            double z = player.getZ();

            while (this.region.isPlayerInside(player, this.getPos()))
            {
                player.setPosition(player.getX() + vec.x, player.getY() + vec.y, player.getZ() + vec.z);
            }

            vec = new Vec3d(x, y, z);

            player.setPosition(x, y, z);

            this.teleportEntity(player, vec, last);
        }

        cache.resetLastPositionTimer();
    }

    private void teleportEntity(Entity entity, Vec3d vec, Vec3d last)
    {
        entity.teleport(vec.x, vec.y, vec.z);

        Vec3d motion = last.subtract(entity.getPos()).multiply(-0.5);

        if (motion.distanceTo(Vec3d.ZERO) < 0.5 * 0.5)
        {
            motion = motion.normalize();
        }

        double y = Math.abs(motion.y) < 0.01 ? 0.2 : motion.y;

        entity.setVelocity(motion.x, y, motion.z);
        ((ServerPlayerEntity) entity).networkHandler.sendPacket(new EntityVelocityUpdateS2CPacket(entity));
    }

    /* Rendering related stuff */

    @Environment(EnvType.CLIENT)
    public Box getRenderBoundingBox()
    {
        return new Box(this.pos).expand(128D);
    }

    @Environment(EnvType.CLIENT)
    public double getMaxRenderDistanceSquared()
    {
        float range = 128;

        return range * range;
    }

    /* NBT stuff */
    public NbtCompound getUpdateTag()
    {
        return this.createNbt();
    }

    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket()
    {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    public NbtCompound writeToNBT(NbtCompound tag)
    {
        tag.put("Region", this.region.serializeNBT());

        return tag;
    }

    public void readFromNBT(NbtCompound tag)
    {
        if (tag.contains("Region"))
        {
            this.region.deserializeNBT(tag.getCompound("Region"));
        }
    }

    @Override protected void writeNbt(NbtCompound tag) { super.writeNbt(tag); writeToNBT(tag); }
    @Override public void readNbt(NbtCompound tag) { super.readNbt(tag); readFromNBT(tag); }
}
