package mod.clicker;

import java.nio.file.*;
import java.util.Properties;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import mod.clicker.mixin.ClientInvoker;

public final class Clicker implements ClientModInitializer {
    private static boolean enabled = false;
    private static boolean right = false;
    private static int cps = 8;
    private static long next;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("simpleautoclicker.properties");
    private static final KeyBinding.Category CATEGORY =
        KeyBinding.Category.create(Identifier.of("unified_client_tools", "main"));

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean value) {
        enabled = value;
        next = 0;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) client.player.sendMessage(Text.literal("Автокликер: " + (enabled ? "ВКЛ" : "ВЫКЛ")), true);
    }
    public static int getCps() { return cps; }
    public static boolean isRight() { return right; }
    public static void setCps(int value) { cps = Math.max(1, Math.min(20, value)); save(); }
    public static void toggleButton() { right = !right; save(); }

    private static void load() {
        try (var in = Files.newInputStream(FILE)) {
            Properties p = new Properties(); p.load(in);
            cps = Math.max(1, Math.min(20, Integer.parseInt(p.getProperty("cps", "8"))));
            right = Boolean.parseBoolean(p.getProperty("right", "false"));
        } catch (Exception ignored) { }
    }
    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (var out = Files.newOutputStream(FILE)) {
                Properties p = new Properties();
                p.setProperty("cps", Integer.toString(cps));
                p.setProperty("right", Boolean.toString(right));
                p.store(out, "Unified Client Tools AutoClicker");
            }
        } catch (Exception ignored) { }
    }

    @Override
    public void onInitializeClient() {
        load();
        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.unified_client_tools.clicker_toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, CATEGORY
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.wasPressed()) {
                if (client.world != null && client.currentScreen == null) setEnabled(!enabled);
            }
            if (!enabled || client.world == null || client.player == null || client.currentScreen != null) {
                next = 0; return;
            }
            long now = System.nanoTime();
            if (now >= next) {
                ClientInvoker invoker = (ClientInvoker) client;
                if (right) invoker.clickerUse(); else invoker.clickerAttack();
                next = now + 1_000_000_000L / cps;
            }
        });
    }
}
