package mod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import mod.KeyCategories;
import org.lwjgl.glfw.GLFW;

public final class UnifiedMenu implements ClientModInitializer {


    @Override
    public void onInitializeClient() {
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.unified_client_tools.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_M, KeyCategories.MAIN
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.wasPressed()) {
                client.setScreen(new UnifiedMenuScreen());
            }
        });
    }
}
