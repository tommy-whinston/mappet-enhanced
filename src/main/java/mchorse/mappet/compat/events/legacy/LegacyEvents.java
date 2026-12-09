package mchorse.mappet.compat.events.legacy;

import mchorse.mappet.compat.events.Event;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Loader-neutral event payloads used while preserving Mappet's 1.12 trigger
 * semantics. Fabric callbacks and mixins create these payloads at runtime.
 */
public final class LegacyEvents
{
    private LegacyEvents() {}

    public enum Side { CLIENT, SERVER }

    public static class TickEvent extends Event
    {
        public enum Phase { START, END }
        public final Side side; public final Phase phase;
        protected TickEvent(Side side, Phase phase) { this.side = side; this.phase = phase; }
        public static class PlayerTickEvent extends TickEvent { public final PlayerEntity player; public PlayerTickEvent(PlayerEntity p, Side s, Phase ph){super(s,ph);player=p;} }
        public static class ServerTickEvent extends TickEvent { public ServerTickEvent(Phase ph){super(Side.SERVER,ph);} }
        public static class RenderTickEvent extends TickEvent { public RenderTickEvent(Phase ph){super(Side.CLIENT,ph);} }
        public static class WorldTickEvent extends TickEvent { public final World world; public WorldTickEvent(World w, Phase ph){super(w.isClient?Side.CLIENT:Side.SERVER,ph);world=w;} }
    }

    public static class PlayerEvent extends Event
    {
        public final PlayerEntity player;
        protected PlayerEvent(PlayerEntity player){this.player=player;}
        public PlayerEntity getPlayer(){return player;} public PlayerEntity getPlayerEntity(){return player;}
        public static class PlayerLoggedInEvent extends PlayerEvent { public PlayerLoggedInEvent(PlayerEntity p){super(p);} }
        public static class PlayerLoggedOutEvent extends PlayerEvent { public PlayerLoggedOutEvent(PlayerEntity p){super(p);} }
        public static class PlayerRespawnEvent extends PlayerEvent { public PlayerRespawnEvent(PlayerEntity p){super(p);} }
        public static class Clone extends PlayerEvent { private final PlayerEntity original; public Clone(PlayerEntity p, PlayerEntity o){super(p);original=o;} public PlayerEntity getOriginal(){return original;} }
    }

    public static class PlayerInteractEvent extends Event
    {
        protected final PlayerEntity player; protected final World world; protected final Hand hand; protected final BlockPos pos;
        protected PlayerInteractEvent(PlayerEntity p, World w, Hand h, BlockPos pos){player=p;world=w;hand=h;this.pos=pos;}
        public PlayerEntity getPlayerEntity(){return player;} public PlayerEntity getPlayer(){return player;} public World getWorld(){return world;} public Hand getHand(){return hand;} public BlockPos getPos(){return pos;} public ItemStack getItem(){return player.getStackInHand(hand);}
        public static class LeftClickEmpty extends PlayerInteractEvent { public LeftClickEmpty(PlayerEntity p,Hand h){super(p,p.getWorld(),h,p.getBlockPos());} }
        public static class RightClickEmpty extends PlayerInteractEvent { public RightClickEmpty(PlayerEntity p,Hand h){super(p,p.getWorld(),h,p.getBlockPos());} }
        public static class RightClickItem extends PlayerInteractEvent { public RightClickItem(PlayerEntity p,Hand h){super(p,p.getWorld(),h,p.getBlockPos());} }
        public static class LeftClickBlock extends PlayerInteractEvent { public LeftClickBlock(PlayerEntity p,Hand h,BlockPos pos){super(p,p.getWorld(),h,pos);} }
        public static class RightClickBlock extends PlayerInteractEvent { public RightClickBlock(PlayerEntity p,Hand h,BlockPos pos){super(p,p.getWorld(),h,pos);} }
        public static class EntityInteract extends PlayerInteractEvent { private final Entity target; public EntityInteract(PlayerEntity p,Hand h,Entity target){super(p,p.getWorld(),h,target.getBlockPos());this.target=target;} public Entity getTarget(){return target;} }
    }

    public static class BlockEvent extends Event
    {
        protected final World world; protected final BlockPos pos; protected final BlockState state; protected final PlayerEntity player; protected final net.minecraft.block.entity.BlockEntity blockEntity;
        protected BlockEvent(World w,BlockPos p,BlockState s,PlayerEntity player){this(w,p,s,player,null);}
        protected BlockEvent(World w,BlockPos p,BlockState s,PlayerEntity player,net.minecraft.block.entity.BlockEntity blockEntity){world=w;pos=p;state=s;this.player=player;this.blockEntity=blockEntity;}
        public World getWorld(){return world;} public BlockPos getPos(){return pos;} public BlockState getState(){return state;} public PlayerEntity getPlayer(){return player;} public net.minecraft.block.entity.BlockEntity getBlockEntity(){return blockEntity;}
        public static class BreakEvent extends BlockEvent { public BreakEvent(World w,BlockPos p,BlockState s,PlayerEntity player){super(w,p,s,player);} public BreakEvent(World w,BlockPos p,BlockState s,PlayerEntity player,net.minecraft.block.entity.BlockEntity blockEntity){super(w,p,s,player,blockEntity);} }
        public static class PlaceEvent extends BlockEvent { public PlaceEvent(World w,BlockPos p,BlockState s,PlayerEntity player){super(w,p,s,player);} public BlockState getPlacedBlock(){return state;} }
    }

