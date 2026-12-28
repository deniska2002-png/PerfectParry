
package com.gonich.perfectparry.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import com.gonich.perfectparry.network.ParryStatePayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.DistExecutor;

public class ModNetworking {

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {

        var registrar = event.registrar("1");

        registrar.playToClient(
                ParryStatePayload.TYPE,
                ParryStatePayload.STREAM_CODEC,
                (payload, context) -> {
                    context.enqueueWork(() -> {
                        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.gonich.perfectparry.client.hud.ParryHudState.setCooldownTicks(payload.cooldownTicks()));
                    });
                }
        );
    }
}
