package mchorse.mappet.client.gui;

import mchorse.mappet.client.RenderingHandler;
import mchorse.mappet.client.gui.panels.GuiClientScriptPanel;
import mchorse.mappet.client.gui.panels.GuiClientSettingsPanel;
import mchorse.mappet.client.gui.panels.GuiConditionModelPanel;
import mchorse.mappet.client.gui.panels.GuiCreativeTabsPanel;
import mchorse.mappet.client.gui.panels.GuiCustomBlocksPanel;
import mchorse.mappet.client.gui.panels.GuiCustomItemsPanel;
import mchorse.mappet.client.gui.panels.GuiFactionPanel;
import mchorse.mappet.client.gui.panels.GuiHUDScenePanel;
import mchorse.mappet.client.gui.panels.GuiLogPanel;
import mchorse.mappet.client.gui.panels.GuiNpcPanel;
import mchorse.mappet.client.gui.panels.GuiArmorPanel;
import mchorse.mappet.client.gui.panels.GuiPlantsPanel;
import mchorse.mappet.client.gui.panels.GuiRecipesPanel;
import mchorse.mappet.client.gui.panels.GuiRegionPanel;
import mchorse.mappet.client.gui.panels.GuiToolsPanel;
import mchorse.mappet.client.gui.panels.GuiScriptPanel;
import mchorse.mappet.client.gui.panels.GuiServerSettingsPanel;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketContentExit;
import mchorse.mappet.utils.MPEIcons;
import mchorse.mappet.utils.MPIcons;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.mclib.GuiAbstractDashboard;
import mchorse.mclib.client.gui.mclib.GuiDashboardPanels;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.client.gui.creative.GuiCreativeMorphsMenu;
import mchorse.metamorph.util.MMIcons;
import net.minecraft.client.MinecraftClient;

import java.util.function.Consumer;

public class GuiMappetDashboard extends GuiAbstractDashboard
{
    public static GuiMappetDashboard dashboard;

    public GuiServerSettingsPanel settings;
    public GuiClientSettingsPanel clientSettings;
    public GuiRegionPanel region;
    public GuiConditionModelPanel conditionModel;
    public GuiNpcPanel npc;
    public GuiFactionPanel faction;
    public GuiScriptPanel script;
    public GuiClientScriptPanel clientScript;
    public GuiHUDScenePanel hud;
    public GuiCustomBlocksPanel customBlocks;
    public GuiCustomItemsPanel customItems;
    public GuiCreativeTabsPanel creativeTabs;
    public GuiRecipesPanel recipes;
    public GuiPlantsPanel plants;
    public GuiToolsPanel tools;
    public GuiArmorPanel armor;
    public GuiLogPanel logs;

    public GuiCreativeMorphsMenu morphs;

    public static GuiMappetDashboard get(MinecraftClient mc)
    {
        if (dashboard == null)
        {
            dashboard = new GuiMappetDashboard(mc);
        }

        return dashboard;
    }

    public GuiMappetDashboard(MinecraftClient mc)
    {
        super(mc);
    }

    @Override
    protected GuiDashboardPanels createDashboardPanels(MinecraftClient mc)
    {
        return new GuiMappetDashboardPanels(mc);
    }

    public GuiCreativeMorphsMenu getMorphMenu()
    {
        if (this.morphs == null)
        {
            this.morphs = new GuiCreativeMorphsMenu(MinecraftClient.getInstance(), null).pickUponExit();
        }

        return this.morphs;
    }

    public void openMorphMenu(GuiElement parent, boolean editing, AbstractMorph morph, Consumer<AbstractMorph> callback)
    {
        GuiBase.getCurrent().unfocus();

        GuiCreativeMorphsMenu menu = this.getMorphMenu();

        menu.callback = callback;
        menu.flex().reset().relative(parent).wh(1F, 1F);
        menu.resize();
        menu.setSelected(morph);

        if (editing)
        {
            menu.enterEditMorph();
        }

        menu.removeFromParent();
        parent.add(menu);
    }

    /** Applies the saved file sidebar side to every dashboard file panel. */
    public void syncSidebarSide()
    {
        this.npc.syncSidebarSide();
        this.faction.syncSidebarSide();
        this.hud.syncSidebarSide();
        this.script.syncSidebarSide();
        this.clientScript.syncSidebarSide();
        this.customBlocks.syncSidebarSide();
        this.customItems.syncSidebarSide();
        this.creativeTabs.syncSidebarSide();
        this.recipes.syncSidebarSide();
        this.plants.syncSidebarSide();
        this.tools.syncSidebarSide();
        this.armor.syncSidebarSide();
    }

