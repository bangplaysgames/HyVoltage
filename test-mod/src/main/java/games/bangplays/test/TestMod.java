package games.bangplays.test;

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import games.bangplays.hyvoltage.HyVoltage;
import games.bangplays.hyvoltage.api.electrical.BlockPos;
import games.bangplays.hyvoltage.api.electrical.IHVLoad;
import games.bangplays.hyvoltage.api.electrical.IHVSource;
import games.bangplays.hyvoltage.api.electrical.VoltageTier;
import games.bangplays.hyvoltage.event.HVEventRegistry;
import games.bangplays.hyvoltage.event.network.NetworkFormedEvent;
import games.bangplays.hyvoltage.impl.component.HVComponentRegistry;
import games.bangplays.test.component.TestConsumer;
import games.bangplays.test.component.TestGenerator;

/**
 * Test mod that depends on HyVoltage.
 *
 * <p>This mod tests the HyVoltage library integration by:
 * <ul>
 *   <li>Registering electrical components</li>
 *   <li>Subscribing to events</li>
 *   <li>Verifying the API is accessible during setup</li>
 * </ul>
 */
public class TestMod extends JavaPlugin {

    /**
     * Constructor - called when plugin is loaded by Hytale.
     *
     * @param init the plugin initialization context provided by the server
     */
    public TestMod(JavaPluginInit init) {
        super(init);
    }

    /**
     * Setup phase - Register our electrical components.
     *
     * <p>This runs AFTER HyVoltage.setup() so the API should be ready.</p>
     */
    @Override
    protected void setup() {
        getLogger().atInfo().log("TestMod: Setting up...");

        try {
            // Verify HyVoltage is initialized
            if (!HyVoltage.isInitialized()) {
                getLogger().atSevere().log("HyVoltage is not initialized! Cannot continue.");
                throw new IllegalStateException("HyVoltage is not initialized!");
            }

            getLogger().atInfo().log("HyVoltage is initialized");

            // Get the component registry
            HVComponentRegistry componentRegistry = HyVoltage.getComponentRegistry();
            getLogger().atInfo().log("Got component registry");

            // Get the event registry
            HVEventRegistry eventRegistry = HyVoltage.getHVEventRegistry();
            getLogger().atInfo().log("Got event registry");

            // Subscribe to network formation events
            eventRegistry.subscribe(NetworkFormedEvent.class,
                (HVEventRegistry.EventListener<NetworkFormedEvent>) this::onNetworkFormed);
            getLogger().atInfo().log("Subscribed to network events");

            // Register some test electrical components
            registerTestComponents(componentRegistry);
            getLogger().atInfo().log("Registered test components");

            getLogger().atInfo().log("TestMod setup complete!");
        } catch (Exception e) {
            getLogger().atSevere().withCause(e).log("Failed to setup TestMod");
            throw new RuntimeException("TestMod setup failed", e);
        }
    }

    /**
     * Start phase - Plugin is now enabled.
     */
    @Override
    protected void start() {
        getLogger().atInfo().log("TestMod: Starting...");
        getLogger().atInfo().log("TestMod started successfully!");
    }

    /**
     * Shutdown phase - Clean up resources.
     */
    @Override
    protected void shutdown0(boolean isReloading) {
        getLogger().atInfo().log("TestMod: Shutting down... (reloading: " + isReloading + ")");
    }

    /**
     * Handle network formation events.
     */
    private void onNetworkFormed(NetworkFormedEvent event) {
        getLogger().atInfo().log(
            "Network formed! ID: %s, Nodes: %d",
            event.getNetworkId(),
            event.getNodeCount()
        );
    }

    /**
     * Register test electrical components.
     *
     * <p>Creates sample generator and consumer components to demonstrate
     * HyVoltage integration.</p>
     */
    private void registerTestComponents(HVComponentRegistry registry) {
        getLogger().atInfo().log("Registering test electrical components...");

        // Create a test generator at position (0, 0, 0)
        BlockPos generatorPos = new BlockPos(0, 0, 0);
        TestGenerator generator = new TestGenerator(
            generatorPos,
            VoltageTier.LV,
            100 // 100 HyAmps output
        );
        registry.registerSource(generatorPos, generator);
        getLogger().atInfo().log("Registered generator at %s (LV, 100 HyAmps)", generatorPos);

        // Create a test consumer at position (1, 0, 0)
        BlockPos consumerPos = new BlockPos(1, 0, 0);
        TestConsumer consumer = new TestConsumer(
            consumerPos,
            VoltageTier.LV,
            50 // 50 HyAmps requested
        );
        registry.registerLoad(consumerPos, consumer);
        getLogger().atInfo().log("Registered consumer at %s (LV, 50 HyAmps)", consumerPos);

        getLogger().atInfo().log("Test components registered successfully!");
    }
}
