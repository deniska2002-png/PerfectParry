
package com.gonich.perfectparry.parry;

import com.gonich.perfectparry.ModAttributes;
import com.gonich.perfectparry.network.ParryStatePayload;
import com.gonich.perfectparry.PerfectParry;
import com.gonich.perfectparry.config.PerfectParryConfig;
import com.gonich.perfectparry.shield.ShieldProtectionHandler;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ShieldItem;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public class ParryHandler {

    private static final ConcurrentMap<UUID, Long> PARRY_START_TICKS =
            new ConcurrentHashMap<>();

    private static final ConcurrentMap<UUID, Long> PARRY_SUCCESS_TICKS =
            new ConcurrentHashMap<>();

    private static final ConcurrentMap<UUID, Long> PARRY_COOLDOWNS =
            new ConcurrentHashMap<>();

    private static final ConcurrentMap<UUID, Long> PARRY_INVULNERABILITY =
            new ConcurrentHashMap<>();

    private static final long COOLDOWN_NANOS = 3_000_000_000L;
    private static final long INVULNERABILITY_TICKS = 10L;

    @SubscribeEvent
    public void onShieldStart(LivingEntityUseItemEvent.Start event) {

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (!(event.getItem().getItem() instanceof ShieldItem)) {
            return;
        }

        UUID uuid = player.getUUID();

        // Cannot start parrying during cooldown.
        if (!isCooldownReady(player)) {
            PARRY_START_TICKS.remove(uuid);
            return;
        }

        // Remember when the shield was raised.
        PARRY_START_TICKS.put(
                uuid,
                player.level().getGameTime()
        );

        ShieldProtectionHandler.setShieldProtection(player, 100);
    }

    @SubscribeEvent
    public void onShieldStop(LivingEntityUseItemEvent.Stop event) {

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (!(event.getItem().getItem() instanceof ShieldItem)) {
            return;
        }

        PARRY_START_TICKS.remove(player.getUUID());

        ShieldProtectionHandler.setShieldProtection(player, 0);
    }

    public static boolean isParryWindowOpen(ServerPlayer player) {

        Long startTick = PARRY_START_TICKS.get(player.getUUID());

        if (startTick == null) {
            return false;
        }

        // Read the current attribute value, including enchantment bonuses.
        double windowTicks =
                player.getAttributeValue(ModAttributes.PARRY_WINDOW);

        if (windowTicks <= 0.0D) {
            return false;
        }

        long elapsedTicks =
                player.level().getGameTime() - startTick;

        return elapsedTicks >= 0 && elapsedTicks <= windowTicks;
    }

    public static boolean isCooldownReady(ServerPlayer player) {

        Long cooldownEnd = PARRY_COOLDOWNS.get(player.getUUID());

        if (cooldownEnd == null) {
            return true;
        }

        return System.nanoTime() >= cooldownEnd;
    }

    private static void scheduleCooldownSound(
            ServerPlayer player,
            long cooldownEnd
    ) {

        MinecraftServer server = player.getServer();

        if (server == null) {
            return;
        }

        CompletableFuture.delayedExecutor(
                COOLDOWN_NANOS,
                TimeUnit.NANOSECONDS
        ).execute(() -> server.execute(() -> {

            if (!PARRY_COOLDOWNS.remove(
                    player.getUUID(),
                    cooldownEnd
            )) {
                return;
            }

            if (player.isRemoved()) {
                return;
            }

            if (player.level() instanceof ServerLevel serverLevel) {
                serverLevel.playSound(
                        null,
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        SoundEvents.NOTE_BLOCK_CHIME,
                        SoundSource.PLAYERS,
                        0.25F,
                        1.8F
                );
            }
        }));
    }

    static void startCooldown(ServerPlayer player) {

        long cooldownEnd = System.nanoTime() + COOLDOWN_NANOS;

        PARRY_COOLDOWNS.put(
                player.getUUID(),
                cooldownEnd
        );

        scheduleCooldownSound(player, cooldownEnd);

        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(
                player,
                new ParryStatePayload(60)
        );
    }

    public static void consumeParryWindow(ServerPlayer player) {
        PARRY_START_TICKS.remove(player.getUUID());
    }

    public static void markSuccessfulParry(ServerPlayer player) {

        PARRY_SUCCESS_TICKS.put(
                player.getUUID(),
                player.level().getGameTime()
        );
    }

    public static boolean consumeSuccessfulParry(ServerPlayer player) {

        Long tick = PARRY_SUCCESS_TICKS.remove(player.getUUID());

        return tick != null && tick == player.level().getGameTime();
    }

    @SubscribeEvent
    public void onShieldBlock(LivingShieldBlockEvent event) {

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (!event.getOriginalBlock()) {
            return;
        }

        // If parrying is unavailable, perform a normal shield block.
        if (!isCooldownReady(player) || !isParryWindowOpen(player)) {

            if (player.level() instanceof ServerLevel serverLevel) {
                serverLevel.playSound(
                        null,
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        SoundEvents.SHIELD_BLOCK,
                        SoundSource.PLAYERS,
                        1.0F,
                        1.0F
                );
            }

            return;
        }

        ShieldProtectionHandler.setShieldProtection(player, 100);

        event.setBlocked(true);
        event.setBlockedDamage(event.getOriginalBlockedDamage());
        event.setShieldDamage(0.0F);

        markSuccessfulParry(player);

        consumeParryWindow(player);
        startCooldown(player);

        PARRY_INVULNERABILITY.put(
                player.getUUID(),
                player.level().getGameTime() + INVULNERABILITY_TICKS
        );

        if (event.getDamageSource().getEntity() instanceof LivingEntity attacker) {

            if (player.level() instanceof ServerLevel serverLevel) {

                double sparkX = (player.getX() + attacker.getX()) / 2.0;
                double sparkY = player.getY() + 1.0;
                double sparkZ = (player.getZ() + attacker.getZ()) / 2.0;

                serverLevel.playSound(
                        null,
                        sparkX,
                        sparkY,
                        sparkZ,
                        SoundEvents.ANVIL_LAND,
                        SoundSource.PLAYERS,
                        0.8F,
                        1.35F
                );

                for (int i = 0; i < 16; i++) {

                    double velocityX =
                            (serverLevel.random.nextDouble() - 0.5) * 1.8;

                    double velocityY =
                            (serverLevel.random.nextDouble() - 0.5) * 1.8;

                    double velocityZ =
                            (serverLevel.random.nextDouble() - 0.5) * 1.8;

                    serverLevel.sendParticles(
                            ParticleTypes.ELECTRIC_SPARK,
                            sparkX,
                            sparkY,
                            sparkZ,
                            0,
                            velocityX,
                            velocityY,
                            velocityZ,
                            1.0
                    );
                }

                double flashX =
                        player.getX() + player.getLookAngle().x * 1.2;

                double flashY =
                        player.getEyeY() + player.getLookAngle().y * 1.2;

                double flashZ =
                        player.getZ() + player.getLookAngle().z * 1.2;

                serverLevel.sendParticles(
                        ParticleTypes.FLASH,
                        flashX,
                        flashY,
                        flashZ,
                        1,
                        0,
                        0,
                        0,
                        0
                );
            }

            // Retaliation only affects attackers within five blocks.
            if (attacker.distanceTo(player) <= 5.0D) {

                double parryStrength = Math.max(
                        1.0,
                        Math.min(
                                1000.0,
                                player.getAttributeValue(ModAttributes.PARRY_STRENGTH)
                        )
                );

                double horizontalMultiplier = parryStrength * 0.05;
                double verticalMultiplier = parryStrength * 0.02;

                double dx = attacker.getX() - player.getX();
                double dz = attacker.getZ() - player.getZ();

                double distance = Math.sqrt(dx * dx + dz * dz);

                if (distance > 0.001D) {

                    dx /= distance;
                    dz /= distance;

                    attacker.push(
                            dx * 0.8 * horizontalMultiplier,
                            0.35 * verticalMultiplier,
                            dz * 0.8 * horizontalMultiplier
                    );

                    attacker.hurtMarked = true;
                }

                float parryDamage = (float) Math.max(
                        1.0,
                        Math.min(
                                1000.0,
                                player.getAttributeValue(ModAttributes.PARRY_DAMAGE)
                        )
                );

                attacker.hurt(
                        player.damageSources().playerAttack(player),
                        parryDamage
                );

                int stunChance = (int) Math.round(
                        player.getAttributeValue(ModAttributes.STUN_CHANCE)
                );

                stunChance = Math.max(1, Math.min(100, stunChance));

                if (ThreadLocalRandom.current().nextInt(100) < stunChance) {
                    applyConfiguredEffect(attacker);
                }
            }
        }

        PerfectParry.LOGGER.info(
                "Successful parry by {}!",
                player.getName().getString()
        );
    }

    static void applyConfiguredEffect(LivingEntity attacker) {

        String effectIdString = PerfectParryConfig.PARRY_EFFECT.get();

        ResourceLocation effectId =
                ResourceLocation.tryParse(effectIdString);

        if (effectId == null) {
            PerfectParry.LOGGER.warn(
                    "Invalid parry effect ID: {}",
                    effectIdString
            );
            return;
        }

        ResourceKey<MobEffect> effectKey =
                ResourceKey.create(Registries.MOB_EFFECT, effectId);

        Optional<net.minecraft.core.Holder.Reference<MobEffect>> effect =
                BuiltInRegistries.MOB_EFFECT.getHolder(effectKey);

        if (effect.isEmpty()) {
            PerfectParry.LOGGER.warn(
                    "Unknown parry effect: {}",
                    effectIdString
            );
            return;
        }

        int effectLevel = Math.max(
                1,
                Math.min(255, PerfectParryConfig.PARRY_EFFECT_LEVEL.get())
        );

        int effectDuration = Math.max(
                1,
                PerfectParryConfig.PARRY_EFFECT_DURATION.get()
        );

        attacker.addEffect(
                new MobEffectInstance(
                        effect.get(),
                        effectDuration * 20,
                        effectLevel - 1,
                        false,
                        true,
                        true
                )
        );
    }

    @SubscribeEvent
    public void onParryInvulnerability(LivingDamageEvent.Pre event) {

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        Long invulnerabilityEnd =
                PARRY_INVULNERABILITY.get(player.getUUID());

        if (invulnerabilityEnd == null) {
            return;
        }

        long currentTick = player.level().getGameTime();

        if (currentTick < invulnerabilityEnd) {

            event.setNewDamage(0.0F);

        } else {

            PARRY_INVULNERABILITY.remove(player.getUUID());
        }
    }
}
