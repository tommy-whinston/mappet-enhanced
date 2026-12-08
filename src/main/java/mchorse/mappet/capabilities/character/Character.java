package mchorse.mappet.capabilities.character;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.huds.HUDMorph;
import mchorse.mappet.api.huds.HUDScene;
import mchorse.mappet.api.states.States;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.huds.PacketHUDMorph;
import mchorse.mappet.network.common.huds.PacketHUDScene;
import mchorse.mappet.utils.CurrentSession;
import mchorse.mappet.utils.PositionCache;
import mchorse.metamorph.api.Morph;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import mchorse.mappet.compat.Constants;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class Character implements ICharacter
{
    private PlayerEntity player;

    public static Character get(PlayerEntity player)
    {
        if (!(player instanceof CharacterHolder holder)) return null;
        Character character = holder.mappet$getCharacter();
        character.player = player;
        return character;
    }

    private States states = new States();

    private Instant lastClear = Instant.now();

    private PositionCache positionCache = new PositionCache();
    private CurrentSession session = new CurrentSession();

    private UIContext uiContext;

    private AbstractMorph localMorph;

    private Map<String, List<HUDScene>> displayedHUDs = new HashMap<>();

    /* The first HUD change in a tick is sent immediately. Further changes to
     * the same or other HUDs are coalesced and flushed at the end of the tick. */
    private static final Set<Character> PENDING_HUDS = Collections.newSetFromMap(new IdentityHashMap<Character, Boolean>());

    private final Map<String, PendingHUDMorph> pendingHUDMorphs = new HashMap<>();
    private final Map<String, NbtCompound> sentHUDMorphs = new HashMap<>();
    private final Map<String, HUDScene> hudSceneCache = new HashMap<>();
    private final Map<String, Long> hudSceneCacheTimes = new HashMap<>();
    private boolean hudTickDirty;
    private boolean hasExpiringHUDs;

    /* Last values used by player state triggers. Not persisted. */
    public boolean sleepTracked;
    public boolean lastSleeping;
    public int lastFoodLevel = -1;
    public int lastExperienceLevel = -1;

    public boolean stateTracked;
    public float lastHealth;
    public int lastTotalExperience;
    public boolean lastSneaking;
    public boolean lastSprinting;
    public boolean lastFallFlying;
    public boolean lastSwimming;
    public int lastVehicleId = Integer.MIN_VALUE;

    private static final long HUD_SCENE_CACHE_INTERVAL = 500L;

    @Override
    public States getStates()
    {
        return this.states;
    }

    @Override
    public Instant getLastClear()
    {
        return this.lastClear;
    }

    @Override
    public void updateLastClear(Instant instant)
    {
        this.lastClear = instant;
    }

    @Override
    public PositionCache getPositionCache()
    {
        return this.positionCache;
    }

    @Override
    public CurrentSession getCurrentSession()
    {
        return this.session;
    }

    @Override
    public void copy(ICharacter character, PlayerEntity player)
    {
        this.states.copy(character.getStates());
        this.lastClear = character.getLastClear();
        this.displayedHUDs = character.getDisplayedHUDs();
        this.pendingHUDMorphs.clear();
        this.sentHUDMorphs.clear();
        this.hudSceneCache.clear();
        this.hudSceneCacheTimes.clear();
        this.hudTickDirty = false;
        PENDING_HUDS.remove(this);
        this.updateExpiringHUDsFlag();
        this.sleepTracked = false;
        this.lastSleeping = false;
        this.lastFoodLevel = -1;
        this.lastExperienceLevel = -1;
        this.stateTracked = false;
        this.lastHealth = 0;
        this.lastTotalExperience = 0;
        this.lastSneaking = false;
        this.lastSprinting = false;
        this.lastFallFlying = false;
        this.lastSwimming = false;
        this.lastVehicleId = Integer.MIN_VALUE;
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        tag.put("States", this.states.serializeNBT());
        tag.putString("LastClear", this.lastClear.toString());
        tag.put("DisplayedHUDs", serializeDisplayedHUDs());

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {

        if (tag.contains("States"))
        {
            this.states.deserializeNBT(tag.getCompound("States"));
        }

        if (tag.contains("LastClear"))
        {
            try
            {
                this.lastClear = Instant.parse(tag.getString("LastClear"));
            }
            catch (Exception e)
            {
            }
        }

        if (tag.contains("DisplayedHUDs"))
        {
            deserializeDisplayedHUDs(tag.getCompound("DisplayedHUDs"));
        }
    }

    /* GUIs */

    @Override
    public UIContext getUIContext()
    {
        return this.uiContext;
    }

    @Override
    public void setUIContext(UIContext context)
    {
        this.uiContext = context;
    }

    @Override
    public AbstractMorph getLocalMorph()
    {
        return this.localMorph == null ? null : this.localMorph.copy();
    }

    @Override
    public void setLocalMorph(AbstractMorph morph)
    {
        this.localMorph = morph == null ? null : morph.copy();
    }

    /* HUDs */

    public boolean setupHUD(String id, boolean addToDisplayedList)
    {
        HUDScene scene = Mappet.huds.load(id);

        if (scene != null)
        {
            Dispatcher.sendTo(new PacketHUDScene(scene.getId(), scene.serializeNBT()), (ServerPlayerEntity) this.player);

            //if the hud is global, display it to all players as well
            if (scene.global)
            {
                for (PlayerEntity player : this.player.getWorld().getPlayers())
                {
                    if (player != this.player)
                    {
                        Dispatcher.sendTo(new PacketHUDScene(scene.getId(), scene.serializeNBT()), (ServerPlayerEntity) player);

                        Character character = get(player);

                        if (character != null)
                        {
                            character.clearHUDMorphs(scene.getId());
                        }
                    }
                }
            }

            // Adds the morph to the displayedHUDs list
            if (addToDisplayedList)
            {
                getDisplayedHUDs().put(id, Arrays.asList(scene));
                this.updateExpiringHUDsFlag();
            }

            this.clearHUDMorphs(id);

            return true;
        }

        return false;
    }

    private HUDScene getCachedHUDScene(String id)
    {
        long now = System.currentTimeMillis();
        HUDScene scene = this.hudSceneCache.get(id);
        Long cachedAt = this.hudSceneCacheTimes.get(id);

        if (scene != null && cachedAt != null && now - cachedAt < HUD_SCENE_CACHE_INTERVAL)
        {
            return scene;
        }

        scene = Mappet.huds.load(id);

        if (scene != null)
        {
            this.hudSceneCache.put(id, scene);
            this.hudSceneCacheTimes.put(id, now);
        }
        else
        {
            this.hudSceneCache.remove(id);
            this.hudSceneCacheTimes.remove(id);
        }

        return scene;
    }

    @Override
    public void changeHUDMorph(String id, int index, NbtCompound tag)
    {
        HUDScene scene = null;
        List<HUDScene> scenes = getDisplayedHUDs().get(id);

        if (scenes != null && !scenes.isEmpty())
        {
            scene = scenes.get(0);
        }
        else
        {
            scene = this.getCachedHUDScene(id);
        }

        HUDMorph current = scene != null && index >= 0 && index < scene.morphs.size() ? scene.morphs.get(index) : null;

        /* HUD morphs can be updated every tick by scripts. Do not send a
         * packet or rebuild the morph when the NBT did not change. */
        if (current != null && Objects.equals(current.morph.toNBT(), tag))
        {
            return;
        }

        if (current != null)
        {
            HUDMorph newMorph = current.copy();
            newMorph.morph = new Morph(MorphManager.INSTANCE.morphFromNBT(tag));
            scene.morphs.set(index, newMorph);

            if (newMorph.expire > 0)
            {
                this.hasExpiringHUDs = true;
            }
        }

        this.sendOrQueueHUDMorph(id, index, tag);

        //if the hud is global, display change it for all players as well
        if (scene != null && scene.global)
        {
            for (PlayerEntity player : this.player.getWorld().getPlayers())
            {
                if (player != this.player)
                {
                    Character character = get(player);

                    if (character != null)
                    {
                        character.sendOrQueueHUDMorph(id, index, tag);
                    }
                }
            }
        }
    }

    @Override
    public void closeHUD(String id)
    {
        Dispatcher.sendTo(new PacketHUDScene(id == null ? "" : id, null), (ServerPlayerEntity) this.player);

        //if the hud is global, close it for all players as well
        HUDScene scene = id == null ? null : Mappet.huds.load(id);

        if (scene != null && scene.global)
        {
            for (PlayerEntity player : this.player.getWorld().getPlayers())
            {
                if (player != this.player)
                {
                    Dispatcher.sendTo(new PacketHUDScene(id == null ? "" : id, null), (ServerPlayerEntity) player);

                    Character character = get(player);

                    if (character != null)
                    {
                        character.clearHUDMorphs(id);
                    }
                }
            }
        }

        this.clearHUDMorphs(id);
        getDisplayedHUDs().remove(id);
        this.updateExpiringHUDsFlag();
    }

    @Override
    public void closeAllHUD()
    {
        this.closeHUD(null);

        //if the player has any global huds, close them for all players as well
        for (Map.Entry<String, List<HUDScene>> entry : getDisplayedHUDs().entrySet())
        {
            if (entry.getValue().get(0).global)
            {
                for (PlayerEntity player : this.player.getWorld().getPlayers())
                {
                    if (player != this.player)
                    {
                        Dispatcher.sendTo(new PacketHUDScene(entry.getKey(), null), (ServerPlayerEntity) player);

                        Character character = get(player);

                        if (character != null)
                        {
                            character.clearHUDMorphs(entry.getKey());
                        }
                    }
                }
            }
        }

        getDisplayedHUDs().clear();
        this.clearHUDMorphs(null);
        this.hasExpiringHUDs = false;
    }

    @Override
    public Map<String, List<HUDScene>> getDisplayedHUDs()
    {
        return displayedHUDs;
    }

    private NbtCompound serializeDisplayedHUDs()
    {
        return getDisplayedHUDsTag();
    }

    private void deserializeDisplayedHUDs(NbtCompound tag)
    {
        displayedHUDs.clear();
        for (String key : tag.getKeys())
        {
            NbtList sceneList = tag.getList(key, Constants.NBT.TAG_COMPOUND);
            List<HUDScene> scenes = new ArrayList<>();
            for (int i = 0; i < sceneList.size(); i++)
            {
                NbtCompound sceneTag = sceneList.getCompound(i);
                HUDScene scene = new HUDScene();
                scene.deserializeNBT(sceneTag);
                scenes.add(scene);
            }
            displayedHUDs.put(key, scenes);
        }

        this.pendingHUDMorphs.clear();
        this.sentHUDMorphs.clear();
        this.hudSceneCache.clear();
        this.hudSceneCacheTimes.clear();
        this.hudTickDirty = false;
        PENDING_HUDS.remove(this);
        this.updateExpiringHUDsFlag();
    }

    public NbtCompound getDisplayedHUDsTag()
    {
        NbtCompound tag = new NbtCompound();
        for (Map.Entry<String, List<HUDScene>> entry : displayedHUDs.entrySet())
        {
            NbtList sceneList = new NbtList();
            for (HUDScene scene : entry.getValue())
            {
                sceneList.add(scene.serializeNBT());
            }
            tag.put(entry.getKey(), sceneList);
        }
        return tag;
    }

    public NbtCompound getGlobalDisplayedHUDsTag()
    {
        NbtCompound tag = new NbtCompound();
        for (Map.Entry<String, List<HUDScene>> entry : displayedHUDs.entrySet())
        {
            if (entry.getValue().get(0).global)
            {
                NbtList sceneList = new NbtList();
                for (HUDScene scene : entry.getValue())
                {
                    sceneList.add(scene.serializeNBT());
                }
                tag.put(entry.getKey(), sceneList);
            }
        }
        return tag;
    }

    /**
     * This method checks on character's tick if it has
     * a scene with an HUDMorph with `expire` in one of its displayedHUDs.
     * If it has, and it's not 0, then it should decrement it.
     * If it's 0, then it should remove the HUDMorph from the scene.
     * If the scene is empty, then it should remove the scene from the displayedHUDs.
     */
    public void updateDisplayedHUDsList()
    {
        if (!this.hasExpiringHUDs)
        {
            return;
        }

        if (getDisplayedHUDs().isEmpty())
        {
            this.hasExpiringHUDs = false;
            return;
        }

        boolean hasExpiring = false;
        Iterator<Map.Entry<String, List<HUDScene>>> iterator = getDisplayedHUDs().entrySet().iterator();
        while (iterator.hasNext())
        {
            Map.Entry<String, List<HUDScene>> entry = iterator.next();
            List<HUDScene> scenes = entry.getValue();
            boolean removeScene = false;
            for (HUDScene scene : scenes)
            {
                List<HUDMorph> morphs = scene.morphs;
                boolean updated = false;
                for (int i = 0; i < morphs.size(); i++)
                {
                    HUDMorph morph = morphs.get(i);
                    if (morph.expire > 0)
                    {
                        morph.expire--;
                        if (morph.expire > 0)
                        {
                            hasExpiring = true;
                        }
                        else
                        {
                            morphs.remove(i);
                            i--;
                            updated = true;
                        }
                    }
                }
                if (updated)
                {
                    /* The client removes expired morphs on its own, so the
                     * cached "last sent" values for this HUD are no longer
                     * valid. A later, identical morph has to be sent again. */
                    this.clearSentHUDMorphs(entry.getKey());

                    if (morphs.isEmpty())
                    {
                        removeScene = true;
                        break;
                    }
                }
            }
            if (removeScene)
            {
                iterator.remove();
                this.clearHUDMorphs(entry.getKey());
            }
        }

        this.hasExpiringHUDs = hasExpiring;
    }

    private static String hudMorphKey(String id, int index)
    {
        return id + '\u0000' + index;
    }

    private void sendOrQueueHUDMorph(String id, int index, NbtCompound tag)
    {
        String key = hudMorphKey(id, index);
        PendingHUDMorph pending = this.pendingHUDMorphs.get(key);

        if (pending != null && Objects.equals(pending.tag, tag))
        {
            return;
        }

        NbtCompound sent = this.sentHUDMorphs.get(key);

        if (sent != null && Objects.equals(sent, tag))
        {
            /* The client already has this exact morph. This also reverts a
             * not-yet-flushed change when a script sets the value back. */
            this.pendingHUDMorphs.remove(key);

            return;
        }

        PENDING_HUDS.add(this);

        if (!this.hudTickDirty)
        {
            this.hudTickDirty = true;
            this.sendHUDMorph(id, index, tag);

            return;
        }

        this.pendingHUDMorphs.put(key, new PendingHUDMorph(id, index, tag.copy()));
    }

    private void sendHUDMorph(String id, int index, NbtCompound tag)
    {
        if (this.player instanceof ServerPlayerEntity player && !player.isRemoved())
        {
            String key = hudMorphKey(id, index);
            NbtCompound sent = this.sentHUDMorphs.get(key);

            if (sent != null && Objects.equals(sent, tag))
            {
                return;
            }

            Dispatcher.sendTo(new PacketHUDMorph(id, index, tag), player);
            this.sentHUDMorphs.put(key, tag.copy());
        }
    }

    private void clearHUDMorphs(String id)
    {
        if (id == null)
        {
            this.pendingHUDMorphs.clear();
            this.sentHUDMorphs.clear();
            this.hudSceneCache.clear();
            this.hudSceneCacheTimes.clear();
        }
        else
        {
            String prefix = id + '\u0000';

            this.pendingHUDMorphs.keySet().removeIf(key -> key.startsWith(prefix));
            this.sentHUDMorphs.keySet().removeIf(key -> key.startsWith(prefix));
            this.hudSceneCache.remove(id);
            this.hudSceneCacheTimes.remove(id);
        }
    }

    private void clearSentHUDMorphs(String id)
    {
        String prefix = id + '\u0000';

        this.sentHUDMorphs.keySet().removeIf(key -> key.startsWith(prefix));
    }

    private void updateExpiringHUDsFlag()
    {
        this.hasExpiringHUDs = false;

        for (List<HUDScene> scenes : this.displayedHUDs.values())
        {
            for (HUDScene scene : scenes)
            {
                for (HUDMorph morph : scene.morphs)
                {
                    if (morph.expire > 0)
                    {
                        this.hasExpiringHUDs = true;
                        return;
                    }
                }
            }
        }
    }

    public void flushHUDMorphs()
    {
        if (!this.pendingHUDMorphs.isEmpty())
        {
            if (!(this.player instanceof ServerPlayerEntity player) || player.isRemoved())
            {
                this.pendingHUDMorphs.clear();
            }
            else
            {
                for (PendingHUDMorph pending : this.pendingHUDMorphs.values())
                {
                    this.sendHUDMorph(pending.id, pending.index, pending.tag);
                }

                this.pendingHUDMorphs.clear();
            }
        }

        this.hudTickDirty = false;
        PENDING_HUDS.remove(this);
    }

    public static void flushAllHUDMorphs()
    {
        if (PENDING_HUDS.isEmpty())
        {
            return;
        }

        for (Character character : new ArrayList<Character>(PENDING_HUDS))
        {
            character.flushHUDMorphs();
        }
    }

    private static final class PendingHUDMorph
    {
        public final String id;
        public final int index;
        public final NbtCompound tag;

        private PendingHUDMorph(String id, int index, NbtCompound tag)
        {
            this.id = id;
            this.index = index;
            this.tag = tag;
        }
    }
}
