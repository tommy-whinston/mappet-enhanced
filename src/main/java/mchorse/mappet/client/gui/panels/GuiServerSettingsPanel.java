package mchorse.mappet.client.gui.panels;

import mchorse.mappet.EventHandler;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.integration.TriggerCategories;
import mchorse.mappet.api.misc.ServerSettings;
import mchorse.mappet.api.states.States;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.gui.events.GuiCustomCommandsOverlayPanel;
import mchorse.mappet.client.gui.events.GuiTriggerHotkeysOverlayPanel;
import mchorse.mappet.client.gui.states.GuiStatesEditor;
import mchorse.mappet.client.gui.triggers.GuiTriggerElement;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlay;
import mchorse.mappet.client.gui.utils.overlays.GuiStringOverlayPanel;
import mchorse.mappet.client.gui.utils.text.GuiText;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketRequestServerSettings;
import mchorse.mappet.network.common.content.PacketRequestStates;
import mchorse.mappet.network.common.content.PacketServerSettings;
import mchorse.mappet.network.common.content.PacketStates;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.GuiScrollElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.framework.elements.context.GuiSimpleContextMenu;
import mchorse.mappet.client.gui.utils.GuiCategoryLabelListElement;
import mchorse.mappet.client.gui.utils.GuiHoverLabelListElement;
import mchorse.mappet.compat.voicechat.VoicechatCompat;
import mchorse.mclib.client.gui.framework.elements.modals.GuiModal;
import mchorse.mclib.client.gui.framework.elements.modals.GuiPromptModal;
import mchorse.mclib.client.gui.framework.elements.utils.GuiLabel;
import mchorse.mclib.client.gui.mclib.GuiDashboardPanel;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.Label;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mappet.utils.MPEIcons;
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
import java.util.stream.Collectors;

public class GuiServerSettingsPanel extends GuiDashboardPanel<GuiMappetDashboard>
{
    public GuiElement states;

    public GuiStatesEditor statesEditor;

    public GuiLabel statesTitle;

    public GuiIconElement statesSwitch;

    public GuiIconElement statesAdd;

    public GuiCategoryLabelListElement triggers;

    public GuiTriggerElement trigger;

    public GuiIconElement hotkeys;

    public GuiIconElement commands;

    public GuiIconElement layoutToggleIcon;

    public GuiScrollElement editor;

    public GuiHoverLabelListElement<String> forgeTriggers;

    public GuiTriggerElement forgeTrigger;

    public GuiElement globalTriggersLayout;

    public GuiElement forgeTriggersLayout;

    private ServerSettings settings;

    private String lastTarget;

    private String lastTrigger = "player_chat";

    private String lastForgeTrigger = "";

    private String lastStates = "~";

    private final Set<String> expandedCategories = new HashSet<String>();

    private boolean editingTrigger;
    private boolean editingForgeTrigger;
    private NbtCompound pendingSettings;

