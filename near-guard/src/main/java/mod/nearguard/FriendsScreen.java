package mod.nearguard;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class FriendsScreen extends Screen {
    private TextFieldWidget input;
    public FriendsScreen() { super(Text.literal("Near Guard — друзья")); }
    @Override protected void init() {
        input = new TextFieldWidget(textRenderer, width / 2 - 100, 45, 200, 20, Text.literal("Ник игрока"));
        input.setMaxLength(16);
        addDrawableChild(input);
        addDrawableChild(ButtonWidget.builder(Text.literal("Добавить"), b -> {
            String nick = input.getText().trim();
            if (nick.matches("[A-Za-z0-9_]{1,16}")) {
                synchronized (NearGuard.friends) { NearGuard.friends.add(nick); NearGuard.save(); }
                input.setText("");
            }
        }).dimensions(width / 2 + 105, 45, 70, 20).build());
        int y = 78;
        synchronized (NearGuard.friends) {
            for (String nick : NearGuard.friends.toArray(new String[0])) {
                final String value = nick;
                addDrawableChild(ButtonWidget.builder(Text.literal("Удалить " + nick), b -> {
                    synchronized (NearGuard.friends) { NearGuard.friends.remove(value); NearGuard.save(); }
                    clearAndInit();
                }).dimensions(width / 2 - 85, y, 170, 20).build());
                y += 24;
                if (y > height - 55) break;
            }
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), b -> close()).dimensions(width / 2 - 50, height - 30, 100, 20).build());
    }
    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 18, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, "Добавь ники друзей — остальные игроки вызовут выход", width / 2, 32, 0xAAAAAA);
        super.render(context, mouseX, mouseY, delta);
    }
    @Override public boolean shouldPause() { return false; }
}
