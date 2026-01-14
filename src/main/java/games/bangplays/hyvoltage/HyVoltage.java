package games.bangplays.hyvoltage;

import games.bangplays.hyvoltage.config.HVConfigManager;
import games.bangplays.hyvoltage.event.HVEventRegistry;
import games.bangplays.hyvoltage.impl.component.HVComponentRegistry;
import games.bangplays.hyvoltage.impl.network.HVNetworkManager;
import games.bangplays.hyvoltage.tick.HVTickSystem;
import games.bangplays.hyvoltage.util.HVLogger;

/**
 * HyVoltage - A unified electrical power system API for Hytale mods.
 *
 * <p>This is a library plugin that provides:</p>
 * <ul>
 *   <li>Electrical abstractions (voltage, current, energy)</li>
 *   <li>Network simulation rules</li>
 *   <li>Failure and protection semantics</li>
 *   <li>A stable API for consuming mods</li>
 * </ul>
 *
 * <p><b>IMPORTANT:</b> This plugin does NOT provide blocks, items, or gameplay content.
 * It is a framework library for other mods to build upon.</p>
 *
 * <h2>Integration for Consuming Mods</h2>
 * <p>Mods that want to use HyVoltage should:</p>
 * <ol>
 *   <li>Implement the appropriate electrical interfaces ({@link games.bangplays.hyvoltage.api.electrical.IHVSource},
 *       {@link games.bangplays.hyvoltage.api.electrical.IHVLoad}, etc.)</li>
 *   <li>Register their blocks with {@link HVComponentRegistry}</li>
 *   <li>Subscribe to events via {@link HVEventRegistry}</li>
 * </ol>
 *
 * @author Banggugyangu
 * @version 1.0.0
 */
public class HyVoltage {

    private static HyVoltage instance;

    // Core managers (initialized in setup)
    private HVConfigManager configManager;
    private HVEventRegistry eventRegistry;
    private HVNetworkManager networkManager;
    private HVComponentRegistry componentRegistry;
    private HVTickSystem tickSystem;

    /**
     * Constructor - called when plugin is loaded by Hytale.
     */
    public HyVoltage() {
        if (instance != null) {
            throw new IllegalStateException("HyVoltage is already initialized!");
        }
        instance = this;
        HVLogger.info("HyVoltage plugin loaded...");
    }

    /**
     * Called when plugin is enabled.
     *
     * <p>This is where we initialize all core systems and register with the game.</p>
     */
    public void onEnable() {
        HVLogger.info("HyVoltage enabling...");

        try {
            // Load configuration
            this.configManager = new HVConfigManager();
            configManager.load();

            // Set debug mode from config
            HVLogger.setDebugMode(configManager.getConfig().isDebugMode());

            // Initialize event registry
            this.eventRegistry = new HVEventRegistry();

            // Initialize network manager
            this.networkManager = new HVNetworkManager(eventRegistry);

            // Initialize component registry (public API for mods)
            this.componentRegistry = new HVComponentRegistry(networkManager);

            // Initialize tick system
            this.tickSystem = new HVTickSystem(networkManager, eventRegistry, configManager);

            HVLogger.info("HyVoltage enabled successfully!");
            HVLogger.info("HyVoltage is ready for mods to register electrical components.");
        } catch (Exception e) {
            HVLogger.error("Failed to enable HyVoltage", e);
            throw new RuntimeException("HyVoltage initialization failed", e);
        }
    }

    /**
     * Called when plugin is disabled.
     *
     * <p>This is where we clean up all resources and shutdown systems gracefully.</p>
     */
    public void onDisable() {
        HVLogger.info("HyVoltage disabling...");

        try {
            // Shutdown tick system
            if (tickSystem != null) {
                tickSystem.shutdown();
            }

            // Shutdown network manager
            if (networkManager != null) {
                networkManager.shutdown();
            }

            // Clear event registry
            if (eventRegistry != null) {
                eventRegistry.shutdown();
            }

            HVLogger.info("HyVoltage disabled.");
        } catch (Exception e) {
            HVLogger.error("Error during HyVoltage shutdown", e);
        }
    }

    // ===== Public API Accessors for Consuming Mods =====

    /**
     * Get the HyVoltage plugin instance.
     *
     * @return the HyVoltage instance
     * @throws IllegalStateException if HyVoltage is not enabled
     */
    public static HyVoltage getInstance() {
        if (instance == null) {
            throw new IllegalStateException("HyVoltage is not enabled!");
        }
        return instance;
    }

    /**
     * Get the component registry for registering electrical nodes.
     *
     * <p>Mods use this to register their blocks as part of the power network.</p>
     *
     * <p>Usage example:</p>
     * <pre>{@code
     * HyVoltage.getComponentRegistry().registerSource(position, new MyGenerator());
     * HyVoltage.getComponentRegistry().registerLoad(position, new MyMachine());
     * }</pre>
     *
     * @return the component registry
     * @throws IllegalStateException if HyVoltage is not enabled
     */
    public static HVComponentRegistry getComponentRegistry() {
        checkEnabled();
        return instance.componentRegistry;
    }

    /**
     * Get the event registry for subscribing to power events.
     *
     * <p>Mods use this to listen for network changes, failures, etc.</p>
     *
     * <p>Usage example:</p>
     * <pre>{@code
     * HyVoltage.getEventRegistry().subscribe(NetworkFormedEvent.class, event -> {
     *     // Handle network formation
     * });
     * }</pre>
     *
     * @return the event registry
     * @throws IllegalStateException if HyVoltage is not enabled
     */
    public static HVEventRegistry getEventRegistry() {
        checkEnabled();
        return instance.eventRegistry;
    }

    /**
     * Get the network manager for querying network state.
     *
     * <p>Mods use this to query power networks for UI/debugging.</p>
     *
     * <p>Usage example:</p>
     * <pre>{@code
     * HyVoltage.getNetworkManager().getNetworkAt(position).ifPresent(network -> {
     *     int voltage = network.getNetworkVoltage();
     *     boolean stable = network.isStable();
     * });
     * }</pre>
     *
     * @return the network manager
     * @throws IllegalStateException if HyVoltage is not enabled
     */
    public static HVNetworkManager getNetworkManager() {
        checkEnabled();
        return instance.networkManager;
    }

    /**
     * Get the configuration manager.
     *
     * <p>Mods can use this to check HyVoltage configuration settings.</p>
     *
     * @return the configuration manager
     * @throws IllegalStateException if HyVoltage is not enabled
     */
    public static HVConfigManager getConfigManager() {
        checkEnabled();
        return instance.configManager;
    }

    /**
     * Check if HyVoltage is enabled.
     *
     * @return true if HyVoltage is enabled
     */
    public static boolean isEnabled() {
        return instance != null;
    }

    /**
     * Internal helper to verify HyVoltage is enabled before providing access to systems.
     */
    private static void checkEnabled() {
        if (instance == null) {
            throw new IllegalStateException("HyVoltage is not enabled! " +
                "Ensure HyVoltage is loaded before calling this method.");
        }
    }
}
