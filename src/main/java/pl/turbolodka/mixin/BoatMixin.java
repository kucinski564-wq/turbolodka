package pl.turbolodka.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractBoatEntity.class)
public abstract class BoatMixin {
    // Predkosci w blokach na tick (20 tickow = 1 sekunda)
    @Unique private static final double MAX_SPEED = 8.0;     // 160 blokow/s
    @Unique private static final double ACCELERATION = 0.25; // przyspieszenie

    @Shadow private boolean pressingForward;
    @Shadow private boolean pressingBack;

    @Inject(method = "updatePaddles", at = @At("TAIL"))
    private void turbo(CallbackInfo ci) {
        Entity boat = (Entity) (Object) this;
        if (!boat.hasPassengers()) return;

        BlockPos below = BlockPos.ofFloored(boat.getX(), boat.getY() - 0.1, boat.getZ());
        if (!boat.getWorld().getBlockState(below).isIn(BlockTags.ICE)) return;

        Vec3d v = boat.getVelocity();
        double speed = Math.hypot(v.x, v.z);

        if (pressingForward) {
            // lodka jedzie tam, gdzie jest obrocona, wiec da sie skrecac
            double newSpeed = Math.min(speed + ACCELERATION, MAX_SPEED);
            double yaw = Math.toRadians(boat.getYaw());
            boat.setVelocity(-Math.sin(yaw) * newSpeed, v.y, Math.cos(yaw) * newSpeed);
        } else if (pressingBack) {
            // hamulec
            boat.setVelocity(v.x * 0.8, v.y, v.z * 0.8);
        }
    }
}
