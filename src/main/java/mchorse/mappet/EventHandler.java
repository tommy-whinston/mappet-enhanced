package mchorse.mappet;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import mchorse.mappet.api.huds.HUDScene;
import mchorse.mappet.api.integration.GlobalTriggers;
import mchorse.mappet.api.states.States;
import mchorse.mappet.api.scripts.code.entities.ScriptEntity;
import mchorse.mappet.api.scripts.code.entities.ScriptEntityItem;
import mchorse.mappet.api.scripts.code.entities.ScriptPlayer;
import mchorse.mappet.api.scripts.code.entities.ai.repeatingCommand.EntityAIRepeatingCommand;
import mchorse.mappet.api.scripts.code.entities.ai.repeatingCommand.RepeatingCommandDataStorage;
import mchorse.mappet.api.scripts.code.entities.ai.rotations.EntityAIRotations;
import mchorse.mappet.api.scripts.code.entities.ai.rotations.RotationDataStorage;
import mchorse.mappet.api.scripts.code.items.ScriptInventory;
import mchorse.mappet.api.scripts.code.items.ScriptItemStack;
import mchorse.mappet.api.scripts.code.nbt.ScriptNBTCompound;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.api.utils.IExecutable;
import mchorse.mappet.blocks.FacadeBlockSupport;
import mchorse.mappet.blocks.IFacadeBlock;
import mchorse.mappet.tile.TileFacade;
import mchorse.mappet.capabilities.character.Character;
import mchorse.mappet.capabilities.character.CharacterProvider;
import mchorse.mappet.capabilities.character.ICharacter;
import mchorse.mappet.client.KeyboardHandler;
import mchorse.mappet.client.RenderingHandler;
import mchorse.mappet.client.SoundPack;
import mchorse.mappet.commands.data.CommandDataClear;
import mchorse.mappet.entities.EntityNpc;
import mchorse.mappet.entities.utils.MappetNpcRespawnManager;
import mchorse.mappet.events.StateChangedEvent;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.events.PacketEventHotkeys;
import mchorse.mappet.network.common.huds.PacketHUDScene;
import mchorse.mappet.network.common.npc.PacketNpcJump;
import mchorse.mappet.network.common.scripts.PacketClick;
import mchorse.mappet.utils.RunnableExecutionFork;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.Items;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import mchorse.mappet.compat.events.legacy.LegacyEvents.*;
import mchorse.mappet.compat.events.Event;
import mchorse.mappet.compat.events.EventPriority;
import mchorse.mappet.compat.events.SubscribeEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.reflections.Reflections;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class EventHandler
{
    /**
     * Resource location for cosmetic capability
     */
    public static final Identifier CAPABILITY = new Identifier(Mappet.MOD_ID, "character");

    private static Boolean isMohist;


    /**
     * Delayed executions
     */
    private List<IExecutable> executables = new ArrayList<IExecutable>();

    /** Deduplicates Fabric interaction callbacks that can arrive twice in one tick. */
    private final Map<String, Long> interactionTicks = new HashMap<String, Long>();

    /**
     * Second executables list to avoid concurrent modification
     * exceptions when adding consequent delayed executions
     */
    private List<IExecutable> secondList = new ArrayList<IExecutable>();

    /**
     * Server data context which is used by server tick global trigger
     */
    private DataContext context;

    /**
     * Set that keeps track of players that just joined (it is needed to avoid
     * triggering the player respawn trigger when player logs in)
     */
    private Set<UUID> loggedInPlayers = new HashSet<UUID>();

    /**
     * Loaded entities whose persistent Mappet data contains a position or
     * rotation lock. The entity load/unload callbacks keep this set in sync,
     * so the server tick does not have to scan every entity in every world.
     */
    private final Set<Entity> lockedEntities = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<Entity, Boolean>());

    private static Set<Class<? extends Event>> registeredEvents = new HashSet<>();
    private static boolean registeredEventsScanned = false;

    private int skinCounter;

    private static boolean isMohist()
    {
        if (isMohist != null)
        {
            return isMohist;
        }

        try
        {
            Class.forName("com.mohistmc.MohistMC");

            isMohist = true;
        }
        catch (Exception e)
        {
            isMohist = false;
        }

        return isMohist;
    }

    public List<String> getIds()
    {
        List<String> ids = new ArrayList<String>();

        for (IExecutable executable : this.executables)
        {
            ids.add(executable.getId());
        }

        return Lists.newArrayList(Sets.newLinkedHashSet(ids));
    }

    public void addExecutables(List<IExecutable> executionForks)
    {
        this.executables.addAll(executionForks);
    }

    public void addExecutable(IExecutable executable)
    {
        this.executables.add(executable);
    }

    public int removeExecutables(String id)
    {
        int size = this.executables.size();

        this.executables.removeIf((e) -> e.getId().equals(id));

        return size - this.executables.size();
    }

    public void reset()
    {
        this.executables.clear();
        this.secondList.clear();
        this.interactionTicks.clear();
        this.context = null;
    }

    public void trigger(Event event, Trigger trigger, DataContext context)
    {
        context.getValues().put("event", event);

        trigger.trigger(context);

        if (event.isCancelable() && context.isCanceled())
        {
            if (event instanceof LivingEquipmentChangeEvent || event instanceof TickEvent.PlayerTickEvent)
            {
                return; //otherwise game crashes
            }
            event.setCanceled(true);
        }
    }

    /* Universal forge event handler */
    @SubscribeEvent
    public void onAnyEvent(Event event)
    {
        MinecraftServer server = Mappet.server;

        if (server == null || Mappet.settings == null)
        {
            return;
        }

        if (!Mappet.enableForgeTriggers.get())
        {
            return;
        }

        if (event instanceof TickEvent && ((TickEvent) event).side == Side.CLIENT)
        {
            return;
        }

        if (event instanceof EntityEvent && (((EntityEvent) event).getEntity() == null || ((EntityEvent) event).getEntity().getWorld().isClient))
        {
            return;
        }

        if (event instanceof WorldEvent && ((WorldEvent) event).getWorld().isClient)
        {
            return;
        }


        String name = getEventClassName(event.getClass());
        Trigger trigger = Mappet.settings.registeredForgeTriggers.get(name);

        if (trigger == null || trigger.isEmpty())
        {
            return;
        }

        this.trigger(event, trigger, DataContext.fromEvent(event, server));
    }

    public static String getEventClassName(Class<? extends Event> clazz)
    {
        return clazz.getName().replace("$", ".");
    }

    public static Set<Class<? extends Event>> getRegisteredEvents()
    {
        if (Mappet.enableForgeTriggers.get() && !registeredEventsScanned)
        {
            Reflections reflections = new Reflections();
            registeredEvents = reflections.getSubTypesOf(Event.class).stream()
                    .filter(clazz -> !(FMLNetworkEvent.class.isAssignableFrom(clazz)))
                    .filter(clazz -> clazz != Event.class)
                    .filter(clazz -> clazz != CommandEvent.class)
                    .filter(clazz -> !(TextureStitchEvent.class.isAssignableFrom(clazz)))
                    .collect(Collectors.toSet());

            registeredEventsScanned = true;
        }

        return registeredEvents;
    }

    /* Server trigger handlers */

    @SubscribeEvent
    public void onPlayerChat(ServerChatEvent event)
    {
        if (!Mappet.settings.playerChat.isEmpty())
        {
            DataContext context = new DataContext(event.getPlayer())
                    .set("message", event.getMessage());

            this.trigger(event, Mappet.settings.playerChat, context);
        }
    }

    @SubscribeEvent
    public void onPlayerBreakBlock(BlockEvent.BreakEvent event)
    {
        BlockState state = event.getState();

        if (!Mappet.settings.blockBreak.isEmpty())
        {
            DataContext context = new DataContext(event.getPlayer())
                    .set("block", net.minecraft.registry.Registries.BLOCK.getId(state.getBlock()).toString())
                    .set("meta", state.getBlock().getStateManager().getStates().indexOf(state))
                    .set("x", event.getPos().getX())
                    .set("y", event.getPos().getY())
                    .set("z", event.getPos().getZ());

            if (event.getBlockEntity() != null)
            {
                NbtCompound nbt = event.getBlockEntity().createNbt();

                if (nbt != null)
                {
                    context.getValues().put("nbt", new ScriptNBTCompound(nbt.copy()));
                }
            }

            this.trigger(event, Mappet.settings.blockBreak, context);
        }

        if (!event.isCanceled() && state.getBlock() instanceof IFacadeBlock
            && event.getBlockEntity() instanceof TileFacade tile)
        {
            FacadeBlockSupport.fireEvent(tile.triggerBreak, event.getWorld(), event.getPos(), event.getPlayer(),
                Hand.MAIN_HAND, null, state);
        }
    }

    @SubscribeEvent
    public void onPlayerPlaceBlock(BlockEvent.PlaceEvent event)
    {
        if (!Mappet.settings.blockPlace.isEmpty())
        {
            BlockState state = event.getPlacedBlock();
            DataContext context = new DataContext(event.getPlayer())
                    .set("block", net.minecraft.registry.Registries.BLOCK.getId(state.getBlock()).toString())
                    .set("meta", state.getBlock().getStateManager().getStates().indexOf(state))
                    .set("x", event.getPos().getX())
                    .set("y", event.getPos().getY())
                    .set("z", event.getPos().getZ());

            this.trigger(event, Mappet.settings.blockPlace, context);
        }
    }

    @SubscribeEvent
    public void onEntityHurt(LivingDamageEvent event)
    {
        DamageSource source = event.getSource();
        LivingEntity attacker = source.getAttacker() instanceof LivingEntity ? (LivingEntity) source.getAttacker() : null;

        //potential compability with zettasword
        if (
                Mappet.settings == null ||
                Mappet.settings.entityDamaged == null ||
                Mappet.settings.entityDamaged.isEmpty()
        )
        {
            return;
        }

        DataContext context = new DataContext(event.getMobEntity(), source.getAttacker())
                .set("damage", event.getAmount());
        context.getValues().put("damageType", source.getName());
        context.getValues().put("attacker", ScriptEntity.create(attacker));

        this.trigger(event, Mappet.settings.entityDamaged, context);
    }

    @SubscribeEvent
    public void onEntityAttacked(LivingAttackEvent event)
    {
        DamageSource source = event.getSource();

        //potential compability with zettasword
        if (
                event.getEntity() == null ||
                event.getEntity().getWorld().isClient ||
                source.getAttacker() == null ||
                Mappet.settings == null ||
                Mappet.settings.entityAttacked == null ||
                Mappet.settings.entityAttacked.isEmpty()
        )
        {
            return;
        }

        DataContext context = new DataContext(event.getMobEntity(), source.getAttacker())
                .set("damage", event.getAmount());
        context.getValues().put("damageType", source.getName());

        this.trigger(event, Mappet.settings.entityAttacked, context);
    }

    @SubscribeEvent
    public void onPlayerOpenOrCloseContainer(PlayerContainerEvent event)
    {
        Trigger trigger = (event instanceof PlayerContainerEvent.Close) ? Mappet.settings.playerCloseContainer : Mappet.settings.playerOpenContainer;


        if (trigger.isEmpty())
        {
            return;
        }

        Inventory container = event.getContainer();
        DataContext context = new DataContext(event.getPlayerEntity());
        Inventory inventory = container;

        if (container instanceof BlockEntity blockEntity)
        {
            BlockPos pos = blockEntity.getPos();
            context.set("x", pos.getX());
            context.set("y", pos.getY());
            context.set("z", pos.getZ());
        }

        if (inventory != null)
        {
            context.getValues().put("inventory", new ScriptInventory(inventory));
        }

        trigger.trigger(context);
    }

    @SubscribeEvent
    @Environment(EnvType.CLIENT)
    public void onPlayerLeftClickEmpty(PlayerInteractEvent.LeftClickEmpty event)
    {
        if (!event.getPlayerEntity().getWorld().isClient)
        {
            return;
        }

        Dispatcher.sendToServer(new PacketClick(Hand.MAIN_HAND));
    }

    @SubscribeEvent
    @Environment(EnvType.CLIENT)
    public void onPlayerRightClickEmpty(PlayerInteractEvent.RightClickEmpty event)
    {
        if (!event.getPlayerEntity().getWorld().isClient || event.getHand() == Hand.OFF_HAND)
        {
            return;
        }

        Dispatcher.sendToServer(new PacketClick(Hand.OFF_HAND));
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onPlayerRightClickItem(PlayerInteractEvent.RightClickItem event)
    {
        PlayerEntity player = event.getPlayerEntity();

        if (player.getWorld().isClient || Mappet.settings.playerItemInteract.isEmpty())
        {
            return;
        }

        DataContext context = new DataContext(player)
                .set("x", event.getPos().getX())
                .set("y", event.getPos().getY())
                .set("z", event.getPos().getZ())
                .set("hand", event.getHand() == Hand.MAIN_HAND ? "main" : "off");

        this.trigger(event, Mappet.settings.playerItemInteract, context);
    }

    @SubscribeEvent
    public void onPlayerLeftClick(PlayerInteractEvent.LeftClickBlock event)
    {
        PlayerEntity player = event.getPlayerEntity();

        if (player.getWorld().isClient)
        {
            return;
        }

        BlockState clicked = player.getWorld().getBlockState(event.getPos());

        if (event.getHand() == Hand.MAIN_HAND && clicked.getBlock() instanceof IFacadeBlock
            && player.getWorld().getBlockEntity(event.getPos()) instanceof TileFacade tile)
        {
            FacadeBlockSupport.fireEvent(tile.triggerClick, player.getWorld(), event.getPos(), player,
                event.getHand(), null, clicked);
        }

        if (Mappet.settings.blockClick.isEmpty())
        {
            return;
        }

        DataContext context = new DataContext(player)
                .set("x", event.getPos().getX())
                .set("y", event.getPos().getY())
                .set("z", event.getPos().getZ())
                .set("hand", event.getHand() == Hand.MAIN_HAND ? "main" : "off");

        this.trigger(event, Mappet.settings.blockClick, context);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onPlayerRightClickBlock(PlayerInteractEvent.RightClickBlock event)
    {
        PlayerEntity player = event.getPlayerEntity();

        /* Fabric calls UseBlock once for each hand when the first call passes. Forge
         * 1.12 exposed the interaction once to this global trigger. */
        if (player.getWorld().isClient || event.getHand() == Hand.OFF_HAND || Mappet.settings.blockInteract.isEmpty())
        {
            return;
        }

        BlockState state = event.getWorld().getBlockState(event.getPos());
        DataContext context = new DataContext(player)
                .set("block", net.minecraft.registry.Registries.BLOCK.getId(state.getBlock()).toString())
                .set("meta", state.getBlock().getStateManager().getStates().indexOf(state))
                .set("x", event.getPos().getX())
                .set("y", event.getPos().getY())
                .set("z", event.getPos().getZ())
                .set("hand", event.getHand() == Hand.MAIN_HAND ? "main" : "off");

        this.trigger(event, Mappet.settings.blockInteract, context);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onPlayerInteractWithEntity(PlayerInteractEvent.EntityInteract event)
    {
        PlayerEntity player = event.getPlayerEntity();

        if (player.getWorld().isClient || event.getHand() == Hand.OFF_HAND ||
            this.isDuplicateInteraction("interact", player, event.getTarget()) ||
            Mappet.settings.playerEntityInteract.isEmpty())
        {
            return;
        }

        DataContext context = new DataContext(player, event.getTarget())
                .set("hand", event.getHand() == Hand.MAIN_HAND ? "main" : "off");

        this.trigger(event, Mappet.settings.playerEntityInteract, context);
    }

    /* Other cool stuff */

    /**
     * Attach player capabilities
     */
    @SubscribeEvent
    public void attachPlayerCapability(AttachCapabilitiesEvent<Entity> event)
    {
        if (event.getObject() instanceof PlayerEntity)
        {
            event.addCapability(CAPABILITY, new CharacterProvider());
        }
    }

    @SubscribeEvent
    @Environment(EnvType.CLIENT)
    public void onPlayerClientLogsIn(PlayerEvent.PlayerLoggedInEvent event)
    {
        ServerPlayerEntity player = (ServerPlayerEntity) event.player;

        // play sounds for the player if he has config "reload all sounds on log in" set to true
        if (Mappet.loadCustomSoundsOnLogin.get())
        {
            IScriptPlayer scriptPlayer = new ScriptPlayer(player);
            for (String sound : SoundPack.getCustomSoundEvents())
            {
                scriptPlayer.playStaticSound(sound, 0.000000001f, 1);
                CommonProxy.eventHandler.addExecutable(new RunnableExecutionFork(1, () ->
                {
                    scriptPlayer.stopSound(sound);
                }));
            }
        }
    }

    @SubscribeEvent
    public void onPlayerLogsIn(PlayerEvent.PlayerLoggedInEvent event)
    {
        ServerPlayerEntity player = (ServerPlayerEntity) event.player;
        ICharacter character = Character.get(player);
        Instant lastClear = Mappet.data.getLastClear();

        if (character != null)
        {
            if (character.getLastClear().isBefore(lastClear))
            {
                CommandDataClear.clear(player, Mappet.data.getLastInventory());

                character.updateLastClear(lastClear);
            }

            this.syncData(player, character);
        }
        /// restore the displayed HUDs
        Map<String, List<HUDScene>> displayedHUDs = character == null ? java.util.Collections.emptyMap() : character.getDisplayedHUDs();
        for (Map.Entry<String, List<HUDScene>> entry : displayedHUDs.entrySet())
        {
            String id = entry.getKey();
            List<HUDScene> scenes = entry.getValue();

            for (HUDScene scene : scenes)
            {
                // Send the PacketHUDScene for each HUDScene
                Dispatcher.sendTo(new PacketHUDScene(id, scene.serializeNBT()), player);
            }
        }

        // display present global HUDs player on any player that has a global HUD in his displayed HUDs scenes list
        for (ServerPlayerEntity p : Mappet.server.getPlayerManager().getPlayerList())
        {
            ICharacter c = Character.get(p);
            if (c != null)
            {
                Map<String, List<HUDScene>> displayed = c.getDisplayedHUDs();
                for (Map.Entry<String, List<HUDScene>> entry : displayed.entrySet())
                {
                    String id = entry.getKey();
                    List<HUDScene> scenes = entry.getValue();

                    for (HUDScene scene : scenes)
                    {
                        if (scene.global)
                        {
                            Dispatcher.sendTo(new PacketHUDScene(id, scene.serializeNBT()), player);
                        }
                    }
                }
            }
        }

        mchorse.mappet.api.scripts.code.bossbar.BossBarManager.onPlayerJoin(player.server, player);

        if (!Mappet.settings.playerLogIn.isEmpty())
        {
            DataContext context = new DataContext(event.player);

            Mappet.settings.playerLogIn.trigger(context);
        }

        this.loggedInPlayers.add(player.getUuid());
    }

    @SubscribeEvent
    public void onPlayerLogsOut(PlayerEvent.PlayerLoggedOutEvent event)
    {
        if (!Mappet.settings.playerLogOut.isEmpty())
        {
            DataContext context = new DataContext(event.player);

            Mappet.settings.playerLogOut.trigger(context);
        }

        this.loggedInPlayers.remove(event.player.getUuid());
    }

    /**
     * Copy data from dead player (or player returning from end) to the new player
     */
    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event)
    {
        PlayerEntity player = event.getPlayerEntity();
        ICharacter character = Character.get(player);
        ICharacter oldCharacter = Character.get(event.getOriginal());

        if (!isMohist())
        {
            character.copy(oldCharacter, player);
        }
    }

    @SubscribeEvent
    public void onPlayerSpawn(PlayerEvent.PlayerRespawnEvent event)
    {
        if (!event.player.getWorld().isClient)
        {
            ServerPlayerEntity player = (ServerPlayerEntity) event.player;
            ICharacter character = Character.get(player);

            this.syncData(player, character);

            if (this.loggedInPlayers.contains(player.getUuid()) && !Mappet.settings.playerRespawn.isEmpty())
            {
                Mappet.settings.playerRespawn.trigger(new DataContext(player));
            }
        }
    }

    private void syncData(ServerPlayerEntity player, ICharacter character)
    {

        if (!Mappet.settings.hotkeys.hotkeys.isEmpty())
        {
            Dispatcher.sendTo(new PacketEventHotkeys(Mappet.settings), player);
        }
    }

    @SubscribeEvent
    public void onPlayerPickUp(ItemEntityPickupEvent event)
    {

        if (!Mappet.settings.playerItemPickup.isEmpty())
        {
            DataContext context = new DataContext(event.getPlayerEntity());

            context.getValues().put("item", ScriptItemStack.create(event.getItem().getStack()));
            context.getValues().put("entityItem", ScriptEntityItem.create(event.getItem()));
            this.trigger(event, Mappet.settings.playerItemPickup, context);
        }
    }

    @SubscribeEvent
    public void onPlayerToss(ItemTossEvent event)
    {
        if (event.getPlayer().getWorld().isClient)
        {
            return;
        }

        if (!Mappet.settings.playerItemToss.isEmpty())
        {
            DataContext context = new DataContext(event.getPlayer());

            context.getValues().put("entityItem", ScriptEntityItem.create(event.getItemEntity()));
            this.trigger(event, Mappet.settings.playerItemToss, context);
        }
    }

    public void onPlayerChangeDimension(ServerPlayerEntity player, ServerWorld origin, ServerWorld destination)
    {
        if (Mappet.settings == null || Mappet.settings.playerDimensionChange.isEmpty())
        {
            return;
        }

        DataContext context = new DataContext(player)
                .set("dimension", destination.getRegistryKey().getValue().toString())
                .set("from", origin.getRegistryKey().getValue().toString());

        Mappet.settings.playerDimensionChange.trigger(context);
    }

    public void onEntityChangeDimension(Entity original, Entity entity, ServerWorld origin, ServerWorld destination)
    {
        if (Mappet.settings == null || Mappet.settings.entityDimensionChange.isEmpty() || entity == null || entity instanceof ServerPlayerEntity)
        {
            return;
        }

        DataContext context = new DataContext(entity)
                .set("dimension", destination.getRegistryKey().getValue().toString())
                .set("from", origin.getRegistryKey().getValue().toString());

        Mappet.settings.entityDimensionChange.trigger(context);
    }

    public void onServerStopping(MinecraftServer server)
    {
        if (Mappet.settings == null || Mappet.settings.serverStop.isEmpty())
        {
            return;
        }

        Mappet.settings.serverStop.trigger(new DataContext(server));
    }

    public void onWorldLoad(ServerWorld world)
    {
        if (Mappet.settings == null || Mappet.settings.worldLoad.isEmpty())
        {
            return;
        }

        Mappet.settings.worldLoad.trigger(new DataContext(world).set("dimension", world.getRegistryKey().getValue().toString()));
    }

    public void onWorldUnload(ServerWorld world)
    {
        if (Mappet.settings == null || Mappet.settings.worldUnload.isEmpty())
        {
            return;
        }

        Mappet.settings.worldUnload.trigger(new DataContext(world).set("dimension", world.getRegistryKey().getValue().toString()));
    }

    public void onPlayerUseItemStart(LivingEntityUseItemEvent.Start event)
    {
        this.onPlayerUseItem(event, Mappet.settings == null ? null : Mappet.settings.playerUseItem);
    }

    public void onPlayerUseItemStop(LivingEntityUseItemEvent.Stop event)
    {
        this.onPlayerUseItem(event, Mappet.settings == null ? null : Mappet.settings.playerStopUseItem);
    }

    public void onPlayerUseItemFinish(LivingEntityUseItemEvent.Finish event)
    {
        this.onPlayerUseItem(event, Mappet.settings == null ? null : Mappet.settings.playerFinishUseItem);
    }

    private void onPlayerUseItem(LivingEntityUseItemEvent event, Trigger trigger)
    {
        if (trigger == null || trigger.isEmpty() || !(event.getEntity() instanceof ServerPlayerEntity player))
        {
            return;
        }

        ItemStack stack = event.getItem();

        if (stack.isEmpty())
        {
            return;
        }

        DataContext context = new DataContext(player)
                .set("item", net.minecraft.registry.Registries.ITEM.getId(stack.getItem()).toString())
                .set("count", stack.getCount())
                .set("duration", event.getDuration());

        this.trigger(event, trigger, context);
    }

    @SubscribeEvent
    public void onMobKilled(LivingDeathEvent event)
    {
        if (event.getEntity().getWorld().isClient || Mappet.settings == null)
        {
            return;
        }

        Entity source = event.getSource().getAttacker();
        String damageType = event.getSource().getName();

        /* Player deaths are handled before death in ServerPlayerEntityDeathMixin. */
        if (!(event.getEntity() instanceof PlayerEntity) && !Mappet.settings.entityDeath.isEmpty())
        {
            DataContext context = new DataContext(event.getMobEntity(), source);

            context.getValues().put("damageType", damageType);

            if (source != null)
            {
                context.getValues().put("killer", ScriptEntity.create(source));
            }

            Entity thrower = null;

            if (source instanceof ProjectileEntity)
            {
                thrower = ((ProjectileEntity) source).getOwner();
            }

            if (thrower != null)
            {
                context.getValues().put("thrower", ScriptEntity.create(thrower));
            }

            this.trigger(event, Mappet.settings.entityDeath, context);
        }

        Entity attacker = source;

        if (attacker instanceof ProjectileEntity projectile && projectile.getOwner() != null)
        {
            attacker = projectile.getOwner();
        }

        if (attacker instanceof ServerPlayerEntity killer && attacker != event.getEntity() && !Mappet.settings.playerKillEntity.isEmpty())
        {
            Entity victim = event.getEntity();
            DataContext context = new DataContext(killer, victim);

            context.getValues().put("damageType", damageType);
            Mappet.settings.playerKillEntity.trigger(context);
        }
    }

    @SubscribeEvent
    public void onEntityJoinWorld(EntityJoinWorldEvent event)
    {
        this.updateEntityLockRegistration(event.getEntity());

        if (event.getEntity() instanceof MobEntity)
        {
            // Handle load AI rotation data
            MobEntity entityLiving = (MobEntity) event.getEntity();
            RotationDataStorage rotationDataStorage = RotationDataStorage.getRotationDataStorage(event.getWorld());
            RotationDataStorage.RotationData rotationData = rotationDataStorage.getRotationData(entityLiving.getUuid());
            if (rotationData != null)
            {
                float yaw = rotationData.yaw;
                float pitch = rotationData.pitch;
                float yawHead = rotationData.yawHead;
                mchorse.mappet.compat.EntityGoals.goals(entityLiving).add(0, new EntityAIRotations(entityLiving, yaw, pitch, yawHead, 1.0F));
            }

            // Handle load AI repeating command data
            RepeatingCommandDataStorage repeatingCommandDataStorage = RepeatingCommandDataStorage.getRepeatingCommandDataStorage(event.getWorld());
            List<RepeatingCommandDataStorage.RepeatingCommandData> repeatingCommandDataList = repeatingCommandDataStorage.getRepeatingCommandData(entityLiving.getUuid());
            if (repeatingCommandDataList != null)
            {
                for (RepeatingCommandDataStorage.RepeatingCommandData repeatingCommandData : repeatingCommandDataList)
                {
                    String command = repeatingCommandData.command;
                    int frequency = repeatingCommandData.frequency;
                    mchorse.mappet.compat.EntityGoals.goals(entityLiving).add(10, new EntityAIRepeatingCommand(entityLiving, command, frequency));
                }
            }

            mchorse.mappet.api.scripts.code.entities.ai.PatrolDataStorage.restorePatrol(entityLiving);
        }
    }

    /**
     * Registers or unregisters a loaded entity according to its persistent
     * lock flags. Public so ScriptEntity can update the index immediately when
     * a script locks or unlocks an entity.
     */
    public void updateEntityLockRegistration(Entity entity)
    {
        if (entity == null || entity.getWorld().isClient)
        {
            return;
        }

        net.minecraft.nbt.NbtCompound data = mchorse.mappet.compat.EntityData.get(entity);

        if (data.getBoolean("positionLocked") || data.getBoolean("rotationLocked"))
        {
            this.lockedEntities.add(entity);
        }
        else
        {
            this.lockedEntities.remove(entity);
        }
    }

    public void unregisterLockedEntity(Entity entity)
    {
        if (entity != null)
        {
            this.lockedEntities.remove(entity);
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event)
    {
        if (event.phase == TickEvent.Phase.START)
        {
            return;
        }

        GlobalTriggers.ensureRegistered();

        // Lock only entities registered by lock/unlock and load/unload events.
        Iterator<Entity> lockedIterator = this.lockedEntities.iterator();

        while (lockedIterator.hasNext())
        {
            Entity entity = lockedIterator.next();

            if (entity == null || entity.isRemoved() || entity.getWorld().isClient)
            {
                lockedIterator.remove();
                continue;
            }

            net.minecraft.nbt.NbtCompound data = mchorse.mappet.compat.EntityData.get(entity);
            boolean positionLocked = data.getBoolean("positionLocked");
            boolean rotationLocked = data.getBoolean("rotationLocked");

            if (!positionLocked && !rotationLocked)
            {
                lockedIterator.remove();
                continue;
            }

            IScriptEntity scriptEntity = ScriptEntity.create(entity);

            if (positionLocked)
            {
                scriptEntity.setPosition(data.getDouble("lockX"), data.getDouble("lockY"), data.getDouble("lockZ"));
                scriptEntity.setMotion(0.0, 0.0, 0.0);
            }

            if (rotationLocked)
            {
                scriptEntity.setRotations(data.getFloat("lockPitch"), data.getFloat("lockYaw"), data.getFloat("lockYawHead"));
            }
        }


        /* This block of code might be a bit confusing, but essentially
         * what it does is prevents concurrent modification when timer nodes
         * add consequent execution forks, this way I can reliably keep track
         * of order of both the old executions which are not yet executed and
         * of new forks that were added by new timer nodes */
        if (!this.executables.isEmpty())
        {
            /* Copy original event forks to another list and clear them
             * to be ready for new forks */
            this.secondList.addAll(this.executables);
            this.executables.clear();

            /* Execute event forks (and remove those which were finished) */
            this.secondList.removeIf(IExecutable::update);

            /* Add back to the original list the remaining forks and
             * new forks that were added by consequent timer nodes */
            this.secondList.addAll(this.executables);
            this.executables.clear();
            this.executables.addAll(this.secondList);
            this.secondList.clear();
        }

        /* Execute a server tick trigger */
        if (!Mappet.settings.serverTick.isEmpty())
        {
            if (this.context == null)
            {
                this.context = new DataContext(Mappet.server);
            }

            Mappet.settings.serverTick.trigger(this.context);
            this.context.cancel(false);
        }

        Character.flushAllHUDMorphs();
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event)
    {
        if (event.phase == TickEvent.Phase.START)
        {
            return;
        }

        ICharacter character = Character.get(event.player);

        if (character != null && !event.player.getWorld().isClient)
        {
            character.getPositionCache().updatePlayer(event.player);
            ((Character) character).updateDisplayedHUDsList();
        }

        if (character != null && !event.player.getWorld().isClient && Mappet.settings != null)
        {
            Character data = (Character) character;
            int food = event.player.getHungerManager().getFoodLevel();

            if (data.lastFoodLevel >= 0 && food != data.lastFoodLevel && !Mappet.settings.playerFoodChange.isEmpty())
            {
                DataContext context = new DataContext(event.player)
                        .set("food", food)
                        .set("previous", data.lastFoodLevel)
                        .set("saturation", event.player.getHungerManager().getSaturationLevel());

                Mappet.settings.playerFoodChange.trigger(context);
            }

            data.lastFoodLevel = food;

            int level = event.player.experienceLevel;

            if (data.lastExperienceLevel >= 0 && level != data.lastExperienceLevel && !Mappet.settings.playerLevelChange.isEmpty())
            {
                DataContext context = new DataContext(event.player)
                        .set("level", level)
                        .set("previous", data.lastExperienceLevel);

                Mappet.settings.playerLevelChange.trigger(context);
            }

            data.lastExperienceLevel = level;

            float health = event.player.getHealth();
            int experience = event.player.totalExperience;
            boolean sneaking = event.player.isSneaking();
            boolean sprinting = event.player.isSprinting();
            boolean fallFlying = event.player.isFallFlying();
            boolean swimming = event.player.isSwimming();

            if (data.stateTracked)
            {
                if (health != data.lastHealth && !Mappet.settings.playerHealthChange.isEmpty())
                {
                    DataContext context = new DataContext(event.player)
                            .set("health", health)
                            .set("previous", data.lastHealth)
                            .set("change", health - data.lastHealth);

                    Mappet.settings.playerHealthChange.trigger(context);
                }

                if (experience != data.lastTotalExperience && !Mappet.settings.playerXpChange.isEmpty())
                {
                    DataContext context = new DataContext(event.player)
                            .set("experience", experience)
                            .set("level", event.player.experienceLevel)
                            .set("previous", data.lastTotalExperience);

                    Mappet.settings.playerXpChange.trigger(context);
                }

                if (sneaking != data.lastSneaking && !Mappet.settings.playerSneak.isEmpty())
                {
                    Mappet.settings.playerSneak.trigger(new DataContext(event.player).set("sneaking", sneaking ? 1 : 0));
                }

                if (sprinting != data.lastSprinting && !Mappet.settings.playerSprint.isEmpty())
                {
                    Mappet.settings.playerSprint.trigger(new DataContext(event.player).set("sprinting", sprinting ? 1 : 0));
                }

                if (fallFlying != data.lastFallFlying && !Mappet.settings.playerElytra.isEmpty())
                {
                    Mappet.settings.playerElytra.trigger(new DataContext(event.player).set("flying", fallFlying ? 1 : 0));
                }

                if (swimming != data.lastSwimming && !Mappet.settings.playerSwim.isEmpty())
                {
                    Mappet.settings.playerSwim.trigger(new DataContext(event.player).set("swimming", swimming ? 1 : 0));
                }
            }

            data.stateTracked = true;
            data.lastHealth = health;
            data.lastTotalExperience = experience;
            data.lastSneaking = sneaking;
            data.lastSprinting = sprinting;
            data.lastFallFlying = fallFlying;
            data.lastSwimming = swimming;
        }

        if (!event.player.getWorld().isClient && Mappet.settings != null && !Mappet.settings.playerTick.isEmpty())
        {
            Mappet.settings.playerTick.trigger(new DataContext(event.player));
        }

        if (event.player.getWorld().isClient && event.player == MinecraftClient.getInstance().player)
        {
            this.onPlayerTickClient(event);
        }
    }

    @Environment(EnvType.CLIENT)
    private void onPlayerTickClient(TickEvent.PlayerTickEvent event)
    {
        RenderingHandler.update();

        KeyboardHandler.updateHeldKeys();
    }

    @Environment(EnvType.CLIENT)
    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event)
    {
        if (event.phase == TickEvent.Phase.START)
        {
            if (this.skinCounter >= 50)
            {
                this.updateSkins();

                this.skinCounter = 0;
            }

            this.skinCounter += 1;
        }
    }

    @Environment(EnvType.CLIENT)
    private void updateSkins()
    {
        /* The 1.20 skin provider owns and refreshes its cache asynchronously. */
    }

    @SubscribeEvent
    public void onStateChange(StateChangedEvent event)
    {
        if (event.isClientSide() || Mappet.server == null || Mappet.settings == null)
        {
            return;
        }

        Trigger trigger = Mappet.settings.stateChanged;
        if (!trigger.isEmpty())
        {
            handleStateChangedEvent(event, trigger);
        }

        handleFactionChangedEvent(event);
        mchorse.mappet.api.misc.commands.CustomCommandNodes.refresh(Mappet.server);
    }

    private void handleFactionChangedEvent(StateChangedEvent event)
    {
        if (event.key == null || !event.key.startsWith(States.FACTIONS_PREFIX)
            || !GlobalTriggers.hasTrigger(GlobalTriggers.FACTION_CHANGED))
        {
            return;
        }

        String faction = event.key.substring(States.FACTIONS_PREFIX.length());

        if (event.isGlobal())
        {
            GlobalTriggers.fireFactionChanged(faction, event.previous, event.current, new DataContext(Mappet.server));

            return;
        }

        for (PlayerEntity player : Mappet.server.getPlayerManager().getPlayerList())
        {
            ICharacter character = Character.get(player);

            if (character != null && character.getStates() == event.states)
            {
                GlobalTriggers.fireFactionChanged(faction, event.previous, event.current, new DataContext(player));
            }
        }

        for (EntityNpc npc : this.getAllNpcs())
        {
            if (npc != null && npc.getStates() == event.states)
            {
                GlobalTriggers.fireFactionChanged(faction, event.previous, event.current, new DataContext(npc));
            }
        }
    }

    private void handleStateChangedEvent(StateChangedEvent event, Trigger trigger)
    {
        if (event.isGlobal())
        {
            handleGlobalStateChangedEvent(event, trigger);
        }
        else
        {
            handlePlayerStateChangedEvent(event, trigger);
            handleNpcStateChangedEvent(event, trigger);
        }
    }

    private void handleGlobalStateChangedEvent(StateChangedEvent event, Trigger trigger)
    {
        this.context = new DataContext(Mappet.server);

        setStateChangedEventValues(context, event);
        trigger.trigger(context);
    }

    private void handlePlayerStateChangedEvent(StateChangedEvent event, Trigger trigger)
    {
        for (PlayerEntity player : Mappet.server.getPlayerManager().getPlayerList())
        {
            ICharacter character = Character.get(player);
            if (character != null && character.getStates() == event.states)
            {
                this.context = new DataContext(player);

                setStateChangedEventValues(context, event);
                context.getValues().put("entity", ScriptEntity.create(player));
                trigger.trigger(context);
            }
        }
    }

    private void handleNpcStateChangedEvent(StateChangedEvent event, Trigger trigger)
    {
        for (EntityNpc npc : getAllNpcs())
        {
            if (npc != null && npc.getStates() == event.states)
            {
                this.context = new DataContext(npc);

                setStateChangedEventValues(context, event);
                context.getValues().put("entity", ScriptEntity.create(npc));
                trigger.trigger(context);
            }
        }
    }

    private void setStateChangedEventValues(DataContext context, StateChangedEvent event)
    {
        context.getValues().put("key", event.key);
        context.getValues().put("current", event.current);
        context.getValues().put("previous", event.previous);
    }

    private List<EntityNpc> getAllNpcs()
    {
        List<EntityNpc> npcs = new ArrayList<EntityNpc>();
        try
        {
            for (World world : Mappet.server.getWorlds())
            {
                ((ServerWorld) world).iterateEntities().forEach(entity -> {
                    if (entity instanceof EntityNpc npc) npcs.add(npc);
                });
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
        return npcs;
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event)
    {
        if (event.phase == TickEvent.Phase.START)
        {
            return;
        }

        MappetNpcRespawnManager respawnManager = MappetNpcRespawnManager.get(event.world);

        respawnManager.onTick();
    }

    @SubscribeEvent
    public void onLivingKnockBack(LivingKnockBackEvent event)
    {
        LivingEntity target = event.getMobEntity();
        Entity attacker = event.getMobEntity().getAttacker();

        if (target != null && mchorse.mappet.compat.EntityData.get(target).getBoolean("positionLocked"))
        {
            event.setCanceled(true);
        }

        if (target.getWorld().isClient || Mappet.settings.livingKnockBack.isEmpty())
        {
            return;
        }

        DataContext context = new DataContext(target, attacker)
                .set("strength", event.getStrength())
                .set("ratioX", event.getRatioX())
                .set("ratioZ", event.getRatioZ());
        context.getValues().put("attacker", ScriptEntity.create(attacker));

        this.trigger(event, Mappet.settings.livingKnockBack, context);
    }

    @SubscribeEvent
    public void onProjectileImpact(ProjectileImpactEvent event)
    {
        if (event.getEntity().getWorld().isClient || Mappet.settings == null)
        {
            return;
        }

        Entity hitEntity = event.getRayTraceResult() instanceof net.minecraft.util.hit.EntityHitResult hit ? hit.getEntity() : null;
        Entity thrower = event.getEntity() instanceof ProjectileEntity ? ((ProjectileEntity) event.getEntity()).getOwner() : null;
        Trigger trigger = Mappet.settings.projectileImpact;

        if (!trigger.isEmpty())
        {
            DataContext context = new DataContext(event.getEntity(), hitEntity);

            context.getValues().put("pos", new ScriptVector(event.getRayTraceResult().getPos()));
            context.getValues().put("projectile", ScriptEntity.create(event.getEntity()));

            if (hitEntity != null && !context.getValues().containsKey("entity"))
            {
                context.getValues().put("entity", ScriptEntity.create(hitEntity));
            }

            if (thrower != null)
            {
                context.getValues().put("thrower", ScriptEntity.create(thrower));
            }

            this.trigger(event, trigger, context);
        }

        if (thrower instanceof ServerPlayerEntity player && !Mappet.settings.playerProjectileHit.isEmpty())
        {
            DataContext context = new DataContext(player, hitEntity);

            context.getValues().put("pos", new ScriptVector(event.getRayTraceResult().getPos()));
            context.getValues().put("projectile", ScriptEntity.create(event.getEntity()));

            this.trigger(event, Mappet.settings.playerProjectileHit, context);
        }
    }

    @SubscribeEvent
    public void onLivingEquipmentChange(LivingEquipmentChangeEvent event)
    {
        if (event.getEntity().getWorld().isClient || Mappet.settings == null)
        {
            return;
        }

        Trigger trigger = Mappet.settings.onLivingEquipmentChange;

        if (!trigger.isEmpty())
        {
            DataContext context = new DataContext(event.getEntity());

            context.getValues().put("item", ScriptItemStack.create(event.getTo()));

            context.getValues().put("previous", ScriptItemStack.create(event.getFrom()));

            if (event.getEntity() instanceof ServerPlayerEntity)
            {
                ScriptPlayer player = new ScriptPlayer((ServerPlayerEntity) event.getEntity());

                context.getValues().put("slot", player.getHotbarIndex());
            }
            else
            {
                context.getValues().put("slot", event.getSlot().getEntitySlotId());
            }

            this.trigger(event, trigger, context);
        }
    }

    @Environment(EnvType.CLIENT)
    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event)
    {
        if (MinecraftClient.getInstance().options.jumpKey.isPressed())
        {
            PlayerEntity player = MinecraftClient.getInstance().player;

            if (
                player.hasVehicle() &&
                player.getVehicle() instanceof EntityNpc && 
                ((EntityNpc) player.getVehicle()).getState().canBeSteered.get()
            ) {
                float jumpPower = ((EntityNpc) player.getVehicle()).getState().jumpPower.get();
              
                Dispatcher.sendToServer(new PacketNpcJump(player.getVehicle().getId(), jumpPower));
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onPlayerLeashEntity(PlayerInteractEvent.EntityInteract event)
    {
        PlayerEntity player = event.getPlayerEntity();
        ItemStack item = player.getStackInHand(event.getHand());

        // Check if the player is on the server, has a leash, and if there's an interaction event set
        if (player.getWorld().isClient || event.getHand() == Hand.OFF_HAND || item.getItem() != Items.LEAD ||
            this.isDuplicateInteraction("leash", player, event.getTarget()) ||
            Mappet.settings.playerEntityLeash.isEmpty())
        {
            return;
        }

        Entity target = event.getTarget();

        // Check if the target entity can be leashed
        if (!(target instanceof MobEntity) || ((MobEntity) target).isLeashed())
        {
            return;
        }

        DataContext context = new DataContext(player, target)
                .set("hand", event.getHand() == Hand.MAIN_HAND ? "main" : "off");

        this.trigger(event, Mappet.settings.playerEntityLeash, context);
    }

    private boolean isDuplicateInteraction(String kind, PlayerEntity player, Entity target)
    {
        long tick = player.getWorld().getTime();
        String key = kind + ':' + player.getUuidAsString() + ':' + target.getUuidAsString();
        Long previous = this.interactionTicks.put(key, tick);

        if (this.interactionTicks.size() > 1024)
        {
            this.interactionTicks.entrySet().removeIf(entry -> tick - entry.getValue() > 2L);
        }

        return previous != null && previous.longValue() == tick;
    }
}
