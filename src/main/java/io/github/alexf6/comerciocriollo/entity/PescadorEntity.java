package io.github.alexf6.comerciocriollo.entity;

import io.github.alexf6.comerciocriollo.item.ModItems;
import java.util.List;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * Pescador del caserío y de las playas: compra pescado y vende cosas del agua. No vende botes ni nada que los aldeanos
 * compren más caro, para que no se pueda revender con ganancia.
 */
public class PescadorEntity extends FolkMerchantEntity {

    public PescadorEntity(EntityType<? extends AbstractVillager> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected int homeRadius() {
        return STALL_HOME_RADIUS;
    }

    @Override
    protected List<OfferSpec> buildOfferSpecs() {
        return List.of(
                new OfferSpec(Items.COD, 8, false, ModItems.PESO_COLOMBIANO, 6, 16, 2),
                new OfferSpec(Items.TROPICAL_FISH, 1, false, ModItems.PESO_COLOMBIANO, 5, 12, 3),
                new OfferSpec(Items.PUFFERFISH, 1, false, ModItems.PESO_COLOMBIANO, 4, 12, 3),
                new OfferSpec(ModItems.PESO_COLOMBIANO, 6, true, Items.LILY_PAD, 4, 12, 2),
                new OfferSpec(ModItems.PESO_COLOMBIANO, 6, true, Items.SEA_PICKLE, 4, 12, 2),
                new OfferSpec(ModItems.PESO_COLOMBIANO, 14, true, Items.TROPICAL_FISH_BUCKET, 1, 4, 3),
                new OfferSpec(ModItems.PESO_COLOMBIANO, 14, true, Items.TURTLE_SCUTE, 1, 5, 4),
                new OfferSpec(ModItems.PESO_COLOMBIANO, 40, true, Items.NAUTILUS_SHELL, 1, 2, 8));
    }
}
