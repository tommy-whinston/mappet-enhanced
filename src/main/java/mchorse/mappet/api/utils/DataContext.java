package mchorse.mappet.api.utils;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.scripts.code.blocks.ScriptBlockState;
import mchorse.mappet.api.scripts.code.entities.ScriptEntity;
import mchorse.mappet.api.scripts.code.items.ScriptInventory;
import mchorse.mappet.api.scripts.code.items.ScriptItemStack;
import mchorse.mappet.api.scripts.code.nbt.ScriptNBTCompound;
import mchorse.mappet.blocks.BlockCustom;
import mchorse.mappet.compat.events.Event;
import mchorse.mappet.compat.events.legacy.LegacyEvents;
import mchorse.mappet.entities.EntityNpc;
import mchorse.mappet.utils.ExpressionRewriter;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.AbstractNbtNumber;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtString;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.state.property.Property;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class DataContext
{
    public static final ExpressionRewriter REWRITER = new ExpressionRewriter();

    public MinecraftServer server;
    public World world;
    public BlockPos pos;
    public Entity subject;
    public Entity object;
    public Entity projectile;

    /**
     * Block state that should be returned by {@code IScriptEvent.getBlockState()}
     * when the event fires before the block state is applied to the world
     * (block placement, door toggle and similar pre-action triggers).
     */
    public BlockState eventState;

    private boolean canceled;
    private String cancelReason;

    private TriggerSender sender;
    private Map<String, Object> values = new HashMap<String, Object>();
    private boolean setup;

    public DataContext(Entity subject, Entity object)
    {
        this(subject.getWorld());

        this.subject = subject;
        this.object = object;
    }

    public DataContext(Entity subject)
    {
        this(subject.getWorld());

        this.subject = subject;
    }

    public DataContext(World world)
    {
        this(world.getServer());

        this.world = world;
    }

    public DataContext(World world, BlockPos pos)
    {
        this(world.getServer());

        this.world = world;
        this.pos = pos;
    }

    public DataContext(MinecraftServer server)
    {
        this.server = server;
    }

    public void cancel()
    {
        this.canceled = true;
        this.cancelReason = null;
    }

    /**
     * Cancel the event and remember a reason string passed by the script
     * (for example {@code "nomoney"} or {@code "404"}). Generic callers that
     * fired the trigger can read it back via {@link #getCancelReason()}.
     */
    public void cancel(String reason)
    {
        this.canceled = true;
        this.cancelReason = reason == null ? "" : reason;
    }

    public void cancel(boolean canceled)
    {
        this.canceled = canceled;

        if (!canceled)
        {
            this.cancelReason = null;
        }
    }

    public boolean isCanceled()
    {
        return this.canceled;
    }

    /**
     * Reason string passed to {@link #cancel(String)}, or null when the
     * context was not canceled or was canceled without a reason.
     */
    public String getCancelReason()
    {
        return this.cancelReason;
    }

    /**
     * Fill the standard event values only when a script actually asks for
     * them. Most scripts use {@link #getPlayer()}/{@link #getSubject()} and
     * never read the string values, so doing this in every constructor is
     * wasted work on hot triggers such as {@code player_tick}.
     */
    private void ensureSetup()
    {
        if (this.setup)
        {
            return;
        }

        this.setup = true;

        PlayerEntity player = this.getPlayer();
        EntityNpc npc = this.getNpc();

        this.values.putIfAbsent("subject", this.subject == null ? "" : this.subject.getUuidAsString());
        this.values.putIfAbsent("subject_name", this.subject == null ? "" : this.subject.getName().getString());
        this.values.putIfAbsent("object", this.object == null ? "" : this.object.getUuidAsString());
        this.values.putIfAbsent("object_name", this.object == null ? "" : this.object.getName().getString());
        this.values.putIfAbsent("player", player == null ? "" : player.getUuidAsString());
        this.values.putIfAbsent("player_name", player == null ? "" : player.getName().getString());
        this.values.putIfAbsent("npc", npc == null ? "" : npc.getUuidAsString());
        this.values.putIfAbsent("npc_name", npc == null ? "" : npc.getName().getString());
    }

    public DataContext set(String key, double value)
    {
        this.values.put(key, value);

        return this;
    }

    public DataContext set(String key, String value)
    {
        this.values.put(key, value);

        return this;
    }

    /**
     * Store an arbitrary script/Java value (entity wrappers, item stacks,
     * lists, etc.) under the given key.
     */
    public DataContext put(String key, Object value)
    {
        this.values.put(key, value);

        return this;
    }

    /**
     * Builds a fully populated context for a Forge/legacy event: fills
     * subject/object/projectile, world/position, block state and common extra
     * values (damage, item, message, inventory, etc.) so scripts can use
     * {@code c.getPlayer()}, {@code c.getSubject()}, {@code c.getBlockPos()},
     * {@code c.getEntity()} and the standard context keys.
     */
    public static DataContext fromEvent(Event event, MinecraftServer server)
    {
        Entity subject = null;
        Entity object = null;
        Entity projectile = null;
        World world = null;
        BlockPos pos = null;
        BlockState state = null;
        Map<String, Object> extra = new LinkedHashMap<String, Object>();

        if (event instanceof LegacyEvents.PlayerEvent e)
        {
            subject = e.getPlayer();
        }
        else if (event instanceof LegacyEvents.PlayerInteractEvent e)
        {
            subject = e.getPlayerEntity();
            world = e.getWorld();
            pos = e.getPos();
            extra.put("hand", e.getHand() == Hand.MAIN_HAND ? "main" : "off");

            if (e instanceof LegacyEvents.PlayerInteractEvent.EntityInteract interact)
            {
                object = interact.getTarget();
            }

            ItemStack stack = e.getItem();

            if (stack != null && !stack.isEmpty())
            {
                extra.put("item", ScriptItemStack.create(stack));
                extra.put("item_id", Registries.ITEM.getId(stack.getItem()).toString());
            }
        }
        else if (event instanceof LegacyEvents.BlockEvent e)
        {
            subject = e.getPlayer();
            world = e.getWorld();
            pos = e.getPos();
            state = e.getState();

            if (e.getBlockEntity() != null)
            {
                try
                {
                    NbtCompound nbt = e.getBlockEntity().createNbt();

                    if (nbt != null)
                    {
                        extra.put("nbt", new ScriptNBTCompound(nbt.copy()));
                    }
                }
                catch (Exception ignored)
                {}
            }
        }
        else if (event instanceof LegacyEvents.LivingAttackEvent e)
        {
            subject = e.getEntity();
            DamageSource source = e.getSource();

            if (source != null)
            {
                Entity attacker = source.getAttacker();

                if (attacker != null)
                {
                    object = attacker;
                    extra.put("attacker", ScriptEntity.create(attacker));
                }

                extra.put("damage", (double) e.getAmount());
                extra.put("damageType", source.getName());
            }
        }
        else if (event instanceof LegacyEvents.LivingEquipmentChangeEvent e)
        {
            subject = e.getEntity();
            extra.put("item", ScriptItemStack.create(e.getTo()));
            extra.put("previous", ScriptItemStack.create(e.getFrom()));

            if (subject instanceof ServerPlayerEntity player)
            {
                extra.put("slot", (double) player.getInventory().selectedSlot);
            }
            else
            {
                extra.put("slot", (double) e.getSlot().getEntitySlotId());
            }
        }
        else if (event instanceof LegacyEvents.LivingKnockBackEvent e)
        {
            LivingEntity living = e.getEntity();
            subject = living;

            Entity knockbackAttacker = living == null ? null : living.getAttacker();

            if (knockbackAttacker != null)
            {
                object = knockbackAttacker;
                extra.put("attacker", ScriptEntity.create(knockbackAttacker));
            }

            extra.put("strength", (double) e.getStrength());
            extra.put("ratioX", (double) e.getRatioX());
            extra.put("ratioZ", (double) e.getRatioZ());
        }
        else if (event instanceof LegacyEvents.LivingEntityUseItemEvent e)
        {
            subject = e.getEntity();
            ItemStack item = e.getItem();

            if (item != null && !item.isEmpty())
            {
                extra.put("item", Registries.ITEM.getId(item.getItem()).toString());
                extra.put("count", (double) item.getCount());
                extra.put("item_stack", ScriptItemStack.create(item));
            }

            extra.put("duration", (double) e.getDuration());
        }
        else if (event instanceof LegacyEvents.ItemEntityPickupEvent e)
        {
            subject = e.getPlayerEntity();
            object = e.getItem();
            world = subject == null ? null : subject.getWorld();
            pos = subject == null ? null : subject.getBlockPos();

            if (e.getItem() != null)
            {
                extra.put("item", ScriptItemStack.create(e.getItem().getStack()));
                extra.put("entityItem", ScriptEntity.create(e.getItem()));
            }
        }
        else if (event instanceof LegacyEvents.ItemTossEvent e)
        {
            subject = e.getPlayer();
            object = e.getItem();
            world = subject == null ? null : subject.getWorld();
            pos = subject == null ? null : subject.getBlockPos();

            if (e.getItem() != null)
            {
                extra.put("item", ScriptItemStack.create(e.getItem().getStack()));
                extra.put("entityItem", ScriptEntity.create(e.getItem()));
            }
        }
        else if (event instanceof LegacyEvents.PlayerContainerEvent e)
        {
            subject = e.getPlayerEntity();
            world = subject == null ? null : subject.getWorld();
            pos = subject == null ? null : subject.getBlockPos();
            Inventory container = e.getContainer();

            if (container instanceof BlockEntity blockEntity)
            {
                pos = blockEntity.getPos();
            }

            if (container != null)
            {
                extra.put("inventory", new ScriptInventory(container));
            }
        }
        else if (event instanceof LegacyEvents.EntityEvent e)
        {
            subject = e.getEntity();
            projectile = subject;
            world = subject == null ? null : subject.getWorld();
            pos = subject == null ? null : subject.getBlockPos();

            if (e instanceof LegacyEvents.EntityJoinWorldEvent join)
            {
                world = join.getWorld();
            }
            else if (e instanceof LegacyEvents.ProjectileImpactEvent impact)
            {
                HitResult result = impact.getRayTraceResult();

                if (result != null)
                {
                    extra.put("pos", new mchorse.mappet.api.scripts.user.data.ScriptVector(result.getPos()));

                    if (result instanceof EntityHitResult entityHit)
                    {
                        object = entityHit.getEntity();
                    }
                    else if (result instanceof BlockHitResult blockHit)
                    {
                        pos = blockHit.getBlockPos();
                        state = world == null ? null : world.getBlockState(pos);
                    }
                }

                if (subject != null)
                {
                    extra.put("projectile", ScriptEntity.create(subject));
                }

                if (object != null)
                {
                    extra.put("entity", ScriptEntity.create(object));
                }
            }
        }
        else if (event instanceof LegacyEvents.WorldEvent e)
        {
            world = e.getWorld();
        }
        else if (event instanceof LegacyEvents.ServerChatEvent e)
        {
            subject = e.getPlayer();
            extra.put("message", e.getMessage());
        }
        else if (event instanceof LegacyEvents.TickEvent e)
        {
            if (e instanceof LegacyEvents.TickEvent.PlayerTickEvent playerTick)
            {
                subject = playerTick.player;
            }
            else if (e instanceof LegacyEvents.TickEvent.WorldTickEvent worldTick)
            {
                world = worldTick.world;
            }
        }
        else if (event instanceof LegacyEvents.AttachCapabilitiesEvent<?> e)
        {
            if (e.getObject() instanceof Entity entity)
            {
                subject = entity;
            }
        }

        if (subject != null)
        {
            if (world == null)
            {
                world = subject.getWorld();
            }

            if (pos == null)
            {
                pos = subject.getBlockPos();
            }
        }

        DataContext context;

        if (subject != null)
        {
            context = new DataContext(subject);
        }
        else if (world != null)
        {
            context = new DataContext(world);
        }
        else
        {
            context = new DataContext(server);
        }

        if (server != null)
        {
            context.server = server;
        }

        context.world = world != null ? world : context.world;
        context.pos = pos;
        context.eventState = state;
        context.subject = subject;
        context.object = object;
        context.projectile = projectile;

        if (pos != null)
        {
            extra.put("x", (double) pos.getX());
            extra.put("y", (double) pos.getY());
            extra.put("z", (double) pos.getZ());
        }

        if (state != null)
        {
            extra.put("block", Registries.BLOCK.getId(state.getBlock()).toString());
            extra.put("meta", (double) state.getBlock().getStateManager().getStates().indexOf(state));

            if (state.getBlock() instanceof BlockCustom custom)
            {
                CustomBlockData data = custom.getDefinition();

                if (data != null)
                {
                    extra.put("form", data.form == null ? "full" : data.form);

                    if (data.getId() != null)
                    {
                        extra.put("custom_id", data.getId());
                    }
                }
            }

            for (Map.Entry<Property<?>, Comparable<?>> entry : state.getEntries().entrySet())
            {
                Object value = entry.getValue();
                String key = "state_" + entry.getKey().getName();

                if (value instanceof Boolean bool)
                {
                    extra.put(key, bool ? 1D : 0D);
                }
                else if (value instanceof Number number)
                {
                    extra.put(key, number.doubleValue());
                }
                else
                {
                    extra.put(key, String.valueOf(value));
                }
            }
        }

        Map<String, Object> values = context.getValues();

        values.putAll(extra);

        if (state != null && context.eventState == null)
        {
            context.eventState = state;
        }

        return context;
    }

    public DataContext parse(String nbt)
    {
        try
        {
            this.parse(StringNbtReader.parse(nbt));
        }
        catch (Exception e)
        {}

        return this;
    }

    public DataContext parse(NbtCompound tag)
    {
        for (String key : tag.getKeys())
        {
            NbtElement value = tag.get(key);

            if (value instanceof AbstractNbtNumber)
            {
                this.set(key, ((AbstractNbtNumber) value).doubleValue());
            }
            else if (value instanceof NbtString)
            {
                this.set(key, ((NbtString) value).asString());
            }
        }

        return this;
    }

    public Map<String, Object> getValues()
    {
        this.ensureSetup();

        return this.values;
    }

    public Object getValue(String key)
    {
        this.ensureSetup();

        return this.values.get(key);
    }

    /**
     * Read an explicitly supplied value without running the lazy standard
     * setup. Used by event preparation for the optional {@code nbt} payload.
     */
    public Object getRawValue(String key)
    {
        return this.values.get(key);
    }

    public int execute(String command)
    {
        command = this.process(command);

        return this.server.getCommandManager().executeWithPrefix(this.getSender(), command);
    }

    public String process(String text)
    {
        /* Get rid off slash, even though it can be used, server API's like Mohist
         * seem to have problem with that, so this should automatically fix command
         * execution there */
        if (text.startsWith("/"))
        {
            text = text.substring(1);
        }

        if (!text.contains("${"))
        {
            return text;
        }

        return REWRITER.set(this).rewrite(text);
    }

    public PlayerEntity getPlayer()
    {
        if (this.subject instanceof PlayerEntity)
        {
            return (PlayerEntity) this.subject;
        }
        else if (this.object instanceof PlayerEntity)
        {
            return (PlayerEntity) this.object;
        }

        return null;
    }

    public EntityNpc getNpc()
    {
        if (this.subject instanceof EntityNpc)
        {
            return (EntityNpc) this.subject;
        }
        else if (this.object instanceof EntityNpc)
        {
            return (EntityNpc) this.object;
        }

        return null;
    }

    public Set<String> getKeys()
    {
        this.ensureSetup();

        return this.values.keySet();
    }

    public ServerCommandSource getSender()
    {
        if (Mappet.eventUseServerForCommands.get())
        {
            return this.server.getCommandSource();
        }

        if (this.sender == null)
        {
            this.sender = new TriggerSender();
        }

        if (this.subject == null)
        {
            this.sender.set(this.server, this.world, this.pos);
        }
        else
        {
            this.sender.set(this.subject);
        }

        return this.sender.getSource();
    }

    public DataContext copy()
    {
        DataContext context = new DataContext(this.server);

        context.subject = this.subject;
        context.object = this.object;
        context.projectile = this.projectile;
        context.eventState = this.eventState;
        context.pos = this.pos;
        context.world = this.world;
        context.values.putAll(this.values);
        context.setup = this.setup;

        return context;
    }
}
