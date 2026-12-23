package mchorse.mappet.client.gui.panels;

import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.utils.ContentType;
import mchorse.mappet.client.gui.GuiCustomBlockScreen;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketContentData;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.Icons;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;

/** List of custom blocks; selecting one opens the fullscreen block editor. */
public class GuiCustomBlocksPanel extends GuiMappetDashboardPanel<CustomBlockData>
{
    private boolean opening;
    private boolean openOnData;

    public GuiCustomBlocksPanel(MinecraftClient mc, GuiMappetDashboard dashboard)
    {
        super(mc, dashboard);

        this.namesList.setFileIcon(Icons.BLOCK);
        this.fill(null);
    }

    @Override
    public void pickData(String id)
    {
        this.openOnData = true;
        super.pickData(id);
    }

    @Override
    public void fill(CustomBlockData data, boolean allowed)
    {
        boolean duplicatePending = data != null && this.pendingDuplicate != null
            && this.pendingDuplicate.equals(data.getId());
        boolean shouldOpen = data != null && allowed && (this.openOnData || this.pendingDuplicate == null
            && (data.registryId == null || data.registryId.isEmpty()));

        super.fill(data, allowed);

        if (data == null)
        {
            this.openOnData = false;
        }

        if (data != null && !allowed)
        {
            this.openOnData = false;
        }

        if (shouldOpen && !duplicatePending)
        {
            this.openOnData = false;
            /* Saving is handled by the fullscreen editor on close. */
            this.save = false;

            if (!this.opening)
            {
                this.opening = true;
                this.mc.execute(() -> {
                    this.opening = false;

                    if (this.data == data)
                    {
                        this.openEditor(data);
                    }
                });
            }
        }
    }

    private void openEditor(CustomBlockData data)
    {
        this.mc.setScreen(new GuiCustomBlockScreen(data, this.allowed, () -> this.finishEditor(data)));
    }

    private void finishEditor(CustomBlockData data)
    {
        if (this.data == data)
        {
            this.save = false;
            Dispatcher.sendToServer(new PacketContentData(this.getType(), data.getId(), data.serializeNBT()));
            this.fill(null, true);
        }

        MinecraftClient.getInstance().setScreen(GuiMappetDashboard.get(MinecraftClient.getInstance()));
    }

    @Override
    public ContentType getType()
    {
        return ContentType.BLOCKS;
    }

    @Override
    public String getTitle()
    {
        return "mappet.gui.panels.blocks";
    }

    @Override
    protected void fillDefaultData(CustomBlockData data)
    {
        String id = data.getId();
        int slash = id.lastIndexOf('/');

        data.name = slash >= 0 ? id.substring(slash + 1) : id;
    }

    @Override
    public void draw(GuiContext context)
    {
        super.draw(context);

        int w = Math.max(120, this.editor.area.w / 2);
        int x = this.editor.area.mx() - w / 2;

        GuiDraw.drawMultiText(this.font, I18n.translate("mappet.gui.blocks.info.empty"), x, this.area.my(),
            0xffffff, w, 12, 0.5F, 0.5F);
    }
}
