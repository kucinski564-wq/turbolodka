package pl.turbolodka.mixin;

import java.util.List;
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
import pl.turbolodka.PathFinder;
import pl.turbolodka.SpeedScreen;

@Mixin(AbstractBoatEntity.class)
public abstract class BoatMixin {
    @Unique private static final double ACCELERATION = 0.25;

    @Unique private static boolean turboOn = false;
    @Unique private static boolean yWasPressed = false;
    @Unique private static List<int[]> path = null;
    @Unique private static double pathX, pathZ;

    @Shadow private boolean pressingForward;
    @Shadow private boolean pressingBack;

    @Inject(method = "updatePaddles", at = @At("TAIL"))
    private void turbo(CallbackInfo ci) {
        Entity boat = (Entity) (Object) this;
        if (!boat.hasPassengers()) return;

        MinecraftClient client = MinecraftClient.getInstance();
        long window = client.getWindow().getHandle();
        boolean noScreen = client.currentScreen == null;

        boolean yPressed = noScreen && InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_Y);
        if (yPressed && !yWasPressed) {
            turboOn = !turboOn;
            message(boat, turboOn ? "Turbo: WLACZONE" : "Turbo: WYLACZONE");
        }
        yWasPressed = yPressed;

        if (noScreen && InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_U)) {
            client.setScreen(new SpeedScreen());
        }

        Vec3d v = boat.getVelocity();

        if (SpeedScreen.auto) {
            if (path == null || pathX != SpeedScreen.targetX || pathZ != SpeedScreen.targetZ) {
                pathX = SpeedScreen.targetX;
                pathZ = SpeedScreen.targetZ;
                int y = (int) Math.floor(boat.getY() + 0.1);
                path = PathFinder.find(boat.getWorld(), boat.getBlockX(), y, boat.getBlockZ(),
                        (int) Math.floor(pathX), (int) Math.floor(pathZ));
                if (path == null) {
                    SpeedScreen.auto = false;
                    message(boat, "Autopilot: brak drogi");
                    return;
                }
            }
            while (!path.isEmpty() && Math.hypot(path.get(0)[0] + 0.5 - boat.getX(),
                    path.get(0)[1] + 0.5 - boat.getZ()) < 1.5) {
                path.remove(0);
            }
            if (path.isEmpty() || pressingBack) {
                SpeedScreen.auto = false;
                path = null;
                boat.setVelocity(0, v.y, 0);
                message(boat, "Autopilot: STOP");
                return;
            }
            double dx = path.get(0)[0] + 0.5 - boat.getX();
            double dz = path.get(0)[1] + 0.5 - boat.getZ();
            double dist = Math.hypot(dx, dz);
            double s = Math.min(Math.hypot(v.x, v.z) + ACCELERATION,
                    Math.min(SpeedScreen.speed / 20.0, dist * 0.3 + 0.15));
            boat.setYaw((float) Math.toDegrees(Math.atan2(-dx, dz)));
            boat.setVelocity(dx / dist * s, v.y, dz / dist * s);
            return;
        }
        path = null;

        if (!turboOn) return;

        BlockPos below = BlockPos.ofFloored(boat.getX(), boat.getY() - 0.1, boat.getZ());
        if (!boat.getWorld().getBlockState(below).isIn(BlockTags.ICE)) return;

        if (pressingForward) {
            double newSpeed = Math.min(Math.hypot(v.x, v.z) + ACCELERATION, SpeedScreen.speed / 20.0);
            double yaw = Math.toRadians(boat.getYaw());
            boat.setVelocity(-Math.sin(yaw) * newSpeed, v.y, Math.cos(yaw) * newSpeed);
        } else if (pressingBack) {
            boat.setVelocity(v.x * 0.8, v.y, v.z * 0.8);
        }
    }

    @Unique
    private static void message(Entity boat, String text) {
        if (boat.getControllingPassenger() instanceof PlayerEntity player) {
            player.sendMessage(Text.literal(text), true);
        }
    }
}
