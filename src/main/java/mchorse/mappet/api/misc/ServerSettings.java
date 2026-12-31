package mchorse.mappet.api.misc;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.misc.commands.CustomCommands;
import mchorse.mappet.api.misc.hotkeys.TriggerHotkeys;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.events.RegisterServerTriggerEvent;
import mchorse.mappet.utils.NBTToJsonLike;
import net.minecraft.nbt.NbtCompound;
import mchorse.mappet.compat.Constants;
import mchorse.mappet.compat.INBTSerializable;

import java.io.File;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Global server settings
 */
public class ServerSettings implements INBTSerializable<NbtCompound>
{
    private File file;

    private Map<String, String> keyToAlias = new HashMap<String, String>();

    public final Map<String, Trigger> registered = new LinkedHashMap<String, Trigger>();

    public final Map<String, Trigger> registeredForgeTriggers = new LinkedHashMap<String, Trigger>();

    public final TriggerHotkeys hotkeys = new TriggerHotkeys();

    public final CustomCommands commands = new CustomCommands();

    public final Trigger blockBreak;

    public final Trigger blockPlace;

    public final Trigger blockInteract;

    public final Trigger blockClick;

    public final Trigger entityDamaged;

    public final Trigger entityAttacked;

    public final Trigger entityDeath;

    public final Trigger serverLoad;

    public final Trigger serverTick;

    /* Player triggers */
    public final Trigger playerChat;

    public final Trigger playerTick;

    public final Trigger playerDimensionChange;

    public final Trigger playerSleep;

    public final Trigger playerWakeUp;

    public final Trigger playerUseItem;

    public final Trigger playerStopUseItem;

    public final Trigger playerFinishUseItem;

    public final Trigger playerKillEntity;

    public final Trigger playerLevelChange;

    public final Trigger playerFoodChange;

    public final Trigger playerGuiOpen;

    public final Trigger playerGuiClose;

    public final Trigger playerHealthChange;

    public final Trigger playerXpChange;

    public final Trigger playerHotbarSlot;

    public final Trigger playerSwapHands;

    public final Trigger playerSneak;

    public final Trigger playerSprint;

    public final Trigger playerElytra;

    public final Trigger playerSwim;

    public final Trigger playerRideEntity;

    public final Trigger playerItemBreak;

    public final Trigger playerProjectileHit;

    public final Trigger playerAdvancement;

    public final Trigger playerCraftItem;

    public final Trigger playerSmeltItem;

    public final Trigger playerEnchantItem;

    public final Trigger playerAnvilItem;

    public final Trigger playerFish;

    public final Trigger playerTameEntity;

    public final Trigger playerBreedEntity;

    public final Trigger playerShearEntity;

    public final Trigger playerCommand;

    public final Trigger entityDimensionChange;

    public final Trigger serverStop;

    public final Trigger worldLoad;

    public final Trigger worldUnload;

    public final Trigger blockExplode;

    public final Trigger blockBurn;

    public final Trigger blockGrow;

    public final Trigger blockPiston;

    public final Trigger blockRedstone;

    public final Trigger blockInventoryChange;

    public final Trigger entityMount;

    public final Trigger entityDismount;

    public final Trigger playerLogIn;

    public final Trigger playerLogOut;

    public final Trigger playerLeftClick;

    public final Trigger playerRightClick;

    public final Trigger playerRespawn;

    public final Trigger playerDeath;

    public final Trigger playerItemPickup;

    public final Trigger playerItemToss;

    public final Trigger playerItemInteract;

    public final Trigger playerEntityInteract;

    public final Trigger playerCloseContainer;

    public final Trigger playerOpenContainer;

    public final Trigger playerJournal;

    public final Trigger livingKnockBack;

    public final Trigger projectileImpact;

    public final Trigger onLivingEquipmentChange;

    public final Trigger playerEntityLeash;

    public final Trigger stateChanged;

    public final Trigger clientData;

    /* Simple Voice Chat triggers */
    public final Trigger voicechatConnect;

    public final Trigger voicechatDisconnect;

    public final Trigger voicechatDisable;

    public final Trigger voicechatTalkStart;

    public final Trigger voicechatTalkStop;

    public final Trigger voicechatTalk;

    public final Trigger voicechatGroupCreate;

    public final Trigger voicechatGroupJoin;

    public final Trigger voicechatGroupLeave;

    public final Trigger voicechatGroupRemove;

    public Trigger register(String key, Trigger trigger)
    {
        return this.register(key, null, trigger);
    }

    public Trigger register(String key, String alias, Trigger trigger)
    {
        if (this.registered.containsKey(key))
        {
            throw new IllegalStateException("Server trigger '" + key + "' is already registered!");
        }

        if (alias != null)
        {
            this.keyToAlias.put(key, alias);
        }

        this.registered.put(key, trigger);

        return trigger;
    }

