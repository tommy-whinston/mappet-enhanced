package mchorse.mappet.client.gui.panels;

import mchorse.mappet.api.misc.ClientSettings;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.gui.events.GuiTriggerHotkeysOverlayPanel;
import mchorse.mappet.client.gui.triggers.GuiTriggerElement;
import mchorse.mappet.client.gui.utils.GuiHoverLabelListElement;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlay;
import mchorse.mappet.client.gui.utils.text.GuiText;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketClientSettings;
import mchorse.mappet.network.common.content.PacketRequestClientSettings;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiScrollElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiLabel;
import mchorse.mclib.client.gui.mclib.GuiDashboardPanel;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.Label;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.utils.Direction;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.nbt.NbtCompound;

public class GuiClientSettingsPanel extends GuiDashboardPanel<GuiMappetDashboard>
{
    public GuiHoverLabelListElement<String> triggers;

    public GuiTriggerElement trigger;

    public GuiIconElement hotkeys;

    public GuiScrollElement editor;

    private final ClientSettings settings = new ClientSettings(null);

    private String lastTrigger = "client_tick";

    private boolean editingTrigger;
    private boolean editingHotkeys;
    private boolean loaded;
    private NbtCompound pendingSettings;

    public GuiClientSettingsPanel(MinecraftClient mc, GuiMappetDashboard dashboard)
    {
        super(mc, dashboard);

        this.triggers = new GuiHoverLabelListElement<String>(mc, (l) -> this.fillTrigger(l.get(0), false));
        this.triggers.background().flex().relative(this).xy(10, 35).w(0.5F, -20).h(246);

        GuiLabel triggersLabel = Elements.label(IKey.lang("mappet.gui.client_settings.triggers")).anchor(0, 0.5F).background();

        triggersLabel.flex().relative(this).xy(10, 10).wh(140, 20);

        this.trigger = new GuiTriggerElement(mc)
                .clientOnly(true)
                .onOpen(() -> this.editingTrigger = true)
                .onChange(this::triggerChanged)
                .onClose(this::saveTriggerChanges);
        this.trigger.flex().relative(this).x(1F, -10).y(1F, -10).wh(120, 20).anchor(1F, 1F);

        this.editor = new GuiScrollElement(mc);
        this.editor.flex().relative(this).x(0.5F, 10).y(35).w(0.5F, -20).h(1F, -75).column(5).scroll().stretch().padding(10);

        this.hotkeys = new GuiIconElement(mc, Icons.DOWNLOAD, (b) -> this.openHotkeysEditor());
        this.hotkeys.tooltip(IKey.lang("mappet.gui.settings.hotkeys"), Direction.LEFT);
        this.hotkeys.flex().relative(this).x(1F, -16).y(20).wh(20, 20).anchor(0.5F, 0.5F);

        this.trigger.setVisible(false);

        this.add(this.triggers, this.editor, this.trigger, triggersLabel, this.hotkeys);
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

        if (current == null)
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

        for (String key : this.settings.triggers.keySet())
        {
            this.triggers.add(this.createTooltip(key, this.settings.triggers.get(key)), key);
        }

        this.triggers.sort();
        this.triggers.setCurrentValue(this.lastTrigger);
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

    private void applySettings(NbtCompound tag)
    {
        ClientSettings remote = new ClientSettings(null);

        remote.deserializeSyncNBT(tag);

        this.loaded = true;
        this.settings.triggers.clear();
        this.settings.triggers.putAll(remote.triggers);
        this.settings.hotkeys.hotkeys.clear();
        this.settings.hotkeys.hotkeys.addAll(remote.hotkeys.hotkeys);

        this.rebuildTriggers();

        Label<String> first = this.triggers.getCurrentFirst();

        if (first != null)
        {
            this.fillTrigger(first, true);
        }

        this.resize();
    }

    private void fillTrigger(Label<String> trigger, boolean select)
    {
        if (!this.loaded)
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
    }

    @Override
    public void appear()
    {
        super.appear();

        this.editingTrigger = false;
        this.editingHotkeys = false;
        this.loaded = false;
        this.pendingSettings = null;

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
    }

    @Override
    public void close()
    {
        super.close();

        this.save();
    }
}
