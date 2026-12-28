
package com.gonich.perfectparry.network;

import com.gonich.perfectparry.PerfectParry;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ParryStatePayload(int cooldownTicks) implements CustomPacketPayload {

    public static final Type<ParryStatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(
                    PerfectParry.MODID,
                    "parry_state"
            ));

    public static final StreamCodec<ByteBuf, ParryStatePayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    ParryStatePayload::cooldownTicks,
                    ParryStatePayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
