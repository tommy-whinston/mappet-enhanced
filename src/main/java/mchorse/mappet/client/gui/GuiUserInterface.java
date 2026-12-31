package mchorse.mappet.client.gui;

import mchorse.mappet.api.ui.UI;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.ui.PacketUI;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Identifier;

public class GuiUserInterface extends GuiBase
{
    private final UIContext context;
    private final boolean local;

    public GuiUserInterface(MinecraftClient mc, UI ui)
    {
        this(mc, ui, new UIContext(ui), false);
    }

    public GuiUserInterface(MinecraftClient mc, UI ui, UIContext context, boolean local)
    {
        this.context = context;
        this.local = local;

        GuiElement element = (GuiElement) ui.root.create(mc, this.context);

        element.flex().relative(this.root).wh(1F, 1F);
        this.root.add(element);
    }

    public UIContext getContext()
    {
        return this.context;
    }

    public boolean isLocal()
    {
        return this.local;
    }

    public void handleUIChanges(NbtCompound data)
    {
        for (String key : data.getKeys())
        {
            NbtCompound tag = data.getCompound(key);
            GuiElement element = this.context.getElement(key);

            this.context.getById(key).handleChanges(this.context, tag, element);
        }

        this.root.resize();
    }

    @Override
    public boolean shouldPause()
    {
        return this.context.ui.paused;
    }

    @Override
    protected void closeScreen()
    {
        if (this.context.ui.closable)
        {
            super.closeScreen();
        }
    }

    @Override
    public void removed()
    {
        super.removed();

        if (this.local)
        {
            if (this.context.isDirtyInProgress())
            {
                this.context.sendToServer();
            }

            if (!this.context.isClosed())
            {
                this.context.close();
            }

            return;
        }

        if (this.context.isDirtyInProgress())
        {
            this.context.sendToPlayer();
        }

        Dispatcher.sendToServer(new PacketUI(new UI(this.context.ui.getUIId())));
    }

    @Override
    public void render(net.minecraft.client.gui.DrawContext drawContext, int mouseX, int mouseY, float partialTicks)
    {
        if (this.context.isDirty())
        {
            this.context.sendToServer();
        }

        if (this.context.ui.background)
        {
            String image = this.context.ui.backgroundImage;
            Identifier imageId = image != null && !image.isEmpty() ? Identifier.tryParse(image) : null;

            if (imageId != null)
            {
                int texW = Math.max(1, this.context.ui.backgroundImageWidth);
                int texH = Math.max(1, this.context.ui.backgroundImageHeight);

                drawContext.drawTexture(imageId, 0, 0, this.width, this.height, 0f, 0f, texW, texH, texW, texH);
            }
            else
            {
                Integer top = this.context.ui.backgroundTop;
                Integer bottom = this.context.ui.backgroundBottom;

                if (top != null || bottom != null)
                {
                    int topColor = top != null ? top : bottom;
                    int bottomColor = bottom != null ? bottom : top;

                    drawContext.fillGradient(0, 0, this.width, this.height, topColor, bottomColor);
                }
                else
                {
                    this.renderBackground(drawContext);
                }
            }
        }

        super.render(drawContext, mouseX, mouseY, partialTicks);
    }
}
