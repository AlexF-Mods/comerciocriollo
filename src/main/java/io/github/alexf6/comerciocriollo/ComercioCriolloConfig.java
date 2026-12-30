package io.github.alexf6.comerciocriollo;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Configuración de {@code comerciocriollo} ({@code config/comerciocriollo.json}). Los valores fuera de rango se corrigen al construirla.
 * <p>
 * Estas opciones vivían en {@code config/mitosyfauna.json}: una clave que falte aquí toma el valor que tuviera allí.
 */
public record ComercioCriolloConfig(boolean enableGastronomiaIntegration, int pesosPerEmerald) {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "comerciocriollo.json";
    private static final String LEGACY_FILE_NAME = "mitosyfauna.json";

    public ComercioCriolloConfig {
        pesosPerEmerald = Math.clamp(pesosPerEmerald, 1, 64);
    }

    public static ComercioCriolloConfig defaults() {
        return new ComercioCriolloConfig(true, 16);
    }

    public static ComercioCriolloConfig get() {
        return Holder.instance;
    }

    public static void load() {
        Path dir = FabricLoader.getInstance().getConfigDir();
        Holder.instance = loadOrCreate(dir.resolve(FILE_NAME), dir.resolve(LEGACY_FILE_NAME));
    }

    /** Lee {@code path} y lo reescribe saneado. Si está dañado, lo guarda como {@code .bak} y lo regenera. */
    static ComercioCriolloConfig loadOrCreate(Path path, Path legacyPath) {
        ComercioCriolloConfig config = defaults();
        try {
            config = read(legacyPath, config);
        } catch (IOException | JsonParseException e) {
            ComercioCriolloMod.LOGGER.warn("No se pudo leer {}; no se migran sus valores.", legacyPath, e);
        }
        try {
            config = read(path, config);
        } catch (IOException | JsonParseException e) {
            ComercioCriolloMod.LOGGER.warn("Configuración dañada en {}; se guarda como .bak y se regenera.", path, e);
            backup(path);
        }
        write(path, config);
        return config;
    }

    private static ComercioCriolloConfig read(Path path, ComercioCriolloConfig fallback) throws IOException {
        if (!Files.exists(path)) {
            return fallback;
        }
        try (Reader reader = Files.newBufferedReader(path)) {
            Raw raw = GSON.fromJson(reader, Raw.class);
            return raw == null ? fallback : raw.over(fallback);
        }
    }

    private static void backup(Path path) {
        try {
            Files.copy(path, path.resolveSibling(path.getFileName() + ".bak"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            ComercioCriolloMod.LOGGER.warn("No se pudo respaldar {}", path, e);
        }
    }

    private static void write(Path path, ComercioCriolloConfig config) {
        try {
            Files.createDirectories(path.toAbsolutePath().getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException e) {
            ComercioCriolloMod.LOGGER.warn("No se pudo guardar {}", path, e);
        }
    }

    private static final class Holder {
        private static volatile ComercioCriolloConfig instance = defaults();
    }

    /** Claves tal como vienen en el JSON; {@code null} si faltan. */
    private static final class Raw {
        Boolean enableGastronomiaIntegration;
        Integer pesosPerEmerald;

        ComercioCriolloConfig over(ComercioCriolloConfig base) {
            return new ComercioCriolloConfig(
                    enableGastronomiaIntegration != null ? enableGastronomiaIntegration : base.enableGastronomiaIntegration,
                    pesosPerEmerald != null ? pesosPerEmerald : base.pesosPerEmerald);
        }
    }
}
