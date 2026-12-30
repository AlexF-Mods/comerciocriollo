package io.github.alexf6.comerciocriollo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ComercioCriolloConfigTest {

    @TempDir
    Path dir;

    private ComercioCriolloConfig load() {
        return ComercioCriolloConfig.loadOrCreate(dir.resolve("comerciocriollo.json"), dir.resolve("mitosyfauna.json"));
    }

    @Test
    void createsTheFileWithDefaults() {
        assertEquals(ComercioCriolloConfig.defaults(), load());
        assertTrue(Files.exists(dir.resolve("comerciocriollo.json")));
    }

    @Test
    void takesTheValuesFromTheOldModOnlyUntilItHasItsOwn() throws IOException {
        Files.writeString(dir.resolve("mitosyfauna.json"), "{\"enableGastronomiaIntegration\": false, \"pesosPerEmerald\": 20}");
        assertEquals(new ComercioCriolloConfig(false, 20), load());
        Files.writeString(dir.resolve("mitosyfauna.json"), "{}");
        assertEquals(new ComercioCriolloConfig(false, 20), load());
    }

    @Test
    void brokenFileIsBackedUpAndRegenerated() throws IOException {
        Path file = dir.resolve("comerciocriollo.json");
        Files.writeString(file, "{no es json");
        assertEquals(ComercioCriolloConfig.defaults(), load());
        assertEquals("{no es json", Files.readString(dir.resolve("comerciocriollo.json.bak")));
        assertEquals(ComercioCriolloConfig.defaults(), load());
    }

    @Test
    void outOfRangeValuesAreClamped() {
        assertEquals(64, new ComercioCriolloConfig(true, 200).pesosPerEmerald());
        assertEquals(1, new ComercioCriolloConfig(true, 0).pesosPerEmerald());
    }
}
