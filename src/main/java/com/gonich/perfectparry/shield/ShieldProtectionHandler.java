
package com.gonich.perfectparry.shield;

import com.gonich.perfectparry.ModAttributes;
import com.gonich.perfectparry.PerfectParry;
import com.gonich.perfectparry.config.PerfectParryConfig;
import com.gonich.perfectparry.parry.ParryHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public class ShieldProtectionHandler {

    // Игрок начинает использовать предмет
    @SubscribeEvent
    public void onShieldStart(LivingEntityUseItemEvent.Start event) {

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        updateProtection(player);
    }

    // Игрок перестаёт использовать предмет
    @SubscribeEvent
    public void onShieldStop(LivingEntityUseItemEvent.Stop event) {

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        setShieldProtection(player, 0);
    }

    // Обновляем атрибут каждый тик
    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        updateProtection(player);
    }

    // Определяем актуальную защиту игрока
    public static void updateProtection(ServerPlayer player) {

        // Во время окна парирования защита всегда 100%
        if (ParryHandler.isParryWindowOpen(player)) {
            setShieldProtection(player, 100);
            return;
        }

        // Обычная система защиты выключена
        if (!PerfectParryConfig.SHIELD_PROTECTION_ENABLED.get()) {
            setShieldProtection(player, 0);
            return;
        }

        // Игрок не использует предмет
        if (!player.isUsingItem()) {
            setShieldProtection(player, 0);
            return;
        }

        int protection = getProtectionForItem(player.getUseItem());

        setShieldProtection(player, protection);
    }

    // Получаем процент защиты предмета из конфигурации
    public static int getProtectionForItem(ItemStack stack) {

        if (stack.isEmpty()) {
            return 0;
        }

        String itemId = BuiltInRegistries.ITEM
                .getKey(stack.getItem())
                .toString();

        for (String entry : PerfectParryConfig.SHIELD_PROTECTION.get()) {

            String[] parts = entry.split("=", 2);

            if (parts.length != 2) {
                continue;
            }

            if (!parts[0].trim().equals(itemId)) {
                continue;
            }

            try {
                int protection = Integer.parseInt(parts[1].trim());
                return Math.max(0, Math.min(100, protection));

            } catch (NumberFormatException exception) {
                PerfectParry.LOGGER.warn(
                        "Invalid shield protection value: {}",
                        entry
                );
            }
        }

        return 0;
    }

    // Изменяем атрибут защиты
    public static void setShieldProtection(
            ServerPlayer player,
            double protection
    ) {

        var attribute = player.getAttribute(ModAttributes.SHIELD_PROTECTION);

        if (attribute != null) {
            attribute.setBaseValue(protection);
        }
    }

    // Изменяем количество урона, поглощаемого щитом
    @SubscribeEvent
    public void onShieldBlock(LivingShieldBlockEvent event) {

        if (!PerfectParryConfig.SHIELD_PROTECTION_ENABLED.get()) {
            return;
        }

        if (!event.getBlocked()) {
            return;
        }

        var attribute = event.getEntity()
                .getAttribute(ModAttributes.SHIELD_PROTECTION);

        if (attribute == null) {
            return;
        }

        double protection = attribute.getBaseValue();

        protection = Math.max(0, Math.min(100, protection));

        float originalBlockedDamage = event.getBlockedDamage();

        float newBlockedDamage = (float) (
                originalBlockedDamage * protection / 100.0
        );

        event.setBlockedDamage(newBlockedDamage);
    }

    // Добавляем процент защиты в описание предмета
    @SubscribeEvent
    public void onItemTooltip(ItemTooltipEvent event) {

        // Не показываем подсказку, если система выключена
        if (!PerfectParryConfig.SHIELD_PROTECTION_ENABLED.get()) {
            return;
        }

        ItemStack stack = event.getItemStack();

        int protection = getProtectionForItem(stack);

        // Не показываем строку для предметов,
        // которых нет в конфигурации
        if (!isItemConfigured(stack)) {
            return;
        }

        event.getToolTip().add(
Component.translatable(
        "tooltip.perfectparry.shield_protection",
        protection
).withStyle(net.minecraft.ChatFormatting.GOLD)
        );
    }

    private boolean isItemConfigured(ItemStack stack) {

        if (stack.isEmpty()) {
            return false;
        }

        String itemId = BuiltInRegistries.ITEM
                .getKey(stack.getItem())
                .toString();

        for (String entry : PerfectParryConfig.SHIELD_PROTECTION.get()) {

            String[] parts = entry.split("=", 2);

            if (parts.length == 2
                    && parts[0].trim().equals(itemId)) {
                return true;
            }
        }

        return false;
    }
}
