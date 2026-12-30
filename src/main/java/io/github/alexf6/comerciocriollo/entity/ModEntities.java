package io.github.alexf6.comerciocriollo.entity;

import io.github.alexf6.comerciocriollo.ComercioCriolloMod;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/**
 * Registro centralizado de los comerciantes y viajeros.
 */
public final class ModEntities {

    // Comerciantes locales
    public static final EntityType<TenderoEntity> TENDERO = register(
            "tendero",
            EntityType.Builder.of(TenderoEntity::new, MobCategory.CREATURE)
                    .sized(0.65F, 1.95F)
                    .clientTrackingRange(8)
    );

    public static final EntityType<VendedorAmbulanteEntity> VENDEDOR_AMBULANTE = register(
            "vendedor_ambulante",
            EntityType.Builder.of(VendedorAmbulanteEntity::new, MobCategory.CREATURE)
                    .sized(0.65F, 1.95F)
                    .clientTrackingRange(8)
    );

    public static final EntityType<MecanicoEntity> MECANICO = register(
            "mecanico",
            EntityType.Builder.of(MecanicoEntity::new, MobCategory.CREATURE)
                    .sized(0.65F, 1.95F)
                    .clientTrackingRange(8)
    );

    public static final EntityType<PanaderaEntity> PANADERA = register(
            "panadera",
            EntityType.Builder.of(PanaderaEntity::new, MobCategory.CREATURE)
                    .sized(0.65F, 1.95F)
                    .clientTrackingRange(8)
    );

    public static final EntityType<PescadorEntity> PESCADOR = register(
            "pescador",
            EntityType.Builder.of(PescadorEntity::new, MobCategory.CREATURE)
                    .sized(0.65F, 1.95F)
                    .clientTrackingRange(8)
    );

    public static final EntityType<ArtesanaEntity> ARTESANA = register(
            "artesana",
            EntityType.Builder.of(ArtesanaEntity::new, MobCategory.CREATURE)
                    .sized(0.65F, 1.95F)
                    .clientTrackingRange(8)
    );

    /** Sentado, la cadera queda a la altura del cojín, como la de un jugador. */
    public static final EntityType<ViajeroEntity> VIAJERO = register(
            "viajero",
            EntityType.Builder.of(ViajeroEntity::new, MobCategory.MISC)
                    .sized(0.65F, 1.95F)
                    .ridingOffset(-0.6F)
                    .clientTrackingRange(8)
    );

    private ModEntities() {
    }

    private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, ComercioCriolloMod.id(name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }

    public static void init() {
        FabricDefaultAttributeRegistry.register(TENDERO, FolkMerchantEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(VENDEDOR_AMBULANTE, FolkMerchantEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(MECANICO, FolkMerchantEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(PANADERA, FolkMerchantEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(PESCADOR, FolkMerchantEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ARTESANA, FolkMerchantEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(VIAJERO, FolkMerchantEntity.createAttributes());
    }
}
