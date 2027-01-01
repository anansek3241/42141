package mod;

import mod.clicker.Clicker;
import mod.clicker.ClickerScreen;
import mod.nearguard.FriendsScreen;
import mod.nearguard.NearGuard;
import mod.nearoptimizer.NearOptimizer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class UnifiedMenuScreen extends Screen {
    public UnifiedMenuScreen() {
        super(Text.literal("Unified Client Tools"));
    }

    @Override
    protected void init() {
        int x = width / 2 - 105;
        int y = Math.max(45, height / 2 - 90);

        addDrawableChild(ButtonWidget.builder(Text.literal("Near Guard: " + state(NearGuard.isActive())), b -> {
            NearGuard.setActive(!NearGuard.isActive());
            b.setMessage(Text.literal("Near Guard: " + state(NearGuard.isActive())));
        }).dimensions(x, y, 210, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Список друзей и настройки"), b ->
            client.setScreen(new FriendsScreen())
        ).dimensions(x, y + 25, 210, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Автокликер: " + state(Clicker.isEnabled())), b -> {
            Clicker.setEnabled(!Clicker.isEnabled());
            b.setMessage(Text.literal("Автокликер: " + state(Clicker.isEnabled())));
        }).dimensions(x, y + 50, 210, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Настройки автокликера"), b ->
            client.setScreen(new ClickerScreen())
        ).dimensions(x, y + 75, 210, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Фоновый FPS: " + state(NearOptimizer.isEnabled())), b -> {
            NearOptimizer.setEnabled(!NearOptimizer.isEnabled());
            b.setMessage(Text.literal("Фоновый FPS: " + state(NearOptimizer.isEnabled())));
        }).dimensions(x, y + 100, 210, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> close())
            .dimensions(x, y + 130, 210, 20).build());
    }

    private static String state(boolean value) {
        return value ? "ВКЛ" : "ВЫКЛ";
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Screen.render() draws the background once; do not call renderBackground() here.
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 20, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
            "M — меню | G — Near Guard | K — автокликер", width / 2, height - 24, 0xAAAAAA);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
