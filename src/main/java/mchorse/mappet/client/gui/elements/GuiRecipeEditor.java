package mchorse.mappet.client.gui.elements;

import mchorse.mappet.api.recipes.CustomRecipes;
import mchorse.mappet.api.recipes.RecipeData;
import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.GuiScrollElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiSlotElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
import mchorse.mclib.client.gui.framework.elements.context.GuiSimpleContextMenu;
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTrackpadElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.framework.elements.utils.GuiLabel;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

/** Editor for one custom recipe definition. */
public class GuiRecipeEditor extends GuiElement
{
    private final GuiScrollElement scroll;
    private final GuiLabel idLabel;
    private final GuiLabel hintLabel;
    private final GuiButtonElement typeButton;
    private final GuiButtonElement categoryButton;
    private final GuiTextElement group;
    private final GuiToggleElement showNotification;
    private final GuiSlotElement[] ingredientSlots = new GuiSlotElement[9];
    private final GuiElement[] ingredientCells = new GuiElement[9];
    private final GuiElement craftRow;
    private final GuiElement gridBox;
    private final GuiElement arrow;
    private final GuiSlotElement resultSlot;
    private final GuiLabel resultCountLabel;
    private final GuiTrackpadElement resultCount;
    private final GuiTrackpadElement experience;
    private final GuiTrackpadElement cookingTime;
    private final GuiElement cookingBox;
    private GuiElement ingredientsPanel;

    private RecipeData data;
    private boolean editable;
    private boolean loading;