    @Override
    protected void registerPanels(MinecraftClient mc)
    {
        this.settings = new GuiServerSettingsPanel(mc, this);
        this.clientSettings = new GuiClientSettingsPanel(mc, this);
        this.region = new GuiRegionPanel(mc, this);
        this.conditionModel = new GuiConditionModelPanel(mc, this);
        this.npc = new GuiNpcPanel(mc, this);
        this.faction = new GuiFactionPanel(mc, this);
        this.script = new GuiScriptPanel(mc, this);
        this.clientScript = new GuiClientScriptPanel(mc, this);
        this.hud = new GuiHUDScenePanel(mc, this);
        this.customBlocks = new GuiCustomBlocksPanel(mc, this);
        this.customItems = new GuiCustomItemsPanel(mc, this);
        this.creativeTabs = new GuiCreativeTabsPanel(mc, this);
        this.recipes = new GuiRecipesPanel(mc, this);
        this.plants = new GuiPlantsPanel(mc, this);
        this.tools = new GuiToolsPanel(mc, this);
        this.armor = new GuiArmorPanel(mc, this);
        this.logs = new GuiLogPanel(mc, this);

        this.panels.registerPanel(this.settings, IKey.lang("mappet.gui.panels.settings"), Icons.GEAR);
        this.panels.registerPanel(this.clientSettings, IKey.lang("mappet.gui.panels.client_settings"), MPEIcons.DEVICE_LAPTOP);
        this.panels.registerPanel(this.region, IKey.lang("mappet.gui.panels.regions"), Icons.FULLSCREEN);
        this.panels.registerPanel(this.conditionModel, IKey.lang("mappet.gui.panels.condition_models"), Icons.BLOCK);
        this.panels.registerPanel(this.npc, IKey.lang("mappet.gui.panels.npcs"), Icons.PROCESSOR);
        this.panels.registerPanel(this.faction, IKey.lang("mappet.gui.panels.factions"), Icons.BOOKMARK);
        this.panels.registerPanel(this.script, IKey.lang("mappet.gui.panels.scripts"), MMIcons.PROPERTIES);
        this.panels.registerPanel(this.clientScript, IKey.lang("mappet.gui.panels.client_scripts"), Icons.CODE);
        this.panels.registerPanel(this.hud, IKey.lang("mappet.gui.panels.huds"), Icons.POSE);
        this.panels.registerPanel(this.logs, IKey.lang("mappet.gui.panels.logs"), MPIcons.CONSOLE);
        GuiIconElement blocksButton = this.panels.registerPanel(this.customBlocks, IKey.lang("mappet.gui.panels.blocks"), Icons.BLOCK);
        GuiIconElement itemsButton = this.panels.registerPanel(this.customItems, IKey.lang("mappet.gui.panels.items"), Icons.MATERIAL);
        GuiIconElement tabsButton = this.panels.registerPanel(this.creativeTabs, IKey.lang("mappet.gui.panels.creative_tabs"), Icons.MORE);
        GuiIconElement recipesButton = this.panels.registerPanel(this.recipes, IKey.lang("mappet.gui.panels.recipes"), Icons.BOOKMARK);
        GuiIconElement plantsButton = this.panels.registerPanel(this.plants, IKey.lang("mappet.gui.panels.plants"), Icons.FAVORITE);
        GuiIconElement toolsButton = this.panels.registerPanel(this.tools, IKey.lang("mappet.gui.panels.tools"), Icons.WRENCH);
        GuiIconElement armorButton = this.panels.registerPanel(this.armor, IKey.lang("mappet.gui.panels.armor"), Icons.POSE);

        if (this.panels instanceof GuiMappetDashboardPanels mappetPanels)
        {
            mappetPanels.pinGlobalPanel(tabsButton, 0);
            mappetPanels.pinGlobalPanel(blocksButton, 1);
            mappetPanels.pinGlobalPanel(itemsButton, 2);
            mappetPanels.pinGlobalPanel(recipesButton, 3);
            mappetPanels.pinGlobalPanel(plantsButton, 4);
            mappetPanels.pinGlobalPanel(toolsButton, 5);
            mappetPanels.pinGlobalPanel(armorButton, 6);
        }

        this.panels.setPanel(this.settings);
    }

    @Override
    protected void closeScreen()
    {
        super.closeScreen();

        Dispatcher.sendToServer(new PacketContentExit());
        RenderingHandler.currentStage = null;
    }
}