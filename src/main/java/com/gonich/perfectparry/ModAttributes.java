
package com.gonich.perfectparry;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModAttributes {

    public static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(BuiltInRegistries.ATTRIBUTE, PerfectParry.MODID);

    // Окно парирования в тиках
    public static final DeferredHolder<Attribute, Attribute> PARRY_WINDOW =
            ATTRIBUTES.register("parry_window", () ->
                    new RangedAttribute(
                            "attributes.perfectparry.parry_window",
                            10.0,
                            0.0,
                            1000.0
                    ).setSyncable(true)
            );

    // Процент поглощения урона щитом
    public static final DeferredHolder<Attribute, Attribute> SHIELD_PROTECTION =
            ATTRIBUTES.register("shield_protection", () ->
                    new RangedAttribute(
                            "attributes.perfectparry.shield_protection",
                            0.0,
                            0.0,
                            100.0
                    ).setSyncable(true)
            );

    // Урон, наносимый атакующему при успешном парировании
    public static final DeferredHolder<Attribute, Attribute> PARRY_DAMAGE =
            ATTRIBUTES.register("parry_damage", () ->
                    new RangedAttribute(
                            "attributes.perfectparry.parry_damage",
                            5.0,
                            1.0,
                            1000.0
                    ).setSyncable(true)
            );

    // Сила отбрасывания атакующего
    public static final DeferredHolder<Attribute, Attribute> PARRY_STRENGTH =
            ATTRIBUTES.register("parry_strength", () ->
                    new RangedAttribute(
                            "attributes.perfectparry.parry_strength",
                            5.0,
                            1.0,
                            1000.0
                    ).setSyncable(true)
            );

    // Шанс наложения эффекта на атакующего, в процентах
    public static final DeferredHolder<Attribute, Attribute> STUN_CHANCE =
            ATTRIBUTES.register("stun_chance", () ->
                    new RangedAttribute(
                            "attributes.perfectparry.stun_chance",
                            5.0,
                            1.0,
                            100.0
                    ).setSyncable(true)
            );

    public static void register(IEventBus modEventBus) {
        ATTRIBUTES.register(modEventBus);
        modEventBus.addListener(ModAttributes::addPlayerAttributes);
    }

    private static void addPlayerAttributes(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, PARRY_WINDOW);
        event.add(EntityType.PLAYER, SHIELD_PROTECTION);
        event.add(EntityType.PLAYER, PARRY_DAMAGE);
        event.add(EntityType.PLAYER, PARRY_STRENGTH);
        event.add(EntityType.PLAYER, STUN_CHANCE);
    }
}
