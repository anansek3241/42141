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
import org.lwjgl.glfw.GLFW;

public class NearGuard implements ClientModInitializer {
    static final Set<String> friends = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
    static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("near-guard-friends.txt");

    // Example after formatting removal: "#1 | PlayerName - 18 блоков ⬆"
    static final Pattern PLAYER = Pattern.compile(
        "#\\s*\\d+\\s*(?:\\|\\s*)?([A-Za-z0-9_]{1,16})\\s*[-–—]\\s*\\d+\\s*(?:блок(?:а|ов)?|бл\\.?|blocks?)",
        Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    static boolean active = true;
    static long nextCheck = 0;
    static final long INTERVAL = 2000;

    static void load() {
        try {
            if (Files.exists(FILE)) {
                for (String s : Files.readAllLines(FILE)) {
                    if (!s.isBlank() && s.trim().matches("[A-Za-z0-9_]{1,16}")) {
                        friends.add(s.trim());
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.write(FILE, friends);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void setActive(boolean enabled) {
        active = enabled;
        nextCheck = 0;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            client.player.sendMessage(
                Text.literal("§eNear Guard: " + (active ? "§aВКЛЮЧЁН" : "§cВЫКЛЮЧЕН")),
                true
            );
        }
    }

    private static void handleRadarMessage(Text message) {
        if (!active) return;

        // Some servers send formatting codes as literal text (for example, §7 and §f).
        String plain = message.getString().replaceAll("(?i)§[0-9A-FK-OR]", "");
        Matcher matcher = PLAYER.matcher(plain);
        while (matcher.find()) {
            String nick = matcher.group(1);

            synchronized (friends) {
                if (friends.contains(nick)) continue;
            }

            // Stop the guard and immediately disconnect from the server.
            active = false;
            MinecraftClient client = MinecraftClient.getInstance();
            client.execute(() -> {
                if (client.getNetworkHandler() != null) {
                    if (client.player != null) {
                        client.player.sendMessage(
                            Text.literal("§cNear Guard: найден незнакомый игрок " + nick + ". Отключаюсь от сервера."),
                            false
                        );
                    }
                    client.disconnect(null, false);
                }
            });
            return;
        }
    }

    @Override
    public void onInitializeClient() {
        load();

        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.nearguard.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_O, "category.nearguard"
        ));
        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.nearguard.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "category.nearguard"
        ));

        // Server system messages and player chat are both checked.
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> handleRadarMessage(message));
        ClientReceiveMessageEvents.CHAT.register(
            (message, signedMessage, sender, params, timestamp) -> handleRadarMessage(message)
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.wasPressed()) {
                client.setScreen(new FriendsScreen());
            }

            while (toggle.wasPressed()) {
                setActive(!active);
            }

            if (!active || client.world == null || client.player == null || client.getNetworkHandler() == null) {
                return;
            }

            long now = System.currentTimeMillis();
            if (now >= nextCheck) {
                client.getNetworkHandler().sendChatCommand("near 140");
                nextCheck = now + INTERVAL;
            }
        });
    }
}
