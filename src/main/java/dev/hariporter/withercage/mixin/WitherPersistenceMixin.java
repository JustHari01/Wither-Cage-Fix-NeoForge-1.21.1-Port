package dev.hariporter.withercage.mixin;

import dev.hariporter.withercage.WitherCageFix;
import dev.hariporter.withercage.WitherTargetMemory;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WitherBoss.class)
abstract class WitherPersistenceMixin implements WitherTargetMemory {
    @Shadow @Final private static TargetingConditions TARGETING_CONDITIONS;
    @Unique private static final String WITHERCAGE_HAS = "wither_cage_fix:HasMainTarget";
    @Unique private static final String WITHERCAGE_UUID = "wither_cage_fix:MainTargetUuid";
    @Unique private UUID withercage$pending;
    @Unique private UUID withercage$lastAccepted;
    @Unique private boolean withercage$searched;

    @Inject(method="readAdditionalSaveData", at=@At("TAIL"))
    private void withercage$read(CompoundTag tag, CallbackInfo ci) {
        if (!(((WitherBoss)(Object)this).level() instanceof ServerLevel)) return;
        withercage$lastAccepted = null;
        withercage$searched = false;
        withercage$pending = tag.getBoolean(WITHERCAGE_HAS) && tag.hasUUID(WITHERCAGE_UUID)
            ? tag.getUUID(WITHERCAGE_UUID)
            : tag.getBoolean("has_main_target") && tag.hasUUID("main_target_uiid")
              ? tag.getUUID("main_target_uiid") : null;
    }

    @Inject(method="addAdditionalSaveData", at=@At("TAIL"))
    private void withercage$write(CompoundTag tag, CallbackInfo ci) {
        if (!(((WitherBoss)(Object)this).level() instanceof ServerLevel)) return;
        // Preserve an unchanged loaded record if no native retarget had its first turn yet.
        UUID value = withercage$searched ? withercage$lastAccepted : withercage$pending;
        tag.putBoolean(WITHERCAGE_HAS, value != null);
        if (value != null) tag.putUUID(WITHERCAGE_UUID, value);
    }

    @Override @Nullable
    public LivingEntity withercage$consumePreviousTarget(ServerLevel level) {
        UUID saved = withercage$pending;
        withercage$searched = true;
        if (saved == null || !(level.getEntity(saved) instanceof LivingEntity living)) return null;
        WitherBoss boss = (WitherBoss)(Object)this;
        // Same 20-block combat selector as upstream; only line of sight is waived once.
        if (!living.isAlive() || living.isRemoved() || living.level() != level
            || !TARGETING_CONDITIONS.copy().ignoreLineOfSight().test(boss, living)) return null;
        withercage$pending = null;
        return living;
    }

    @Override
    public void withercage$rememberAcceptedTarget(@Nullable LivingEntity accepted) {
        withercage$lastAccepted = accepted != null && accepted.isAlive() ? accepted.getUUID() : null;
    }

    @ModifyArg(method="performRangedAttack(IDDDZ)V", at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/projectile/WitherSkull;setDangerous(Z)V"), index=0)
    private boolean withercage$filterNativeBlue(boolean requested) {
        WitherBoss boss = (WitherBoss)(Object)this;
        return requested && boss.level().getGameRules().getBoolean(WitherCageFix.ALLOW_BLUE);
    }
}
