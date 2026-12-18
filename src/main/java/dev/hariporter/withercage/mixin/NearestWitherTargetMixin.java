package dev.hariporter.withercage.mixin;

import dev.hariporter.withercage.WitherTargetMemory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NearestAttackableTargetGoal.class)
abstract class NearestWitherTargetMixin extends TargetGoal {
    @Shadow protected LivingEntity target;
    protected NearestWitherTargetMixin(Mob mob, boolean mustSee) {super(mob, mustSee);}

    @Inject(method="findTarget", at=@At("TAIL"))
    private void withercage$restoreOnce(CallbackInfo ci) {
        if (!(mob instanceof WitherBoss) || !(mob.level() instanceof ServerLevel level)) return;
        WitherTargetMemory memory = (WitherTargetMemory)mob;
        LivingEntity remembered = memory.withercage$consumePreviousTarget(level);
        if (remembered != null) this.target = remembered;
        if (this.target == null) memory.withercage$rememberAcceptedTarget(null);
    }

    @Inject(method="start", at=@At("TAIL"))
    private void withercage$recordAccepted(CallbackInfo ci) {
        if (mob instanceof WitherBoss && mob.level() instanceof ServerLevel)
            ((WitherTargetMemory)mob).withercage$rememberAcceptedTarget(mob.getTarget());
    }
}
