package io.github.alexf6.comerciocriollo.bank;

import io.github.alexf6.comerciocriollo.ComercioCriolloMod;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Cliente → servidor: transferir {@code pesos} a otro jugador conectado. No es de fiar: el servidor comprueba que
 * tenga un cajero abierto y al lado, que el otro exista y que el saldo alcance.
 */
public record TransferPayload(UUID to, int pesos) implements CustomPacketPayload {

    public static final Type<TransferPayload> TYPE = new Type<>(ComercioCriolloMod.id("transfer"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TransferPayload> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, TransferPayload::to,
            ByteBufCodecs.VAR_INT, TransferPayload::pesos,
            TransferPayload::new);

    @Override
    public Type<TransferPayload> type() {
        return TYPE;
    }
}
