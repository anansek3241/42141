package mod.nearoptimizer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;

/**
 * Caps rendering while this Minecraft window is not focused.
 * It restores the user's previous FPS limit when the window becomes active.
 */
public final class NearOptimizer implements ClientModInitializer {
    private static final int BACKGROUND_FPS = 10;
    private Integer foregroundFpsLimit;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
    }

    private void onClientTick(MinecraftClient client) {
        if (client.options == null) {
            return;
        }

        SimpleOption<Integer> fpsOption = client.options.getMaxFps();

        if (!client.isWindowFocused()) {
            if (foregroundFpsLimit == null) {
                foregroundFpsLimit = fpsOption.getValue();
            }

            if (fpsOption.getValue() > BACKGROUND_FPS) {
                fpsOption.setValue(BACKGROUND_FPS);
            }
            return;
        }

        if (foregroundFpsLimit != null) {
            fpsOption.setValue(foregroundFpsLimit);
            foregroundFpsLimit = null;
        }
    }
}
