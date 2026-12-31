package io.github.alexf6.comerciocriollo;

import io.github.alexf6.comerciocriollo.bank.Bank;
import io.github.alexf6.comerciocriollo.craft.Handicrafts;
import io.github.alexf6.comerciocriollo.entity.ModEntities;
import io.github.alexf6.comerciocriollo.entity.ModSpawns;
import io.github.alexf6.comerciocriollo.item.ModItems;
import io.github.alexf6.comerciocriollo.job.Delivery;
import io.github.alexf6.comerciocriollo.job.JobBlocks;
import io.github.alexf6.comerciocriollo.item.ModPlayerEffects;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Punto de entrada: pesos, comerciantes y prendas de comercio. */
public class ComercioCriolloMod implements ModInitializer {

    public static final String MOD_ID = "comerciocriollo";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ComercioCriolloConfig.load();
        Delivery.init();
        JobBlocks.init();
        Bank.init();
        Handicrafts.init();
        ModEntities.init();
        ModItems.init();
        ModSpawns.init();
        ModPlayerEffects.init();
        ModLootModifiers.init();
        LegacyIds.init();
        LOGGER.info("Comercio Criollo inicializado correctamente.");
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
