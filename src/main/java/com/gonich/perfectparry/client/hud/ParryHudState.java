
package com.gonich.perfectparry.client.hud;

public class ParryHudState {

    private static long cooldownStartNanos = 0;
    private static long cooldownEndNanos = 0;
    private static long cooldownDurationNanos = 0;

    // Получаем перезарядку от сервера
    public static void setCooldownTicks(int ticks) {
        int safeTicks = Math.max(0, ticks);

        cooldownStartNanos = System.nanoTime();
        cooldownDurationNanos = safeTicks * 50_000_000L;
        cooldownEndNanos = cooldownStartNanos + cooldownDurationNanos;
    }

    // Проверяем, идёт ли перезарядка
    public static boolean isOnCooldown() {
        return System.nanoTime() < cooldownEndNanos;
    }

    // Получаем прогресс перезарядки от 0.0 до 1.0
    public static float getCooldownProgress() {
        if (cooldownDurationNanos <= 0) {
            return 1.0F;
        }

        long elapsed = System.nanoTime() - cooldownStartNanos;

        return Math.max(
                0.0F,
                Math.min(1.0F, (float) elapsed / cooldownDurationNanos)
        );
    }

    // Сброс состояния
    public static void reset() {
        cooldownStartNanos = 0;
        cooldownEndNanos = 0;
        cooldownDurationNanos = 0;
    }
}
