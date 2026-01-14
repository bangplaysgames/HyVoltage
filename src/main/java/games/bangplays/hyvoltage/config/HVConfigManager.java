package games.bangplays.hyvoltage.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import games.bangplays.hyvoltage.util.HVLogger;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Configuration manager for HyVoltage.
 *
 * <p>HyVoltage itself has minimal configuration (e.g., debug mode).
 * Voltage tiers and network parameters are managed through the API by mods that use HyVoltage.</p>
 */
public class HVConfigManager {

    private static final String CONFIG_FILE = "config.json";
    private final Gson gson;
    private HVConfig config;

    /**
     * Create a new configuration manager.
     */
    public HVConfigManager() {
        // Create Gson instance with pretty printing for saving
        this.gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();

        // Initialize with default configuration
        this.config = createDefaultConfig();
    }

    /**
     * Load configuration from config.json.
     *
     * <p>If the file doesn't exist or is invalid, default configuration will be used.</p>
     */
    public void load() {
        Path configPath = Paths.get(CONFIG_FILE);

        if (!Files.exists(configPath)) {
            HVLogger.info("Configuration file not found: " + CONFIG_FILE + ", using defaults");
            HVLogger.info("To enable debug mode, create a " + CONFIG_FILE + " with {\"debugMode\": true}");
            return;
        }

        try (Reader reader = Files.newBufferedReader(configPath)) {
            HVConfig loadedConfig = gson.fromJson(reader, HVConfig.class);

            if (loadedConfig == null) {
                HVLogger.warn("Configuration file is empty, using defaults");
                return;
            }

            // Copy the debug mode setting (the only HyVoltage-specific setting)
            config.setDebugMode(loadedConfig.isDebugMode());

            HVLogger.info("Configuration loaded successfully from " + CONFIG_FILE);
            if (config.isDebugMode()) {
                HVLogger.info("Debug mode enabled");
            }
        } catch (IOException e) {
            HVLogger.error("Failed to read configuration file, using defaults", e);
        } catch (Exception e) {
            HVLogger.error("Failed to parse configuration file, using defaults", e);
        }
    }

    /**
     * Save current configuration to config.json.
     *
     * <p>This can be used to create a default configuration file for users to customize.</p>
     */
    public void save() {
        Path configPath = Paths.get(CONFIG_FILE);

        try {
            String json = gson.toJson(config);
            Files.writeString(configPath, json);
            HVLogger.info("Configuration saved to " + CONFIG_FILE);
        } catch (IOException e) {
            HVLogger.error("Failed to save configuration file", e);
        }
    }

    /**
     * Get the current configuration.
     *
     * @return the configuration
     */
    public HVConfig getConfig() {
        return config;
    }

    /**
     * Reload configuration from file.
     *
     * <p>This will discard any in-memory configuration changes.</p>
     */
    public void reload() {
        HVLogger.info("Reloading configuration...");
        load();
    }

    /**
     * Create default configuration.
     *
     * @return default configuration with sensible values
     */
    private HVConfig createDefaultConfig() {
        HVConfig defaultConfig = new HVConfig();

        // Default: debug mode off
        defaultConfig.setDebugMode(false);

        // Note: Voltage tiers and network simulation parameters are NOT configured here.
        // They are managed through the API by mods that use HyVoltage.
        // Mods should register voltage tiers and configure network behavior through
        // the HyVoltage API.

        return defaultConfig;
    }
}
