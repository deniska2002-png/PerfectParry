
package com.gonich.perfectparry.enchantment.handler;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import com.gonich.perfectparry.client.hud.ParryHudState;

public class ModNetworking {

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {

        var registrar = event.registrar("1");

        registrar.playToClient(
                ParryStatePayload.TYPE,
                ParryStatePayload.STREAM_CODEC,
                (payload, context) -> {
                    context.enqueueWork(() -> {
                        ParryHudState.setCooldownTicks(payload.cooldownTicks());
                    });
                }
        );
    }
}
