package com.example.jjkspells;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue BLOCK_DAMAGE = B
            .comment("Ломают ли заклинания Сукуны блоки")
            .define("blockDamage", true);
    public static final ModConfigSpec.DoubleValue DISMANTLE_MAX_HARDNESS = B
            .comment("Макс. прочность блока, который ломает Рассечение/Паутина/Обитель (камень = 1.5, обсидиан = 50)")
            .defineInRange("dismantleMaxHardness", 3.0, 0.0, 3600000.0);
    public static final ModConfigSpec.DoubleValue WORLD_SLASH_MAX_HARDNESS = B
            .comment("Макс. прочность блока для Разреза, рассекающего мир")
            .defineInRange("worldSlashMaxHardness", 50.0, 0.0, 3600000.0);

    public static final ModConfigSpec SPEC = B.build();

    private Config() {}
}