    public GuiRecipeEditor(MinecraftClient mc)
    {
        super(mc);

        int header = 0x88000000 | (McLib.primaryColor.get() & 0xffffff);

        this.scroll = new GuiScrollElement(mc);
        this.scroll.flex().relative(this).wh(1F, 1F).column(5).stretch().vertical().scroll().padding(10);

        this.idLabel = Elements.label(IKey.str("")).color(0x999999);
        this.hintLabel = Elements.label(IKey.str("")).color(0x999999);
        this.typeButton = new GuiButtonElement(mc, this.typeLabel(), b -> this.openTypeMenu());
        this.categoryButton = new GuiButtonElement(mc, this.categoryLabel(), b -> this.openCategoryMenu());
        this.group = new GuiTextElement(mc, 128, text ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.group = text == null ? "" : text;
            }
        });
        this.showNotification = new GuiToggleElement(mc, IKey.lang("mappet.gui.recipes.show_notification"), b ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.showNotification = b.isToggled();
            }
        });

        for (int i = 0; i < 9; i++)
        {
            final int index = i;
            GuiElement cell = new GuiElement(mc);

            cell.flex().wh(28, 28);

            /* slot 0 avoids McLib's armor-slot placeholder icons on empty slots */
            GuiSlotElement slot = new GuiSlotElement(mc, 0, stack ->
            {
                if (this.data != null && !this.loading && this.editable)
                {
                    this.data.setIngredient(index, stack == null || stack.isEmpty()
                        ? "" : Registries.ITEM.getId(stack.getItem()).toString());
                }
            });

            slot.flex().relative(cell).wh(1F, 1F);
            slot.inventory.flex().wh(220, 150);
            slot.context(() -> new GuiSimpleContextMenu(this.mc).action(Icons.REMOVE,
                IKey.lang("mappet.gui.recipes.clear_slot"), () ->
            {
                if (this.data != null && this.editable)
                {
                    this.data.setIngredient(index, "");
                    slot.setStack(ItemStack.EMPTY);
                }
            }));
            cell.add(slot);
            this.ingredientCells[i] = cell;
            this.ingredientSlots[i] = slot;
        }

        this.craftRow = new GuiElement(mc);
        this.craftRow.flex().h(92);

        this.gridBox = new GuiElement(mc);
        this.gridBox.flex().relative(this.craftRow).xy(0, 0).wh(90, 92);

        for (int i = 0; i < 9; i++)
        {
            this.ingredientCells[i].flex().relative(this.gridBox)
                .xy((i % 3) * 31, (i / 3) * 31).wh(28, 28);
            this.gridBox.add(this.ingredientCells[i]);
        }

        this.resultSlot = new GuiSlotElement(mc, 0, stack ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.result = stack == null || stack.isEmpty()
                    ? "" : Registries.ITEM.getId(stack.getItem()).toString();
            }
        });
        this.resultSlot.flex().relative(this.craftRow).xy(130, 32).wh(28, 28);
        this.resultSlot.inventory.flex().wh(220, 150);
        this.resultSlot.context(() -> new GuiSimpleContextMenu(this.mc).action(Icons.REMOVE,
            IKey.lang("mappet.gui.recipes.clear_slot"), () ->
        {
            if (this.data != null && this.editable)
            {
                this.data.result = "";
                this.resultSlot.setStack(ItemStack.EMPTY);
            }
        }));

        this.arrow = new GuiElement(mc)
        {
            @Override
            public void draw(GuiContext context)
            {
                Icons.MOVE_RIGHT.render(this.area.mx() - 8, this.area.my() - 8);
            }
        };
        this.arrow.flex().relative(this.craftRow).xy(98, 38).wh(24, 16);
        this.craftRow.add(this.gridBox, this.arrow, this.resultSlot);

        this.resultCountLabel = this.field("mappet.gui.recipes.field.result_count");
        GuiLabel resultHint = Elements.label(IKey.lang("mappet.gui.recipes.result_hint")).color(0x999999);

        this.resultCount = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.resultCount = Math.max(1, Math.min(64, (int) Math.round(v)));
            }
        });
        this.resultCount.limit(1, 64).integer();
        this.experience = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.experience = Math.max(0D, Math.min(1000D, v));
            }
        });
        this.experience.limit(0, 1000);
        this.cookingTime = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.cookingTime = Math.max(1, Math.min(72000, (int) Math.round(v)));
            }
        });
        this.cookingTime.limit(1, 72000).integer();

        this.typeButton.flex().h(20);
        this.categoryButton.flex().h(20);
        this.group.flex().h(20);
        this.showNotification.flex().h(20);
        this.resultCount.flex().h(20);
        this.experience.flex().h(20);
        this.cookingTime.flex().h(20);

        this.cookingBox = new GuiElement(mc);
        this.cookingBox.flex().column(4).vertical().stretch();
        this.cookingBox.add(Elements.label(IKey.lang("mappet.gui.recipes.field.experience")).color(0xbfc5cc));
        this.cookingBox.add(this.experience);
        this.cookingBox.add(Elements.label(IKey.lang("mappet.gui.recipes.field.cooking_time")).color(0xbfc5cc));
        this.cookingBox.add(this.cookingTime);

        GuiElement general = this.group("mappet.gui.recipes.section_general", header,
            this.field("mappet.gui.recipes.field.type"),
            this.typeButton,
            this.idLabel,
            this.field("mappet.gui.recipes.field.group"),
            this.group,
            this.field("mappet.gui.recipes.field.category"),
            this.categoryButton,
            this.showNotification);

        this.ingredientsPanel = this.group("mappet.gui.recipes.section_ingredients", header,
            this.hintLabel,
            this.craftRow,
            resultHint,
            this.resultCountLabel,
            this.resultCount);

        GuiElement left = Elements.column(mc, 8, general);
        GuiElement right = Elements.column(mc, 8, this.ingredientsPanel);
        this.scroll.add(Elements.row(mc, 12, left, right).marginTop(2));
        this.add(this.scroll);
        this.setVisible(false);
    }

    private GuiElement group(String titleKey, int header, GuiElement... children)
    {
        RecipePanel panel = new RecipePanel(this.mc);

        panel.flex().column(4).vertical().stretch().padding(8);
        panel.add(Elements.label(IKey.lang(titleKey)).color(0xffffff).background(header));

        for (GuiElement child : children)
        {
            panel.add(child);
        }

        return panel;
    }

    private GuiLabel field(String key)
    {
        return Elements.label(IKey.lang(key)).color(0xbfc5cc);
    }

    public void setData(RecipeData data, boolean editable)
    {
        this.data = data;
        this.editable = data != null && editable;
        this.setVisible(data != null);
        this.setEnabled(this.editable);

        if (data == null)
        {
            return;
        }

        this.loading = true;

        while (data.ingredients.size() < 9)
        {
            data.ingredients.add("");
        }

        for (int i = 0; i < 9; i++)
        {
            this.ingredientSlots[i].setStack(itemStackFor(data.getIngredient(i)));
        }

        this.resultSlot.setStack(itemStackFor(data.result));
        this.resultCount.setValue(data.resultCount);
        this.experience.setValue(data.experience);
        this.cookingTime.setValue(data.cookingTime);
        this.group.setText(data.group == null ? "" : data.group);
        this.showNotification.toggled(data.showNotification);

        this.typeButton.label = this.typeLabel();
        this.categoryButton.label = this.categoryLabel();
        this.idLabel.label = IKey.str(I18n.translate("mappet.gui.recipes.id_label",
            CustomRecipes.recipeIdFor(data).toString()));

        this.loading = false;

        this.updateLayout();

        if (this.area.w > 0 && this.area.h > 0)
        {
            this.resize();
        }
    }

    private static ItemStack itemStackFor(String id)
    {
        if (id == null || id.isEmpty())
        {
            return ItemStack.EMPTY;
        }

        String value = id.startsWith("#") ? id.substring(1) : id;
        Identifier identifier = Identifier.tryParse(value);

        if (identifier == null)
        {
            return ItemStack.EMPTY;
        }

        Item item = Registries.ITEM.get(identifier);

        return item == null || item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    private String currentType()
    {
        return this.data == null ? "crafting" : RecipeData.normalizeType(this.data.type);
    }

    private IKey typeLabel()
    {
        return IKey.str(I18n.translate("mappet.gui.recipes.type_button",
            I18n.translate("mappet.gui.recipes.type." + this.currentType())));
    }

    private IKey categoryLabel()
    {
        String category = this.data == null ? "MISC" : RecipeData.normalizeCategory(this.currentType(), this.data.category);

        return IKey.str(I18n.translate("mappet.gui.recipes.category_button",
            I18n.translate("mappet.gui.recipes.category." + category.toLowerCase(java.util.Locale.ROOT))));
    }

    private void openTypeMenu()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        GuiSimpleContextMenu menu = new GuiSimpleContextMenu(this.mc).shadow();
        String current = this.currentType();

        for (String type : RecipeData.TYPES)
        {
            IKey label = IKey.lang("mappet.gui.recipes.type." + type);
            Runnable action = () ->
            {
                if (this.data != null && this.editable)
                {
                    this.data.type = type;
                    this.data.category = RecipeData.normalizeCategory(type, this.data.category);
                    this.typeButton.label = this.typeLabel();
                    this.categoryButton.label = this.categoryLabel();
                    this.idLabel.label = IKey.str(I18n.translate("mappet.gui.recipes.id_label",
                        CustomRecipes.recipeIdFor(this.data).toString()));
                    this.updateLayout();
                    this.resize();
                }
            };

            if (type.equals(current))
            {
                menu.action(Icons.SAVED, label, action);
            }
            else
            {
                menu.action(label, action);
            }
        }

        GuiContext context = GuiBase.getCurrent();

        if (context != null && !context.hasContextMenu())
        {
            context.setContextMenu(menu);
        }
    }

    private void openCategoryMenu()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        String type = this.currentType();
        String[] options = switch (type)
        {
            case "crafting", "crafting_shapeless" -> new String[] {"BUILDING", "REDSTONE", "EQUIPMENT", "MISC"};
            case "smelting", "blasting", "smoking" -> new String[] {"FOOD", "BLOCKS", "MISC"};
            default -> new String[] {"MISC"};
        };
        String current = RecipeData.normalizeCategory(type, this.data.category);
        GuiSimpleContextMenu menu = new GuiSimpleContextMenu(this.mc).shadow();

        for (String option : options)
        {
            IKey label = IKey.lang("mappet.gui.recipes.category." + option.toLowerCase(java.util.Locale.ROOT));
            Runnable action = () ->
            {
                if (this.data != null && this.editable)
                {
                    this.data.category = option;
                    this.categoryButton.label = this.categoryLabel();
                }
            };

            if (option.equals(current))
            {
                menu.action(Icons.SAVED, label, action);
            }
            else
            {
                menu.action(label, action);
            }
        }

        GuiContext context = GuiBase.getCurrent();

        if (context != null && !context.hasContextMenu())
        {
            context.setContextMenu(menu);
        }
    }

    private void updateLayout()
    {
        String type = this.currentType();
        boolean grid = "crafting".equals(type) || "crafting_shapeless".equals(type);
        boolean smithing = "smithing".equals(type);
        boolean cooking = "smelting".equals(type) || "blasting".equals(type) || "smoking".equals(type);

        for (int i = 0; i < 9; i++)
        {
            this.ingredientCells[i].setVisible(grid || (smithing && i < 3) || (i == 0));
        }

        if (grid)
        {
            this.craftRow.flex().h(92);
            this.gridBox.flex().xy(0, 0).wh(90, 92);
            this.arrow.flex().xy(98, 38).wh(24, 16);
            this.resultSlot.flex().xy(130, 32).wh(28, 28);
        }
        else if (smithing)
        {
            this.craftRow.flex().h(32);
            this.gridBox.flex().xy(0, 2).wh(90, 28);
            this.arrow.flex().xy(98, 8).wh(24, 16);
            this.resultSlot.flex().xy(130, 2).wh(28, 28);
        }
        else
        {
            this.craftRow.flex().h(32);
            this.gridBox.flex().xy(0, 2).wh(28, 28);
            this.arrow.flex().xy(36, 8).wh(24, 16);
            this.resultSlot.flex().xy(68, 2).wh(28, 28);
        }

        if (cooking)
        {
            if (this.cookingBox.getParent() == null)
            {
                this.ingredientsPanel.add(this.cookingBox);
            }
        }
        else if (this.cookingBox.getParent() != null)
        {
            this.cookingBox.removeFromParent();
        }

        boolean showCount = !cooking && !smithing;

        if (showCount)
        {
            if (this.resultCountLabel.getParent() == null)
            {
                this.ingredientsPanel.add(this.resultCountLabel);
            }

            if (this.resultCount.getParent() == null)
            {
                this.ingredientsPanel.add(this.resultCount);
            }
        }
        else
        {
            this.resultCountLabel.removeFromParent();
            this.resultCount.removeFromParent();
        }

        this.resultCount.setEnabled(this.editable && showCount);

        String hintKey = grid ? "mappet.gui.recipes.hint.crafting"
            : smithing ? "mappet.gui.recipes.hint.smithing"
            : cooking ? "mappet.gui.recipes.hint.cooking" : "mappet.gui.recipes.hint.stonecutting";

        this.hintLabel.label = IKey.lang(hintKey);
    }

    private static class RecipePanel extends GuiElement
    {
        RecipePanel(MinecraftClient mc)
        {
            super(mc);
        }

        @Override
        public void draw(GuiContext context)
        {
            int x = this.area.x;
            int y = this.area.y;
            int w = this.area.w;
            int h = this.area.h;

            if (w > 0 && h > 0)
            {
                context.drawContext.fill(x, y, x + w, y + h, 0xD90B0E12);
                GuiDraw.drawRect(x, y, x + w, y + 1, 0xFF2C333B);
                GuiDraw.drawRect(x, y + h - 1, x + w, y + h, 0xFF2C333B);
                GuiDraw.drawRect(x, y, x + 1, y + h, 0xFF2C333B);
                GuiDraw.drawRect(x + w - 1, y, x + w, y + h, 0xFF2C333B);
            }

            super.draw(context);
        }
    }
}
