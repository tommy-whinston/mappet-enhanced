package mchorse.mappet.client.scripts;

import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.Icon;
import mchorse.mclib.client.gui.utils.IconRegistry;
import mchorse.mclib.client.gui.utils.Icons;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.toast.Toast;
import net.minecraft.client.toast.ToastManager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

/**
 * Local toast notification with McLib icon or item icon support.
 */
@Environment(EnvType.CLIENT)
public class MappetToast implements Toast
{
    private static final int WIDTH = 160;
    private static final int HEIGHT = 32;
    private static final long DURATION = 3200L;

    private final String icon;
    private final String title;
    private final String description;
    private long startTime = -1L;

    public MappetToast(String icon, String title, String description)
    {
        this.icon = icon == null ? "" : icon;
        this.title = title == null ? "" : title;
        this.description = description == null ? "" : description;
    }

    @Override
    public int getWidth()
    {
        return WIDTH;
    }

    @Override
    public int getHeight()
    {
        return HEIGHT;
    }

    @Override
    public Visibility draw(DrawContext context, ToastManager manager, long time)
    {
        if (this.startTime < 0L)
        {
            this.startTime = time;
        }

        long elapsed = time - this.startTime;

        if (elapsed > DURATION)
        {
            return Visibility.HIDE;
        }

        context.fill(0, 0, WIDTH, HEIGHT, 0xee212121);
        context.fill(0, 0, WIDTH, 1, 0xffffffff);
        context.fill(0, HEIGHT - 1, WIDTH, HEIGHT, 0xffffffff);
        context.fill(0, 0, 1, HEIGHT, 0xffffffff);
        context.fill(WIDTH - 1, 0, WIDTH, HEIGHT, 0xffffffff);

        this.drawIcon(context, manager);

        MinecraftClient mc = manager.getClient();

        context.drawText(mc.textRenderer, this.title, 30, 7, 0xffffffff, false);
        context.drawText(mc.textRenderer, this.description, 30, 18, 0xffaaaaaa, false);

        return Visibility.SHOW;
    }

    private void drawIcon(DrawContext context, ToastManager manager)
    {
        if (this.icon.startsWith("item:"))
        {
            Identifier id = Identifier.tryParse(this.icon.substring(5));

            if (id != null)
            {
                Item item = Registries.ITEM.get(id);

                if (item != null)
                {
                    context.drawItem(new ItemStack(item), 8, 8);
                }
            }

            return;
        }

        Icon icon = IconRegistry.icons.get(this.icon);

        if (icon == null)
        {
            icon = Icons.NONE;
        }

        GuiDraw.bindDrawContext(context);
        GuiDraw.bindColor(0xffffffff);
        icon.render(8, 8, 0, 0);
        GuiDraw.resetColor();
    }
}
