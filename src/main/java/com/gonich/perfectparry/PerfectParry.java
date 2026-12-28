
package com.gonich.perfectparry;

import org.slf4j.Logger;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import com.gonich.perfectparry.config.PerfectParryConfig;
import net.neoforged.fml.DistExecutor;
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

        // Регистрация конфигурации
        modContainer.registerConfig(
                ModConfig.Type.COMMON,
                PerfectParryConfig.SPEC,
                "perfectparry-common.toml"
        );

        // Регистрация сетевых пакетов
        modEventBus.addListener(ModNetworking::registerPayloads);

        // Регистрация атрибутов
        ModAttributes.register(modEventBus);

        // Регистрация HUD только на клиенте
        DistExecutor.unsafeRunWhenOn(net.neoforged.api.distmarker.Dist.CLIENT,
                () -> () -> modEventBus.addListener(com.gonich.perfectparry.client.hud.ParryHud::registerLayers));

        // Регистрация обработчика парирования
        NeoForge.EVENT_BUS.register(new ParryHandler());

        // Регистрация системы защиты щитов
        NeoForge.EVENT_BUS.register(new ShieldProtectionHandler());
        // Регистрация взрывного блока
NeoForge.EVENT_BUS.register(new ExplosiveBlockHandler());
        NeoForge.EVENT_BUS.register(new ShieldCombatEnchantmentHandler());

        LOGGER.info("Perfect Parry is loading!");
    }
}
