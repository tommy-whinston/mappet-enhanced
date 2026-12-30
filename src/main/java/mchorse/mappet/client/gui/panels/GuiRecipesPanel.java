package mchorse.mappet.client.gui.panels;

import mchorse.mappet.api.recipes.RecipeData;
import mchorse.mappet.api.utils.ContentType;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.gui.elements.GuiRecipeEditor;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.Icons;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;

/** Dashboard panel listing custom recipes; the selected recipe editor is shown on the right. */
public class GuiRecipesPanel extends GuiMappetDashboardPanel<RecipeData>
{
    public GuiRecipeEditor recipeEditor;

    public GuiRecipesPanel(MinecraftClient mc, GuiMappetDashboard dashboard)
    {
        super(mc, dashboard);

        this.namesList.setFileIcon(Icons.BOOKMARK);
        this.recipeEditor = new GuiRecipeEditor(mc);
        this.recipeEditor.flex().relative(this.editor).xy(0, 0).wh(1F, 1F);
        this.editor.add(this.recipeEditor);
        this.fill(null);
    }

    @Override
    public void fill(RecipeData data, boolean allowed)
    {
        super.fill(data, allowed);

        this.recipeEditor.setData(data, allowed);
        this.save = data != null && allowed;
        this.resize();
    }

    @Override
    public ContentType getType()
    {
        return ContentType.RECIPES;
    }

    @Override
    public String getTitle()
    {
        return "mappet.gui.panels.recipes";
    }

    @Override
    protected void fillDefaultData(RecipeData data)
    {
        // Recipe id is derived from the content file id.
    }

    @Override
    public void draw(GuiContext context)
    {
        super.draw(context);

        if (this.data == null)
        {
            int w = Math.max(120, this.editor.area.w / 2);
            int x = this.editor.area.mx() - w / 2;

            GuiDraw.drawMultiText(this.font, I18n.translate("mappet.gui.recipes.info.empty"), x, this.area.my(),
                0xffffff, w, 12, 0.5F, 0.5F);
        }
    }
}
