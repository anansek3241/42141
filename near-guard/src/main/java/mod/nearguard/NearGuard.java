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
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class NearGuard implements ClientModInitializer {
    static final Set<String> friends = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
    static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("near-guard-friends.txt");

    // Supports "1 блок", "2 блока", "18 блоков" and English "blocks".
    static final Pattern PLAYER = Pattern.compile(
        "#\\s*\\d+\\s+([A-Za-z0-9_]{1,16})\\s*[-–—]\\s*\\d+\\s*(?:блок(?:а|ов)?|бл\\.?|blocks?)",
        Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    static boolean active = true;
    static long nextCheck = 0;
    static long responseUntil = 0;
    static final long INTERVAL = 2000;
    static final long RESPONSE_WINDOW = 6000;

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
        responseUntil = 0;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            client.player.sendMessage(
                Text.literal("§eNear Guard: " + (active ? "§aВКЛЮЧЁН" : "§cВЫКЛЮЧЕН")),
                true
            );
        }
    }

    static void disconnect(String name) {
        MinecraftClient client = MinecraftClient.getInstance();
        active = false;
        responseUntil = 0;

        client.execute(() -> {
            if (client.getNetworkHandler() != null) {
                if (client.player != null) {
                    client.player.sendMessage(
                        Text.literal("§cNear Guard: неизвестный игрок " + name + " обнаружен. Выход с сервера."),
                        false
                    );
                }
                client.disconnect(new TitleScreen(), false);
            }
        });
    }

    private static void handleRadarMessage(Text message) {
        if (!active || System.currentTimeMillis() > responseUntil) {
            return;
        }

        Matcher matcher = PLAYER.matcher(message.getString());
        while (matcher.find()) {
            String nick = matcher.group(1);
            synchronized (friends) {
                if (!friends.contains(nick)) {
                    disconnect(nick);
                    return;
                }
            }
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

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> handleRadarMessage(message));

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
                responseUntil = now + RESPONSE_WINDOW;
                client.getNetworkHandler().sendChatCommand("near 140");
                nextCheck = now + INTERVAL;
            }
        });
    }
}
