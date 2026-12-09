package mchorse.mappet.client;

import mchorse.mappet.Mappet;
import mchorse.mappet.CommonProxy;
import mchorse.mappet.api.misc.hotkeys.TriggerHotkey;
import mchorse.mappet.api.scripts.Script;
import mchorse.mappet.client.gui.GuiJournalScreen;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.gui.scripts.scriptedItem.GuiScriptedItemScreen;
import mchorse.mappet.client.scripts.ClientTriggerManager;
import mchorse.mappet.mixins.ScreenAccessor;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.events.PacketEventHotkey;
import mchorse.mappet.network.common.events.PacketPlayerJournal;
import mchorse.mappet.compat.events.legacy.LegacyEvents.InputEvent;
import mchorse.mclib.utils.OpHelper;
import mchorse.mclib.utils.KeyCodes;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Environment(EnvType.CLIENT)
public final class KeyboardHandler
{
    public static final Set<TriggerHotkey> hotkeys = new HashSet<>();
    public static final List<TriggerHotkey> held = new ArrayList<>();
    public static final Set<TriggerHotkey> clientHotkeys = new HashSet<>();
    public static final List<TriggerHotkey> clientHeld = new ArrayList<>();
    public static boolean clientPlayerJournal;

    private static final Set<Integer> pressed = new HashSet<>();
    private static final Set<Integer> clientPressed = new HashSet<>();
    private static final Map<Integer, Boolean> toggled = new HashMap<>();
    private static final Map<Integer, Boolean> clientToggled = new HashMap<>();
    private static boolean jumpWasDown;
    private static boolean attackWasDown;
    private static boolean useWasDown;

    private static KeyBinding dashboard;
    private static KeyBinding journal;
    private static KeyBinding runScript;
    private static KeyBinding scriptedItem;

    private KeyboardHandler()
    {}

