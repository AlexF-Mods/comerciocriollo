package io.github.alexf6.comerciocriollo.bank;

import io.github.alexf6.comerciocriollo.ComercioCriolloMod;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** Registro del cajero automático: bloque, pantalla y transferencias. */
public final class Bank {

    private static final Identifier ATM_ID = ComercioCriolloMod.id("cajero_automatico");
    private static final int LIGHT = 7;

    public static final Block ATM = Registry.register(BuiltInRegistries.BLOCK, ATM_ID, new AtmBlock(
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(3.5F, 6.0F)
                    .sound(SoundType.METAL)
                    .lightLevel(state -> LIGHT)
                    .noOcclusion()
                    .pushReaction(PushReaction.IMMOVEABLE)
                    .setId(ResourceKey.create(Registries.BLOCK, ATM_ID))));

    public static final MenuType<AtmMenu> MENU = Registry.register(
            BuiltInRegistries.MENU, ATM_ID, new MenuType<>(AtmMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private Bank() {
    }

    public static void init() {
        BankAccount.init();
        PayloadTypeRegistry.serverboundPlay().register(TransferPayload.TYPE, TransferPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(TransferPayload.TYPE,
                (payload, context) -> transfer(context.player(), payload));
    }

    private static void transfer(ServerPlayer from, TransferPayload payload) {
        if (!(from.containerMenu instanceof AtmMenu menu) || !menu.stillValid(from)) {
            return;
        }
        ServerPlayer to = from.level().getServer().getPlayerList().getPlayer(payload.to());
        if (to == null || !BankAccount.transfer(from, to, payload.pesos())) {
            from.sendOverlayMessage(Component.translatable("message.comerciocriollo.bank.rejected"));
            return;
        }
        menu.broadcastChanges();
        from.sendSystemMessage(Component.translatable(
                "message.comerciocriollo.bank.sent", payload.pesos(), to.getDisplayName()));
        to.sendSystemMessage(Component.translatable(
                "message.comerciocriollo.bank.received", from.getDisplayName(), payload.pesos()));
    }
}
