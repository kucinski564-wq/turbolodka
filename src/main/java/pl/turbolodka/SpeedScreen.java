package pl.turbolodka;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;

public class SpeedScreen extends Screen {
    public static int speed = 50; // bloki na sekunde
    public static boolean auto = false;
    public static double targetX, targetZ;

    private static final int CELLS = 80, PX = 2, BLOCKS = 3;
    private final int[][] colors = new int[CELLS][CELLS];
    private int startX, startZ, left, top;

    public SpeedScreen() {
        super(Text.literal("Mapa lodki"));
    }

    @Override
    protected void init() {
        left = width / 2 - CELLS * PX / 2;
        top = height / 2 - 100;
        startX = client.player.getBlockX() - CELLS * BLOCKS / 2;
        startZ = client.player.getBlockZ() - CELLS * BLOCKS / 2;
        for (int i = 0; i < CELLS; i++) {
            for (int j = 0; j < CELLS; j++) {
                int x = startX + i * BLOCKS, z = startZ + j * BLOCKS;
                int y = client.world.getTopY(Heightmap.Type.WORLD_SURFACE, x, z) - 1;
                BlockPos pos = new BlockPos(x, y, z);
                int c = client.world.getBlockState(pos).getMapColor(client.world, pos).color;
                colors[i][j] = 0xFF000000 | (c == 0 ? 0x333333 : c);
            }
        }
        int x = width / 2;
        addButton("-10", x - 105, top + 165, -10);
        addButton("+10", x + 5, top + 165, 10);
        addDrawableChild(ButtonWidget.builder(Text.literal("Stop"), b -> auto = false)
                .dimensions(x - 105, top + 188, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Gotowe"), b -> close())
                .dimensions(x + 5, top + 188, 100, 20).build());
    }

    private void addButton(String label, int x, int y, int change) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label),
                b -> speed = Math.max(20, Math.min(160, speed + change)))
                .dimensions(x, y, 100, 20).build());
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int size = CELLS * PX;
        if (mouseX >= left && mouseX < left + size && mouseY >= top && mouseY < top + size) {
            targetX = startX + (mouseX - left) / PX * BLOCKS;
            targetZ = startZ + (mouseY - top) / PX * BLOCKS;
            auto = true;
            close();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        for (int i = 0; i < CELLS; i++) {
            for (int j = 0; j < CELLS; j++) {
                int x = left + i * PX, y = top + j * PX;
                context.fill(x, y, x + PX, y + PX, colors[i][j]);
            }
        }
        int mid = CELLS * PX / 2;
        context.fill(left + mid - 2, top + mid - 2, left + mid + 2, top + mid + 2, 0xFFFF0000);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Kliknij cel. Predkosc: " + speed + " blokow/s"), width / 2, top - 12, 0xFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