    public static void register()
    {
        String category = "mappet.keys.category";

        dashboard = key("mappet.keys.dashboard", Keyboard.KEY_EQUALS, category);
        journal = key("mappet.keys.journal", Keyboard.KEY_J, category);
        runScript = key("mappet.keys.runCurrentScript", Keyboard.KEY_F6, category);
        scriptedItem = key("mappet.keys.scripted_item", Keyboard.KEY_END, category);

        ClientTickEvents.END_CLIENT_TICK.register(KeyboardHandler::tick);

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) ->
        {
            if (screen instanceof InventoryScreen || screen instanceof CreativeInventoryScreen)
            {
                int x = Mappet.journalButtonX.get();
                int y = height - 20 - Mappet.journalButtonY.get();

                ButtonWidget button = ButtonWidget.builder(
                        Text.literal("§6✎"),
                        ignored -> openPlayerJournal()
                    )
                    .dimensions(x, y, 20, 20)
                    .tooltip(net.minecraft.client.gui.tooltip.Tooltip.of(
                        Text.translatable("mappet.gui.player_journal")
                    ))
                    .build();

                ((ScreenAccessor) screen).mappet$addDrawableChild(button);
            }
        });
    }

    private static KeyBinding key(String id, int code, String category)
    {
        return KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                id,
                InputUtil.Type.KEYSYM,
                KeyCodes.lwjgl2ToGlfw(code),
                category
            )
        );
    }

    public static void openPlayerJournal()
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (clientPlayerJournal)
        {
            mc.setScreen(new GuiJournalScreen(mc));
        }
        else
        {
            Dispatcher.sendToServer(new PacketPlayerJournal());
        }
    }

    private static void tick(MinecraftClient mc)
    {
        if (mc.player == null)
        {
            return;
        }

        boolean jumpDown = mc.options.jumpKey.isPressed();

        if (jumpDown && !jumpWasDown)
        {
            CommonProxy.eventHandler.onKeyInput(new InputEvent.KeyInputEvent());
            ClientTriggerManager.get().run("client_jump", null);
        }

        jumpWasDown = jumpDown;

        boolean attackDown = mc.currentScreen == null && mc.options.attackKey.isPressed();
        boolean useDown = mc.currentScreen == null && mc.options.useKey.isPressed();

        if (attackDown && !attackWasDown)
        {
            ClientTriggerManager.get().run("client_lmb", null);
        }

        if (useDown && !useWasDown)
        {
            ClientTriggerManager.get().run("client_rmb", null);
        }

        attackWasDown = attackDown;
        useWasDown = useDown;

        while (dashboard.wasPressed())
        {
            if (
                OpHelper.isPlayerOp() &&
                (!Mappet.dashboardOnlyCreative.get() || mc.player.getAbilities().creativeMode)
            )
            {
                mc.setScreen(GuiMappetDashboard.get(mc));
            }
        }

        while (journal.wasPressed())
        {
            openPlayerJournal();
        }

        while (runScript.wasPressed())
        {
            GuiMappetDashboard dashboard = GuiMappetDashboard.get(mc);

            if (dashboard.panels.view.delegate == dashboard.clientScript)
            {
                dashboard.clientScript.runCurrentScript();
            }
            else
            {
                Script script = dashboard.script.getData();

                if (script != null)
                {
                    mc.player.networkHandler.sendChatCommand(
                        "mp script exec " +
                        mc.player.getName().getString() +
                        " " +
                        script.getId()
                    );
                }
            }
        }

        while (scriptedItem.wasPressed())
        {
            ItemStack stack = mc.player.getMainHandStack();

            if (!stack.isEmpty() && stack.getItem() != Items.AIR)
            {
                mc.setScreen(new GuiScriptedItemScreen(mc, stack));
            }
        }

        long window = mc.getWindow().getHandle();

        for (TriggerHotkey hotkey : hotkeys)
        {
            int glfwKey = KeyCodes.lwjgl2ToGlfw(hotkey.keycode);
            boolean down = glfwKey >= 0 && GLFW.glfwGetKey(window, glfwKey) == GLFW.GLFW_PRESS;

            if (down && pressed.add(hotkey.keycode))
            {
                boolean state = true;

                if (hotkey.toggle)
                {
                    state = !toggled.getOrDefault(hotkey.keycode, false);
                    toggled.put(hotkey.keycode, state);
                }

                Dispatcher.sendToServer(new PacketEventHotkey(hotkey.keycode, state));
            }
            else if (!down)
            {
                pressed.remove(hotkey.keycode);
            }
        }

        for (TriggerHotkey hotkey : clientHotkeys)
        {
            int glfwKey = KeyCodes.lwjgl2ToGlfw(hotkey.keycode);
            boolean down = glfwKey >= 0 && GLFW.glfwGetKey(window, glfwKey) == GLFW.GLFW_PRESS;

            if (down && clientPressed.add(hotkey.keycode))
            {
                boolean state = true;

                if (hotkey.toggle)
                {
                    state = !clientToggled.getOrDefault(hotkey.keycode, false);
                    clientToggled.put(hotkey.keycode, state);
                }

                ClientTriggerManager.get().runHotkey(hotkey, state);
            }
            else if (!down)
            {
                clientPressed.remove(hotkey.keycode);
            }
        }

        updateHeldKeys();
    }

    public static void resetClientHotkeys()
    {
        clientHotkeys.clear();
        clientHeld.clear();
        clientToggled.clear();
        clientPressed.clear();
    }

    public static void resetServerHotkeys()
    {
        hotkeys.clear();
        held.clear();
        toggled.clear();
        pressed.clear();
    }

    public static void updateHeldKeys()
    {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.getWindow() == null) return;
        long window = mc.getWindow().getHandle();
        Iterator<TriggerHotkey> iterator = held.iterator();

        while (iterator.hasNext())
        {
            TriggerHotkey hotkey = iterator.next();

            int glfwKey = KeyCodes.lwjgl2ToGlfw(hotkey.keycode);
            if (glfwKey < 0 || GLFW.glfwGetKey(window, glfwKey) != GLFW.GLFW_PRESS)
            {
                iterator.remove();
            }
        }
    }
}