    public static class LivingAttackEvent extends Event { private final LivingEntity entity; private final DamageSource source; private final float amount; public LivingAttackEvent(LivingEntity e,DamageSource s,float a){entity=e;source=s;amount=a;} public LivingEntity getEntity(){return entity;} public LivingEntity getMobEntity(){return entity;} public DamageSource getSource(){return source;} public float getAmount(){return amount;} }
    public static class LivingDamageEvent extends LivingAttackEvent { public LivingDamageEvent(LivingEntity e,DamageSource s,float a){super(e,s,a);} }
    public static class LivingDeathEvent extends LivingAttackEvent { public LivingDeathEvent(LivingEntity e,DamageSource s){super(e,s,0);} }
    public static class LivingEquipmentChangeEvent extends Event { private final LivingEntity entity; private final EquipmentSlot slot; private final ItemStack from,to; public LivingEquipmentChangeEvent(LivingEntity e,EquipmentSlot s,ItemStack f,ItemStack t){entity=e;slot=s;from=f;to=t;} public LivingEntity getEntity(){return entity;} public LivingEntity getMobEntity(){return entity;} public EquipmentSlot getSlot(){return slot;} public ItemStack getFrom(){return from;} public ItemStack getTo(){return to;} }
    public static class LivingKnockBackEvent extends Event { private final LivingEntity entity; private final float strength,ratioX,ratioZ; public LivingKnockBackEvent(LivingEntity e,float s,float x,float z){entity=e;strength=s;ratioX=x;ratioZ=z;} public LivingEntity getEntity(){return entity;} public LivingEntity getMobEntity(){return entity;} public float getStrength(){return strength;} public float getRatioX(){return ratioX;} public float getRatioZ(){return ratioZ;} }
    public static class LivingEntityUseItemEvent extends Event { protected final LivingEntity entity; protected final ItemStack item; protected final int duration; protected LivingEntityUseItemEvent(LivingEntity e,ItemStack i,int d){entity=e;item=i;duration=d;} public LivingEntity getEntity(){return entity;} public LivingEntity getMobEntity(){return entity;} public ItemStack getItem(){return item;} public int getDuration(){return duration;} public static class Start extends LivingEntityUseItemEvent{public Start(LivingEntity e,ItemStack i,int d){super(e,i,d);}} public static class Stop extends LivingEntityUseItemEvent{public Stop(LivingEntity e,ItemStack i,int d){super(e,i,d);}} public static class Tick extends LivingEntityUseItemEvent{public Tick(LivingEntity e,ItemStack i,int d){super(e,i,d);}} public static class Finish extends LivingEntityUseItemEvent{public Finish(LivingEntity e,ItemStack i,int d){super(e,i,d);}} }

    public static class ItemEntityPickupEvent extends Event { private final PlayerEntity player; private final ItemEntity item; public ItemEntityPickupEvent(PlayerEntity p,ItemEntity i){player=p;item=i;} public PlayerEntity getPlayer(){return player;} public PlayerEntity getPlayerEntity(){return player;} public ItemEntity getItem(){return item;} public ItemEntity getItemEntity(){return item;} }
    public static class ItemTossEvent extends Event { private final PlayerEntity player; private final ItemEntity item; public ItemTossEvent(PlayerEntity p,ItemEntity i){player=p;item=i;} public PlayerEntity getPlayer(){return player;} public PlayerEntity getPlayerEntity(){return player;} public ItemEntity getItem(){return item;} public ItemEntity getItemEntity(){return item;} }
    public static class PlayerContainerEvent extends Event { protected final PlayerEntity player; protected final Inventory container; protected PlayerContainerEvent(PlayerEntity p,Inventory c){player=p;container=c;} public PlayerEntity getPlayer(){return player;} public PlayerEntity getPlayerEntity(){return player;} public Inventory getContainer(){return container;} public static class Open extends PlayerContainerEvent{public Open(PlayerEntity p,Inventory c){super(p,c);}} public static class Close extends PlayerContainerEvent{public Close(PlayerEntity p,Inventory c){super(p,c);}} }

    public static class EntityEvent extends Event { protected final Entity entity; public EntityEvent(Entity e){entity=e;} public Entity getEntity(){return entity;} }
    public static class EntityJoinWorldEvent extends EntityEvent { private final World world; public EntityJoinWorldEvent(Entity e,World w){super(e);world=w;} public World getWorld(){return world;} }
    public static class ProjectileImpactEvent extends EntityEvent { private final HitResult result; public ProjectileImpactEvent(Entity e,HitResult r){super(e);result=r;} public HitResult getRayTraceResult(){return result;} }
    public static class WorldEvent extends Event { private final World world; public WorldEvent(World w){world=w;} public World getWorld(){return world;} }
    public static class ServerChatEvent extends Event { private final PlayerEntity player; private final String message; public ServerChatEvent(PlayerEntity p,String m){player=p;message=m;} public PlayerEntity getPlayer(){return player;} public String getMessage(){return message;} }
    public static class AttachCapabilitiesEvent<T> extends Event { private final T object; public AttachCapabilitiesEvent(T o){object=o;} public T getObject(){return object;} public void addCapability(Identifier id,Object provider){} }
    public static class CommandEvent extends Event {}
    public static class TextureStitchEvent extends Event {}
    public static class FMLNetworkEvent extends Event {}
    public static class InputEvent extends Event { public static class KeyInputEvent extends InputEvent {} }
}
