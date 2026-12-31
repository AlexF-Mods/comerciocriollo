package io.github.alexf6.comerciocriollo.item;

import io.github.alexf6.comerciocriollo.ComercioCriolloMod;
import io.github.alexf6.comerciocriollo.bank.Bank;
import io.github.alexf6.comerciocriollo.craft.Handicrafts;
import io.github.alexf6.comerciocriollo.entity.ModEntities;
import io.github.alexf6.comerciocriollo.job.CrateItem;
import io.github.alexf6.comerciocriollo.job.DeliveryItem;
import io.github.alexf6.comerciocriollo.job.JobBlocks;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

/** Registro del peso, las prendas de comercio y los huevos generadores de los comerciantes. */
public final class ModItems {

    private static final ResourceKey<EquipmentAsset> RUANA_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, ComercioCriolloMod.id("ruana"));

    // Materiales de fauna
    public static final Item PESO_COLOMBIANO = registerSimple("peso_colombiano");

    // Encargos
    public static final Item TABLERO_ENCARGOS = register(
            "tablero_encargos", props -> new BlockItem(JobBlocks.BOARD, props.useBlockDescriptionPrefix()));
    public static final Item CAJERO_AUTOMATICO = register(
            "cajero_automatico", props -> new BlockItem(Bank.ATM, props.useBlockDescriptionPrefix()));
    /** Solo sale de un tablero, que le pone su origen; por eso no está en las pestañas creativas. */
    public static final Item PAQUETE = register("paquete", props -> new DeliveryItem(props.stacksTo(1)));
    /** Tiquete de un viajero; como el paquete, solo sale de un tablero. */
    public static final Item TIQUETE = register("tiquete", props -> new DeliveryItem(props.stacksTo(1)));

    /** Guacal de carga; como el paquete, solo sale de un tablero. */
    public static final Item GUACAL = register("guacal", props -> new CrateItem(props.stacksTo(1)));

    // Prendas culturales equipables
    public static final Item SOMBRERO_VUELTIAO = registerEquippable(
            "sombrero_vueltiao", EquipmentSlot.HEAD, null, 220);
    public static final Item RUANA = registerEquippable(
            "ruana", EquipmentSlot.CHEST, RUANA_ASSET, 320);

    // Huevos generadores
    public static final Item TENDERO_SPAWN_EGG = registerSpawnEgg("tendero_spawn_egg", ModEntities.TENDERO);
    public static final Item VENDEDOR_AMBULANTE_SPAWN_EGG =
            registerSpawnEgg("vendedor_ambulante_spawn_egg", ModEntities.VENDEDOR_AMBULANTE);
    public static final Item MECANICO_SPAWN_EGG = registerSpawnEgg("mecanico_spawn_egg", ModEntities.MECANICO);
    public static final Item PANADERA_SPAWN_EGG = registerSpawnEgg("panadera_spawn_egg", ModEntities.PANADERA);
    public static final Item PESCADOR_SPAWN_EGG = registerSpawnEgg("pescador_spawn_egg", ModEntities.PESCADOR);
    public static final Item ARTESANA_SPAWN_EGG = registerSpawnEgg("artesana_spawn_egg", ModEntities.ARTESANA);

    public static final ResourceKey<CreativeModeTab> TAB_KEY = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            ComercioCriolloMod.id("comerciocriollo")
    );

    private static final List<Item> MATERIAL_ITEMS = List.of(
            PESO_COLOMBIANO
    );
    private static final List<Item> BLOCK_ITEMS = Stream.concat(
            Stream.of(TABLERO_ENCARGOS, CAJERO_AUTOMATICO),
            Handicrafts.ALL.stream().map(craft -> register(
                    craft.id(), props -> new BlockItem(craft.block(), props.useBlockDescriptionPrefix())))
    ).toList();
    private static final List<Item> GEAR_ITEMS = List.of(
            SOMBRERO_VUELTIAO,
            RUANA
    );
    private static final List<Item> SPAWN_EGG_ITEMS = List.of(
            TENDERO_SPAWN_EGG,
            VENDEDOR_AMBULANTE_SPAWN_EGG,
            MECANICO_SPAWN_EGG,
            PANADERA_SPAWN_EGG,
            PESCADOR_SPAWN_EGG,
            ARTESANA_SPAWN_EGG
    );
    private static final List<Item> ALL_ITEMS = Stream.of(MATERIAL_ITEMS, BLOCK_ITEMS, GEAR_ITEMS, SPAWN_EGG_ITEMS)
            .flatMap(List::stream)
            .toList();

    private ModItems() {
    }

    private static Item registerSimple(String name) {
        return register(name, p -> new FolkLoreItem(p, "item.comerciocriollo." + name + ".desc"));
    }

    /** Con {@code assetKey} nulo, vanilla dibuja en la cabeza el modelo del propio ítem. */
    private static Item registerEquippable(
            String name,
            EquipmentSlot slot,
            ResourceKey<EquipmentAsset> assetKey,
            int durability
    ) {
        Equippable.Builder equippable = Equippable.builder(slot).setEquipSound(SoundEvents.ARMOR_EQUIP_LEATHER);
        if (assetKey != null) {
            equippable.setAsset(assetKey);
        }
        return register(name, props -> new FolkLoreItem(
                props.stacksTo(1)
                        .durability(durability)
                        .component(DataComponents.EQUIPPABLE, equippable.build()),
                "item.comerciocriollo." + name + ".desc"
        ));
    }

    private static Item registerSpawnEgg(String name, EntityType<? extends Mob> entityType) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ComercioCriolloMod.id(name));
        return Registry.register(
                BuiltInRegistries.ITEM,
                key,
                new SpawnEggItem(new Item.Properties().spawnEgg(entityType).setId(key))
        );
    }

    private static Item register(String name, Function<Item.Properties, Item> factory) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ComercioCriolloMod.id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(new Item.Properties().setId(key)));
    }

    public static void init() {
        Registry.register(
                BuiltInRegistries.CREATIVE_MODE_TAB,
                TAB_KEY,
                FabricCreativeModeTab.builder()
                        .icon(() -> new ItemStack(SOMBRERO_VUELTIAO))
                        .title(Component.translatable("itemGroup.comerciocriollo.comerciocriollo"))
                        .displayItems((params, output) -> ALL_ITEMS.forEach(output::accept))
                        .build()
        );

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS)
                .register(tab -> MATERIAL_ITEMS.forEach(tab::accept));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                .register(tab -> BLOCK_ITEMS.forEach(tab::accept));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT)
                .register(tab -> GEAR_ITEMS.forEach(tab::accept));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS)
                .register(tab -> SPAWN_EGG_ITEMS.forEach(tab::accept));
    }
}
