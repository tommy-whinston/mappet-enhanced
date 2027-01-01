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
import mchorse.mappet.client.gui.utils.GuiHoverLabelListElement;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlay;
import mchorse.mappet.client.gui.utils.overlays.GuiStringOverlayPanel;
import mchorse.mappet.client.gui.utils.text.GuiText;
import mchorse.mappet.compat.voicechat.VoicechatCompat;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketRequestServerSettings;
import mchorse.mappet.network.common.content.PacketRequestStates;
import mchorse.mappet.network.common.content.PacketServerSettings;
import mchorse.mappet.network.common.content.PacketStates;
import mchorse.mappet.utils.MPEIcons;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.GuiScrollElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.framework.elements.context.GuiSimpleContextMenu;
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.framework.elements.modals.GuiModal;
import mchorse.mclib.client.gui.framework.elements.modals.GuiPromptModal;
import mchorse.mclib.client.gui.framework.elements.utils.GuiLabel;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.mclib.GuiDashboardPanel;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.Label;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.McLib;
import mchorse.mclib.utils.Direction;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.nbt.NbtCompound;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class GuiServerSettingsPanel extends GuiDashboardPanel<GuiMappetDashboard>
{
    static final int EVENT_COLUMNS = 5;
    static final int EVENT_CARD_HEIGHT = 80;
    private static final Pattern CHIP_PATTERN = Pattern.compile("\u00a76([^\u00a7]+?)\u00a7r");

    public GuiServerTabs tabs;

    public GuiElement eventsView;
    public GuiElement statesView;

    public GuiElement globalTriggersLayout;
    public GuiElement forgeTriggersLayout;

    public GuiStatesEditor statesEditor;

    public GuiLabel statesTitle;

    public GuiIconElement statesSwitch;

    public GuiIconElement statesAdd;

    public GuiIconElement hotkeys;

    public GuiIconElement commands;

    public GuiIconElement layoutToggleIcon;

    public GuiCategoryFilter categoryFilter;

    public GuiTextElement eventsSearch;

    public GuiScrollElement eventsScroll;

    public GuiHoverLabelListElement<String> forgeTriggers;

    public GuiTriggerElement forgeTrigger;

    private ServerSettings settings;

    private String lastTarget;

    private String lastTrigger = "player_chat";

    private String lastForgeTrigger = "";

    private String lastStates = "~";

    private String selectedCategory = "all";

    private String eventSearch = "";

    private int activeTab;

    private boolean editingTrigger;
    private boolean editingForgeTrigger;
    private NbtCompound pendingSettings;

    public GuiServerSettingsPanel(MinecraftClient mc, GuiMappetDashboard dashboard)
    {
        super(mc, dashboard);

        this.tabs = new GuiServerTabs(mc, new String[] {
            "mappet.gui.settings.tab.states",
            "mappet.gui.settings.tab.events"
        }, this::setTab);
        this.tabs.flex().relative(this).xy(8, 1).w(310).h(20);

        this.hotkeys = new GuiIconElement(mc, Icons.DOWNLOAD, (b) -> this.openHotkeysEditor());
        this.hotkeys.tooltip(IKey.lang("mappet.gui.settings.hotkeys"), Direction.LEFT);
        this.hotkeys.flex().relative(this).x(1F, -15).y(11).wh(18, 18).anchor(0.5F, 0.5F);

        this.commands = new GuiIconElement(mc, MPEIcons.SLASH, (b) -> this.openCommandsEditor());
        this.commands.tooltip(IKey.lang("mappet.gui.settings.commands"), Direction.LEFT);
        this.commands.flex().relative(this).x(1F, -43).y(11).wh(18, 18).anchor(0.5F, 0.5F);

        this.layoutToggleIcon = new GuiIconElement(mc, Icons.PROCESSOR, (i) -> this.toggleTriggerLayouts());
        boolean enableForgeTriggers = Mappet.enableForgeTriggers.get();
        IKey tooltip = IKey.lang("mappet.gui.settings.forge." + (enableForgeTriggers ? "toggle_triggers" : "disabled"));
        this.layoutToggleIcon.tooltip(tooltip, Direction.LEFT).setEnabled(enableForgeTriggers);
        this.layoutToggleIcon.disabledColor(0xFF880000);
        this.layoutToggleIcon.flex().relative(this).x(1F, -71).y(11).wh(18, 18).anchor(0.5F, 0.5F);

        this.buildEventsView(mc);
        this.buildStatesView(mc);

        this.add(this.eventsView, this.statesView, this.tabs, this.layoutToggleIcon, this.commands, this.hotkeys);
        this.setTab(0);
    }

    private void buildEventsView(MinecraftClient mc)
    {
        this.eventsView = new GuiElement(mc);
        this.eventsView.flex().relative(this).x(0).y(23).w(1F).h(1F, -23);

        this.globalTriggersLayout = new GuiElement(mc);
        this.globalTriggersLayout.flex().relative(this.eventsView).wh(1F, 1F);

        this.categoryFilter = new GuiCategoryFilter(mc, (category) ->
        {
            this.selectedCategory = category;
            this.rebuildEventGrid();
        });
        this.categoryFilter.flex().relative(this.globalTriggersLayout).xy(8, 5).w(1F, -204).h(18);

        this.eventsSearch = new GuiTextElement(mc, 100, (text) ->
        {
            this.eventSearch = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
            this.rebuildEventGrid();
        });
        this.eventsSearch.tooltip(IKey.lang("mappet.gui.settings.search"));
        this.eventsSearch.flex().relative(this.globalTriggersLayout).x(1F, -192).y(5).w(184).h(18);

        GuiLabel hint = Elements.label(IKey.lang("mappet.gui.settings.triggers_hint")).color(0x9ba4b0);
        hint.flex().relative(this.globalTriggersLayout).xy(10, 27).w(1F, -20).h(11);

        this.eventsScroll = new GuiScrollElement(mc);
        this.eventsScroll.flex().relative(this.globalTriggersLayout).x(4).y(40).w(1F, -8).h(1F, -42)
            .column(3).vertical().stretch().scroll().padding(4);
        this.eventsScroll.scroll.scrollSpeed *= 2;

        this.globalTriggersLayout.add(this.categoryFilter, this.eventsSearch, hint, this.eventsScroll);

        this.forgeTriggersLayout = new GuiElement(mc);
        this.forgeTriggersLayout.flex().relative(this.eventsView).wh(1F, 1F);
        this.forgeTriggersLayout.setVisible(false);

        GuiLabel forgeTriggersLabel = Elements.label(IKey.lang("mappet.gui.settings.forge_title")).anchor(0, 0.5F).background();
        forgeTriggersLabel.flex().relative(this.forgeTriggersLayout).xy(12, 12).wh(260, 20);

        this.forgeTriggers = new GuiHoverLabelListElement<String>(mc, (l) -> this.fillForgeTrigger(l.get(0), false));
        this.forgeTriggers.background().flex().relative(this.forgeTriggersLayout).xy(10, 38).w(0.46F, -10).h(1F, -48);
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
        this.forgeTrigger.flex().relative(this.forgeTriggersLayout).x(1F, -12).y(1F, -12).wh(150, 20).anchor(1F, 1F);

        GuiText forgeAttention = new GuiText(this.mc).text(IKey.lang("mappet.gui.settings.forge.attention"));
        forgeAttention.flex().relative(this.forgeTriggersLayout).x(0.46F, 8).y(38).w(0.54F, -18).h(1F, -60);
        forgeAttention.padding(10);

        this.forgeTriggersLayout.add(this.forgeTriggers, this.forgeTrigger, forgeTriggersLabel, forgeAttention);
        this.eventsView.add(this.globalTriggersLayout, this.forgeTriggersLayout);
    }

    private void buildStatesView(MinecraftClient mc)
    {
        this.statesView = new GuiElement(mc);
        this.statesView.flex().relative(this).x(0).y(23).w(1F).h(1F, -23);
        this.statesView.setVisible(false);

        this.statesTitle = Elements.label(IKey.str("")).anchor(0, 0.5F).background();
        this.statesTitle.flex().relative(this.statesView).xy(10, 9).w(1F, -96).h(18);

        this.statesSwitch = new GuiIconElement(mc, Icons.SEARCH, this::openSearch);
        this.statesSwitch.tooltip(IKey.lang("mappet.gui.states.pick"), Direction.LEFT);
        this.statesSwitch.flex().relative(this.statesView).x(1F, -44).y(4).wh(18, 18);

        this.statesAdd = new GuiIconElement(mc, Icons.ADD, this::addState);
        this.statesAdd.tooltip(IKey.lang("mappet.gui.states.add"), Direction.LEFT);
        this.statesAdd.flex().relative(this.statesView).x(1F, -22).y(4).wh(18, 18);

        this.statesEditor = new GuiStatesEditor(mc);
        this.statesEditor.flex().relative(this.statesView).x(0).y(24).w(1F).h(1F, -24);

        this.statesView.add(this.statesTitle, this.statesSwitch, this.statesAdd, this.statesEditor);
    }

    private void setTab(int index)
    {
        this.activeTab = index;
        this.tabs.setActive(index);
        this.statesView.setVisible(index == 0);
        this.eventsView.setVisible(index == 1);
        this.layoutToggleIcon.setVisible(index == 1);
        this.resize();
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

    private void saveTriggerChanges()
    {
        this.editingTrigger = false;
        this.mergePendingSettings(false);
        this.saveSettings();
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

    private void updateCurrentForgeTrigger()
    {
        Label<String> current = this.forgeTriggers.getCurrentFirst();

        if (current == null)
        {
            return;
        }

        Trigger trigger = this.settings.registeredForgeTriggers.get(this.lastForgeTrigger);

        current.title = this.createForgeTooltip(this.lastForgeTrigger, trigger);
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

        this.lastTarget = target;
        this.statesTitle.label = target.equals("~") ? IKey.lang("mappet.gui.states.server") : IKey.format("mappet.gui.states.player", target);
        states.deserializeNBT(data);
        this.statesEditor.set(states);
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

        if (this.lastTarget != null && this.statesEditor.get() != null)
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

        this.categoryFilter.setCategories(this.collectCategories(), this.selectedCategory);
        this.rebuildEventGrid();

        this.forgeTriggers.clear();

        for (String key : this.settings.registeredForgeTriggers.keySet())
        {
            this.forgeTriggers.add(this.createForgeTooltip(key, this.settings.registeredForgeTriggers.get(key)), key);
        }

        this.forgeTriggers.sort();
        this.forgeTrigger.setVisible(false);
        this.resize();
    }

    private List<String> collectCategories()
    {
        LinkedHashSet<String> categories = new LinkedHashSet<String>();

        categories.add("all");

        if (this.settings == null)
        {
            return new ArrayList<String>(categories);
        }

        for (String category : TriggerCategories.order("blocks", "server", "world", "player", "entities", "voicechat", "other"))
        {
            for (String key : this.settings.registered.keySet())
            {
                if (this.isTriggerVisible(key) && category.equals(this.getTriggerCategory(key)))
                {
                    categories.add(category);

                    break;
                }
            }
        }

        for (String key : this.settings.registered.keySet())
        {
            if (this.isTriggerVisible(key))
            {
                categories.add(this.getTriggerCategory(key));
            }
        }

        return new ArrayList<String>(categories);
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
            case "region_enter":
            case "region_exit":
                return "world";

            case "faction_changed":
                return "entities";

            case "quest_started":
            case "quest_completed":
            case "quest_failed":
            case "quest_objective":
                return "player";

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

    private void rebuildEventGrid()
    {
        if (this.eventsScroll == null || this.settings == null)
        {
            return;
        }

        this.eventsScroll.removeAll();

        List<String> keys = new ArrayList<String>();
        String query = this.eventSearch;

        for (String key : this.settings.registered.keySet())
        {
            if (!this.isTriggerVisible(key))
            {
                continue;
            }

            if (!"all".equals(this.selectedCategory) && !this.getTriggerCategory(key).equals(this.selectedCategory))
            {
                continue;
            }

            if (!query.isEmpty())
            {
                String title = I18n.translate("mappet.gui.settings.triggers." + key).toLowerCase(Locale.ROOT);
                String description = I18n.translate("mappet.gui.settings.triggers.descriptions." + key).toLowerCase(Locale.ROOT);

                if (!title.contains(query) && !description.contains(query) && !key.toLowerCase(Locale.ROOT).contains(query))
                {
                    continue;
                }
            }

            keys.add(key);
        }

        if (keys.isEmpty())
        {
            GuiText empty = new GuiText(this.mc).text(IKey.lang("mappet.gui.settings.no_events"));
            empty.marginTop(14);
            this.eventsScroll.add(empty);
            this.eventsScroll.resize();

            return;
        }

        for (int start = 0; start < keys.size(); start += EVENT_COLUMNS)
        {
            GuiElement row = new GuiElement(this.mc);

            row.flex().h(EVENT_CARD_HEIGHT);

            for (int col = 0; col < EVENT_COLUMNS; col++)
            {
                int index = start + col;

                if (index >= keys.size())
                {
                    break;
                }

                String key = keys.get(index);
                Trigger trigger = this.settings.registered.get(key);
                GuiTriggerElement element = new GuiTriggerElement(this.mc);

                element.set(trigger);
                element.clientOnly(false);
                element.onOpen(() ->
                {
                    this.editingTrigger = true;
                    this.editingForgeTrigger = false;
                    this.lastTrigger = key;
                });
                element.onChange(this::saveSettings);
                element.onClose(this::saveTriggerChanges);

                GuiServerEventCard card = new GuiServerEventCard(this.mc, key, this.parseChips(key), element);

                card.flex().relative(row).x(col / (float) EVENT_COLUMNS, 1).y(0)
                    .w(1F / EVENT_COLUMNS, -3).h(EVENT_CARD_HEIGHT);
                row.add(card);
            }

            this.eventsScroll.add(row.marginTop(start == 0 ? 1 : 3));
        }

        this.eventsScroll.resize();
    }

    static java.util.LinkedHashMap<String, String> parseChips(String key)
    {
        java.util.LinkedHashMap<String, String> chips = new java.util.LinkedHashMap<String, String>();
        String variables = I18n.translate("mappet.gui.settings.triggers.variables." + key);

        for (String line : variables.split("\\n"))
        {
            Matcher matcher = CHIP_PATTERN.matcher(line);
            String description = line.replaceAll("\u00a7[0-9a-fk-orA-FK-OR]", "").trim();

            while (matcher.find())
            {
                String chip = matcher.group(1).trim();

                if (!chip.isEmpty())
                {
                    chips.putIfAbsent(chip, description);
                }
            }
        }

        return chips;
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

    /** Two-tab switch at the top of the server panel. */
    public static class GuiServerTabs extends GuiElement
    {
        private final String[] keys;
        private final java.util.function.IntConsumer callback;
        private int active;

        GuiServerTabs(MinecraftClient mc, String[] keys, java.util.function.IntConsumer callback)
        {
            super(mc);

            this.keys = keys;
            this.callback = callback;
        }

        void setActive(int active)
        {
            this.active = active;
        }

        private int tabWidth()
        {
            return Math.max(1, this.area.w / this.keys.length);
        }

        @Override
        public void draw(GuiContext context)
        {
            int x = this.area.x;
            int y = this.area.y;
            int w = this.area.w;
            int h = this.area.h;
            int primary = McLib.primaryColor.get() & 0xffffff;

            GuiDraw.drawRect(x, y, x + w, y + h, 0xFF0C0E11);
            GuiDraw.drawRect(x, y + h - 1, x + w, y + h, 0xFF2A2E35);

            int tabW = this.tabWidth();

            for (int i = 0; i < this.keys.length; i++)
            {
                int tx = x + i * tabW;
                int right = i == this.keys.length - 1 ? x + w : tx + tabW;
                boolean selected = i == this.active;
                boolean hover = context.mouseX >= tx && context.mouseX < right
                    && context.mouseY >= y && context.mouseY < y + h;

                if (selected)
                {
                    GuiDraw.drawRect(tx, y, right, y + h - 1, 0xFF1D1226);
                    GuiDraw.drawRect(tx, y + h - 3, right, y + h, primary);
                }
                else if (hover)
                {
                    GuiDraw.drawRect(tx, y, right, y + h - 1, 0xFF171A1F);
                }

                if (i > 0)
                {
                    GuiDraw.drawRect(tx, y + 5, tx + 1, y + h - 5, 0xFF22262C);
                }

                String label = I18n.translate(this.keys[i]);
                int color = selected ? 0xFFFFFFFF : (hover ? 0xFFE6E8EB : 0xFF9AA0A6);
                int textX = tx + (right - tx - this.font.getWidth(label)) / 2;
                int textY = y + Math.max(0, (h - 1 - this.font.fontHeight) / 2);

                GuiDraw.drawString(this.font, label, textX, textY, color, false);
            }
        }

        @Override
        public boolean mouseClicked(GuiContext context)
        {
            if (this.area.isInside(context) && context.mouseButton == 0)
            {
                int index = (context.mouseX - this.area.x) / this.tabWidth();

                if (index >= 0 && index < this.keys.length)
                {
                    this.callback.accept(index);

                    return true;
                }
            }

            return super.mouseClicked(context);
        }
    }

    /** Category chips row, short enough to fit in one line. */
    public static class GuiCategoryFilter extends GuiElement
    {
        private final Consumer<String> callback;
        private List<String> categories = new ArrayList<String>();
        private String selected = "all";

        GuiCategoryFilter(MinecraftClient mc, Consumer<String> callback)
        {
            super(mc);

            this.callback = callback;
        }

        void setCategories(List<String> categories, String selected)
        {
            this.categories = new ArrayList<String>(categories);

            if (!this.categories.contains(selected))
            {
                selected = "all";
            }

            this.selected = selected;
        }

        private String label(String category)
        {
            return "all".equals(category)
                ? I18n.translate("mappet.gui.settings.category_all")
                : I18n.translate("mappet.gui.settings.categories." + category);
        }

        @Override
        public void draw(GuiContext context)
        {
            int x = this.area.x;
            int y = this.area.y + 1;
            int h = Math.max(14, this.area.h - 2);
            int primary = McLib.primaryColor.get() & 0xffffff;

            for (String category : this.categories)
            {
                String label = this.label(category);
                int width = this.font.getWidth(label) + 12;

                if (x + width > this.area.ex())
                {
                    break;
                }

                boolean active = category.equals(this.selected);
                boolean hover = context.mouseX >= x && context.mouseX < x + width
                    && context.mouseY >= y && context.mouseY < y + h;

                GuiDraw.drawRect(x, y, x + width, y + h, active ? 0xFF1D1226 : (hover ? 0xFF1B1F24 : 0xFF14181D));
                GuiDraw.drawRect(x, y, x + width, y + 1, active ? primary : 0xFF2E353F);
                GuiDraw.drawRect(x, y + h - 1, x + width, y + h, active ? primary : 0xFF2E353F);
                GuiDraw.drawRect(x, y, x + 1, y + h, active ? primary : 0xFF2E353F);
                GuiDraw.drawRect(x + width - 1, y, x + width, y + h, active ? primary : 0xFF2E353F);
                GuiDraw.drawString(this.font, label, x + 5, y + Math.max(0, (h - this.font.fontHeight) / 2),
                    active ? 0xFFFFFFFF : (hover ? 0xFFE6E8EB : 0xFFA0A8B2), false);
                x += width + 4;
            }
        }

        @Override
        public boolean mouseClicked(GuiContext context)
        {
            int x = this.area.x;
            int y = this.area.y + 1;
            int h = Math.max(14, this.area.h - 2);

            if (context.mouseButton == 0 && context.mouseY >= y && context.mouseY < y + h)
            {
                for (String category : this.categories)
                {
                    int width = this.font.getWidth(this.label(category)) + 12;

                    if (x + width > this.area.ex())
                    {
                        break;
                    }

                    if (context.mouseX >= x && context.mouseX < x + width)
                    {
                        this.selected = category;
                        this.callback.accept(category);

                        return true;
                    }

                    x += width + 4;
                }
            }

            return super.mouseClicked(context);
        }
    }

    /** Server event card with variable chips, a title and an edit-actions button. */
    public static class GuiServerEventCard extends GuiElement
    {
        private final String key;
        private final String title;
        private final java.util.LinkedHashMap<String, String> chips;
        private final IKey description;

        GuiServerEventCard(MinecraftClient mc, String key, java.util.LinkedHashMap<String, String> chips, GuiTriggerElement trigger)
        {
            super(mc);

            this.key = key;
            this.title = I18n.translate("mappet.gui.settings.triggers." + key);
            this.chips = chips;
            this.description = IKey.lang("mappet.gui.settings.triggers.descriptions." + key);

            this.tooltip(this.description);
            trigger.flex().relative(this).x(6).y(1F, -22).w(1F, -12).h(19);
            this.add(trigger);
        }

        private int chipColor(String chip)
        {
            switch (chip)
            {
                case "x":
                case "y":
                case "z":
                    return 0xFF5B3E73;
                case "world":
                    return 0xFF2F6B46;
                case "block":
                case "state_*":
                    return 0xFF475E36;
                case "player":
                    return 0xFF7A5128;
                case "hand":
                case "face":
                    return 0xFF2B5F7A;
                default:
                    return 0xFF444C56;
            }
        }

        private String drawChips(GuiContext context, int startX, int startY, int maxWidth, int maxY)
        {
            int cx = startX;
            int cy = startY;
            String hovered = null;

            for (Map.Entry<String, String> entry : this.chips.entrySet())
            {
                String chip = entry.getKey();
                int cw = this.font.getWidth(chip) + 8;

                if (cx + cw > startX + maxWidth)
                {
                    cx = startX;
                    cy += 11;
                }

                if (cy + 10 > maxY)
                {
                    break;
                }

                int color = this.chipColor(chip);

                GuiDraw.drawRect(cx, cy, cx + cw, cy + 10, 0xFF11161C);
                GuiDraw.drawRect(cx + 1, cy + 1, cx + cw - 1, cy + 9, color);
                context.drawContext.drawTextWithShadow(this.font, chip, cx + 4, cy + 1, 0xfff0f0f0);

                if (context.mouseX >= cx && context.mouseX < cx + cw && context.mouseY >= cy && context.mouseY < cy + 10)
                {
                    hovered = entry.getValue();
                }

                cx += cw + 3;
            }

            return hovered;
        }

        @Override
        public void draw(GuiContext context)
        {
            int x = this.area.x;
            int y = this.area.y;
            int w = this.area.w;
            int h = this.area.h;

            if (w <= 0 || h <= 0)
            {
                return;
            }

            boolean hover = this.area.isInside(context);
            int primary = McLib.primaryColor.get() & 0xffffff;
            int border = hover ? (0xFF000000 | primary) : 0xFF2E353F;

            context.drawContext.fill(x, y, x + w, y + h, hover ? 0xFF141A21 : 0xFF0D1116);
            GuiDraw.drawRect(x, y, x + w, y + 1, border);
            GuiDraw.drawRect(x, y + h - 1, x + w, y + h, border);
            GuiDraw.drawRect(x, y, x + 1, y + h, border);
            GuiDraw.drawRect(x + w - 1, y, x + w, y + h, border);

            int titleHeight = GuiDraw.drawMultiText(this.font, this.title, x + 6, y + 4, 0xffffff,
                Math.max(20, w - 12), 9);

            String hovered = this.drawChips(context, x + 6, y + 4 + titleHeight + 2, w - 12, y + h - 24);

            this.tooltip(hovered == null ? this.description : IKey.str(hovered));
            super.draw(context);
        }
    }
}
