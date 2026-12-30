package io.github.alexf6.comerciocriollo.job;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.alexf6.comerciocriollo.ComercioCriolloMod;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Datos de un paquete: el tablero de donde salió y, si se conoce, un pueblo donde entregarlo. */
public record Delivery(GlobalPos origin, Optional<BlockPos> destination) {

    private static final Codec<Delivery> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            GlobalPos.CODEC.fieldOf("origin").forGetter(Delivery::origin),
            BlockPos.CODEC.optionalFieldOf("destination").forGetter(Delivery::destination)
    ).apply(instance, Delivery::new));

    private static final StreamCodec<RegistryFriendlyByteBuf, Delivery> STREAM_CODEC = StreamCodec.composite(
            GlobalPos.STREAM_CODEC, Delivery::origin,
            ByteBufCodecs.optional(BlockPos.STREAM_CODEC), Delivery::destination,
            Delivery::new);

    public static final DataComponentType<Delivery> COMPONENT = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            ComercioCriolloMod.id("delivery"),
            new DataComponentType.Builder<Delivery>().persistent(CODEC).networkSynchronized(STREAM_CODEC).build());

    /** Dispara el registro. */
    public static void init() {
    }
}
