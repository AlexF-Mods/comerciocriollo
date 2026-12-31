package io.github.alexf6.comerciocriollo.entity;

import io.github.alexf6.comerciocriollo.compat.OptionalItems;
import io.github.alexf6.comerciocriollo.item.ModItems;
import io.github.alexf6.comerciocriollo.logic.VehiclePrices;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * Mecánico del pueblo: vende combustible, los vehículos de {@code garage} ya armados y sus mejoras, y compra hierro.
 * No aparece suelto en el mundo; vive en el taller de {@code pueblocriollo}.
 */
public class MecanicoEntity extends FolkMerchantEntity {

    public MecanicoEntity(EntityType<? extends AbstractVillager> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected List<OfferSpec> buildOfferSpecs() {
        List<OfferSpec> list = new ArrayList<>();
        list.add(new OfferSpec(Items.IRON_INGOT, 4, false, ModItems.PESO_COLOMBIANO, 8, 16, 2));
        // Carbón vegetal y no mineral: los aldeanos compran el mineral y se podría revender con ganancia
        list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 10, true, Items.CHARCOAL, 16, 12, 2));
        for (VehiclePrices.Price price : VehiclePrices.ALL) {
            addGarage(list, price);
        }
        for (VehiclePrices.Price price : VehiclePrices.UPGRADES) {
            addGarage(list, price);
        }
        return list;
    }

    private static void addGarage(List<OfferSpec> list, VehiclePrices.Price price) {
        OptionalItems.garage(price.item()).ifPresent(item ->
                list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, price.pesos(), true, item, 1, 2, 10)));
    }
}
