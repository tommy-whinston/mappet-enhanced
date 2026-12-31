package mchorse.mappet.api.recipes;

import mchorse.mappet.api.utils.AbstractData;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Configuration of one custom recipe stored in config/mappet/recipes. */
public class RecipeData extends AbstractData
{
    public static final String[] TYPES = {
        "crafting", "crafting_shapeless", "smelting", "blasting", "smoking", "campfire_cooking", "stonecutting", "smithing"
    };
    public static final String[] CATEGORIES = {"MISC", "BUILDING", "REDSTONE", "EQUIPMENT", "FOOD", "BLOCKS"};

    /** crafting (shaped), crafting_shapeless, smelting, blasting, smoking, campfire_cooking, stonecutting or smithing. */
    public String type = "crafting";
    /** Nine ingredient slots (item ids or #tags); empty means no ingredient. */
    public final List<String> ingredients = new ArrayList<String>();
    public String result = "";
    public int resultCount = 1;
    public String group = "";
    public String category = "MISC";
    public boolean showNotification = true;
    public double experience = 0.35D;
    public int cookingTime = 200;

    public RecipeData()
    {
        for (int i = 0; i < 9; i++)
        {
            this.ingredients.add("");
        }
    }

    public static String normalizeType(String value)
    {
        String normalized = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);

        for (String type : TYPES)
        {
            if (type.equals(normalized))
            {
                return type;
            }
        }

        return "crafting";
    }

    public static String normalizeCategory(String type, String value)
    {
        String normalized = value == null ? "" : value.trim().toUpperCase(Locale.ROOT);

        if ("crafting".equals(type) || "crafting_shapeless".equals(type))
        {
            return switch (normalized)
            {
                case "BUILDING", "REDSTONE", "EQUIPMENT" -> normalized;
                default -> "MISC";
            };
        }

        if ("smelting".equals(type) || "blasting".equals(type) || "smoking".equals(type)
            || "campfire_cooking".equals(type))
        {
            return switch (normalized)
            {
                case "FOOD", "BLOCKS" -> normalized;
                default -> "MISC";
            };
        }

        return "MISC";
    }

    public String getIngredient(int index)
    {
        return index >= 0 && index < this.ingredients.size() ? this.ingredients.get(index) : "";
    }

    public void setIngredient(int index, String value)
    {
        while (this.ingredients.size() < 9)
        {
            this.ingredients.add("");
        }

        if (index >= 0 && index < this.ingredients.size())
        {
            this.ingredients.set(index, value == null ? "" : value);
        }
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();
        tag.putString("Type", normalizeType(this.type));
        NbtList list = new NbtList();

        for (int i = 0; i < 9; i++)
        {
            list.add(NbtString.of(this.getIngredient(i)));
        }

        tag.put("Ingredients", list);
        tag.putString("Result", this.result == null ? "" : this.result);
        tag.putInt("ResultCount", Math.max(1, Math.min(64, this.resultCount)));
        tag.putString("Group", this.group == null ? "" : this.group);
        tag.putString("Category", this.category == null ? "MISC" : this.category);
        tag.putBoolean("ShowNotification", this.showNotification);
        tag.putDouble("Experience", Math.max(0D, Math.min(1000D, this.experience)));
        tag.putInt("CookingTime", Math.max(1, Math.min(72000, this.cookingTime)));

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        this.type = normalizeType(tag.getString("Type"));
        NbtList list = tag.getList("Ingredients", 8);
        this.ingredients.clear();

        for (int i = 0; i < 9; i++)
        {
            this.ingredients.add(i < list.size() ? list.getString(i) : "");
        }

        this.result = tag.getString("Result");
        this.resultCount = tag.contains("ResultCount") ? Math.max(1, Math.min(64, tag.getInt("ResultCount"))) : 1;
        this.group = tag.getString("Group");
        this.category = normalizeCategory(this.type, tag.getString("Category"));
        this.showNotification = !tag.contains("ShowNotification") || tag.getBoolean("ShowNotification");
        this.experience = tag.contains("Experience") ? Math.max(0D, Math.min(1000D, tag.getDouble("Experience"))) : 0.35D;
        this.cookingTime = tag.contains("CookingTime") ? Math.max(1, Math.min(72000, tag.getInt("CookingTime"))) : 200;
    }
}
