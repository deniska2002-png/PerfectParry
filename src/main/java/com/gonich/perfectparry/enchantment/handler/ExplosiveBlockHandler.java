
package com.gonich.perfectparry.enchantment.handler;

import com.gonich.perfectparry.ModAttributes;
import com.gonich.perfectparry.PerfectParry;
import com.gonich.perfectparry.parry.ParryHandler;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;

import java.util.Optional;

public class ExplosiveBlockHandler {

    private static final ResourceKey<Enchantment> EXPLOSIVE_BLOCK =
            ResourceKey.create(
                    Registries.ENCHANTMENT,
                    ResourceLocation.fromNamespaceAndPath(
                            PerfectParry.MODID,
                            "explosive_block"
                    )
            );

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onShieldBlock(LivingShieldBlockEvent event) {

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        // Проверяем, что щит находится во второй руке
        ItemStack shield = player.getOffhandItem();

        if (shield.isEmpty()) {
            return;
        }

        // Проверяем, что удар действительно заблокирован
        if (!event.getOriginalBlock() || !event.getBlocked()) {
            return;
        }

        // Получаем зарегистрированное зачарование
        Optional<Holder.Reference<Enchantment>> enchantment =
                player.registryAccess()
                        .lookupOrThrow(Registries.ENCHANTMENT)
                        .get(EXPLOSIVE_BLOCK);

        if (enchantment.isEmpty()) {
            return;
        }

        int level = shield.getEnchantmentLevel(enchantment.get());

        if (level <= 0) {
            return;
        }

        // Проверяем, что произошло именно успешное парирование
        if (!ParryHandler.consumeSuccessfulParry(player)) {
            return;
        }

        // Радиус зависит от уровня зачарования
        float radius = 1.2F * level;

        // Снимаем ровно 5 прочности за срабатывание
        event.setShieldDamage(5.0F);

        // Создаём настоящий взрыв Minecraft
        createExplosion(player, radius);

        PerfectParry.LOGGER.info(
                "Explosive Block activated! Player: {}, Level: {}, Radius: {}",
                player.getName().getString(),
                level,
                radius
        );
    }

    private void createExplosion(
            ServerPlayer player,
            float radius
    ) {

        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }

        double x = player.getX();
        double y = player.getY() + 1.0;
        double z = player.getZ();

        // Временно защищаем владельца щита от взрыва
        boolean wasInvulnerable = player.isInvulnerable();

        try {
            player.setInvulnerable(true);

            level.explode(
                    player,
                    x,
                    y,
                    z,
                    radius,
                    false,
                    Level.ExplosionInteraction.NONE
            );

        } finally {
            player.setInvulnerable(wasInvulnerable);
        }
    }
}
