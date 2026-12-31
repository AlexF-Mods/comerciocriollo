package io.github.alexf6.comerciocriollo.bank;

import com.mojang.serialization.Codec;
import io.github.alexf6.comerciocriollo.ComercioCriolloMod;
import io.github.alexf6.comerciocriollo.ModAchievements;
import io.github.alexf6.comerciocriollo.item.ModItems;
import io.github.alexf6.comerciocriollo.logic.BankLogic;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Cuenta de un jugador. Se guarda con él, en el mismo archivo que su inventario: si el servidor se cae, el saldo y
 * los pesos que llevaba vuelven al mismo momento y no se duplican. Se conserva al morir.
 */
public final class BankAccount {

    private static final AttachmentType<Integer> BALANCE = AttachmentRegistry.create(ComercioCriolloMod.id("bank_balance"),
            builder -> builder.persistent(Codec.intRange(0, BankLogic.MAX_BALANCE)).copyOnDeath());

    private BankAccount() {
    }

    static void init() {
    }

    public static int balance(Player player) {
        return player.getAttachedOrElse(BALANCE, 0);
    }

    /** Pesos sueltos que lleva encima. */
    static int carried(Player player) {
        return player.getInventory().countItem(ModItems.PESO_COLOMBIANO);
    }

    /** Pasa pesos del inventario a la cuenta. Devuelve los que entraron. */
    static int deposit(ServerPlayer player, int wanted) {
        int moved = BankLogic.deposit(balance(player), carried(player), wanted);
        if (moved > 0) {
            Inventory inventory = player.getInventory();
            int left = moved;
            for (int slot = 0; slot < inventory.getContainerSize() && left > 0; slot++) {
                ItemStack stack = inventory.getItem(slot);
                if (stack.is(ModItems.PESO_COLOMBIANO)) {
                    int taken = Math.min(left, stack.getCount());
                    stack.shrink(taken);
                    left -= taken;
                }
            }
            inventory.setChanged();
            add(player, moved);
            ModAchievements.award(player, "bank_account");
        }
        return moved;
    }

    /** Saca pesos de la cuenta, solo los que quepan en el inventario. Devuelve los que salieron. */
    static int withdraw(ServerPlayer player, int wanted) {
        int moved = BankLogic.withdraw(balance(player), room(player.getInventory()), wanted);
        if (moved > 0) {
            add(player, -moved);
            int stackSize = ModItems.PESO_COLOMBIANO.getDefaultMaxStackSize();
            for (int left = moved; left > 0; left -= stackSize) {
                player.getInventory().placeItemBackInInventory(
                        new ItemStack(ModItems.PESO_COLOMBIANO, Math.min(left, stackSize)), Prediction.SERVER_ONLY);
            }
        }
        return moved;
    }

    /** Pasa {@code pesos} a la cuenta de {@code to}, todos o ninguno. */
    static boolean transfer(ServerPlayer from, ServerPlayer to, int pesos) {
        if (from == to || BankLogic.transfer(balance(from), balance(to), pesos) == 0) {
            return false;
        }
        add(from, -pesos);
        add(to, pesos);
        return true;
    }

    private static void add(Player player, int pesos) {
        player.setAttached(BALANCE, balance(player) + pesos);
    }

    /** Pesos que caben en las casillas normales, sin contar la armadura. O(casillas). */
    private static int room(Inventory inventory) {
        int stackSize = ModItems.PESO_COLOMBIANO.getDefaultMaxStackSize();
        int room = 0;
        for (ItemStack stack : inventory.getNonEquipmentItems()) {
            if (stack.isEmpty()) {
                room += stackSize;
            } else if (ItemStack.isSameItemSameComponents(stack, new ItemStack(ModItems.PESO_COLOMBIANO))) {
                room += stackSize - stack.getCount();
            }
        }
        return room;
    }
}
