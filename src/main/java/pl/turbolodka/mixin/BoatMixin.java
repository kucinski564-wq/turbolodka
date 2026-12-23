package pl.turbolodka.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.turbolodka.SpeedScreen;

@Mixin(AbstractBoatEntity.class)
public abstract class BoatMixin {
    @Unique private static final double ACCELERATION = 0.25; // przyspieszenie

    @Unique private static boolean turboOn = false;
    @Unique private static boolean yWasPressed = false;

    @Shadow private boolean pressingForward;
    @Shadow private boolean pressingBack;

    @Inject(method = "updatePaddles", at = @At("TAIL"))
    private void turbo(CallbackInfo ci) {
        Entity boat = (Entity) (Object) this;
        if (!boat.hasPassengers()) return;

        MinecraftClient client = MinecraftClient.getInstance();
        long window = client.getWindow().getHandle();
        boolean noScreen = client.currentScreen == null;

        // Y - turbo wl/wyl
        boolean yPressed = noScreen && InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_Y);
        if (yPressed && !yWasPressed) {
            turboOn = !turboOn;
            if (boat.getControllingPassenger() instanceof PlayerEntity player) {
                player.sendMessage(Text.literal(turboOn ? "Turbo: WLACZONE" : "Turbo: WYLACZONE"), true);
            }
        }
        yWasPressed = yPressed;

        // U - menu predkosci
        if (noScreen && InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_U)) {
            client.setScreen(new SpeedScreen());
        }

        if (!turboOn) return;

        BlockPos below = BlockPos.ofFloored(boat.getX(), boat.getY() - 0.1, boat.getZ());
        if (!boat.getWorld().getBlockState(below).isIn(BlockTags.ICE)) return;

        Vec3d v = boat.getVelocity();
        double speed = Math.hypot(v.x, v.z);

        if (pressingForward) {
            double newSpeed = Math.min(speed + ACCELERATION, SpeedScreen.speed / 20.0);
            double yaw = Math.toRadians(boat.getYaw());
            boat.setVelocity(-Math.sin(yaw) * newSpeed, v.y, Math.cos(yaw) * newSpeed);
        } else if (pressingBack) {
            boat.setVelocity(v.x * 0.8, v.y, v.z * 0.8);
        }
    }
}
