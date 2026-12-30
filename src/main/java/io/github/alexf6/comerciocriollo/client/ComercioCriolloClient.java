package io.github.alexf6.comerciocriollo.client;

import io.github.alexf6.comerciocriollo.ComercioCriolloMod;
import io.github.alexf6.comerciocriollo.client.model.ComercianteModel;
import io.github.alexf6.comerciocriollo.client.renderer.FolkMobRenderer;
import io.github.alexf6.comerciocriollo.entity.ModEntities;
import io.github.alexf6.comerciocriollo.entity.VendedorAmbulanteEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.resources.Identifier;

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
        ModelLayerRegistry.registerModelLayer(ComercianteModel.LAYER, ComercianteModel::createBodyLayer);

        EntityRendererRegistry.register(ModEntities.TENDERO, ctx -> new FolkMobRenderer<>(
                ctx, new ComercianteModel(ctx.bakeLayer(ComercianteModel.LAYER)), 0.5F,
                state -> TENDERO_TEX,
                (entity, state) -> state.isVendor = false
        ));
        EntityRendererRegistry.register(ModEntities.MECANICO, ctx -> new FolkMobRenderer<>(
                ctx, new ComercianteModel(ctx.bakeLayer(ComercianteModel.LAYER)), 0.5F,
                state -> MECANICO_TEX,
                (entity, state) -> state.isVendor = false
        ));
        EntityRendererRegistry.register(ModEntities.VENDEDOR_AMBULANTE, ctx -> new FolkMobRenderer<>(
                ctx, new ComercianteModel(ctx.bakeLayer(ComercianteModel.LAYER)), 0.5F,
                state -> state.variant == VendedorAmbulanteEntity.VARIANT_CAFE ? VENDEDOR_CAFE_TEX : VENDEDOR_FRUTAS_TEX,
                (entity, state) -> {
                    state.variant = entity.getVariant();
                    state.isVendor = true;
                }
        ));
    }
}
