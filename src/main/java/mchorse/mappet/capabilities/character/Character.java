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
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import mchorse.mappet.compat.Constants;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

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

    private States clientStates = new States();

    private Instant lastClear = Instant.now();

    private PositionCache positionCache = new PositionCache();
    private CurrentSession session = new CurrentSession();

    private UIContext uiContext;

    private Map<String, List<HUDScene>> displayedHUDs = new HashMap<>();

    @Override
    public States getStates()
    {
        return this.states;
    }

    @Override
    public States getClientStates()
    {
        return this.clientStates;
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
        this.clientStates.copy(character.getClientStates());
        this.lastClear = character.getLastClear();
        this.displayedHUDs = character.getDisplayedHUDs();
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        tag.put("States", this.states.serializeNBT());
        tag.put("ClientStates", this.clientStates.serializeNBT());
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

        if (tag.contains("ClientStates"))
        {
            this.clientStates.deserializeNBT(tag.getCompound("ClientStates"));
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
                    }
                }
            }

            // Adds the morph to the displayedHUDs list
            if (addToDisplayedList)
            {
                getDisplayedHUDs().put(id, Arrays.asList(scene));
            }
            return true;
        }

        return false;
    }

    @Override
    public void changeHUDMorph(String id, int index, NbtCompound tag)
    {
        Dispatcher.sendTo(new PacketHUDMorph(id, index, tag), (ServerPlayerEntity) this.player);

        //if the hud is global, display change it for all players as well
        HUDScene scene = Mappet.huds.load(id);

        if (scene != null && scene.global)
        {
            for (PlayerEntity player : this.player.getWorld().getPlayers())
            {
                if (player != this.player)
                {
                    Dispatcher.sendTo(new PacketHUDMorph(id, index, tag), (ServerPlayerEntity) player);
                }
            }
        }

        // Changing the HUDMorph in the displayedHUDs list
        for (Map.Entry<String, List<HUDScene>> entry : getDisplayedHUDs().entrySet())
        {
            if (entry.getKey().equals(id))
            {
                List<HUDScene> scenes = entry.getValue();
                if (!scenes.isEmpty())
                {
                    scene = scenes.get(0);
                    if (scene.morphs.size() > index)
                    {
                        HUDMorph newMorph = scene.morphs.get(index).copy();
                        newMorph.morph = new Morph(MorphManager.INSTANCE.morphFromNBT(tag));
                        scene.morphs.set(index, newMorph);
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
                }
            }
        }

        getDisplayedHUDs().remove(id);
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
                    }
                }
            }
        }

        getDisplayedHUDs().clear();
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
        if (getDisplayedHUDs().isEmpty())
        {
            return;
        }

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
                        if (morph.expire == 0)
                        {
                            morphs.remove(i);
                            i--;
                            updated = true;
                        }
                    }
                }
                if (updated && morphs.isEmpty())
                {
                    removeScene = true;
                    break;
                }
            }
            if (removeScene)
            {
                iterator.remove();
            }
        }
    }
}
