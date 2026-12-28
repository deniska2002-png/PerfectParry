
package com.gonich.perfectparry.config;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public class PerfectParryConfig {

    private static final ModConfigSpec.Builder BUILDER =
            new ModConfigSpec.Builder();

    // Включение собственной системы защиты щитов
    public static final ModConfigSpec.BooleanValue SHIELD_PROTECTION_ENABLED =
            BUILDER
                    .comment("Enable the custom shield protection system.")
                    .define("shield_protection_enabled", false);

    // Список щитов и процентов поглощения урона
    public static final ModConfigSpec.ConfigValue<List<? extends String>> SHIELD_PROTECTION =
            BUILDER
                    .comment(
                            "Shield protection values.",
                            "Format: modid:item_id=percentage",
                            "Example: minecraft:shield=50"
                    )
                    .defineList(
                            "shield_protection",
                            List.of("minecraft:shield=50"),
                            value -> value instanceof String
                    );

    // ID эффекта после успешного парирования
    public static final ModConfigSpec.ConfigValue<String> PARRY_EFFECT =
            BUILDER
                    .comment("Effect applied to the attacker after a successful parry.")
                    .define("parry_effect", "minecraft:slowness");

    // Уровень эффекта (от 1 до 255)
    public static final ModConfigSpec.IntValue PARRY_EFFECT_LEVEL =
            BUILDER
                    .comment("Effect level applied after a successful parry.")
                    .defineInRange("parry_effect_level", 5, 1, 255);

    // Длительность эффекта в секундах
    public static final ModConfigSpec.IntValue PARRY_EFFECT_DURATION =
            BUILDER
                    .comment("Effect duration in seconds.")
                    .defineInRange("parry_effect_duration", 5, 1, 3600);

    public static final ModConfigSpec SPEC = BUILDER.build();
}
