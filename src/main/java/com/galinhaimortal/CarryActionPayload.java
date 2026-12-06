package com.galinhaimortal;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Pacote cliente -> servidor com a ação que o jogador fez enquanto carrega a galinha. */
public record CarryActionPayload(int action) implements CustomPacketPayload {
    public static final int GLIDE_START = 1;
    public static final int GLIDE_STOP = 2;
    public static final int THROW = 3;

    public static final CustomPacketPayload.Type<CarryActionPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(GalinhaMod.MOD_ID, "carry_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CarryActionPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, CarryActionPayload::action, CarryActionPayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
