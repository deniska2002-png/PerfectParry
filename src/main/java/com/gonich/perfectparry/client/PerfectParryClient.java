package com.gonich.perfectparry.client;

import com.gonich.perfectparry.PerfectParry;
import com.gonich.perfectparry.client.hud.ParryHud;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = PerfectParry.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(
        modid = PerfectParry.MODID,
        value = Dist.CLIENT,
        bus = EventBusSubscriber.Bus.MOD
)
public class PerfectParryClient {

    public PerfectParryClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        ParryHud.registerLayers(event);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        PerfectParry.LOGGER.info("Perfect Parry client setup complete.");
        PerfectParry.LOGGER.info("Minecraft username: {}", Minecraft.getInstance().getUser().getName());
    }
}
