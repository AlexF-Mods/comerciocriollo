package io.github.alexf6.comerciocriollo.job;

import io.github.alexf6.comerciocriollo.ComercioCriolloMod;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/** Registro del tablero de encargos y su entidad de bloque. */
public final class JobBlocks {

    private static final Identifier BOARD_ID = ComercioCriolloMod.id("tablero_encargos");

    public static final Block BOARD = Registry.register(BuiltInRegistries.BLOCK, BOARD_ID, new JobBoardBlock(
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .setId(ResourceKey.create(Registries.BLOCK, BOARD_ID))));

    public static final BlockEntityType<JobBoardBlockEntity> BOARD_ENTITY = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, BOARD_ID,
            FabricBlockEntityTypeBuilder.create(JobBoardBlockEntity::new, BOARD).build());

    private JobBlocks() {
    }

    /** Dispara el registro. */
    public static void init() {
    }
}
