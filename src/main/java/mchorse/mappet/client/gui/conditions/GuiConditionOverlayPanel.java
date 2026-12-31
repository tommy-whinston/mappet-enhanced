package mchorse.mappet.client.gui.conditions;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.conditions.blocks.AbstractConditionBlock;
import mchorse.mappet.api.conditions.blocks.ConditionConditionBlock;
import mchorse.mappet.api.conditions.blocks.EntityConditionBlock;
import mchorse.mappet.api.conditions.blocks.ExpressionConditionBlock;
import mchorse.mappet.api.conditions.blocks.FactionConditionBlock;
import mchorse.mappet.api.conditions.blocks.ItemConditionBlock;
import mchorse.mappet.api.conditions.blocks.MorphConditionBlock;
import mchorse.mappet.api.conditions.blocks.StateConditionBlock;
import mchorse.mappet.api.conditions.blocks.WorldTimeConditionBlock;
import mchorse.mappet.client.gui.conditions.blocks.GuiAbstractConditionBlockPanel;
import mchorse.mappet.client.gui.conditions.blocks.GuiConditionConditionBlockPanel;
import mchorse.mappet.client.gui.conditions.blocks.GuiEntityConditionBlockPanel;
import mchorse.mappet.client.gui.conditions.blocks.GuiPermissionConditionBlockPanel;
import mchorse.mappet.client.gui.conditions.blocks.GuiExpressionConditionBlockPanel;
import mchorse.mappet.client.gui.conditions.blocks.GuiFactionConditionBlockPanel;
import mchorse.mappet.client.gui.conditions.blocks.GuiItemConditionBlockPanel;
import mchorse.mappet.client.gui.conditions.blocks.GuiMorphConditionBlockPanel;
import mchorse.mappet.client.gui.conditions.blocks.GuiStateConditionBlockPanel;
import mchorse.mappet.client.gui.conditions.blocks.GuiWorldTimeConditionBlockPanel;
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
import mchorse.mclib.utils.ColorUtils;
import net.minecraft.client.MinecraftClient;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.nbt.NbtCompound;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class GuiConditionOverlayPanel extends GuiEditorOverlayPanel<AbstractConditionBlock>
{
    public static final Map<
            Class<? extends AbstractConditionBlock>,
            Class<? extends GuiAbstractConditionBlockPanel<? extends AbstractConditionBlock>>>
            PANELS = new HashMap<>();

    private Condition condition;

    static
    {
        PANELS.put(StateConditionBlock.class, GuiStateConditionBlockPanel.class);
        PANELS.put(FactionConditionBlock.class, GuiFactionConditionBlockPanel.class);
        PANELS.put(ItemConditionBlock.class, GuiItemConditionBlockPanel.class);
        PANELS.put(WorldTimeConditionBlock.class, GuiWorldTimeConditionBlockPanel.class);
        PANELS.put(EntityConditionBlock.class, GuiEntityConditionBlockPanel.class);
        PANELS.put(ConditionConditionBlock.class, GuiConditionConditionBlockPanel.class);
        PANELS.put(MorphConditionBlock.class, GuiMorphConditionBlockPanel.class);
        PANELS.put(ExpressionConditionBlock.class, GuiExpressionConditionBlockPanel.class);
        PANELS.put(mchorse.mappet.api.conditions.blocks.PermissionConditionBlock.class, GuiPermissionConditionBlockPanel.class);
    }

    public GuiConditionOverlayPanel(MinecraftClient mc, Condition condition)
    {
        super(mc, IKey.lang("mappet.gui.conditions.title"));

        this.condition = condition;

        this.list.sorting().setList(condition.blocks);
        this.list.context(() ->
        {
            GuiSimpleContextMenu menu = new GuiSimpleContextMenu(this.mc).shadow();

            menu.action(Icons.ADD, IKey.lang("mappet.gui.conditions.context.add"), () ->
            {
                GuiSimpleContextMenu adds = new GuiSimpleContextMenu(this.mc).shadow();

                for (String key : CommonProxy.getConditionBlocks().getKeys())
                {
                    IKey label = IKey.format("mappet.gui.conditions.context.add_condition", IKey.lang("mappet.gui.condition_types." + key));
                    int color = CommonProxy.getConditionBlocks().getColor(key);

                    adds.action(Icons.ADD, label, () -> this.addBlock(key), color);
                }

                GuiBase.getCurrent().replaceContextMenu(adds);
            });

            if (!this.list.isDeselected())
            {
                menu.action(Icons.COPY, IKey.lang("mappet.gui.conditions.context.copy"), this::copyCondition);
            }

            try
            {
                NbtCompound tag = StringNbtReader.parse(mchorse.mclib.client.gui.utils.GuiUtils.getClipboardString());

                if (tag.getBoolean("_ConditionCopy"))
                {
                    menu.action(Icons.PASTE, IKey.lang("mappet.gui.conditions.context.paste"), () -> this.pasteCondition(tag));
                }
            }
            catch (Exception e)
            {}

            if (!this.list.isDeselected())
            {
                menu.action(Icons.REMOVE, IKey.lang("mappet.gui.conditions.context.remove"), this::removeItem, Colors.NEGATIVE);
            }

            return menu;
        });
        /* Let the same menu bubble from the editor/title area as it did in
         * the 1.12 GUI, instead of requiring a click on the list column. */
        this.context(() -> this.list.createContextMenu(GuiBase.getCurrent()));

        this.pickItem(this.condition.blocks.isEmpty() ? null : this.condition.blocks.get(0), true);
    }

    @Override
    protected GuiListElement<AbstractConditionBlock> createList(MinecraftClient mc)
    {
        return new GuiAbstractBlockListElement(mc, (l) -> this.pickItem(l.get(0), false));
    }

    private void addBlock(String type)
    {
        AbstractConditionBlock block = CommonProxy.getConditionBlocks().create(type);

        this.condition.blocks.add(block);
        this.pickItem(block, true);
        this.list.update();
    }

    private void copyCondition()
    {
        AbstractConditionBlock block = this.list.getCurrentFirst();
        NbtCompound tag = block.serializeNBT();

        tag.putBoolean("_ConditionCopy", true);
        tag.putString("Type", CommonProxy.getConditionBlocks().getType(block));
        mchorse.mclib.client.gui.utils.GuiUtils.setClipboardString(tag.toString());
    }

    private void pasteCondition(NbtCompound tag)
    {
        AbstractConditionBlock block = CommonProxy.getConditionBlocks().create(tag.getString("Type"));

        block.deserializeNBT(tag);
        this.condition.blocks.add(block);
        this.list.update();

        this.pickItem(block, true);
    }

    @Override
    protected void fillData(AbstractConditionBlock block)
    {
        this.editor.removeAll();

        try
        {
            this.editor.add((GuiAbstractConditionBlockPanel) PANELS.get(block.getClass()).getConstructors()[0].newInstance(this.mc, this, block));
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    @Override
    public void draw(GuiContext context)
    {
        super.draw(context);

        if (this.condition.blocks.isEmpty())
        {
            GuiMappetUtils.drawRightClickHere(context, this.list.area);
        }
    }

    public static class GuiAbstractBlockListElement extends GuiListElement<AbstractConditionBlock>
    {
        public GuiAbstractBlockListElement(MinecraftClient mc, Consumer<List<AbstractConditionBlock>> callback)
        {
            super(mc, callback);

            this.postDraw = true;
            this.scroll.scrollItemSize = 24;
        }

        @Override
        public void drawPostListElement(AbstractConditionBlock element, int i, int x, int y, boolean hover, boolean selected)
        {
            if (i > 0)
            {
                String label = I18n.translate(element.or ? "mappet.gui.conditions.label_or" : "mappet.gui.conditions.label_and");

                y -= 4;
                int w = this.font.getWidth(label);

                GuiDraw.drawTextBackground(this.font, label, this.scroll.mx(w), y, 0xffffff, ColorUtils.HALF_BLACK, 2);
            }
        }

        @Override
        protected void drawElementPart(AbstractConditionBlock element, int i, int x, int y, boolean hover, boolean selected)
        {
            int color = CommonProxy.getConditionBlocks().getColor(element);

            GuiDraw.drawRect(x, y, x + 4, y + this.scroll.scrollItemSize, 0xff000000 + color);
            GuiDraw.drawHorizontalGradientRect(x + 4, y, x + 24, y + this.scroll.scrollItemSize, 0x44000000 + color, color);

            if (element.not)
            {
                GuiDraw.drawTextBackground(this.font, "!", x + 6, y + this.scroll.scrollItemSize / 2 - this.font.fontHeight / 2, 0xffffff, ColorUtils.HALF_BLACK, 2);
            }

            super.drawElementPart(element, i, x + 4, y, hover, selected);
        }

        @Override
        protected String elementToString(AbstractConditionBlock element)
        {
            return element.stringify();
        }
    }
}
