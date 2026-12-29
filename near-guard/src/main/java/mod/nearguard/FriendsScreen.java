package mod.nearguard;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class FriendsScreen extends Screen {
    private TextFieldWidget input;

    public FriendsScreen() {
        super(Text.literal("Near Guard"));
    }

    @Override
    protected void init() {
        int center = width / 2;

        addDrawableChild(ButtonWidget.builder(Text.literal("ВКЛЮЧИТЬ"), button ->
            NearGuard.setActive(true)
        ).dimensions(center - 95, 52, 90, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("ВЫКЛЮЧИТЬ"), button ->
            NearGuard.setActive(false)
        ).dimensions(center + 5, 52, 90, 20).build());

        input = new TextFieldWidget(
            textRenderer, center - 120, 82, 175, 20, Text.literal("Ник друга")
        );
        input.setMaxLength(16);
        addDrawableChild(input);

        addDrawableChild(ButtonWidget.builder(Text.literal("Добавить"), button -> {
            String nick = input.getText().trim();
            if (nick.matches("[A-Za-z0-9_]{1,16}")) {
                synchronized (NearGuard.friends) {
                    NearGuard.friends.add(nick);
                    NearGuard.save();
                }
                input.setText("");
                clearAndInit();
            }
        }).dimensions(center + 60, 82, 65, 20).build());

        int y = 116;
        synchronized (NearGuard.friends) {
            for (String nick : NearGuard.friends.toArray(new String[0])) {
                final String value = nick;
                if (y > height - 52) {
                    break;
                }

                addDrawableChild(ButtonWidget.builder(Text.literal("Удалить " + nick), button -> {
                    synchronized (NearGuard.friends) {
                        NearGuard.friends.remove(value);
                        NearGuard.save();
                    }
                    clearAndInit();
                }).dimensions(center - 90, y, 180, 20).build());

                y += 23;
            }
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), button -> close())
            .dimensions(center - 45, height - 30, 90, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Solid background: avoids the duplicate per-frame blur crash in 1.21.8.
        context.fill(0, 0, width, height, 0xE0101010);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 17, 0xFFFFFF);

        String status = NearGuard.active ? "Статус: ВКЛЮЧЁН" : "Статус: ВЫКЛЮЧЕН";
        int statusColor = NearGuard.active ? 0x55FF55 : 0xFF5555;
        context.drawCenteredTextWithShadow(textRenderer, status, width / 2, 36, statusColor);

        context.drawCenteredTextWithShadow(
            textRenderer,
            "Добавь друзей — незнакомые игроки вызовут выход",
            width / 2,
            108,
            0xAAAAAA
        );
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
