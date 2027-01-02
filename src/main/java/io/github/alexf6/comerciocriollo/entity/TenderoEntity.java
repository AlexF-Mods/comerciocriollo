package io.github.alexf6.comerciocriollo.entity;

import io.github.alexf6.comerciocriollo.ComercioCriolloConfig;
import io.github.alexf6.comerciocriollo.item.ModItems;
import io.github.alexf6.comerciocriollo.logic.EconomyLogic;
import io.github.alexf6.comerciocriollo.compat.OptionalItems;
import io.github.alexf6.comerciocriollo.job.TownMaps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Tendero de barrio con delantal: cambia esmeraldas por pesos colombianos (y viceversa),
 * vende víveres cotidianos, la Ruana tradicional y, si están
 * instalados, comida de {@code gastronomia}, muebles de {@code homestead}, discos de {@code musicacriolla} y tejos, mechas
 * y trompos de {@code juegoscriollos}. También vende el mapa del pueblo al que hoy conviene llevar los paquetes.
 */
public class TenderoEntity extends FolkMerchantEntity {

    /** Mapa a otro pueblo, o {@code ItemStack.EMPTY} si no se conoce ninguno. */
    private ItemStack townMap = ItemStack.EMPTY;

    public TenderoEntity(EntityType<? extends AbstractVillager> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected boolean updateStock(ServerLevel level) {
        ItemStack current = TownMaps.mapFrom(level, blockPosition());
        boolean changed = !ItemStack.isSameItemSameComponents(current, townMap);
        townMap = current;
        return changed;
    }

    @Override
    protected List<OfferSpec> buildOfferSpecs() {
        List<OfferSpec> list = new ArrayList<>();
        int pesosRate = ComercioCriolloConfig.get().pesosPerEmerald();
        int pesosGain = EconomyLogic.emeraldsToPesos(1, pesosRate);

        // Cambio de divisas local (sin descuento para evitar arbitraje)
        list.add(new OfferSpec(Items.EMERALD, 1, false, ModItems.PESO_COLOMBIANO, pesosGain, 24, 2));
        list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, pesosRate, false, Items.EMERALD, 1, 24, 2));

        // Compra de cosechas locales con pesos colombianos
        list.add(new OfferSpec(Items.WHEAT, 16, false, ModItems.PESO_COLOMBIANO, 8, 16, 2));
        list.add(new OfferSpec(Items.SUGAR_CANE, 16, false, ModItems.PESO_COLOMBIANO, 8, 16, 2));

        // Víveres de la tienda de barrio
        list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 4, true, Items.BREAD, 4, 16, 2));
        list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 6, true, Items.COOKED_BEEF, 3, 12, 3));
        list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 8, true, Items.HONEY_BOTTLE, 2, 12, 3));
        list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 10, true, Items.COCOA_BEANS, 6, 12, 3));

        // Prenda exclusiva del tendero
        list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 28, true, ModItems.RUANA, 1, 4, 8));
        list.add(new OfferSpec(Items.EMERALD, 5, true, ModItems.RUANA, 1, 4, 8));

        // Integración opcional con el mod gastronomia
        OptionalItems.food("tinto").ifPresent(food ->
                list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 8, true, food, 2, 12, 3)));
        OptionalItems.food("empanada").ifPresent(food ->
                list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 10, true, food, 2, 12, 4)));
        OptionalItems.food("chocoramo").ifPresent(food ->
                list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 6, true, food, 2, 12, 3)));
        OptionalItems.food("bon_bon_bum").ifPresent(food ->
                list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 5, true, food, 3, 16, 2)));

        // Muebles y discos de los mods hermanos
        for (String color : List.of("blanca", "roja", "azul")) {
            OptionalItems.furniture("silla_rimax_" + color).ifPresent(chair ->
                    list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 6, true, chair, 1, 8, 2)));
        }
        OptionalItems.furniture("hamaca").ifPresent(hammock ->
                list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 16, true, hammock, 1, 4, 4)));
        for (String disc : List.of("cumbia", "vallenato", "salsa", "rap_local")) {
            OptionalItems.music("disco_" + disc).ifPresent(record ->
                    list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 24, true, record, 1, 2, 6)));
        }
        OptionalItems.game("mecha").ifPresent(mecha ->
                list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 6, true, mecha, 8, 16, 2)));
        OptionalItems.game("tejo").ifPresent(tejo ->
                list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 8, true, tejo, 1, 8, 2)));
        OptionalItems.game("trompo_rojo").ifPresent(top ->
                list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 5, true, top, 1, 8, 2)));

        // Siempre al final: los usos se guardan por posición
        if (!townMap.isEmpty()) {
            list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 20, true, townMap, 4, 4));
        }
        return list;
    }
}
