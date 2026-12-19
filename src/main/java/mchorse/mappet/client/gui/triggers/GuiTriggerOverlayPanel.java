package mchorse.mappet.client.gui.triggers;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.integration.ClientTriggerBlocks;
import mchorse.mappet.api.triggers.blocks.AbstractTriggerBlock;
import mchorse.mappet.api.triggers.blocks.ClientScriptTriggerBlock;
import mchorse.mappet.api.triggers.blocks.CommandTriggerBlock;
import mchorse.mappet.api.triggers.blocks.ItemTriggerBlock;
import mchorse.mappet.api.triggers.blocks.MorphTriggerBlock;
import mchorse.mappet.api.triggers.blocks.ScriptTriggerBlock;
import mchorse.mappet.api.triggers.blocks.SoundTriggerBlock;
import mchorse.mappet.api.triggers.blocks.StateTriggerBlock;
import mchorse.mappet.client.gui.triggers.panels.GuiAbstractTriggerBlockPanel;
import mchorse.mappet.client.gui.triggers.panels.GuiClientScriptTriggerBlockPanel;
import mchorse.mappet.client.gui.triggers.panels.GuiCommandTriggerBlockPanel;
import mchorse.mappet.client.gui.triggers.panels.GuiItemTriggerBlockPanel;
import mchorse.mappet.client.gui.triggers.panels.GuiMorphTriggerBlockPanel;
import mchorse.mappet.client.gui.triggers.panels.GuiScriptTriggerBlockPanel;
import mchorse.mappet.client.gui.triggers.panels.GuiSoundTriggerBlockPanel;
import mchorse.mappet.client.gui.triggers.panels.GuiStateTriggerBlockPanel;
import mchorse.mappet.client.gui.utils.GuiMappetUtils;
import mchorse.mappet.client.gui.utils.overlays.GuiEditorOverlayPanel;
import mchorse.mappet.utils.Colors;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.context.GuiSimpleContextMenu;
import mchorse.mclib.client.gui.framework.elements.list.GuiListElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.nbt.NbtCompound;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class GuiTriggerOverlayPanel extends GuiEditorOverlayPanel<AbstractTriggerBlock>
{
    public static final Map<
            Class<? extends AbstractTriggerBlock>,
            Class<? extends GuiAbstractTriggerBlockPanel<? extends AbstractTriggerBlock>>>
            PANELS = new HashMap<>();

    private Trigger trigger;
    private Runnable onClose;
    private Runnable onChange;
    private boolean clientOnly;

    static
    {
        PANELS.put(CommandTriggerBlock.class, GuiCommandTriggerBlockPanel.class);
        PANELS.put(SoundTriggerBlock.class, GuiSoundTriggerBlockPanel.class);
        PANELS.put(ScriptTriggerBlock.class, GuiScriptTriggerBlockPanel.class);
        PANELS.put(ClientScriptTriggerBlock.class, GuiClientScriptTriggerBlockPanel.class);
        PANELS.put(ItemTriggerBlock.class, GuiItemTriggerBlockPanel.class);
        PANELS.put(StateTriggerBlock.class, GuiStateTriggerBlockPanel.class);
        PANELS.put(MorphTriggerBlock.class, GuiMorphTriggerBlockPanel.class);
    }

    public GuiTriggerOverlayPanel(MinecraftClient mc, Trigger trigger)
    {
        this(mc, trigger, null);
    }

    public GuiTriggerOverlayPanel(MinecraftClient mc, Trigger trigger, Runnable onClose)
    {
        super(mc, IKey.lang("mappet.gui.triggers.title"));

        this.trigger = trigger;
        this.onClose = onClose;

        this.list.sorting().setList(trigger.blocks);
        this.list.context(() ->
        {
            GuiSimpleContextMenu menu = new GuiSimpleContextMenu(this.mc).shadow();

            menu.action(Icons.ADD, IKey.lang("mappet.gui.triggers.context.add"), () ->
            {
                GuiSimpleContextMenu adds = new GuiSimpleContextMenu(this.mc).shadow();

                for (String key : CommonProxy.getTriggerBlocks().getKeys())
                {
                    if (!this.isAllowed(key))
                    {
                        continue;
                    }

                    IKey label = IKey.format("mappet.gui.triggers.context.add_trigger", IKey.lang("mappet.gui.trigger_types." + key));
                    int color = CommonProxy.getTriggerBlocks().getColor(key);

                    adds.action(Icons.ADD, label, () -> this.addBlock(key), color);
                }

                GuiBase.getCurrent().replaceContextMenu(adds);
            });

            if (!this.list.isDeselected())
            {
                menu.action(Icons.COPY, IKey.lang("mappet.gui.triggers.context.copy"), this::copyTrigger);
            }

            try
            {
                NbtCompound tag = StringNbtReader.parse(mchorse.mclib.client.gui.utils.GuiUtils.getClipboardString());

                if (tag.contains("_TriggerType"))
                {
                    menu.action(Icons.PASTE, IKey.lang("mappet.gui.triggers.context.paste"), () -> this.pasteTrigger(tag));
                }
            }
            catch (Exception e)
            {}

            if (!this.list.isDeselected())
            {
                menu.action(Icons.REMOVE, IKey.lang("mappet.gui.triggers.context.remove"), this::removeItem, Colors.NEGATIVE);
            }

            return menu;
        });

        this.pickItem(this.trigger.blocks.isEmpty() ? null : this.trigger.blocks.get(0), true);
    }

    public GuiTriggerOverlayPanel onChange(Runnable onChange)
    {
        this.onChange = onChange;

        return this;
    }

    public GuiTriggerOverlayPanel clientOnly(boolean clientOnly)
    {
        this.clientOnly = clientOnly;

        return this;
    }

    public boolean isClientOnly()
    {
        return this.clientOnly;
    }

    private boolean isAllowed(String key)
    {
        if (this.clientOnly)
        {
            return key.equals("client_script") || key.equals("sound") || key.equals("command")
                || key.equals("state") || key.equals("morph") || ClientTriggerBlocks.isClientBlock(key);
        }

        return !key.equals("client_script") && !ClientTriggerBlocks.isClientBlock(key);
    }

    public void changed()
    {
        if (this.onChange != null)
        {
            this.onChange.run();
        }
    }

    @Override
    protected GuiListElement<AbstractTriggerBlock> createList(MinecraftClient mc)
    {
        return new GuiAbstractBlockListElement(mc, (l) -> this.pickItem(l.get(0), false));
    }

    private void addBlock(String type)
    {
        if (!this.isAllowed(type))
        {
            return;
        }

        AbstractTriggerBlock block = CommonProxy.getTriggerBlocks().create(type);

        this.trigger.blocks.add(block);
        this.trigger.recalculateEmpty();
        this.pickItem(block, true);
        this.list.update();
        this.changed();
    }

    private void copyTrigger()
    {
        AbstractTriggerBlock block = this.list.getCurrentFirst();
        NbtCompound tag = block.serializeNBT();

        tag.putString("_TriggerType", CommonProxy.getTriggerBlocks().getType(block));
        mchorse.mclib.client.gui.utils.GuiUtils.setClipboardString(tag.toString());
    }

    private void pasteTrigger(NbtCompound tag)
    {
        String type = tag.getString("_TriggerType");

        if (!this.isAllowed(type))
        {
            return;
        }

        AbstractTriggerBlock block = CommonProxy.getTriggerBlocks().create(type);

        block.deserializeNBT(tag);
        this.trigger.blocks.add(block);
        this.trigger.recalculateEmpty();
        this.list.update();

        this.pickItem(block, true);
        this.changed();
    }

    /**
     * The list edits {@link Trigger#blocks} in place, so the cached empty flag
     * has to be refreshed after a removal as well.
     */
    @Override
    protected void removeItem()
    {
        super.removeItem();

        this.trigger.recalculateEmpty();
        this.changed();
    }

    @Override
    protected void fillData(AbstractTriggerBlock block)
    {
        this.applyPendingCode();
        this.editor.removeAll();

        try
        {
            this.editor.add((GuiAbstractTriggerBlockPanel) PANELS.get(block.getClass()).getConstructors()[0].newInstance(this.mc, this, block));
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    @Override
    public void onClose()
    {
        this.applyPendingCode();
        super.onClose();

        if (this.onClose != null)
        {
            this.onClose.run();
        }
    }

    private void applyPendingCode()
    {
        for (GuiScriptTriggerBlockPanel panel : this.editor.getChildren(GuiScriptTriggerBlockPanel.class))
        {
            panel.applyPendingCode();
        }
    }

    @Override
    public void draw(GuiContext context)
    {
        super.draw(context);

        if (this.trigger.blocks.isEmpty())
        {
            GuiMappetUtils.drawRightClickHere(context, this.list.area);
        }
    }

    public static class GuiAbstractBlockListElement extends GuiListElement<AbstractTriggerBlock>
    {
        public GuiAbstractBlockListElement(MinecraftClient mc, Consumer<List<AbstractTriggerBlock>> callback)
        {
            super(mc, callback);
        }

        @Override
        protected void drawElementPart(AbstractTriggerBlock element, int i, int x, int y, boolean hover, boolean selected)
        {
            int color = CommonProxy.getTriggerBlocks().getColor(element);

            GuiDraw.drawRect(x, y, x + 4, y + this.scroll.scrollItemSize, 0xff000000 + color);
            GuiDraw.drawHorizontalGradientRect(x + 4, y, x + 24, y + this.scroll.scrollItemSize, 0x44000000 + color, color);

            super.drawElementPart(element, i, x + 4, y, hover, selected);
        }

        @Override
        protected String elementToString(AbstractTriggerBlock element)
        {
            return element.stringify();
        }
    }
}