    public ServerSettings(File file)
    {
        this.file = file;

        this.blockBreak = this.register("block_break", "break_block", new Trigger());
        this.blockPlace = this.register("block_place", "place_block", new Trigger());
        this.blockInteract = this.register("block_interact", "interact_block", new Trigger());
        this.blockClick = this.register("block_click", new Trigger());
        this.entityDamaged = this.register("entity_damaged", "damage_entity", new Trigger());
        this.entityAttacked = this.register("entity_attacked", "attack_entity", new Trigger());
        this.entityDeath = this.register("entity_death", new Trigger());
        this.serverLoad = this.register("server_load", new Trigger());
        this.serverTick = this.register("server_tick", new Trigger());

        this.playerChat = this.register("player_chat", "chat", new Trigger());
        this.playerTick = this.register("player_tick", new Trigger());
        this.playerDimensionChange = this.register("player_dimension_change", new Trigger());
        this.playerSleep = this.register("player_sleep", new Trigger());
        this.playerWakeUp = this.register("player_wake_up", new Trigger());
        this.playerUseItem = this.register("player_use_item", new Trigger());
        this.playerStopUseItem = this.register("player_stop_use_item", new Trigger());
        this.playerFinishUseItem = this.register("player_finish_use_item", new Trigger());
        this.playerKillEntity = this.register("player_kill_entity", new Trigger());
        this.playerLevelChange = this.register("player_level_change", new Trigger());
        this.playerFoodChange = this.register("player_food_change", new Trigger());
        this.playerGuiOpen = this.register("player_gui_open", new Trigger());
        this.playerGuiClose = this.register("player_gui_close", new Trigger());
        this.playerHealthChange = this.register("player_health_change", new Trigger());
        this.playerXpChange = this.register("player_xp_change", new Trigger());
        this.playerHotbarSlot = this.register("player_hotbar_slot", new Trigger());
        this.playerSwapHands = this.register("player_swap_hands", new Trigger());
        this.playerSneak = this.register("player_sneak", new Trigger());
        this.playerSprint = this.register("player_sprint", new Trigger());
        this.playerElytra = this.register("player_elytra", new Trigger());
        this.playerSwim = this.register("player_swim", new Trigger());
        this.playerRideEntity = this.register("player_ride_entity", new Trigger());
        this.playerItemBreak = this.register("player_item_break", new Trigger());
        this.playerProjectileHit = this.register("player_projectile_hit", new Trigger());
        this.playerAdvancement = this.register("player_advancement", new Trigger());
        this.playerCraftItem = this.register("player_craft_item", new Trigger());
        this.playerSmeltItem = this.register("player_smelt_item", new Trigger());
        this.playerEnchantItem = this.register("player_enchant_item", new Trigger());
        this.playerAnvilItem = this.register("player_anvil_item", new Trigger());
        this.playerFish = this.register("player_fish", new Trigger());
        this.playerTameEntity = this.register("player_tame_entity", new Trigger());
        this.playerBreedEntity = this.register("player_breed_entity", new Trigger());
        this.playerShearEntity = this.register("player_shear_entity", new Trigger());
        this.playerCommand = this.register("player_command", new Trigger());
        this.entityDimensionChange = this.register("entity_dimension_change", new Trigger());
        this.serverStop = this.register("server_stop", new Trigger());
        this.worldLoad = this.register("world_load", new Trigger());
        this.worldUnload = this.register("world_unload", new Trigger());
        this.blockExplode = this.register("block_explode", new Trigger());
        this.blockBurn = this.register("block_burn", new Trigger());
        this.blockGrow = this.register("block_grow", new Trigger());
        this.blockPiston = this.register("block_piston", new Trigger());
        this.blockRedstone = this.register("block_redstone", new Trigger());
        this.blockInventoryChange = this.register("block_inventory_change", new Trigger());
        this.entityMount = this.register("entity_mount", new Trigger());
        this.entityDismount = this.register("entity_dismount", new Trigger());
        this.playerLogIn = this.register("player_login", new Trigger());
        this.playerLogOut = this.register("player_logout", new Trigger());
        this.playerLeftClick = this.register("player_lmb", new Trigger());
        this.playerRightClick = this.register("player_rmb", new Trigger());
        this.playerRespawn = this.register("player_respawn", new Trigger());
        this.playerDeath = this.register("player_death", new Trigger());
        this.playerItemPickup = this.register("player_item_pickup", new Trigger());
        this.playerItemToss = this.register("player_item_toss", new Trigger());
        this.playerItemInteract = this.register("player_item_interact", new Trigger());
        this.playerEntityInteract = this.register("player_entity_interact", new Trigger());
        this.playerCloseContainer = this.register("player_close_container", new Trigger());
        this.playerOpenContainer = this.register("player_open_container", new Trigger());
        this.playerJournal = this.register("player_journal", new Trigger());
        this.livingKnockBack = this.register("living_knockback", new Trigger());
        this.projectileImpact = this.register("projectile_impact", new Trigger());
        this.onLivingEquipmentChange = this.register("living_equipment_change", new Trigger());
        this.playerEntityLeash = this.register("player_entity_leash", new Trigger());
        this.stateChanged = this.register("state_changed", new Trigger());
        this.clientData = this.register("client_data", new Trigger());

        this.voicechatConnect = this.register("voicechat_connect", new Trigger());
        this.voicechatDisconnect = this.register("voicechat_disconnect", new Trigger());
        this.voicechatDisable = this.register("voicechat_disable", new Trigger());
        this.voicechatTalkStart = this.register("voicechat_talk_start", new Trigger());
        this.voicechatTalkStop = this.register("voicechat_talk_stop", new Trigger());
        this.voicechatTalk = this.register("voicechat_talk", new Trigger());
        this.voicechatGroupCreate = this.register("voicechat_group_create", new Trigger());
        this.voicechatGroupJoin = this.register("voicechat_group_join", new Trigger());
        this.voicechatGroupLeave = this.register("voicechat_group_leave", new Trigger());
        this.voicechatGroupRemove = this.register("voicechat_group_remove", new Trigger());

        this.register("region_enter", new Trigger());
        this.register("region_exit", new Trigger());
        this.register("faction_changed", new Trigger());
        this.register("quest_started", new Trigger());
        this.register("quest_completed", new Trigger());
        this.register("quest_failed", new Trigger());
        this.register("quest_objective", new Trigger());

        Mappet.EVENT_BUS.post(new RegisterServerTriggerEvent(this));
    }

