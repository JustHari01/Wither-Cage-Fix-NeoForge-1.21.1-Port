package dev.hariporter.withercage;

import net.minecraft.world.level.GameRules;
import net.neoforged.fml.common.Mod;

@Mod(WitherCageFix.ID)
public final class WitherCageFix {
    public static final String ID = "wither_cage_fix";
    public static final String BLUE_RULE = "wither_cage_fix:allowBlueWitherSkulls";
    public static final GameRules.Key<GameRules.BooleanValue> ALLOW_BLUE =
        GameRules.register(BLUE_RULE, GameRules.Category.MOBS, GameRules.BooleanValue.create(false));
}