    public GuiServerSettingsPanel(MinecraftClient mc, GuiMappetDashboard dashboard)
    {
        super(mc, dashboard);

        this.states = new GuiElement(mc);
        this.states.flex().relative(this).wh(0.5F, 1F);

        this.statesEditor = new GuiStatesEditor(mc);
        this.statesEditor.flex().relative(this.states).y(25).w(1F).h(1F, -25);
        this.statesTitle = Elements.label(IKey.str("")).anchor(0, 0.5F).background();
        this.statesTitle.flex().relative(this.states).xy(10, 10).wh(120, 20);
        this.statesSwitch = new GuiIconElement(mc, Icons.SEARCH, this::openSearch);
        this.statesSwitch.flex().relative(this.states).x(1F, -50).y(10);
        this.statesAdd = new GuiIconElement(mc, Icons.ADD, this::addState);
        this.statesAdd.flex().relative(this.states).x(1F, -30).y(10);

        this.globalTriggersLayout = new GuiElement(mc);
        this.globalTriggersLayout.flex().relative(this).wh(0.5F, 0.5F);

        this.triggers = new GuiCategoryLabelListElement(mc, (l) -> this.fillTrigger(l.get(0), false));
        this.triggers.setCategoryClick(this::toggleCategory);
        this.triggers.setExpanded(this.expandedCategories::contains);
        this.triggers.background().flex().relative(this).x(0.5F, 10).y(35).w(0.5F, -20).h(246);

        this.trigger = new GuiTriggerElement(mc)
                .onOpen(() ->
                {
                    this.editingTrigger = true;
                    this.editingForgeTrigger = false;
                })
                .onChange(this::triggerChanged)
                .onClose(this::saveTriggerChanges);
        this.trigger.flex().relative(this).x(1F, -10).y(1F, -10).wh(120, 20).anchor(1F, 1F);
        this.editor = new GuiScrollElement(mc);
        this.editor.flex().relative(this).x(0.5F).y(281).w(0.5F).h(1F, -311).column(5).scroll().stretch().padding(10);

        GuiLabel triggersLabel = Elements.label(IKey.lang("mappet.gui.settings.title")).anchor(0, 0.5F).background();

        triggersLabel.flex().relative(this).x(0.5F, 10).y(10).wh(120, 20);

        this.forgeTriggersLayout = new GuiElement(mc);
        this.forgeTriggersLayout.flex().relative(this).wh(0.5F, 0.5F);
        this.forgeTriggersLayout.setVisible(false);

        this.forgeTriggers = new GuiHoverLabelListElement<String>(mc, (l) -> this.fillForgeTrigger(l.get(0), false));
        this.forgeTriggers.background().flex().relative(this).x(0.5F, 10).y(35).w(0.5F, -20).h(246);
        this.forgeTriggers.context(() ->
                new GuiSimpleContextMenu(mc)
                        .action(Icons.ADD, IKey.lang("mappet.gui.settings.forge.add"), this::addForgeTrigger)
                        .action(Icons.ADD, IKey.lang("mappet.gui.settings.forge.add_from_list"), this::addForgeTriggerFromList)
                        .action(Icons.REMOVE, IKey.lang("mappet.gui.settings.forge.remove"), this::removeCurrentForgeTrigger));

        this.forgeTrigger = new GuiTriggerElement(mc)
                .onOpen(() ->
                {
                    this.editingTrigger = true;
                    this.editingForgeTrigger = true;
                })
                .onChange(this::forgeTriggerChanged)
                .onClose(this::saveForgeTriggerChanges);
        this.forgeTrigger.flex().relative(this).x(1F, -10).y(1F, -10).wh(120, 20).anchor(1F, 1F);

        GuiText forgeAttention = new GuiText(this.mc).text(IKey.lang("mappet.gui.settings.forge.attention"));
        forgeAttention.flex().relative(this).x(0.5F).y(281).w(0.5F).h(1F, -311);
        forgeAttention.padding(10);


        GuiLabel forgeTriggersLabel = Elements.label(IKey.lang("mappet.gui.settings.forge_title")).anchor(0, 0.5F).background();

        forgeTriggersLabel.flex().relative(this).x(0.5F, 10).y(10).wh(120, 20);

        this.hotkeys = new GuiIconElement(mc, Icons.DOWNLOAD, (b) -> this.openHotkeysEditor());
        this.hotkeys.tooltip(IKey.lang("mappet.gui.settings.hotkeys"), Direction.LEFT);
        this.hotkeys.flex().relative(this).x(1F, -16).y(20).wh(20, 20).anchor(0.5F, 0.5F);

        this.commands = new GuiIconElement(mc, MPEIcons.SLASH, (b) -> this.openCommandsEditor());
        this.commands.tooltip(IKey.lang("mappet.gui.settings.commands"), Direction.LEFT);
        this.commands.flex().relative(this).x(1F, -48).y(20).wh(20, 20).anchor(0.5F, 0.5F);

        this.layoutToggleIcon = new GuiIconElement(mc, Icons.PROCESSOR, (i) -> this.toggleTriggerLayouts());
        boolean enableForgeTriggers = Mappet.enableForgeTriggers.get();
        IKey tooltip = IKey.lang("mappet.gui.settings.forge." + (enableForgeTriggers ? "toggle_triggers" : "disabled"));
        this.layoutToggleIcon.tooltip(tooltip, Direction.LEFT).setEnabled(enableForgeTriggers);
        this.layoutToggleIcon.disabledColor(0xFF880000);
        this.layoutToggleIcon.flex().relative(this).x(1F, -80).y(20).wh(20, 20).anchor(0.5F, 0.5F);


        this.states.add(this.statesTitle, this.statesSwitch, this.statesAdd, this.statesEditor);
        this.globalTriggersLayout.add(this.triggers, this.editor, this.trigger, triggersLabel);
        this.forgeTriggersLayout.add(this.forgeTriggers, this.forgeTrigger, forgeTriggersLabel, forgeAttention);
        this.add(this.states, this.layoutToggleIcon, this.commands, this.hotkeys, this.globalTriggersLayout, this.forgeTriggersLayout);
    }

