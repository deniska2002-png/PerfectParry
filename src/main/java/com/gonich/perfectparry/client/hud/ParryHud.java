
package com.gonich.perfectparry.client.hud;

import com.gonich.perfectparry.ModAttributes;
import com.gonich.perfectparry.PerfectParry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.DeltaTracker;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ShieldItem;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

public class ParryHud {

    private static final ResourceLocation RESISTANCE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(
                    "minecraft",
                    "textures/mob_effect/resistance.png"
            );

    private static long shieldStartTick = -1;
    private static boolean wasUsingShield = false;

    public static void registerLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(
                VanillaGuiLayers.CROSSHAIR,
                ResourceLocation.fromNamespaceAndPath(
                        PerfectParry.MODID,
                        "parry_hud"
                ),
                ParryHud::render
        );
    }

    private static void render(
            GuiGraphics guiGraphics,
            DeltaTracker deltaTracker
    ) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null || minecraft.level == null) {
            shieldStartTick = -1;
            wasUsingShield = false;
            return;
        }

        var player = minecraft.player;

        int centerX = minecraft.getWindow().getGuiScaledWidth() / 2;
        int centerY = minecraft.getWindow().getGuiScaledHeight() / 2;

        int iconX = centerX + 9;
        int iconY = centerY - 4;

        // Показываем анимацию перезарядки
        if (ParryHudState.isOnCooldown()) {

            float progress = ParryHudState.getCooldownProgress();

            // Высота открытой части значка
            int visibleHeight = Math.round(9 * progress);

            if (visibleHeight > 0) {
                guiGraphics.blit(
                        RESISTANCE_TEXTURE,
                        iconX,
                        iconY + 9 - visibleHeight,
                        9,
                        visibleHeight,
                        0,
                        18 - visibleHeight * 2,
                        18,
                        visibleHeight * 2,
                        18,
                        18
                );
            }

            // Пока идёт перезарядка, обычное окно не отображаем
            return;
        }

        double windowTicks =
                player.getAttributeValue(ModAttributes.PARRY_WINDOW);

        boolean usingShield =
                player.isUsingItem()
                && player.getUseItem().getItem() instanceof ShieldItem;

        if (!usingShield) {
            shieldStartTick = -1;
            wasUsingShield = false;
            return;
        }

        long currentTick = minecraft.level.getGameTime();

        // Обрабатываем только новое поднятие щита
        if (!wasUsingShield) {
            wasUsingShield = true;
            shieldStartTick = currentTick;

            if (ParryHudState.isOnCooldown()) {
                shieldStartTick = -1;
                return;
            }
        }

        if (ParryHudState.isOnCooldown()) {
            shieldStartTick = -1;
            return;
        }

        // Не показываем значок, если окно отключено
        if (shieldStartTick < 0 || windowTicks <= 0) {
            return;
        }

        long elapsedTicks = currentTick - shieldStartTick;

        if (elapsedTicks < 0 || elapsedTicks > windowTicks) {
            return;
        }

        // Обычное отображение значка окна парирования
        guiGraphics.blit(
                RESISTANCE_TEXTURE,
                iconX,
                iconY,
                9,
                9,
                0,
                0,
                18,
                18,
                18,
                18
        );
    }
}
