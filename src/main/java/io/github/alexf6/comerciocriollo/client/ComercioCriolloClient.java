package io.github.alexf6.comerciocriollo.client;

import io.github.alexf6.comerciocriollo.ComercioCriolloMod;
import io.github.alexf6.comerciocriollo.bank.Bank;
import io.github.alexf6.comerciocriollo.client.model.ComercianteModel;
import io.github.alexf6.comerciocriollo.client.renderer.FolkMobRenderer;
import io.github.alexf6.comerciocriollo.client.renderer.FolkRenderState;
import io.github.alexf6.comerciocriollo.entity.FolkMerchantEntity;
import io.github.alexf6.comerciocriollo.entity.ModEntities;
import io.github.alexf6.comerciocriollo.entity.VendedorAmbulanteEntity;
import java.util.Locale;
import java.util.function.Consumer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;

/**
 * Inicializador cliente de Comercio Criollo: registra capas geométricas 3D y renderizadores de entidades.
 */
public class ComercioCriolloClient implements ClientModInitializer {

    private static final Identifier TENDERO_TEX = ComercioCriolloMod.id("textures/entity/tendero.png");
    private static final Identifier VENDEDOR_FRUTAS_TEX = ComercioCriolloMod.id("textures/entity/vendedor_frutas.png");
    private static final Identifier VENDEDOR_CAFE_TEX = ComercioCriolloMod.id("textures/entity/vendedor_cafe.png");
    private static final Identifier MECANICO_TEX = ComercioCriolloMod.id("textures/entity/mecanico.png");

    @Override
    public void onInitializeClient() {
        MenuScreens.register(Bank.MENU, AtmScreen::new);
        ModelLayerRegistry.registerModelLayer(ComercianteModel.LAYER, ComercianteModel::createBodyLayer);

        EntityRendererRegistry.register(ModEntities.TENDERO, ctx -> new FolkMobRenderer<>(
                ctx, new ComercianteModel(ctx.bakeLayer(ComercianteModel.LAYER)), 0.5F,
                state -> TENDERO_TEX,
                (entity, state) -> state.hasApron = true
        ));
        EntityRendererRegistry.register(ModEntities.MECANICO, ctx -> new FolkMobRenderer<>(
                ctx, new ComercianteModel(ctx.bakeLayer(ComercianteModel.LAYER)), 0.5F,
                state -> MECANICO_TEX,
                (entity, state) -> state.hasApron = true
        ));
        EntityRendererRegistry.register(ModEntities.VENDEDOR_AMBULANTE, ctx -> new FolkMobRenderer<>(
                ctx, new ComercianteModel(ctx.bakeLayer(ComercianteModel.LAYER)), 0.5F,
                state -> state.variant == VendedorAmbulanteEntity.VARIANT_CAFE ? VENDEDOR_CAFE_TEX : VENDEDOR_FRUTAS_TEX,
                (entity, state) -> {
                    state.variant = entity.getVariant();
                    state.hasHat = true;
                    state.hasPack = true;
                }
        ));
        registerSeller(ModEntities.PANADERA, "panadera", state -> state.hasApron = true);
        registerSeller(ModEntities.PESCADOR, "pescador", state -> {
            state.hasHat = true;
            state.hasPack = true;
        });
        registerSeller(ModEntities.ARTESANA, "artesana", state -> { });
        EntityRendererRegistry.register(ModEntities.VIAJERO, ctx -> new FolkMobRenderer<>(
                ctx, new ComercianteModel(ctx.bakeLayer(ComercianteModel.LAYER)), 0.5F,
                state -> TravelerLook.values()[state.variant].texture,
                (entity, state) -> {
                    TravelerLook look = TravelerLook.values()[entity.getVariant()];
                    state.variant = look.ordinal();
                    state.hasHat = look.hasHat;
                    state.hasPack = look.hasPack;
                }
        ));
    }

    private static <T extends FolkMerchantEntity> void registerSeller(
            EntityType<T> type, String texture, Consumer<FolkRenderState> accessories
    ) {
        Identifier location = ComercioCriolloMod.id("textures/entity/" + texture + ".png");
        EntityRendererRegistry.register(type, ctx -> new FolkMobRenderer<>(
                ctx, new ComercianteModel(ctx.bakeLayer(ComercianteModel.LAYER)), 0.5F,
                state -> location,
                (entity, state) -> accessories.accept(state)
        ));
    }

    /** Aspectos de los viajeros, en el orden de {@code ViajeroEntity.getVariant()}. */
    private enum TravelerLook {
        ESTUDIANTE(false, true),
        CAMPESINA(false, false),
        ABUELO(true, false);

        private final Identifier texture =
                ComercioCriolloMod.id("textures/entity/viajero_" + name().toLowerCase(Locale.ROOT) + ".png");
        private final boolean hasHat;
        private final boolean hasPack;

        TravelerLook(boolean hasHat, boolean hasPack) {
            this.hasHat = hasHat;
            this.hasPack = hasPack;
        }
    }
}
