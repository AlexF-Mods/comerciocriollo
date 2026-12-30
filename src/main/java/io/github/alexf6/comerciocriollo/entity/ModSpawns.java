package io.github.alexf6.comerciocriollo.entity;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.List;

/**
 * Registra las reglas de colocación ({@link SpawnPlacements}) y distribución por biomas
 * para los comerciantes locales.
 */
public final class ModSpawns {

    private ModSpawns() {
    }

    public static void init() {
        registerPlacements();
        registerBiomes();
    }

    private static void registerPlacements() {
        for (EntityType<? extends FolkMerchantEntity> merchant : List.of(ModEntities.TENDERO,
                ModEntities.VENDEDOR_AMBULANTE, ModEntities.PANADERA, ModEntities.PESCADOR, ModEntities.ARTESANA)) {
            SpawnPlacements.register(merchant, SpawnPlacementTypes.ON_GROUND,
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModSpawns::checkMerchantSpawnRules);
        }
    }

    private static void registerBiomes() {
        // Comerciantes locales
        BiomeModifications.addSpawn(
                BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.MEADOW, Biomes.SAVANNA, Biomes.TAIGA),
                MobCategory.CREATURE, ModEntities.TENDERO, 3, 1, 1
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.MEADOW, Biomes.SAVANNA)
                        .or(BiomeSelectors.tag(BiomeTags.IS_JUNGLE)),
                MobCategory.CREATURE, ModEntities.VENDEDOR_AMBULANTE, 3, 1, 1
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.includeByKey(Biomes.SUNFLOWER_PLAINS, Biomes.FLOWER_FOREST),
                MobCategory.CREATURE, ModEntities.PANADERA, 2, 1, 1
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.includeByKey(Biomes.BEACH, Biomes.SWAMP, Biomes.MANGROVE_SWAMP),
                MobCategory.CREATURE, ModEntities.PESCADOR, 2, 1, 1
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.includeByKey(Biomes.DESERT, Biomes.SAVANNA_PLATEAU),
                MobCategory.CREATURE, ModEntities.ARTESANA, 2, 1, 1
        );
    }

    private static boolean checkMerchantSpawnRules(
            EntityType<? extends Mob> type,
            ServerLevelAccessor level,
            EntitySpawnReason reason,
            BlockPos pos,
            RandomSource random
    ) {
        BlockState below = level.getBlockState(pos.below());
        boolean validGround = below.is(Blocks.GRASS_BLOCK) || below.is(Blocks.DIRT_PATH)
                || below.is(Blocks.COARSE_DIRT) || below.is(Blocks.SAND);
        return validGround && level.getRawBrightness(pos, 0) > 8 && Mob.checkMobSpawnRules(type, level, reason, pos, random);
    }
}
