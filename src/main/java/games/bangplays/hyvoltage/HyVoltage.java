package games.bangplays.hyvoltage;

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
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
 * @version 0.1.0-alpha
 */
public class HyVoltage extends JavaPlugin {

    private static HyVoltage instance;

    // Core managers (initialized early for other mods)
    private HVConfigManager configManager;
    private HVEventRegistry eventRegistry;
    private HVNetworkManager networkManager;
    private HVComponentRegistry componentRegistry;
    private HVTickSystem tickSystem;

    /**
     * Constructor - called when plugin is loaded by Hytale.
     *
     * @param init the plugin initialization context provided by the server
     */
    public HyVoltage(JavaPluginInit init) {
        super(init);
        if (instance != null) {
            throw new IllegalStateException("HyVoltage is already initialized!");
        }
        instance = this;

        // Initialize logger immediately so it's available for all other initialization
        HVLogger.init(getLogger());
        HVLogger.info("HyVoltage plugin loaded...");
    }

    /**
     * Called during plugin setup phase - BEFORE other mods' setup().
     *
     * <p>This runs before start() and is where we initialize all core systems
     * so they're available when other mods try to register their components.</p>
     *
     * <p>As a library plugin, we MUST initialize early to avoid issues with
     * dependent mods trying to access our systems before they're ready.</p>
     */
    @Override
    protected void setup() {
        HVLogger.info("HyVoltage setting up...");

        try {
            HVLogger.debug("Loading configuration...");
            // Load configuration
            this.configManager = new HVConfigManager();
            configManager.load();

            // Set debug mode from config
            HVLogger.setDebugMode(configManager.getConfig().isDebugMode());
            HVLogger.debug("Configuration loaded, debug mode: " + configManager.getConfig().isDebugMode());

            HVLogger.debug("Initializing event registry...");
            // Initialize event registry
            this.eventRegistry = new HVEventRegistry();

            HVLogger.debug("Initializing network manager...");
            // Initialize network manager
            this.networkManager = new HVNetworkManager(eventRegistry);

            HVLogger.debug("Initializing component registry...");
            // Initialize component registry (public API for mods)
            // This is the primary entry point that other mods will use
            this.componentRegistry = new HVComponentRegistry(networkManager);

            HVLogger.info("HyVoltage setup complete - API ready for mod integration");
        } catch (Exception e) {
            HVLogger.error("Failed to setup HyVoltage", e);
            throw new RuntimeException("HyVoltage setup failed", e);
        }
    }

    /**
     * Called when plugin is enabled.
     *
     * <p>This is where we start the tick system and begin active simulation.</p>
     */
    @Override
    protected void start() {
        HVLogger.info("HyVoltage starting...");

        try {
            HVLogger.debug("Initializing tick system...");
            // Initialize tick system (started during start phase, not setup)
            this.tickSystem = new HVTickSystem(networkManager, eventRegistry, configManager);
            HVLogger.debug("Tick system initialized");

            HVLogger.info("HyVoltage started successfully!");
            HVLogger.info("Power network simulation is now active.");
        } catch (Exception e) {
            HVLogger.error("Failed to start HyVoltage", e);
            throw new RuntimeException("HyVoltage start failed", e);
        }
    }

    /**
     * Called when plugin is disabled.
     *
     * <p>This is where we clean up all resources and shutdown systems gracefully.</p>
     */
    @Override
    protected void shutdown0(boolean isReloading) {
        HVLogger.info("HyVoltage disabling... (reloading: " + isReloading + ")");

        try {
            // Shutdown tick system
            if (tickSystem != null) {
                HVLogger.debug("Shutting down tick system...");
                tickSystem.shutdown();
            }

            // Shutdown network manager
            if (networkManager != null) {
                HVLogger.debug("Shutting down network manager...");
                networkManager.shutdown();
            }

            // Clear event registry
            if (eventRegistry != null) {
                HVLogger.debug("Shutting down event registry...");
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
     * HyVoltage.getHVEventRegistry().subscribe(NetworkFormedEvent.class, event -> {
     *     // Handle network formation
     * });
     * }</pre>
     *
     * @return the HyVoltage event registry
     * @throws IllegalStateException if HyVoltage is not enabled
     */
    public static HVEventRegistry getHVEventRegistry() {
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
     * Check if HyVoltage is initialized.
     *
     * @return true if HyVoltage is initialized
     */
    public static boolean isInitialized() {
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
