package mchorse.mappet.client.gui.panels;

import mchorse.mappet.api.integration.TriggerCategories;
import mchorse.mappet.api.misc.ClientSettings;
import mchorse.mappet.api.states.States;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.gui.events.GuiTriggerHotkeysOverlayPanel;
import mchorse.mappet.client.gui.states.GuiStatesEditor;
import mchorse.mappet.client.gui.triggers.GuiTriggerElement;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlay;
import mchorse.mappet.client.gui.utils.overlays.GuiStringOverlayPanel;
import mchorse.mappet.client.scripts.ClientScriptManager;
import mchorse.mappet.compat.voicechat.VoicechatCompat;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketClientSettings;
import mchorse.mappet.network.common.content.PacketClientStatesUpdate;
import mchorse.mappet.network.common.content.PacketRequestClientSettings;
import mchorse.mappet.network.common.content.PacketRequestClientStates;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.GuiScrollElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiLabel;
import mchorse.mclib.client.gui.mclib.GuiDashboardPanel;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.utils.Direction;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.nbt.NbtCompound;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class GuiClientSettingsPanel extends GuiDashboardPanel<GuiMappetDashboard>
{
    private static final int EVENT_COLUMNS = GuiServerSettingsPanel.EVENT_COLUMNS;
    private static final int EVENT_CARD_HEIGHT = GuiServerSettingsPanel.EVENT_CARD_HEIGHT;

    public GuiServerSettingsPanel.GuiServerTabs tabs;

    public GuiElement eventsView;
    public GuiElement statesView;

    public GuiStatesEditor statesEditor;

    public GuiLabel statesTitle;

    public GuiIconElement statesSwitch;

    public GuiIconElement statesAdd;

    public GuiIconElement hotkeys;

    public GuiServerSettingsPanel.GuiCategoryFilter categoryFilter;

    public GuiTextElement eventsSearch;

    public GuiScrollElement eventsScroll;

    private final ClientSettings settings = new ClientSettings(null);

    private String lastTrigger = "client_tick";

    private String lastTarget = "~";
    private boolean remoteLoaded;
    private NbtCompound lastOwnStates;

    private String selectedCategory = "all";
    private String eventSearch = "";
    private int activeTab;

    private boolean editingTrigger;
    private boolean editingHotkeys;
    private boolean loaded;
    private NbtCompound pendingSettings;

    public GuiClientSettingsPanel(MinecraftClient mc, GuiMappetDashboard dashboard)
    {
        super(mc, dashboard);

        this.tabs = new GuiServerSettingsPanel.GuiServerTabs(mc, new String[] {
            "mappet.gui.settings.tab.states",
            "mappet.gui.client_settings.triggers"
        }, this::setTab);
        this.tabs.flex().relative(this).xy(8, 1).w(310).h(20);

        this.hotkeys = new GuiIconElement(mc, Icons.DOWNLOAD, (b) -> this.openHotkeysEditor());
        this.hotkeys.tooltip(IKey.lang("mappet.gui.settings.hotkeys"), Direction.LEFT);
        this.hotkeys.flex().relative(this).x(1F, -15).y(11).wh(18, 18).anchor(0.5F, 0.5F);

        this.buildStatesView(mc);
        this.buildEventsView(mc);

        this.add(this.eventsView, this.statesView, this.tabs, this.hotkeys);
        this.setTab(0);
    }

    private void buildStatesView(MinecraftClient mc)
    {
        this.statesView = new GuiElement(mc);
        this.statesView.flex().relative(this).x(0).y(23).w(1F).h(1F, -23);

        this.statesEditor = new GuiStatesEditor(mc);
        this.statesEditor.flex().relative(this.statesView).x(0).y(24).w(1F).h(1F, -24);

        this.statesTitle = Elements.label(IKey.lang("mappet.gui.client_settings.own_states")).anchor(0, 0.5F).background();
        this.statesTitle.flex().relative(this.statesView).xy(10, 9).w(1F, -96).h(18);

        this.statesSwitch = new GuiIconElement(mc, Icons.SEARCH, this::openSearch);
        this.statesSwitch.tooltip(IKey.lang("mappet.gui.states.pick"), Direction.LEFT);
        this.statesSwitch.flex().relative(this.statesView).x(1F, -44).y(4).wh(18, 18);

        this.statesAdd = new GuiIconElement(mc, Icons.ADD, this::addState);
        this.statesAdd.tooltip(IKey.lang("mappet.gui.states.add"), Direction.LEFT);
        this.statesAdd.flex().relative(this.statesView).x(1F, -22).y(4).wh(18, 18);

        this.statesView.add(this.statesTitle, this.statesSwitch, this.statesAdd, this.statesEditor);
    }

    private void buildEventsView(MinecraftClient mc)
    {
        this.eventsView = new GuiElement(mc);
        this.eventsView.flex().relative(this).x(0).y(23).w(1F).h(1F, -23);
        this.eventsView.setVisible(false);

        this.categoryFilter = new GuiServerSettingsPanel.GuiCategoryFilter(mc, (category) ->
        {
            this.selectedCategory = category;
            this.rebuildEventGrid();
        });
        this.categoryFilter.flex().relative(this.eventsView).xy(8, 5).w(1F, -204).h(18);

        this.eventsSearch = new GuiTextElement(mc, 100, (text) ->
        {
            this.eventSearch = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
            this.rebuildEventGrid();
        });
        this.eventsSearch.tooltip(IKey.lang("mappet.gui.settings.search"));
        this.eventsSearch.flex().relative(this.eventsView).x(1F, -192).y(5).w(184).h(18);

        GuiLabel hint = Elements.label(IKey.lang("mappet.gui.settings.triggers_hint")).color(0x9ba4b0);
        hint.flex().relative(this.eventsView).xy(10, 27).w(1F, -20).h(11);

        this.eventsScroll = new GuiScrollElement(mc);
        this.eventsScroll.flex().relative(this.eventsView).x(4).y(40).w(1F, -8).h(1F, -42)
            .column(3).vertical().stretch().scroll().padding(4);
        this.eventsScroll.scroll.scrollSpeed *= 2;

        this.eventsView.add(this.categoryFilter, this.eventsSearch, hint, this.eventsScroll);
    }

    private void setTab(int index)
    {
        this.activeTab = index;
        this.tabs.setActive(index);
        this.statesView.setVisible(index == 0);
        this.eventsView.setVisible(index == 1);
        this.resize();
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

    private void saveTriggerChanges()
    {
        this.editingTrigger = false;

        if (!this.loaded)
        {
            this.pendingSettings = null;

            return;
        }

        this.mergePendingSettings();
        this.saveSettings();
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

    private List<String> collectCategories()
    {
        LinkedHashSet<String> categories = new LinkedHashSet<String>();

        categories.add("all");

        for (String category : TriggerCategories.order("blocks", "player", "entities", "world", "client", "voicechat", "other"))
        {
            for (String key : this.settings.triggers.keySet())
            {
                if (this.isTriggerVisible(key) && category.equals(this.getTriggerCategory(key)))
                {
                    categories.add(category);

                    break;
                }
            }
        }

        for (String key : this.settings.triggers.keySet())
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

        this.categoryFilter.setCategories(this.collectCategories(), this.selectedCategory);
        this.rebuildEventGrid();
        this.resize();
    }

    private void rebuildEventGrid()
    {
        if (this.eventsScroll == null || !this.loaded)
        {
            return;
        }

        this.eventsScroll.removeAll();

        List<String> keys = new ArrayList<String>();
        String query = this.eventSearch;

        for (String key : this.settings.triggers.keySet())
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
            mchorse.mappet.client.gui.utils.text.GuiText empty = new mchorse.mappet.client.gui.utils.text.GuiText(this.mc)
                .text(IKey.lang("mappet.gui.settings.no_events"));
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

                final String key = keys.get(index);
                Trigger trigger = this.settings.triggers.get(key);
                GuiTriggerElement element = new GuiTriggerElement(this.mc);

                element.set(trigger);
                element.clientOnly(true);
                element.onOpen(() ->
                {
                    this.editingTrigger = true;
                    this.lastTrigger = key;
                });
                element.onChange(this::saveSettings);
                element.onClose(this::saveTriggerChanges);

                GuiServerSettingsPanel.GuiServerEventCard card = new GuiServerSettingsPanel.GuiServerEventCard(
                    this.mc, key, GuiServerSettingsPanel.parseChips(key), element);

                card.flex().relative(row).x(col / (float) EVENT_COLUMNS, 1).y(0)
                    .w(1F / EVENT_COLUMNS, -3).h(EVENT_CARD_HEIGHT);
                row.add(card);
            }

            this.eventsScroll.add(row.marginTop(start == 0 ? 1 : 3));
        }

        this.eventsScroll.resize();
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
        this.eventsScroll.removeAll();
        this.categoryFilter.setCategories(new ArrayList<String>(), "all");
        this.setTab(0);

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
