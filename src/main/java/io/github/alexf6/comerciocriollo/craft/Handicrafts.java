package io.github.alexf6.comerciocriollo.craft;

import io.github.alexf6.comerciocriollo.ComercioCriolloMod;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Artesanías que solo vende la artesana: las compras grandes en pesos. Añadir una es añadir una entrada. */
public final class Handicrafts {

    /**
     * @param pesos precio sin descuento
     */
    public record Handicraft(String id, Block block, int pesos) {
    }

    public static final List<Handicraft> ALL = List.of(
            register("mochila_wayuu", 56, SoundType.WOOL, 10, 13, 8),
            register("chiva_barro", 80, SoundType.DECORATED_POT, 14, 11, 8),
            register("mascara_marimonda", 96, SoundType.WOOD, 14, 15, 8),
            register("balsa_muisca", 128, SoundType.METAL, 14, 13, 14));

    private Handicrafts() {
    }

    private static Handicraft register(String name, int pesos, SoundType sound, double width, double height, double depth) {
        Identifier id = ComercioCriolloMod.id(name);
        Block block = Registry.register(BuiltInRegistries.BLOCK, id, new HandicraftBlock(
                BlockBehaviour.Properties.of()
                        .strength(0.6F)
                        .sound(sound)
                        .noOcclusion()
                        .setId(ResourceKey.create(Registries.BLOCK, id)),
                width, height, depth));
        return new Handicraft(name, block, pesos);
    }

    /** Dispara el registro. */
    public static void init() {
    }
}
