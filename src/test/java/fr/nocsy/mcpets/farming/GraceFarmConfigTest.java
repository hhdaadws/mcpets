package fr.nocsy.mcpets.farming;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GraceFarmConfigTest {

    private static final Path CONFIG = Path.of("plugins", "MCPets", "Farm", "grace.yml");

    @AfterEach
    void cleanup() throws IOException {
        Files.deleteIfExists(CONFIG);
        Files.deleteIfExists(CONFIG.getParent());
        Files.deleteIfExists(CONFIG.getParent().getParent());
        Files.deleteIfExists(CONFIG.getParent().getParent().getParent());
    }

    @Test
    void initWritesDefaultsWhenConfigFileIsEmpty() throws IOException {
        Files.createDirectories(CONFIG.getParent());
        Files.writeString(CONFIG, "");

        GraceFarmConfig.getInstance().init();

        assertTrue(GraceFarmConfig.getInstance().isEnabled());
        assertTrue(Files.exists(CONFIG));
        assertFalse(Files.readString(CONFIG).isBlank());
    }
}
