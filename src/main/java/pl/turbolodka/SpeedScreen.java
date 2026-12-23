package pl.turbolodka;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class SpeedScreen extends Screen {
    public static int speed = 50; // bloki na sekunde

    public SpeedScreen() {
        super(Text.literal("Predkosc lodki"));
    }

    @Override
    protected void init() {
        int x = width / 2;
        int y = height / 2;
        addButton("-10", x - 105, y, 100, -10);
        addButton("+10", x + 5, y, 100, 10);
        addDrawableChild(ButtonWidget.builder(Text.literal("Gotowe"), b -> close())
                .dimensions(x - 105, y + 25, 210, 20).build());
    }

    private void addButton(String label, int x, int y, int w, int change) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label),
                b -> speed = Math.max(20, Math.min(160, speed + change)))
                .dimensions(x, y, w, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Predkosc: " + speed + " blokow/s"), width / 2, height / 2 - 20, 0xFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
