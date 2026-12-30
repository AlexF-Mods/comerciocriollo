package io.github.alexf6.comerciocriollo.job;

import io.github.alexf6.comerciocriollo.entity.ViajeroEntity;
import io.github.alexf6.comerciocriollo.item.ModItems;
import io.github.alexf6.comerciocriollo.logic.ReputationLevel;
import io.github.alexf6.comerciocriollo.town.TownStanding;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

/**
 * Adapta un tablero a la pantalla de comercio vanilla. Hay uno por jugador; toda la zona comparte las ofertas,
 * así que un encargo que se agota se agota para todos.
 */
final class JobBoardMerchant implements Merchant {

    private final JobBoardBlockEntity board;
    private final JobAreas areas;
    private final JobAreas.Area area;
    private Player player;
    private boolean movingStack;

    JobBoardMerchant(JobBoardBlockEntity board, JobAreas areas, JobAreas.Area area) {
        this.board = board;
        this.areas = areas;
        this.area = area;
    }

    void open(Player customer, Component title) {
        setTradingPlayer(customer);
        customer.openMenu(new SimpleMenuProvider((id, inventory, p) -> new Menu(id, inventory, this), title))
                .ifPresent(id -> customer.sendMerchantOffers(id, area.offers(), 0, 0, false, false));
    }

    @Override
    public void setTradingPlayer(Player player) {
        this.player = player;
    }

    @Override
    public Player getTradingPlayer() {
        return player;
    }

    @Override
    public MerchantOffers getOffers() {
        return area.offers();
    }

    @Override
    public void overrideOffers(MerchantOffers ignored) {
        // Solo lo usa el cliente
    }

    @Override
    public void notifyTrade(MerchantOffer offer) {
        offer.increaseUses();
        areas.setDirty();
        if (player.level() instanceof ServerLevel level) {
            onTaken(level, offer.getResult());
        }
        refreshOtherScreens();
    }

    /** Recoger un paquete, un guacal o un viajero todavía no es cumplir. */
    private void onTaken(ServerLevel level, ItemStack result) {
        if (result.is(ModItems.TIQUETE)) {
            ViajeroEntity.waitFor(level, board.getBlockPos(), player);
            player.sendSystemMessage(Component.translatable("message.comerciocriollo.traveler.taken"));
        } else if (!result.is(ModItems.PAQUETE) && !result.is(ModItems.GUACAL)) {
            JobAchievements.completedJob(player);
            TownStanding.earn(level, board.getBlockPos(), player, ReputationLevel.SUPPLY_POINTS);
        }
    }

    /**
     * Vanilla deja listo el resultado al poner el pago y no vuelve a mirar si quedan usos: sin esto, dos jugadores
     * cobrarían el último. O(jugadores de la dimensión), solo al completar un encargo.
     */
    private void refreshOtherScreens() {
        for (Player other : player.level().players()) {
            if (other != player && other.containerMenu instanceof Menu menu && menu.merchant.area == area) {
                menu.updateSellItem();
                other.sendMerchantOffers(menu.containerId, area.offers(), 0, 0, false, false);
            }
        }
    }

    @Override
    public void notifyTradeUpdated(ItemStack stack) {
    }

    @Override
    public int getVillagerXp() {
        return 0;
    }

    @Override
    public void overrideXp(int xp) {
    }

    @Override
    public boolean showProgressBar() {
        return false;
    }

    @Override
    public SoundEvent getNotifyTradeSound() {
        return SoundEvents.VILLAGER_WORK_CARTOGRAPHER;
    }

    @Override
    public boolean isClientSide() {
        return movingStack;
    }

    /** También cierra la pantalla si cambia el día, porque sus ofertas ya no valen. */
    @Override
    public boolean stillValid(Player customer) {
        return customer == player && area.isCurrent(customer.level()) && board.isReachableBy(customer);
    }

    /**
     * Al sacar el resultado con shift, vanilla convierte al comerciante en {@code Entity} para sonar, y un bloque no lo
     * es. Mientras dura ese movimiento se responde "cliente", que es la condición con la que se salta el sonido.
     */
    private static final class Menu extends MerchantMenu {

        private final JobBoardMerchant merchant;

        private Menu(int id, Inventory inventory, JobBoardMerchant merchant) {
            super(id, inventory, merchant);
            this.merchant = merchant;
        }

        @Override
        public ItemStack quickMoveStack(Player player, int slot) {
            merchant.movingStack = true;
            try {
                return super.quickMoveStack(player, slot);
            } finally {
                merchant.movingStack = false;
            }
        }
    }
}