    public void toggleTriggerLayouts()
    {
        boolean trigger = this.globalTriggersLayout.isVisible();

        this.layoutToggleIcon.both(trigger ? Icons.COPY : Icons.PROCESSOR);
        this.globalTriggersLayout.setVisible(!trigger);
        this.forgeTriggersLayout.setVisible(trigger);
    }

    public void addForgeTrigger()
    {
        GuiModal.addFullModal(this, () -> new GuiPromptModal(this.mc, IKey.lang("mappet.gui.panels.modals.add"), this::addForgeTrigger));
    }

    public void addForgeTrigger(String name)
    {
        if (this.forgeTriggers.getList().contains(name))
        {
            return;
        }
        this.forgeTriggers.add(IKey.str(name), name);
        this.settings.registeredForgeTriggers.put(name, new Trigger());
        this.saveSettings();
    }

    public void removeCurrentForgeTrigger()
    {
        Label<String> current = this.forgeTriggers.getCurrentFirst();

        if (current == null)
        {
            return;
        }

        String name = current.value;

        this.forgeTriggers.remove(current);
        this.settings.registeredForgeTriggers.remove(name);
        this.forgeTrigger.setVisible(false);
        this.saveSettings();
    }

    public void addForgeTriggerFromList()
    {
        Set<String> events = EventHandler.getRegisteredEvents().stream()
                .map(EventHandler::getEventClassName).collect(Collectors.toSet());
        GuiStringOverlayPanel overlay = new GuiStringOverlayPanel(this.mc, IKey.lang("mappet.gui.forge.pick"), false, events, this::addForgeTrigger);

        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay.set(this.lastTarget), 0.5F, 0.6F);
    }

    private void triggerChanged()
    {
        this.updateCurrentTrigger();
        this.updateCategoryCount();
        this.saveSettings();
    }

    private void saveTriggerChanges()
    {
        this.editingTrigger = false;
        this.mergePendingSettings(false);
        this.triggerChanged();
    }

    private void forgeTriggerChanged()
    {
        this.updateCurrentForgeTrigger();
        this.saveSettings();
    }

    private void saveForgeTriggerChanges()
    {
        this.editingTrigger = false;
        this.mergePendingSettings(true);
        this.forgeTriggerChanged();
    }

    private ServerSettings createMergedSettings(boolean forge)
    {
        ServerSettings remote = new ServerSettings(null);

        remote.deserializeNBT(this.pendingSettings);

        if (forge)
        {
            Trigger local = this.settings.registeredForgeTriggers.get(this.lastForgeTrigger);

            if (local != null)
            {
                remote.registeredForgeTriggers.put(this.lastForgeTrigger, local);
            }
        }
        else
        {
            Trigger local = this.settings.registered.get(this.lastTrigger);

            if (local != null)
            {
                remote.registered.put(this.lastTrigger, local);
            }
        }

        return remote;
    }

    private void mergePendingSettings(boolean forge)
    {
        if (this.pendingSettings == null)
        {
            return;
        }

        ServerSettings remote = this.createMergedSettings(forge);

        this.pendingSettings = null;
        this.applySettings(remote);
    }

    private void updateCurrentTrigger()
    {
        Label<String> current = this.triggers.getCurrentFirst();

        if (current == null || this.triggers.isCategory(current.value) || this.triggers.isNote(current.value))
        {
            return;
        }

        Trigger trigger = this.getTriggerMap(this.lastTrigger).get(this.lastTrigger);

        current.title = this.createTooltip(this.lastTrigger, trigger);
    }

    private void updateCurrentForgeTrigger()
    {
        Trigger trigger = this.settings.registeredForgeTriggers.get(this.lastForgeTrigger);

        this.forgeTriggers.getCurrentFirst().title = this.createForgeTooltip(this.lastForgeTrigger, trigger);
    }

    public IKey createTooltip(String key, Trigger trigger)
    {
        IKey title = IKey.lang("mappet.gui.settings.triggers." + key);

        if (trigger.blocks.isEmpty())
        {
            return title;
        }

        IKey count = IKey.str(" §7(§6" + trigger.blocks.size() + "§7)§r");

        return IKey.comp(title, count);
    }

    public IKey createForgeTooltip(String key, Trigger trigger)
    {
        IKey title = IKey.str(key);

        if (trigger.blocks.isEmpty())
        {
            return title;
        }

        IKey count = IKey.str(" §7(§6" + trigger.blocks.size() + "§7)§r");

        return IKey.comp(title, count);
    }

    private void openSearch(GuiIconElement element)
    {
        List<String> targets = new ArrayList<String>();

        targets.add("~");

        if (this.mc.getNetworkHandler() != null)
        {
            for (PlayerListEntry entry : this.mc.getNetworkHandler().getPlayerList())
            {
                targets.add(entry.getProfile().getName());
            }
        }

        GuiStringOverlayPanel overlay = new GuiStringOverlayPanel(this.mc, IKey.lang("mappet.gui.states.pick"), false, targets, (target) ->
        {
            if (target.isEmpty())
            {
                return;
            }

            this.save();

            Dispatcher.sendToServer(new PacketRequestStates(target));
        });

        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay.set(this.lastTarget), 0.4F, 0.6F);
    }

    private void addState(GuiIconElement element)
    {
        this.statesEditor.addNew();
    }

    private void openHotkeysEditor()
    {
        GuiTriggerHotkeysOverlayPanel overlay = new GuiTriggerHotkeysOverlayPanel(this.mc, this.settings.hotkeys, this::saveSettings);

        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.7F);
    }

    private void openCommandsEditor()
    {
        GuiCustomCommandsOverlayPanel overlay = new GuiCustomCommandsOverlayPanel(this.mc, this.settings.commands, this::saveSettings);

        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.7F);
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

    private void rebuildTriggers()
    {
        this.triggers.clear();

        Map<String, List<String>> groups = new LinkedHashMap<String, List<String>>();

        for (String key : this.settings.registered.keySet())
        {
            if (!this.isTriggerVisible(key))
            {
                continue;
            }

            groups.computeIfAbsent(this.getTriggerCategory(key), (k) -> new ArrayList<String>()).add(key);
        }

        for (String category : TriggerCategories.order("blocks", "server", "world", "player", "entities", "voicechat", "other"))
        {
            List<String> keys = groups.get(category);

            if (keys == null || keys.isEmpty())
            {
                continue;
            }

            this.triggers.addCategory(this.createCategoryTitle(category), category);

            if (!this.expandedCategories.contains(category))
            {
                continue;
            }

            for (String key : keys)
            {
                this.triggers.add(this.createTooltip(key, this.settings.registered.get(key)), key);
            }
        }

        this.triggers.setCurrentValue(this.lastTrigger);
    }

    private IKey createCategoryTitle(String category)
    {
        int blocks = 0;

        for (Map.Entry<String, Trigger> entry : this.settings.registered.entrySet())
        {
            if (entry.getValue() != null && this.isTriggerVisible(entry.getKey()) && this.getTriggerCategory(entry.getKey()).equals(category))
            {
                blocks += entry.getValue().blocks.size();
            }
        }

        IKey title = IKey.lang("mappet.gui.settings.categories." + category);

        return IKey.comp(title, IKey.str(" §7(" + blocks + ")"));
    }

    private void updateCategoryCount()
    {
        if (this.settings == null || this.lastTrigger == null || this.lastTrigger.isEmpty())
        {
            return;
        }

        String category = this.getTriggerCategory(this.lastTrigger);

        this.triggers.updateCategory(this.createCategoryTitle(category), category);
    }

    public void fill(NbtCompound tag)
    {
        if (this.editingTrigger)
        {
            this.pendingSettings = tag.copy();

            return;
        }

        ServerSettings settings = new ServerSettings(null);

        settings.deserializeNBT(tag);
        this.pendingSettings = null;
        this.applySettings(settings);
    }

    private boolean isTriggerVisible(String key)
    {
        return key != null && (!"voicechat".equals(this.getTriggerCategory(key)) || VoicechatCompat.hasServerVoicechat());
    }

    public void refreshVoicechatVisibility()
    {
        if (this.settings == null || this.editingTrigger || this.editingForgeTrigger)
        {
            return;
        }

        if (!this.isTriggerVisible(this.lastTrigger))
        {
            this.lastTrigger = "player_chat";
        }

        this.applySettings(this.settings);
    }

    private void applySettings(ServerSettings settings)
    {
        this.settings = settings;

        if (!this.isTriggerVisible(this.lastTrigger))
        {
            this.lastTrigger = "player_chat";
        }

        this.rebuildTriggers();

        this.forgeTriggers.clear();

        for (String key : this.settings.registeredForgeTriggers.keySet())
        {
            this.forgeTriggers.add(this.createForgeTooltip(key, this.settings.registeredForgeTriggers.get(key)), key);
        }

        this.forgeTriggers.sort();
        this.forgeTrigger.setVisible(false);

        Label<String> first = this.triggers.getCurrentFirst();

        if (first != null && !this.triggers.isCategory(first.value) && !this.triggers.isNote(first.value))
        {
            this.fillTrigger(first, true);
        }

        this.refreshEditor();
        this.resize();
    }

    private void refreshEditor()
    {
        if (this.lastTrigger == null || this.lastTrigger.isEmpty() || !this.isTriggerVisible(this.lastTrigger))
        {
            return;
        }

        this.trigger.set(this.settings.registered.get(this.lastTrigger));
        this.trigger.clientOnly(false);
    }

    private Map<String, Trigger> getTriggerMap(String key)
    {
        return this.settings.registered;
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
            case "block_break":
            case "block_place":
            case "block_interact":
            case "block_click":
            case "block_explode":
            case "block_burn":
            case "block_grow":
            case "block_piston":
            case "block_redstone":
            case "block_inventory_change":
                return "blocks";

            case "server_load":
            case "server_tick":
            case "server_stop":
            case "client_data":
                return "server";

            case "player_chat":
            case "player_tick":
            case "player_dimension_change":
            case "player_sleep":
            case "player_wake_up":
            case "player_use_item":
            case "player_stop_use_item":
            case "player_finish_use_item":
            case "player_kill_entity":
            case "player_level_change":
            case "player_food_change":
            case "player_gui_open":
            case "player_gui_close":
            case "player_health_change":
            case "player_xp_change":
            case "player_hotbar_slot":
            case "player_swap_hands":
            case "player_sneak":
            case "player_sprint":
            case "player_elytra":
            case "player_swim":
            case "player_ride_entity":
            case "player_item_break":
            case "player_projectile_hit":
            case "player_advancement":
            case "player_craft_item":
            case "player_smelt_item":
            case "player_enchant_item":
            case "player_anvil_item":
            case "player_fish":
            case "player_tame_entity":
            case "player_breed_entity":
            case "player_shear_entity":
            case "player_command":
            case "player_login":
            case "player_logout":
            case "player_lmb":
            case "player_rmb":
            case "player_respawn":
            case "player_death":
            case "player_item_pickup":
            case "player_item_toss":
            case "player_item_interact":
            case "player_entity_interact":
            case "player_close_container":
            case "player_open_container":
            case "player_journal":
            case "player_entity_leash":
                return "player";

            case "entity_damaged":
            case "entity_attacked":
            case "entity_death":
            case "entity_dimension_change":
            case "entity_mount":
            case "entity_dismount":
            case "living_knockback":
            case "living_equipment_change":
            case "projectile_impact":
                return "entities";

            case "state_changed":
            case "world_load":
            case "world_unload":
                return "world";

            case "voicechat_connect":
            case "voicechat_disconnect":
            case "voicechat_disable":
            case "voicechat_talk_start":
            case "voicechat_talk_stop":
            case "voicechat_talk":
            case "voicechat_group_create":
            case "voicechat_group_join":
            case "voicechat_group_leave":
            case "voicechat_group_remove":
                return "voicechat";

            default:
                return "other";
        }
    }

    private void fillTrigger(Label<String> trigger, boolean select)
    {
        if (this.triggers.isCategory(trigger.value) || this.triggers.isNote(trigger.value) || !this.isTriggerVisible(trigger.value))
        {
            return;
        }

        this.editor.removeAll();
        this.editor.add(new GuiText(this.mc).text(IKey.lang("mappet.gui.settings.triggers.descriptions." + trigger.value))); //THIS
        this.editor.add(Elements.label(IKey.lang("mappet.gui.settings.variables")).background().marginTop(16).marginBottom(8));

        String variables = I18n.translate("mappet.gui.settings.triggers.variables." + trigger.value);

        for (String line : variables.split("\\n"))
        {
            this.editor.add(new GuiText(this.mc).text(IKey.str(line)));
        }

        this.trigger.set(this.getTriggerMap(trigger.value).get(trigger.value));
        this.trigger.clientOnly(false);

        if (select)
        {
            this.triggers.setCurrentScroll(trigger);
        }

        this.lastTrigger = trigger.value;

        this.resize();
    }

    private void fillForgeTrigger(Label<String> trigger, boolean select)
    {
        this.forgeTrigger.set(this.settings.registeredForgeTriggers.get(trigger.value));
        this.forgeTrigger.clientOnly(false);
        this.forgeTrigger.setVisible(true);

        if (select)
        {
            this.forgeTriggers.setCurrentScroll(trigger);
        }

        this.lastForgeTrigger = trigger.value;

        this.resize();
    }

    public void fillStates(String target, NbtCompound data)
    {
        States states = new States();

        this.statesTitle.label = target.equals("~") ? IKey.lang("mappet.gui.states.server") : IKey.format("mappet.gui.states.player", target);
        states.deserializeNBT(data);
        this.statesEditor.set(states);
        this.lastTarget = target;
    }

    public void saveSettings()
    {
        if (this.settings != null)
        {
            NbtCompound tag = this.pendingSettings != null && this.editingTrigger
                ? this.createMergedSettings(this.editingForgeTrigger).serializeNBT()
                : this.settings.serializeNBT();

            Dispatcher.sendToServer(new PacketServerSettings(tag));
        }
    }

    public void save()
    {
        this.saveSettings();

        if (this.statesEditor.get() != null)
        {
            Dispatcher.sendToServer(new PacketStates(this.lastTarget, this.statesEditor.get().serializeNBT()));
        }
    }

    @Override
    public void appear()
    {
        super.appear();

        this.editingTrigger = false;

        Dispatcher.sendToServer(new PacketRequestServerSettings());
        Dispatcher.sendToServer(new PacketRequestStates(this.lastStates));
    }

    @Override
    public void disappear()
    {
        super.disappear();

        this.save();
    }

    @Override
    public void close()
    {
        super.close();

        this.save();
        this.statesEditor.set(null);
    }
}