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
    static final Pattern PLAYER = Pattern.compile("#\\d+\\s+([A-Za-z0-9_]{1,16})\\s+-\\s+\\d+\\s+блоков", Pattern.CASE_INSENSITIVE);
    static boolean active = false, responseOpen = false;
    static long nextCheck = 0, responseUntil = 0;
    static final long INTERVAL = 2000, RESPONSE_WINDOW = 1800;

    static void load() {
        try { if (Files.exists(FILE)) for (String s : Files.readAllLines(FILE)) if (!s.isBlank()) friends.add(s.trim()); }
        catch (Exception e) { e.printStackTrace(); }
    }
    static void save() {
        try { Files.createDirectories(FILE.getParent()); Files.write(FILE, friends); }
        catch (Exception e) { e.printStackTrace(); }
    }
    static void disconnect(String name) {
        MinecraftClient c = MinecraftClient.getInstance();
        c.execute(() -> {
            active = false;
            if (c.world != null) {
                c.player.sendMessage(Text.literal("§cNear Guard: неизвестный игрок " + name + " обнаружен. Выход с сервера."), false);
                c.disconnect();
            }
        });
    }
    @Override public void onInitializeClient() {
        load();
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.nearguard.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_O, "category.nearguard"));
        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.nearguard.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "category.nearguard"));
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!active || !responseOpen) return;
            String line = message.getString();
            if (line.contains("Радар: Игроки в радиусе 140 блоков")) {
                responseUntil = System.currentTimeMillis() + RESPONSE_WINDOW;
                return;
            }
            Matcher m = PLAYER.matcher(line);
            if (m.find()) {
                String nick = m.group(1);
                synchronized (friends) {
                    if (!friends.contains(nick)) disconnect(nick);
                }
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(c -> {
            while (menu.wasPressed()) { active = false; c.setScreen(new FriendsScreen()); }
            while (toggle.wasPressed()) {
                if (c.world != null && c.player != null && c.currentScreen == null) {
                    active = !active;
                    nextCheck = 0;
                    c.player.sendMessage(Text.literal("§eNear Guard: " + (active ? "§aON" : "§cOFF")), true);
                }
            }
            if (!active || c.world == null || c.player == null || c.currentScreen != null) return;
            long now = System.currentTimeMillis();
            if (now >= nextCheck) {
                c.player.networkHandler.sendChatCommand("near 140");
                responseOpen = true;
                responseUntil = now + RESPONSE_WINDOW;
                nextCheck = now + INTERVAL;
            }
            if (responseOpen && now > responseUntil) responseOpen = false;
        });
    }
}
