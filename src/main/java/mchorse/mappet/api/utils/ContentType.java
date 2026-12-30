package mchorse.mappet.api.utils;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.manager.IManager;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.gui.panels.GuiMappetDashboardPanel;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Mappet content types
 */
public enum ContentType implements IContentType
{
    NPC()
    {
        @Override
        public IManager<? extends AbstractData> getManager()
        {
            return Mappet.npcs;
        }

        @Override
        @Environment(EnvType.CLIENT)
        public GuiMappetDashboardPanel get(GuiMappetDashboard dashboard)
        {
            return dashboard.npc;
        }

        @Override
        @Environment(EnvType.CLIENT)
        public IKey getPickLabel()
        {
            return IKey.lang("mappet.gui.overlays.npc");
        }

        @Override
        public String getName() {
            return "NPC";
        }
    },
    FACTION()
    {
        @Override
        public IManager<? extends AbstractData> getManager()
        {
            return Mappet.factions;
        }

        @Override
        @Environment(EnvType.CLIENT)
        public GuiMappetDashboardPanel get(GuiMappetDashboard dashboard)
        {
            return dashboard.faction;
        }

        @Override
        @Environment(EnvType.CLIENT)
        public IKey getPickLabel()
        {
            return IKey.lang("mappet.gui.overlays.faction");
        }

        @Override
        public String getName() {
            return "FACTION";
        }
    },
    SCRIPTS()
    {
        @Override
        public IManager<? extends AbstractData> getManager()
        {
            return Mappet.scripts;
        }

        @Override
        @Environment(EnvType.CLIENT)
        public GuiMappetDashboardPanel get(GuiMappetDashboard dashboard)
        {
            return dashboard.script;
        }

        @Override
        @Environment(EnvType.CLIENT)
        public IKey getPickLabel()
        {
            return IKey.lang("mappet.gui.overlays.script");
        }

        @Override
        public String getName() {
            return "SCRIPTS";
        }
    },
    HUDS()
    {
        @Override
        public IManager<? extends AbstractData> getManager()
        {
            return Mappet.huds;
        }

        @Override
        @Environment(EnvType.CLIENT)
        public GuiMappetDashboardPanel get(GuiMappetDashboard dashboard)
        {
            return dashboard.hud;
        }

        @Override
        public IKey getPickLabel()
        {
            return IKey.lang("mappet.gui.overlays.hud");
        }

        @Override
        public String getName() {
            return "HUDS";
        }
    },
    CLIENT_SCRIPTS()
    {
        @Override
        public IManager<? extends AbstractData> getManager()
        {
            return Mappet.clientScripts;
        }

        @Override
        @Environment(EnvType.CLIENT)
        public GuiMappetDashboardPanel get(GuiMappetDashboard dashboard)
        {
            return dashboard.clientScript;
        }

        @Override
        @Environment(EnvType.CLIENT)
        public IKey getPickLabel()
        {
            return IKey.lang("mappet.gui.overlays.client_script");
        }

        @Override
        public String getName() {
            return "CLIENT_SCRIPTS";
        }
    },
    BLOCKS()
    {
        @Override
        public IManager<? extends AbstractData> getManager()
        {
            return Mappet.customBlocks;
        }

        @Override
        @Environment(EnvType.CLIENT)
        public GuiMappetDashboardPanel get(GuiMappetDashboard dashboard)
        {
            return dashboard.customBlocks;
        }

        @Override
        @Environment(EnvType.CLIENT)
        public IKey getPickLabel()
        {
            return IKey.lang("mappet.gui.overlays.blocks");
        }

        @Override
        public String getName() {
            return "BLOCKS";
        }
    },
    CREATIVE_TABS()
    {
        @Override
        public IManager<? extends AbstractData> getManager()
        {
            return Mappet.creativeTabs;
        }

        @Override
        @Environment(EnvType.CLIENT)
        public GuiMappetDashboardPanel get(GuiMappetDashboard dashboard)
        {
            return dashboard.creativeTabs;
        }

        @Override
        @Environment(EnvType.CLIENT)
        public IKey getPickLabel()
        {
            return IKey.lang("mappet.gui.overlays.creative_tabs");
        }

        @Override
        public String getName() {
            return "CREATIVE_TABS";
        }
    },
    PLANTS()
    {
        @Override
        public IManager<? extends AbstractData> getManager()
        {
            return Mappet.customBlocks;
        }

        @Override
        @Environment(EnvType.CLIENT)
        public GuiMappetDashboardPanel get(GuiMappetDashboard dashboard)
        {
            return dashboard.plants;
        }

        @Override
        @Environment(EnvType.CLIENT)
        public IKey getPickLabel()
        {
            return IKey.lang("mappet.gui.overlays.plants");
        }

        @Override
        public String getName()
        {
            return "PLANTS";
        }
    },
    TOOLS()
    {
        @Override
        public IManager<? extends AbstractData> getManager()
        {
            return Mappet.customItems;
        }

        @Override
        @Environment(EnvType.CLIENT)
        public GuiMappetDashboardPanel get(GuiMappetDashboard dashboard)
        {
            return dashboard.tools;
        }

        @Override
        @Environment(EnvType.CLIENT)
        public IKey getPickLabel()
        {
            return IKey.lang("mappet.gui.overlays.tools");
        }

        @Override
        public String getName()
        {
            return "TOOLS";
        }
    },
    ARMOR()
    {
        @Override
        public IManager<? extends AbstractData> getManager()
        {
            return Mappet.customItems;
        }

        @Override
        @Environment(EnvType.CLIENT)
        public GuiMappetDashboardPanel get(GuiMappetDashboard dashboard)
        {
            return dashboard.armor;
        }

        @Override
        @Environment(EnvType.CLIENT)
        public IKey getPickLabel()
        {
            return IKey.lang("mappet.gui.overlays.armor");
        }

        @Override
        public String getName()
        {
            return "ARMOR";
        }
    },
    RECIPES()
    {
        @Override
        public IManager<? extends AbstractData> getManager()
        {
            return Mappet.customRecipes;
        }

        @Override
        @Environment(EnvType.CLIENT)
        public GuiMappetDashboardPanel get(GuiMappetDashboard dashboard)
        {
            return dashboard.recipes;
        }

        @Override
        @Environment(EnvType.CLIENT)
        public IKey getPickLabel()
        {
            return IKey.lang("mappet.gui.overlays.recipes");
        }

        @Override
        public String getName()
        {
            return "RECIPES";
        }
    },
    ITEMS()
    {
        @Override
        public IManager<? extends AbstractData> getManager()
        {
            return Mappet.customItems;
        }

        @Override
        @Environment(EnvType.CLIENT)
        public GuiMappetDashboardPanel get(GuiMappetDashboard dashboard)
        {
            return dashboard.customItems;
        }

        @Override
        @Environment(EnvType.CLIENT)
        public IKey getPickLabel()
        {
            return IKey.lang("mappet.gui.overlays.items");
        }

        @Override
        public String getName() {
            return "ITEMS";
        }
    };
}