    /* Deserialization / Serialization */

    public void load()
    {
        if (this.file == null || !this.file.isFile())
        {
            return;
        }

        try
        {
            NbtCompound tag = NBTToJsonLike.read(this.file);

            this.deserializeNBT(tag);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    public void save()
    {
        try
        {
            NBTToJsonLike.write(this.file, this.serializeNBT());
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    /* NBT */

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();
        NbtCompound triggers = new NbtCompound();

        for (Map.Entry<String, Trigger> entry : this.registered.entrySet())
        {
            this.writeTrigger(triggers, entry.getKey(), entry.getValue());
        }

        if (!triggers.isEmpty())
        {
            tag.put("Triggers", triggers);
        }

        NbtCompound forgeTriggers = new NbtCompound();

        for (Map.Entry<String, Trigger> entry : this.registeredForgeTriggers.entrySet())
        {
            this.writeTrigger(forgeTriggers, entry.getKey(), entry.getValue());
        }

        if (!forgeTriggers.isEmpty())
        {
            tag.put("ForgeTriggers", forgeTriggers);
        }

        tag.put("Hotkeys", this.hotkeys.serializeNBT());
        tag.put("Commands", this.commands.serializeNBT());

        return tag;
    }

    private void writeTrigger(NbtCompound tag, String key, Trigger trigger)
    {
        if (trigger != null)
        {
            NbtCompound triggerTag = trigger.serializeNBT();

            if (!triggerTag.isEmpty())
            {
                tag.put(key, triggerTag);
            }
        }
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        if (tag.contains("Triggers"))
        {
            NbtCompound triggers = tag.getCompound("Triggers");

            for (Map.Entry<String, Trigger> entry : this.registered.entrySet())
            {
                String oldAlias = this.keyToAlias.get(entry.getKey());

                if (triggers.contains(oldAlias, Constants.NBT.TAG_COMPOUND))
                {
                    this.readTrigger(triggers, oldAlias, entry.getValue());
                }
                else
                {
                    this.readTrigger(triggers, entry.getKey(), entry.getValue());
                }
            }
        }

        this.registeredForgeTriggers.clear();

        if (tag.contains("ForgeTriggers"))
        {
            NbtCompound forgeTriggers = tag.getCompound("ForgeTriggers");

            for (String key : forgeTriggers.getKeys())
            {
                Trigger trigger = new Trigger();
                trigger.deserializeNBT(forgeTriggers.getCompound(key));
                this.registeredForgeTriggers.put(key, trigger);
            }
        }

        if (tag.contains("Hotkeys"))
        {
            this.hotkeys.deserializeNBT(tag.getCompound("Hotkeys"));
        }

        this.commands.deserializeNBT(tag.contains("Commands") ? tag.getCompound("Commands") : new NbtCompound());
    }

    private void readTrigger(NbtCompound tag, String key, Trigger trigger)
    {
        if (tag.contains(key, Constants.NBT.TAG_COMPOUND))
        {
            NbtCompound triggerTag = tag.getCompound(key);

            if (!triggerTag.isEmpty())
            {
                trigger.deserializeNBT(triggerTag);
            }
        }
    }
}