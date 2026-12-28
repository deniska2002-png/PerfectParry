package com.gonich.perfectparry;

import org.slf4j.Logger;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;

import com.gonich.perfectparry.config.PerfectParryConfig;
import com.gonich.perfectparry.parry.ParryHandler;
import com.gonich.perfectparry.shield.ShieldProtectionHandler;
import com.gonich.perfectparry.enchantment.handler.ExplosiveBlockHandler;
import com.gonich.perfectparry.enchantment.handler.ShieldCombatEnchantmentHandler;
import com.gonich.perfectparry.network.ModNetworking;

@Mod(PerfectParry.MODID)
public class PerfectParry {

    public static final String MODID = "perfectparry";
    public static final Logger LOGGER = LogUtils.getLogger();

    public PerfectParry(IEventBus modEventBus, ModContainer modContainer) {

        // Register the common configuration.
        modContainer.registerConfig(
                ModConfig.Type.COMMON,
                PerfectParryConfig.SPEC,
                "perfectparry-common.toml"
        );

        // Register network payloads and attributes.
        modEventBus.addListener(ModNetworking::registerPayloads);
        ModAttributes.register(modEventBus);

        // Register gameplay event handlers.
        NeoForge.EVENT_BUS.register(new ParryHandler());
        NeoForge.EVENT_BUS.register(new ShieldProtectionHandler());
        NeoForge.EVENT_BUS.register(new ExplosiveBlockHandler());
        NeoForge.EVENT_BUS.register(new ShieldCombatEnchantmentHandler());

        LOGGER.info("Perfect Parry is loading!");
    }
}
