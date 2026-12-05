package mchorse.mappet.client.gui;

import mchorse.mappet.api.factions.Faction;
import mchorse.mappet.client.gui.factions.GuiFactionCard;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.factions.PacketRequestFactions;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.GuiScrollElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;

import java.util.Map;

public class GuiJournalScreen extends GuiBase
{
    public GuiScrollElement factions;

    public GuiJournalScreen(MinecraftClient mc)
    {
        this.factions = new GuiScrollElement(mc);

        this.factions.flex().relative(this.viewport).x(1F, -250).y(22).w(240).h(1F, -22).column(10).vertical().stretch().scroll().padding(10);

        this.root.add(this.factions);

        Dispatcher.sendToServer(new PacketRequestFactions());
    }


    public void fillFactions(Map<String, Faction> factions, Map<String, Double> states)
    {
        this.factions.removeAll();

        for (String key : factions.keySet())
        {
            this.factions.add(new GuiFactionCard(MinecraftClient.getInstance(), factions.get(key), states.get(key)));
        }

        this.root.resize();
    }


    @Override
    public void render(net.minecraft.client.gui.DrawContext drawContext, int mouseX, int mouseY, float partialTicks)
    {
        this.renderBackground(drawContext);

        mchorse.mclib.client.gui.framework.elements.utils.GuiDraw.drawStringWithShadow(this.textRenderer, I18n.translate("mappet.gui.panels.factions"), this.factions.area.x + 10, 10, 0xffffff);

        super.render(drawContext, mouseX, mouseY, partialTicks);
    }
}