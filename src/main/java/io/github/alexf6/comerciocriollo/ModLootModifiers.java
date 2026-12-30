package io.github.alexf6.comerciocriollo;

import io.github.alexf6.comerciocriollo.item.ModItems;
import java.util.Map;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/** Hace que los mitos de {@code mitosyfauna}, si está instalado, suelten pesos además de su reliquia. */
final class ModLootModifiers {

    private record PesoDrop(int min, int max) {
    }

    private static final Map<ResourceKey<LootTable>, PesoDrop> MYTH_DROPS = Map.of(
            myth("mohan"), new PesoDrop(6, 12),
            myth("patasola"), new PesoDrop(6, 12),
            myth("llorona"), new PesoDrop(6, 12),
            myth("sombreron"), new PesoDrop(8, 16),
            myth("madremonte"), new PesoDrop(8, 16),
            myth("silbon"), new PesoDrop(6, 12),
            myth("candileja"), new PesoDrop(6, 12),
            myth("hombre_caiman"), new PesoDrop(8, 16)
    );

    private ModLootModifiers() {
    }

    static void init() {
        LootTableEvents.MODIFY.register((key, table, source, registries) -> {
            PesoDrop drop = MYTH_DROPS.get(key);
            if (drop == null || !source.isBuiltin()) {
                return;
            }
            table.withPool(LootPool.lootPool()
                    .setRolls(ContextIntProviders.exactly(1))
                    .add(LootItem.lootTableItem(ModItems.PESO_COLOMBIANO)
                            .apply(SetItemCountFunction.setCount(ContextIntProviders.between(drop.min(), drop.max())))));
        });
    }

    private static ResourceKey<LootTable> myth(String name) {
        return ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath("mitosyfauna", "entities/" + name));
    }
}
