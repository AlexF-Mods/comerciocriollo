package io.github.alexf6.comerciocriollo.entity;

import io.github.alexf6.comerciocriollo.compat.OptionalItems;
import io.github.alexf6.comerciocriollo.craft.Handicrafts;
import io.github.alexf6.comerciocriollo.item.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Artesana wayuu: vende las artesanías exclusivas y, si están instalados, adornos e instrumentos de otros mods. */
public class ArtesanaEntity extends FolkMerchantEntity {

    public ArtesanaEntity(EntityType<? extends AbstractVillager> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected int homeRadius() {
        return STALL_HOME_RADIUS;
    }

    @Override
    protected List<OfferSpec> buildOfferSpecs() {
        List<OfferSpec> list = new ArrayList<>();
        for (Handicrafts.Handicraft craft : Handicrafts.ALL) {
            add(list, craft.pesos(), Optional.of(craft.block().asItem()), 1);
        }
        add(list, 6, OptionalItems.town("maceta_geranios"), 2);
        add(list, 10, OptionalItems.town("farol_colonial"), 2);
        add(list, 20, OptionalItems.furniture("mecedora"), 1);
        add(list, 48, OptionalItems.game("juego_rana"), 1);
        add(list, 6, OptionalItems.game("argolla"), 3);
        add(list, 12, OptionalItems.game("cometa"), 1);
        add(list, 16, OptionalItems.music("maracas"), 1);
        add(list, 18, OptionalItems.music("guacharaca"), 1);
        add(list, 24, OptionalItems.music("gaita"), 1);
        add(list, 28, OptionalItems.music("caja_vallenata"), 1);
        add(list, 48, OptionalItems.music("acordeon"), 1);
        for (String disc : List.of("champeta", "mapale", "porro", "joropo", "bambuco", "currulao")) {
            add(list, 24, OptionalItems.music("disco_" + disc), 1);
        }
        return list;
    }

    private static void add(List<OfferSpec> list, int pesos, Optional<Item> item, int count) {
        item.ifPresent(result -> list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, pesos, true, result, count, 4, 6)));
    }
}
