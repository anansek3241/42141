package mod.nearguard;

import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class NearGuard implements ClientModInitializer {
    static final Set<String> friends = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
    static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("near-guard-friends.txt");
    private static final KeyBinding.Category CATEGORY =
        KeyBinding.Category.create(Identifier.of("unified_client_tools", "main"));
    private static final Pattern PLAYER = Pattern.compile(
        "#\\s*\\d+\\s*(?:\\|\\s*)?([A-Za-z0-9_]{1,16})\\s*[-–—]\\s*\\d+\\s*(?:блок(?:а|ов)?|бл\\.?|blocks?)",
        Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );
    private static boolean active = true;
    private static long nextCheck;
    private static final long INTERVAL = 2000;

    public static boolean isActive() { return active; }

    public static void setActive(boolean enabled) {
        active = enabled;
        nextCheck = 0;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            client.player.sendMessage(Text.literal("Near Guard: " + (active ? "ВКЛЮЧЁН" : "ВЫКЛЮЧЕН")), true);
        }
    }

    static void load() {
        try {
            if (Files.exists(FILE)) for (String s : Files.readAllLines(FILE)) {
                if (!s.isBlank() && s.trim().matches("[A-Za-z0-9_]{1,16}")) friends.add(s.trim());
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.write(FILE, friends);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private static void handleRadarMessage(Text message) {
        if (!active) return;
        Matcher matcher = PLAYER.matcher(message.getString());
        while (matcher.find()) {
            String nick = matcher.group(1);
            synchronized (friends) {
                if (friends.contains(nick)) continue;
            }
            active = false;
            MinecraftClient client = MinecraftClient.getInstance();
            client.execute(() -> {
                if (client.getNetworkHandler() != null) {
                    client.disconnect(Text.literal("Near Guard: обнаружен незнакомый игрок " + nick));
                }
            });
            return;
        }
    }

    @Override
    public void onInitializeClient() {
        load();
        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.unified_client_tools.near_guard_toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY
        ));
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> handleRadarMessage(message));
        ClientReceiveMessageEvents.CHAT.register(
            (message, signedMessage, sender, params, timestamp) -> handleRadarMessage(message)
        );
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.wasPressed()) setActive(!active);
            if (!active || client.world == null || client.player == null || client.getNetworkHandler() == null) return;
            long now = System.currentTimeMillis();
            if (now >= nextCheck) {
                client.getNetworkHandler().sendChatCommand("near 60");
                nextCheck = now + INTERVAL;
            }
        });
    }
}
