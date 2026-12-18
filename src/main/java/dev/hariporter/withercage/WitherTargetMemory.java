package dev.hariporter.withercage;

import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

public interface WitherTargetMemory {
    @Nullable LivingEntity withercage$consumePreviousTarget(ServerLevel level);
    void withercage$rememberAcceptedTarget(@Nullable LivingEntity target);
}
