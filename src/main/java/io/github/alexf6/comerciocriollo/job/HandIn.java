package io.github.alexf6.comerciocriollo.job;

import io.github.alexf6.comerciocriollo.entity.ViajeroEntity;
import io.github.alexf6.comerciocriollo.item.ModItems;
import io.github.alexf6.comerciocriollo.logic.JobLogic;
import io.github.alexf6.comerciocriollo.logic.ReputationLevel;
import io.github.alexf6.comerciocriollo.town.TownStanding;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Cobro en un tablero de lo que se recogió en otro: un paquete, o un viajero con su tiquete. */
final class HandIn {

    private HandIn() {
    }

    static boolean accepts(ItemStack stack) {
        return stack.is(ModItems.PAQUETE) || stack.is(ModItems.TIQUETE);
    }

    static void at(ServerLevel level, BlockPos board, Player player, ItemStack stack) {
        boolean ticket = stack.is(ModItems.TIQUETE);
        Delivery delivery = stack.get(Delivery.COMPONENT);
        double distance = distance(level, delivery, board);
        int pay = ticket ? JobLogic.passengerPay(distance) : JobLogic.deliveryPay(distance);
        if (pay == 0) {
            player.sendOverlayMessage(Component.translatable(ticket
                    ? "message.comerciocriollo.traveler.too_close"
                    : "message.comerciocriollo.delivery.too_close", JobLogic.MIN_DELIVERY_DISTANCE));
            return;
        }
        if (ticket) {
            Optional<ViajeroEntity> traveler = ViajeroEntity.arrivingAt(level, board, player, delivery.origin());
            if (traveler.isEmpty()) {
                player.sendOverlayMessage(Component.translatable(
                        "message.comerciocriollo.traveler.missing", JobLogic.TRAVELER_ARRIVAL_RADIUS));
                return;
            }
            if (traveler.get().cameByTaxi()) {
                pay = JobLogic.taxiPay(distance);
            }
            traveler.get().arrive();
        }
        // Se consume siempre, también en creativo: es el recibo del pago
        stack.shrink(1);
        pay(level, board, player, pay);
        player.sendOverlayMessage(Component.translatable(ticket
                ? "message.comerciocriollo.traveler.paid"
                : "message.comerciocriollo.delivery.paid", pay));
        if (ticket) {
            JobAchievements.droveTraveler(player);
        } else {
            JobAchievements.delivered(player, pay);
        }
        int points = ticket ? ReputationLevel.PASSENGER_POINTS : ReputationLevel.DELIVERY_POINTS;
        TownStanding.earn(level, delivery.origin().pos(), player, points);
        TownStanding.earn(level, board, player, points);
    }

    /** Bloques entre el origen y {@code board}; 0, que no paga, sin datos o en otra dimensión. */
    static double distance(ServerLevel level, Delivery delivery, BlockPos board) {
        return delivery != null && delivery.origin().dimension() == level.dimension()
                ? JobBoardBlockEntity.horizontalDistance(delivery.origin().pos(), board)
                : 0;
    }

    /** Entrega los pesos en pilas válidas; lo que no quepa cae a los pies. */
    static void pay(ServerLevel level, BlockPos board, Player player, int pesos) {
        int stackSize = ModItems.PESO_COLOMBIANO.getDefaultMaxStackSize();
        for (int left = pesos; left > 0; left -= stackSize) {
            player.getInventory().placeItemBackInInventory(
                    new ItemStack(ModItems.PESO_COLOMBIANO, Math.min(left, stackSize)), Prediction.SERVER_ONLY);
        }
        level.playSound(null, board, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.6F, 1.0F);
    }
}
