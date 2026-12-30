package io.github.alexf6.comerciocriollo.job;

import io.github.alexf6.comerciocriollo.item.ModItems;
import io.github.alexf6.comerciocriollo.logic.JobLogic;
import io.github.alexf6.comerciocriollo.logic.ReputationLevel;
import io.github.alexf6.comerciocriollo.town.TownStanding;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Cobro de guacales: un clic entrega todos los que el jugador lleve encima y vengan de lo bastante lejos. */
final class CargoHandIn {

    private CargoHandIn() {
    }

    static void at(ServerLevel level, BlockPos board, Player player) {
        Inventory inventory = player.getInventory();
        Map<BlockPos, Integer> cratesByOrigin = new HashMap<>();
        int pay = 0;
        int crates = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            Delivery delivery = stack.is(ModItems.GUACAL) ? stack.get(Delivery.COMPONENT) : null;
            int each = JobLogic.cratePay(HandIn.distance(level, delivery, board));
            if (each > 0) {
                int count = stack.getCount();
                pay += each * count;
                crates += count;
                cratesByOrigin.merge(delivery.origin().pos(), count, Integer::sum);
                inventory.setItem(slot, ItemStack.EMPTY);
            }
        }
        if (crates == 0) {
            player.sendOverlayMessage(Component.translatable(
                    "message.comerciocriollo.delivery.too_close", JobLogic.MIN_DELIVERY_DISTANCE));
            return;
        }
        HandIn.pay(level, board, player, pay);
        player.sendOverlayMessage(Component.translatable("message.comerciocriollo.cargo.paid", crates, pay));
        JobAchievements.deliveredCargo(player, crates);
        cratesByOrigin.forEach((origin, count) ->
                TownStanding.earn(level, origin, player, ReputationLevel.cargoPoints(count)));
        TownStanding.earn(level, board, player, ReputationLevel.cargoPoints(crates));
    }
}
