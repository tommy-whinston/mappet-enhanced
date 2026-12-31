package mchorse.mappet.client.scripts;

import mchorse.mappet.client.gui.GuiJournalScreen;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.gui.GuiUserInterface;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.AnvilScreen;
import net.minecraft.client.gui.screen.ingame.BeaconScreen;
import net.minecraft.client.gui.screen.ingame.BlastFurnaceScreen;
import net.minecraft.client.gui.screen.ingame.BrewingStandScreen;
import net.minecraft.client.gui.screen.ingame.CartographyTableScreen;
import net.minecraft.client.gui.screen.ingame.CraftingScreen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.EnchantmentScreen;
import net.minecraft.client.gui.screen.ingame.FurnaceScreen;
import net.minecraft.client.gui.screen.ingame.Generic3x3ContainerScreen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.GrindstoneScreen;
import net.minecraft.client.gui.screen.ingame.HopperScreen;
import net.minecraft.client.gui.screen.ingame.HorseScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.ingame.LoomScreen;
import net.minecraft.client.gui.screen.ingame.MerchantScreen;
import net.minecraft.client.gui.screen.ingame.ShulkerBoxScreen;
import net.minecraft.client.gui.screen.ingame.SmithingScreen;
import net.minecraft.client.gui.screen.ingame.SmokerScreen;
import net.minecraft.client.gui.screen.ingame.StonecutterScreen;

import java.util.Locale;

/**
 * Stable, mapping-independent screen identifiers for GUI trigger events.
 */
public final class ClientScreenIds
{
    private ClientScreenIds()
    {}

    public static String of(Screen screen)
    {
        if (screen == null)
        {
            return "";
        }

        if (screen instanceof GuiUserInterface)
        {
            return "mappet:ui";
        }

        if (screen instanceof GuiMappetDashboard)
        {
            return "mappet:dashboard";
        }

        if (screen instanceof GuiJournalScreen)
        {
            return "mappet:journal";
        }

        if (screen instanceof InventoryScreen)
        {
            return "minecraft:inventory";
        }

        if (screen instanceof CreativeInventoryScreen)
        {
            return "minecraft:creative_inventory";
        }

        if (screen instanceof GenericContainerScreen)
        {
            return "minecraft:chest";
        }

        if (screen instanceof Generic3x3ContainerScreen)
        {
            return "minecraft:dispenser";
        }

        if (screen instanceof CraftingScreen)
        {
            return "minecraft:crafting_table";
        }

        if (screen instanceof FurnaceScreen)
        {
            return "minecraft:furnace";
        }

        if (screen instanceof SmokerScreen)
        {
            return "minecraft:smoker";
        }

        if (screen instanceof BlastFurnaceScreen)
        {
            return "minecraft:blast_furnace";
        }

        if (screen instanceof EnchantmentScreen)
        {
            return "minecraft:enchanting_table";
        }

        if (screen instanceof AnvilScreen)
        {
            return "minecraft:anvil";
        }

        if (screen instanceof BeaconScreen)
        {
            return "minecraft:beacon";
        }

        if (screen instanceof BrewingStandScreen)
        {
            return "minecraft:brewing_stand";
        }

        if (screen instanceof HopperScreen)
        {
            return "minecraft:hopper";
        }

        if (screen instanceof ShulkerBoxScreen)
        {
            return "minecraft:shulker_box";
        }

        if (screen instanceof MerchantScreen)
        {
            return "minecraft:villager";
        }

        if (screen instanceof GrindstoneScreen)
        {
            return "minecraft:grindstone";
        }

        if (screen instanceof StonecutterScreen)
        {
            return "minecraft:stonecutter";
        }

        if (screen instanceof LoomScreen)
        {
            return "minecraft:loom";
        }

        if (screen instanceof CartographyTableScreen)
        {
            return "minecraft:cartography_table";
        }

        if (screen instanceof SmithingScreen)
        {
            return "minecraft:smithing_table";
        }

        if (screen instanceof HorseScreen)
        {
            return "minecraft:horse";
        }

        if (screen instanceof ChatScreen)
        {
            return "minecraft:chat";
        }

        if (screen instanceof GameMenuScreen)
        {
            return "minecraft:pause";
        }

        if (screen instanceof DeathScreen)
        {
            return "minecraft:death";
        }

        String className = screen.getClass().getName();

        if (className.startsWith("net.minecraft."))
        {
            return "minecraft:screen";
        }

        if (className.contains(".mappet."))
        {
            return "mappet:screen";
        }

        String simple = screen.getClass().getSimpleName().toLowerCase(Locale.ROOT);
        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < simple.length(); i++)
        {
            char c = simple.charAt(i);

            builder.append((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_' ? c : '_');
        }

        return "custom:" + builder;
    }
}
