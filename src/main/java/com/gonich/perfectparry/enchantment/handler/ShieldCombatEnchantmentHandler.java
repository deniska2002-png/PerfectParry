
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public class ShieldCombatEnchantmentHandler {

    private static final ResourceKey<net.minecraft.world.item.enchantment.Enchantment> CRUSHING_DESCENT =
            ResourceKey.create(Registries.ENCHANTMENT,
                    ResourceLocation.fromNamespaceAndPath(PerfectParry.MODID, "crushing_descent"));

    private static final ResourceKey<net.minecraft.world.item.enchantment.Enchantment> SHIELD_CHARGE =
            ResourceKey.create(Registries.ENCHANTMENT,
                    ResourceLocation.fromNamespaceAndPath(PerfectParry.MODID, "shield_charge"));

    private static final Map<UUID, Double> FALL_PEAK_HEIGHT = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> FALL_PROTECTION = new ConcurrentHashMap<>();
    private static final Map<UUID, DashState> ACTIVE_DASHES = new ConcurrentHashMap<>();

    private static final int DASH_DURATION_TICKS = 8;
    private static final int DASH_COOLDOWN_TICKS = 60;

    private static class DashState {
        private final Vec3 direction;
        private final double speed;
        private final Item shieldItem;
        private final Set<UUID> hitEntities = new HashSet<>();
        private int ticksRemaining;

        private DashState(Vec3 direction, double speed, Item shieldItem, int ticksRemaining) {
            this.direction = direction;
            this.speed = speed;
            this.shieldItem = shieldItem;
            this.ticksRemaining = ticksRemaining;
        }
    }

    @SubscribeEvent
    public void onShieldStart(LivingEntityUseItemEvent.Start event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (!(event.getItem().getItem() instanceof ShieldItem)) {
            return;
        }

        ItemStack shield = event.getItem();
        int chargeLevel = getEnchantmentLevel(player, shield, SHIELD_CHARGE);

        if (chargeLevel > 0
                && player.isSprinting()
                && !player.getCooldowns().isOnCooldown(shield.getItem())
                && !ACTIVE_DASHES.containsKey(player.getUUID())) {

            startShieldCharge(player, chargeLevel, shield);
        }
    }

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        tickDash(player);

        UUID uuid = player.getUUID();
        long gameTime = player.level().getGameTime();

        if (player.onGround()) {
            FALL_PEAK_HEIGHT.put(uuid, player.getY());
        } else {
            FALL_PEAK_HEIGHT.merge(uuid, player.getY(), Math::max);
        }

        Long protectionTime = FALL_PROTECTION.get(uuid);

        if (protectionTime != null && gameTime > protectionTime + 40) {
            FALL_PROTECTION.remove(uuid);
        }

        ItemStack shield = player.getOffhandItem();

        if (shield.isEmpty() || !(shield.getItem() instanceof ShieldItem)) {
            return;
        }

        int descentLevel = getEnchantmentLevel(player, shield, CRUSHING_DESCENT);

        if (descentLevel <= 0) {
            return;
        }

        if (!player.isUsingItem()
                || !(player.getUseItem().getItem() instanceof ShieldItem)) {
            return;
        }

        if (player.getDeltaMovement().y >= -0.05D
                || player.getLookAngle().y >= -0.45D) {
            return;
        }

        Double peakHeight = FALL_PEAK_HEIGHT.get(uuid);

        if (peakHeight == null || peakHeight - player.getY() < 3.0D) {
            return;
        }

        if (FALL_PROTECTION.containsKey(uuid)) {
            return;
        }

        LivingEntity target = findShieldContactTarget(player);

        if (target != null) {
            performCrushingDescent(player, target, shield);
        }
    }

    @SubscribeEvent
    public void onLivingFall(LivingFallEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        Long triggeredAt = FALL_PROTECTION.remove(player.getUUID());

        if (triggeredAt != null
                && player.level().getGameTime() <= triggeredAt + 40) {
            event.setDamageMultiplier(0.0F);
        }
    }

    private static LivingEntity findShieldContactTarget(ServerPlayer player) {
        Vec3 look = player.getLookAngle();

        AABB contactArea = player.getBoundingBox()
                .inflate(0.25D)
                .move(look.x * 0.30D, -0.40D, look.z * 0.30D)
                .expandTowards(0.0D, -0.75D, 0.0D);

        return player.level().getEntitiesOfClass(
                        LivingEntity.class,
                        contactArea,
                        entity -> entity != player
                                && entity.isAlive()
                                && !entity.isSpectator())
                .stream()
                .min((a, b) -> Double.compare(
                        player.distanceToSqr(a),
                        player.distanceToSqr(b)))
                .orElse(null);
    }

    private static void performCrushingDescent(
            ServerPlayer player,
            LivingEntity target,
            ItemStack shield
    ) {
        FALL_PROTECTION.put(player.getUUID(), player.level().getGameTime());

        float damage = (float) Math.max(1.0D, Math.min(1000.0D,
                player.getAttributeValue(ModAttributes.PARRY_DAMAGE) * 2.0D));

        target.hurt(player.damageSources().playerAttack(player), damage);

        player.stopUsingItem();
        player.getCooldowns().addCooldown(shield.getItem(), 60);
        ParryHandler.startCooldown(player);

        if (player.level() instanceof ServerLevel serverLevel) {
            double x = target.getX();
            double y = target.getY() + target.getBbHeight() * 0.5D;
            double z = target.getZ();

            serverLevel.playSound(null, x, y, z,
                    net.minecraft.sounds.SoundEvents.ANVIL_LAND,
                    net.minecraft.sounds.SoundSource.PLAYERS, 0.65F, 1.15F);

            serverLevel.sendParticles(
                    net.minecraft.core.particles.ParticleTypes.CRIT,
                    x, y, z, 18,
                    0.35D, 0.3D, 0.35D, 0.18D);

            serverLevel.sendParticles(
                    net.minecraft.core.particles.ParticleTypes.CLOUD,
                    x, target.getY() + 0.1D, z, 10,
                    0.3D, 0.08D, 0.3D, 0.08D);

            serverLevel.sendParticles(
                    net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK,
                    x, y, z, 8,
                    0.3D, 0.3D, 0.3D, 0.12D);
        }
    }

    private static void startShieldCharge(
            ServerPlayer player,
            int level,
            ItemStack shield
    ) {
        Vec3 look = player.getLookAngle();
        Vec3 direction = new Vec3(look.x, 0.0D, look.z);

        if (direction.lengthSqr() < 0.0001D) {
            float yaw = player.getYRot() * ((float) Math.PI / 180.0F);
            direction = new Vec3(-Math.sin(yaw), 0.0D, Math.cos(yaw));
        } else {
            direction = direction.normalize();
        }

        double speed = 1.0D
                + (Math.max(1, Math.min(3, level)) - 1) * 0.35D;

        ACTIVE_DASHES.put(player.getUUID(),
                new DashState(direction, speed, shield.getItem(), DASH_DURATION_TICKS));

        Vec3 current = player.getDeltaMovement();

        player.setDeltaMovement(
                direction.x * speed,
                current.y,
                direction.z * speed);

        player.hurtMarked = true;

        if (player.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null,
                    player.getX(), player.getY(), player.getZ(),
                    net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP,
                    net.minecraft.sounds.SoundSource.PLAYERS, 0.9F, 0.85F);
        }
    }

    private static void tickDash(ServerPlayer player) {
        DashState dash = ACTIVE_DASHES.get(player.getUUID());

        if (dash == null) {
            return;
        }

        if (!player.isAlive()) {
            finishDash(player, dash, false, false);
            return;
        }

        // Stop movement only when the player releases the shield.
        if (!player.isUsingItem()
                || !(player.getUseItem().getItem() instanceof ShieldItem)) {
            finishDash(player, dash, true, true);
            return;
        }

        // Natural completion preserves the remaining horizontal momentum.
        if (dash.ticksRemaining-- <= 0) {
            finishDash(player, dash, false, true);
            return;
        }

        Vec3 current = player.getDeltaMovement();

        player.setDeltaMovement(
                dash.direction.x * dash.speed,
                current.y,
                dash.direction.z * dash.speed);

        player.hurtMarked = true;

        AABB path = player.getBoundingBox()
                .inflate(0.28D)
                .expandTowards(dash.direction.scale(0.95D));

        for (LivingEntity target : player.level().getEntitiesOfClass(
                LivingEntity.class,
                path,
                entity -> entity != player
                        && entity.isAlive()
                        && !dash.hitEntities.contains(entity.getUUID()))) {

            dash.hitEntities.add(target.getUUID());

            float damage = (float) Math.max(1.0D, Math.min(1000.0D,
                    player.getAttributeValue(ModAttributes.PARRY_DAMAGE)));

            target.hurt(player.damageSources().playerAttack(player), damage);

            int stunChance = (int) Math.round(
                    player.getAttributeValue(ModAttributes.STUN_CHANCE));

            stunChance = Math.max(0, Math.min(100, stunChance));

            if (ThreadLocalRandom.current().nextInt(100) < stunChance) {
                ParryHandler.applyConfiguredEffect(target);
            }
        }
    }

    private static void finishDash(
            ServerPlayer player,
            DashState dash,
            boolean stopMovement,
            boolean applyCooldown
    ) {
        if (!ACTIVE_DASHES.remove(player.getUUID(), dash)) {
            return;
        }

        if (stopMovement && player.isAlive()) {
            Vec3 current = player.getDeltaMovement();

            player.setDeltaMovement(0.0D, current.y, 0.0D);
            player.hurtMarked = true;
        }

        if (applyCooldown && player.isAlive()) {
            player.getCooldowns().addCooldown(
                    dash.shieldItem,
                    DASH_COOLDOWN_TICKS);
        }
    }

    private static int getEnchantmentLevel(
            ServerPlayer player,
            ItemStack stack,
            ResourceKey<net.minecraft.world.item.enchantment.Enchantment> key
    ) {
        Optional<Holder.Reference<net.minecraft.world.item.enchantment.Enchantment>> enchantment =
                player.registryAccess()
                        .lookupOrThrow(Registries.ENCHANTMENT)
                        .get(key);

        return enchantment.map(stack::getEnchantmentLevel).orElse(0);
    }
}
