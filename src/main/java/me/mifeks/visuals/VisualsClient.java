package me.mifeks.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import org.lwjgl.glfw.GLFW;

/** Точка входа клиентского мода: меню на правый Shift и применение настроек каждый тик. */
public class VisualsClient implements ClientModInitializer {
    public static final VisualsConfig CONFIG = new VisualsConfig();
    private static KeyBinding menuKey;

    @Override
    public void onInitializeClient() {
        CONFIG.load();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mifeksvisuals.menu", GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new VisualsScreen());
                }
            }

            CONFIG.apply(client);

            if (CONFIG.autoSprint && client.options.forwardKey.isPressed() && !client.player.isSneaking()) {
                client.player.setSprinting(true);
            }
        });
    }

    public static void openMenu(MinecraftClient client) {
        client.setScreen(new VisualsScreen());
    }
}
