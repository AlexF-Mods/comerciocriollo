package io.github.alexf6.comerciocriollo.entity;

import io.github.alexf6.comerciocriollo.compat.OptionalItems;
import io.github.alexf6.comerciocriollo.item.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Panadera de la plaza: compra huevos y maíz, y vende amasijos de {@code gastronomia} y repostería vanilla. */
public class PanaderaEntity extends FolkMerchantEntity {

    public PanaderaEntity(EntityType<? extends AbstractVillager> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected int homeRadius() {
        return STALL_HOME_RADIUS;
    }

    @Override
    protected List<OfferSpec> buildOfferSpecs() {
        List<OfferSpec> list = new ArrayList<>();
        list.add(new OfferSpec(Items.EGG, 12, false, ModItems.PESO_COLOMBIANO, 6, 12, 2));
        OptionalItems.food("maiz").ifPresent(corn ->
                list.add(new OfferSpec(corn, 16, false, ModItems.PESO_COLOMBIANO, 8, 12, 2)));

        list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 6, true, Items.COOKIE, 8, 12, 2));
        list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 7, true, Items.PUMPKIN_PIE, 2, 12, 3));
        list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 14, true, Items.CAKE, 1, 6, 4));
        addFood(list, 8, "pandebono", 3);
        addFood(list, 8, "bunuelo", 3);
        addFood(list, 6, "arepa", 3);
        addFood(list, 9, "arepa_huevo", 2);
        addFood(list, 12, "tamal", 2);
        return list;
    }

    private static void addFood(List<OfferSpec> list, int pesos, String id, int count) {
        OptionalItems.food(id).ifPresent(food ->
                list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, pesos, true, food, count, 12, 3)));
    }
}
