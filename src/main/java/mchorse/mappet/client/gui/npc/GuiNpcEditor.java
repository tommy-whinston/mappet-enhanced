package mchorse.mappet.client.gui.npc;

import mchorse.mappet.api.npcs.NpcState;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.GuiCollapseSection;
import mchorse.mclib.client.gui.framework.elements.GuiScrollElement;
import mchorse.mclib.client.gui.utils.ScrollDirection;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;

public class GuiNpcEditor extends GuiScrollElement
{
    private NpcState state;

    private GuiNpcMetaPanel meta;
    private GuiNpcGeneralPanel general;
    private GuiNpcHealthPanel health;
    private GuiNpcDamagePanel damage;
    private GuiNpcMovementPanel movement;
    private GuiNpcBehaviorPanel behavior;

    private GuiNpcRespawnPanel respawn;

    public GuiNpcEditor(MinecraftClient mc, boolean id)
    {
        super(mc, ScrollDirection.HORIZONTAL);

        this.scroll.scrollSpeed *= 2;

        this.meta = new GuiNpcMetaPanel(mc, id);
        this.general = new GuiNpcGeneralPanel(mc);
        this.health = new GuiNpcHealthPanel(mc);
        this.damage = new GuiNpcDamagePanel(mc);
        this.movement = new GuiNpcMovementPanel(mc);
        this.behavior = new GuiNpcBehaviorPanel(mc);
        this.respawn = new GuiNpcRespawnPanel(mc);

        this.flex().column(5).scroll().width(180).padding(15);
        this.addSection(mc, "mappet.gui.npcs.meta.title", this.meta);
        this.addSection(mc, "mappet.gui.npcs.general.title", this.general);
        this.addSection(mc, "mappet.gui.npcs.health.title", this.health);
        this.addSection(mc, "mappet.gui.npcs.damage.title", this.damage);
        this.addSection(mc, "mappet.gui.npcs.movement.title", this.movement);
        this.addSection(mc, "mappet.gui.npcs.behavior.title", this.behavior);
        this.addSection(mc, "mappet.gui.npcs.respawn.title", this.respawn);
    }

    private void addSection(MinecraftClient mc, String title, GuiElement content)
    {
        GuiCollapseSection section = new GuiCollapseSection(mc, IKey.lang(title));
        content.flex().w(1F);
        section.addField(content);

        this.add(section);
    }

    public void set(NpcState state)
    {
        this.state = state;

        this.meta.set(state);
        this.general.set(state);
        this.health.set(state);
        this.damage.set(state);
        this.movement.set(state);
        this.behavior.set(state);
        this.respawn.set(state);

        this.resize();
    }

    public NpcState get()
    {
        return this.state;
    }
}
