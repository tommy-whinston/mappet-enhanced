package mchorse.mappet.client.gui.panels;

import mchorse.mappet.api.integration.TriggerCategories;
import mchorse.mappet.api.misc.ClientSettings;
import mchorse.mappet.api.states.States;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.gui.events.GuiTriggerHotkeysOverlayPanel;
import mchorse.mappet.client.gui.states.GuiStatesEditor;
import mchorse.mappet.client.gui.triggers.GuiTriggerElement;
import mchorse.mappet.client.gui.utils.GuiCategoryLabelListElement;
import mchorse.mappet.compat.voicechat.VoicechatCompat;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlay;
import mchorse.mappet.client.gui.utils.overlays.GuiStringOverlayPanel;
import mchorse.mappet.client.gui.utils.text.GuiText;
import mchorse.mappet.client.scripts.ClientScriptManager;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketClientSettings;
import mchorse.mappet.network.common.content.PacketClientStatesUpdate;
import mchorse.mappet.network.common.content.PacketRequestClientSettings;
import mchorse.mappet.network.common.content.PacketRequestClientStates;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.GuiScrollElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiLabel;
import mchorse.mclib.client.gui.mclib.GuiDashboardPanel;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.Label;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.utils.Direction;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.nbt.NbtCompound;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class GuiClientSettingsPanel extends GuiDashboardPanel<GuiMappetDashboard>
{
    public GuiElement states;

    public GuiStatesEditor statesEditor;

    public GuiLabel statesTitle;

    public GuiIconElement statesSwitch;

    public GuiIconElement statesAdd;

    public GuiCategoryLabelListElement triggers;

    public GuiTriggerElement trigger;

    public GuiIconElement hotkeys;

    public GuiScrollElement editor;

    private final ClientSettings settings = new ClientSettings(null);

    private final Set<String> expandedCategories = new HashSet<String>();

    private String lastTrigger = "client_tick";

    private String lastTarget = "~";
    private boolean remoteLoaded;
    private NbtCompound lastOwnStates;

    private boolean editingTrigger;
    private boolean editingHotkeys;
    private boolean loaded;
    private NbtCompound pendingSettings;

    public GuiClientSettingsPanel(MinecraftClient mc, GuiMappetDashboard dashboard)
    {
        super(mc, dashboard);

        this.states = new GuiElement(mc);
        this.states.flex().relative(this).wh(0.5F, 1F);

        this.statesEditor = new GuiStatesEditor(mc);
        this.statesEditor.flex().relative(this.states).y(25).w(1F).h(1F, -25);

        this.statesTitle = Elements.label(IKey.lang("mappet.gui.client_settings.own_states")).anchor(0, 0.5F).background();
        this.statesTitle.flex().relative(this.states).xy(10, 10).wh(140, 20);

        this.statesSwitch = new GuiIconElement(mc, Icons.SEARCH, this::openSearch);
        this.statesSwitch.tooltip(IKey.lang("mappet.gui.states.pick"), Direction.LEFT);
        this.statesSwitch.flex().relative(this.states).x(1F, -50).y(10);

        this.statesAdd = new GuiIconElement(mc, Icons.ADD, this::addState);
        this.statesAdd.flex().relative(this.states).x(1F, -30).y(10);

        for (String category : new String[] {"blocks", "player", "entities", "world", "client", "voicechat"})
        {
            this.expandedCategories.add(category);
        }

        this.triggers = new GuiCategoryLabelListElement(mc, (l) -> this.fillTrigger(l.get(0), false));
        this.triggers.setCategoryClick(this::toggleCategory);
        this.triggers.setExpanded(this.expandedCategories::contains);
        this.triggers.background().flex().relative(this).x(0.5F, 10).y(35).w(0.5F, -20).h(246);

        GuiLabel triggersLabel = Elements.label(IKey.lang("mappet.gui.client_settings.triggers")).anchor(0, 0.5F).background();

        triggersLabel.flex().relative(this).x(0.5F, 10).y(10).wh(140, 20);

        this.trigger = new GuiTriggerElement(mc)
                .clientOnly(true)
                .onOpen(() -> this.editingTrigger = true)
                .onChange(this::triggerChanged)
                .onClose(this::saveTriggerChanges);
        this.trigger.flex().relative(this).x(1F, -10).y(1F, -10).wh(120, 20).anchor(1F, 1F);

        this.editor = new GuiScrollElement(mc);
        this.editor.flex().relative(this).x(0.5F).y(281).w(0.5F).h(1F, -311).column(5).scroll().stretch().padding(10);

        this.hotkeys = new GuiIconElement(mc, Icons.DOWNLOAD, (b) -> this.openHotkeysEditor());
        this.hotkeys.tooltip(IKey.lang("mappet.gui.settings.hotkeys"), Direction.LEFT);
        this.hotkeys.flex().relative(this).x(1F, -16).y(20).wh(20, 20).anchor(0.5F, 0.5F);

        this.trigger.setVisible(false);

        this.states.add(this.statesTitle, this.statesSwitch, this.statesAdd, this.statesEditor);
        this.add(this.states, this.triggers, this.editor, this.trigger, triggersLabel, this.hotkeys);
    }

    private void addState(GuiIconElement element)
    {
        this.statesEditor.addNew();

        if ("~".equals(this.lastTarget))
        {
            ClientScriptManager.get().saveStates();
        }
    }

    private void openSearch(GuiIconElement element)
    {
        if (this.mc.player == null || this.mc.world == null)
        {
            return;
        }

        List<String> targets = new ArrayList<String>();

        targets.add("~");

        if (this.mc.getNetworkHandler() != null)
        {
            for (PlayerListEntry entry : this.mc.getNetworkHandler().getPlayerList())
            {
                String name = entry.getProfile().getName();

                if (this.mc.player == null || !name.equals(this.mc.player.getGameProfile().getName()))
                {
                    targets.add(name);
                }
            }
        }

        GuiStringOverlayPanel overlay = new GuiStringOverlayPanel(this.mc, IKey.lang("mappet.gui.states.pick"), false, targets, this::selectTarget);

        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay.set(this.lastTarget), 0.4F, 0.6F);
    }

    private void selectTarget(String target)
    {
        if (target == null || target.isEmpty() || target.equals(this.lastTarget))
        {
            return;
        }

        this.saveStatesTarget();

        this.lastTarget = target;
        this.remoteLoaded = false;
        this.lastOwnStates = null;

        if ("~".equals(target))
        {
            this.statesTitle.label = IKey.lang("mappet.gui.client_settings.own_states");
            this.statesEditor.set(ClientScriptManager.get().getStates());
        }
        else
        {
            this.statesTitle.label = IKey.format("mappet.gui.client_settings.player_states", target);
            this.statesEditor.set(new States().clientSide());
            Dispatcher.sendToServer(new PacketRequestClientStates(target));
        }

        this.resize();
    }

    public void fillStates(String target, NbtCompound data)
    {
        if (target == null || !target.equals(this.lastTarget))
        {
            return;
        }

        States states = new States().clientSide();

        states.deserializeNBT(data == null ? new NbtCompound() : data);
        this.statesEditor.set(states);
        this.statesTitle.label = IKey.format("mappet.gui.client_settings.player_states", target);
        this.remoteLoaded = true;
        this.resize();
    }

    private void saveStatesTarget()
    {
        if ("~".equals(this.lastTarget))
        {
            ClientScriptManager.get().saveStates();
        }
        else if (this.remoteLoaded && this.statesEditor.get() != null)
        {
            Dispatcher.sendToServer(new PacketClientStatesUpdate(this.lastTarget, this.statesEditor.get().serializeNBT()));
        }
    }

    private void toggleCategory(String category)
    {
        if (!this.expandedCategories.remove(category))
        {
            this.expandedCategories.add(category);
        }

        this.rebuildTriggers();
        this.resize();
    }

    private void openHotkeysEditor()
    {
        if (!this.loaded)
        {
            return;
        }

        this.editingHotkeys = true;

        GuiTriggerHotkeysOverlayPanel overlay = new GuiTriggerHotkeysOverlayPanel(this.mc, this.settings.hotkeys, this::saveSettings, this::closeHotkeysEditor);

        overlay.trigger.clientOnly(true);
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.7F);
    }

    private void closeHotkeysEditor()
    {
        this.editingHotkeys = false;

        if (this.pendingSettings == null)
        {
            return;
        }

        ClientSettings remote = new ClientSettings(null);

        remote.deserializeSyncNBT(this.pendingSettings);
        remote.hotkeys.hotkeys.clear();
        remote.hotkeys.hotkeys.addAll(this.settings.hotkeys.hotkeys);
        this.pendingSettings = null;
        this.applySettings(remote.serializeSyncNBT());
        this.saveSettings();
    }

    private void triggerChanged()
    {
        this.updateCurrentTrigger();
        this.saveSettings();
    }

    private void saveTriggerChanges()
    {
        this.editingTrigger = false;

        if (!this.loaded)
        {
            this.pendingSettings = null;

            return;
        }

        this.mergePendingSettings();
        this.triggerChanged();
    }

    private void mergePendingSettings()
    {
        if (this.pendingSettings == null)
        {
            return;
        }

        NbtCompound tag = this.pendingSettings;

        this.pendingSettings = null;

        ClientSettings remote = new ClientSettings(null);

        remote.deserializeSyncNBT(tag);

        Trigger local = this.settings.triggers.get(this.lastTrigger);

        if (local != null)
        {
            remote.triggers.put(this.lastTrigger, local);
        }

        this.applySettings(remote.serializeSyncNBT());
    }

    private void updateCurrentTrigger()
    {
        Label<String> current = this.triggers.getCurrentFirst();

        if (current == null || this.triggers.isCategory(current.value) || this.triggers.isNote(current.value))
        {
            return;
        }

        current.title = this.createTooltip(this.lastTrigger, this.settings.triggers.get(this.lastTrigger));
    }

    private IKey createTooltip(String key, Trigger trigger)
    {
        IKey title = IKey.lang("mappet.gui.settings.triggers." + key);

        if (trigger == null || trigger.blocks.isEmpty())
        {
            return title;
        }

        IKey count = IKey.str(" §7(§6" + trigger.blocks.size() + "§7)§r");

        return IKey.comp(title, count);
    }

    private void rebuildTriggers()
    {
        this.triggers.clear();

        Map<String, List<String>> groups = new LinkedHashMap<String, List<String>>();

        for (String key : this.settings.triggers.keySet())
        {
            if (!this.isTriggerVisible(key))
            {
                continue;
            }

            groups.computeIfAbsent(this.getTriggerCategory(key), (k) -> new ArrayList<String>()).add(key);
        }

        for (String category : TriggerCategories.order("blocks", "player", "entities", "world", "client", "voicechat", "other"))
        {
            List<String> keys = groups.get(category);

            if (keys == null || keys.isEmpty())
            {
                continue;
            }

            this.triggers.addCategory(this.createCategoryTitle(category, keys), category);

            if (!this.expandedCategories.contains(category))
            {
                continue;
            }

            for (String key : keys)
            {
                this.triggers.add(this.createTooltip(key, this.settings.triggers.get(key)), key);
            }
        }

        this.triggers.setCurrentValue(this.lastTrigger);
    }

    private IKey createCategoryTitle(String category, List<String> keys)
    {
        int blocks = 0;

        for (String key : keys)
        {
            Trigger trigger = this.settings.triggers.get(key);

            if (trigger != null)
            {
                blocks += trigger.blocks.size();
            }
        }

        IKey title = IKey.lang("mappet.gui.settings.categories." + category);

        return IKey.comp(title, IKey.str(" §7(" + blocks + ")"));
    }

    private String getTriggerCategory(String key)
    {
        String custom = TriggerCategories.getCategory(key);

        if (custom != null)
        {
            return custom;
        }

        switch (key)
        {
            case "client_lmb":
            case "client_rmb":
            case "client_jump":
            case "client_death":
            case "client_respawn":
            case "client_damage":
            case "client_sneak":
            case "client_sprint":
            case "client_hotbar_slot":
            case "client_riding":
            case "client_sleep":
            case "client_item_use":
            case "client_health_change":
            case "client_food_change":
            case "client_xp_change":
            case "client_elytra":
            case "client_swim":
            case "client_ride_entity":
            case "client_item_pickup":
                return "player";

            case "client_block_break":
            case "client_block_place":
            case "client_block_interact":
            case "client_attack_block":
                return "blocks";

            case "client_entity_attack":
            case "client_entity_interact":
                return "entities";

            case "client_dimension":
                return "world";

            case "client_voicechat_connection":
            case "client_voicechat_disable":
            case "client_voicechat_mute":
            case "client_voicechat_talk_start":
            case "client_voicechat_talk_stop":
            case "client_voicechat_talk":
                return "voicechat";

            default:
                return "client";
        }
    }

    public void fill(NbtCompound tag)
    {
        if (this.editingTrigger || this.editingHotkeys)
        {
            this.pendingSettings = tag.copy();

            return;
        }

        this.pendingSettings = null;
        this.applySettings(tag);
    }

    private boolean isTriggerVisible(String key)
    {
        return key != null && (!"voicechat".equals(this.getTriggerCategory(key)) || VoicechatCompat.isModLoaded());
    }

    private void applySettings(NbtCompound tag)
    {
        ClientSettings remote = new ClientSettings(null);

        remote.deserializeSyncNBT(tag);

        this.loaded = true;
        this.settings.triggers.clear();
        this.settings.triggers.putAll(remote.triggers);
        this.settings.hotkeys.hotkeys.clear();
        this.settings.hotkeys.hotkeys.addAll(remote.hotkeys.hotkeys);

        if (!this.isTriggerVisible(this.lastTrigger))
        {
            this.lastTrigger = "client_tick";
        }

        this.rebuildTriggers();

        Label<String> first = this.triggers.getCurrentFirst();

        if (first != null && !this.triggers.isCategory(first.value) && !this.triggers.isNote(first.value))
        {
            this.fillTrigger(first, true);
        }

        this.resize();
    }

    private void fillTrigger(Label<String> trigger, boolean select)
    {
        if (!this.loaded || this.triggers.isCategory(trigger.value) || this.triggers.isNote(trigger.value) || !this.isTriggerVisible(trigger.value))
        {
            return;
        }

        this.editor.removeAll();
        this.editor.add(new GuiText(this.mc).text(IKey.lang("mappet.gui.settings.triggers.descriptions." + trigger.value)));
        this.editor.add(Elements.label(IKey.lang("mappet.gui.settings.variables")).background().marginTop(16).marginBottom(8));

        String variables = I18n.translate("mappet.gui.settings.triggers.variables." + trigger.value);

        for (String line : variables.split("\\n"))
        {
            this.editor.add(new GuiText(this.mc).text(IKey.str(line)));
        }

        this.trigger.set(this.settings.triggers.get(trigger.value));
        this.trigger.clientOnly(true);
        this.trigger.setVisible(true);

        if (select)
        {
            this.triggers.setCurrentScroll(trigger);
        }

        this.lastTrigger = trigger.value;

        this.resize();
    }

    public void saveSettings()
    {
        if (!this.loaded)
        {
            return;
        }

        NbtCompound tag;

        if (this.pendingSettings != null && this.editingTrigger)
        {
            tag = this.createMergedSettings().serializeSyncNBT();
        }
        else if (this.pendingSettings != null && this.editingHotkeys)
        {
            ClientSettings remote = new ClientSettings(null);

            remote.deserializeSyncNBT(this.pendingSettings);
            remote.hotkeys.hotkeys.clear();
            remote.hotkeys.hotkeys.addAll(this.settings.hotkeys.hotkeys);

            tag = remote.serializeSyncNBT();
        }
        else
        {
            tag = this.settings.serializeSyncNBT();
        }

        Dispatcher.sendToServer(new PacketClientSettings(tag));
    }

    private ClientSettings createMergedSettings()
    {
        ClientSettings remote = new ClientSettings(null);

        remote.deserializeSyncNBT(this.pendingSettings);

        Trigger local = this.settings.triggers.get(this.lastTrigger);

        if (local != null)
        {
            remote.triggers.put(this.lastTrigger, local);
        }

        return remote;
    }

    public void save()
    {
        this.saveSettings();
        this.saveStatesTarget();
    }

    private boolean isTargetOnline()
    {
        if ("~".equals(this.lastTarget))
        {
            return true;
        }

        if (this.mc.getNetworkHandler() == null)
        {
            return false;
        }

        for (PlayerListEntry entry : this.mc.getNetworkHandler().getPlayerList())
        {
            if (entry.getProfile().getName().equals(this.lastTarget))
            {
                return true;
            }
        }

        return false;
    }

    @Override
    public void draw(GuiContext context)
    {
        if ("~".equals(this.lastTarget) && this.statesEditor.get() != null)
        {
            NbtCompound snapshot = this.statesEditor.get().serializeNBT();

            if (this.lastOwnStates == null)
            {
                this.lastOwnStates = snapshot;
            }
            else if (!this.lastOwnStates.equals(snapshot))
            {
                this.lastOwnStates = snapshot;
                ClientScriptManager.get().saveStates();
            }
        }

        if (!"~".equals(this.lastTarget) && !this.isTargetOnline())
        {
            this.lastTarget = "~";
            this.remoteLoaded = false;
            this.lastOwnStates = null;
            this.statesTitle.label = IKey.lang("mappet.gui.client_settings.own_states");
            this.statesEditor.set(ClientScriptManager.get().getStates());
            this.resize();
        }

        super.draw(context);
    }

    @Override
    public void appear()
    {
        super.appear();

        this.editingTrigger = false;
        this.editingHotkeys = false;
        this.loaded = false;
        this.pendingSettings = null;
        this.lastTarget = "~";
        this.remoteLoaded = false;
        this.lastOwnStates = null;

        this.statesTitle.label = IKey.lang("mappet.gui.client_settings.own_states");
        this.statesEditor.set(ClientScriptManager.get().getStates());
        this.triggers.clear();
        this.editor.removeAll();
        this.trigger.setVisible(false);

        Dispatcher.sendToServer(new PacketRequestClientSettings());
    }

    @Override
    public void disappear()
    {
        super.disappear();

        this.save();
        this.pushOwnStates();
    }

    @Override
    public void close()
    {
        super.close();

        this.save();
        this.pushOwnStates();
    }

    private void pushOwnStates()
    {
        if ("~".equals(this.lastTarget))
        {
            ClientScriptManager.get().saveStates();
            ClientScriptManager.get().flushStates();
        }
    }
}
