package mod.clicker;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public final class ClickerScreen extends Screen {
    public ClickerScreen() { super(Text.literal("Автокликер")); }

    @Override
    protected void init() {
        int x = width / 2 - 100, y = height / 2 - 55;
        addDrawableChild(new SliderWidget(x, y, 200, 20, Text.literal("CPS: " + Clicker.getCps()),
            (Clicker.getCps() - 1) / 19.0) {
            @Override protected void updateMessage() { setMessage(Text.literal("CPS: " + Clicker.getCps())); }
            @Override protected void applyValue() { Clicker.setCps(1 + (int)Math.round(value * 19)); }
        });
        addDrawableChild(ButtonWidget.builder(Text.literal(Clicker.isRight() ? "Кнопка: ПКМ" : "Кнопка: ЛКМ"), b -> {
            Clicker.toggleButton();
            b.setMessage(Text.literal(Clicker.isRight() ? "Кнопка: ПКМ" : "Кнопка: ЛКМ"));
        }).dimensions(x, y + 27, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(Clicker.isEnabled() ? "Отключить" : "Включить"), b -> {
            Clicker.setEnabled(!Clicker.isEnabled());
            b.setMessage(Text.literal(Clicker.isEnabled() ? "Отключить" : "Включить"));
        }).dimensions(x, y + 54, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Назад"), b -> close()).dimensions(x, y + 81, 200, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 85, 0xFFFFFF);
    }
    @Override public boolean shouldPause() { return false; }
}
