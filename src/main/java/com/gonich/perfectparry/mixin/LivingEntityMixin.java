
package com.gonich.perfectparry.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ShieldItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Inject(
            method = "isBlocking",
            at = @At("HEAD"),
            cancellable = true
    )
    private void perfectparry$reduceShieldDelay(
            CallbackInfoReturnable<Boolean> cir
    ) {
        LivingEntity entity = (LivingEntity) (Object) this;

        // Изменяем задержку только для щитов
        if (entity.isUsingItem()
                && entity.getUseItem().getItem() instanceof ShieldItem) {

            // Вместо 5 тиков требуется всего 1
            cir.setReturnValue(entity.getTicksUsingItem() >= 1);
        }
    }
}
