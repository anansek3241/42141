package mod.nearoptimizer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;

public final class NearOptimizer implements ClientModInitializer {
    private static final int BACKGROUND_FPS = 10;
    private static boolean enabled = true;
    private Integer foregroundFpsLimit;

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean value) {
        enabled = value;
        MinecraftClient client = MinecraftClient.getInstance();
        if (!enabled && client.options != null && client.options.getMaxFps() != null) {
            // The saved foreground value is restored on the next client tick.
        }
    }

    @Override public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
    }

    private void onClientTick(MinecraftClient client) {
        if (client.options == null) return;
        SimpleOption<Integer> fps = client.options.getMaxFps();
        if (!enabled) {
            if (foregroundFpsLimit != null) {
                fps.setValue(foregroundFpsLimit);
                foregroundFpsLimit = null;
            }
            return;
        }
        if (!client.isWindowFocused()) {
            if (foregroundFpsLimit == null) foregroundFpsLimit = fps.getValue();
            if (fps.getValue() > BACKGROUND_FPS) fps.setValue(BACKGROUND_FPS);
        } else if (foregroundFpsLimit != null) {
            fps.setValue(foregroundFpsLimit);
            foregroundFpsLimit = null;
        }
    }
}
