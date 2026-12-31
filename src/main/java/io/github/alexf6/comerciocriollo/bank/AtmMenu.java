package io.github.alexf6.comerciocriollo.bank;

import io.github.alexf6.comerciocriollo.logic.BankLogic;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;

/**
 * Pantalla del cajero, sin casillas: los pesos se mueven con botones. El cliente solo dice qué botón pulsó; cuánto
 * se mueve lo decide el servidor con lo que el jugador lleva y tiene de verdad.
 */
public class AtmMenu extends AbstractContainerMenu {

    private final ContainerLevelAccess access;
    private final DataSlot low = DataSlot.standalone();
    private final DataSlot high = DataSlot.standalone();
    private final DataSlot carried = DataSlot.standalone();
    private final Player player;

    public AtmMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    AtmMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(Bank.MENU, containerId);
        this.access = access;
        this.player = inventory.player;
        addDataSlot(low);
        addDataSlot(high);
        addDataSlot(carried);
        refresh();
    }

    /** Saldo de la cuenta, en pesos. */
    public int balance() {
        return BankLogic.join(low.get(), high.get());
    }

    /** Pesos que el jugador lleva encima; un inventario lleno son 2368, así que cabe en 16 bits. */
    public int carried() {
        return carried.get();
    }

    @Override
    public boolean clickMenuButton(Player clicker, int button) {
        if (button < 0 || button >= BankLogic.BUTTONS || !(clicker instanceof ServerPlayer serverPlayer)) {
            return false;
        }
        int wanted = BankLogic.AMOUNTS[button % BankLogic.AMOUNTS.length];
        int moved = button < BankLogic.AMOUNTS.length
                ? BankAccount.deposit(serverPlayer, wanted) : BankAccount.withdraw(serverPlayer, wanted);
        broadcastChanges();
        // Este menú no tiene casillas: sin esto el cliente seguiría viendo los pesos que ya ingresó
        serverPlayer.inventoryMenu.broadcastChanges();
        return moved > 0;
    }

    /** También cuando alguien le transfiere con la pantalla abierta. */
    @Override
    public void broadcastChanges() {
        refresh();
        super.broadcastChanges();
    }

    private void refresh() {
        if (player instanceof ServerPlayer) {
            int balance = BankAccount.balance(player);
            low.set(BankLogic.low(balance));
            high.set(BankLogic.high(balance));
            carried.set(Math.min(Short.MAX_VALUE, BankAccount.carried(player)));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player clicker, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player clicker) {
        return stillValid(access, clicker, Bank.ATM);
    }
}
