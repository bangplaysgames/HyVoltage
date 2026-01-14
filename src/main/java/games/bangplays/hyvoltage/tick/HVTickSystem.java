package games.bangplays.hyvoltage.tick;

import games.bangplays.hyvoltage.api.network.IHVNetwork;
import games.bangplays.hyvoltage.api.electrical.IHVLoad;
import games.bangplays.hyvoltage.api.electrical.IHVSource;
import games.bangplays.hyvoltage.api.electrical.IHVConnector;
import games.bangplays.hyvoltage.config.HVConfigManager;
import games.bangplays.hyvoltage.event.HVEventRegistry;
import games.bangplays.hyvoltage.impl.network.HVNetworkManager;
import games.bangplays.hyvoltage.impl.simulation.FailureDetector;
import games.bangplays.hyvoltage.impl.simulation.LossCalculator;
import games.bangplays.hyvoltage.impl.simulation.PowerAllocator;
import games.bangplays.hyvoltage.util.HVLogger;

/**
 * Tick system for per-tick power network simulation.
 *
 * <p>Orchestrates the entire power simulation cycle each tick.</p>
 */
public class HVTickSystem {

    private final HVNetworkManager networkManager;
    private final HVEventRegistry eventRegistry;
    private final HVConfigManager configManager;
    private final PowerAllocator powerAllocator;
    private final LossCalculator lossCalculator;
    private final FailureDetector failureDetector;
    private int tickCounter;
    private boolean shutdown;

    public HVTickSystem(HVNetworkManager networkManager, HVEventRegistry eventRegistry, HVConfigManager configManager) {
        this.networkManager = networkManager;
        this.eventRegistry = eventRegistry;
        this.configManager = configManager;
        this.powerAllocator = new PowerAllocator();
        this.lossCalculator = new LossCalculator();
        this.failureDetector = new FailureDetector(eventRegistry);
        this.tickCounter = 0;
        this.shutdown = false;

        HVLogger.info("TickSystem initialized");
    }

    /**
     * Called every game tick to run power simulation.
     */
    public void onTick() {
        if (shutdown) {
            return;
        }

        tickCounter++;

        // Rebuild topology if needed
        networkManager.rebuildTopology();

        // Simulate each network
        for (IHVNetwork network : networkManager.getAllNetworks()) {
            try {
                simulateNetwork(network);
            } catch (Exception e) {
                HVLogger.error("Error simulating network: " + network.getNetworkId(), e);
            }
        }

        if (HVLogger.isDebugMode() && tickCounter % 100 == 0) {
            HVLogger.debug("Tick " + tickCounter + " - Networks: " + networkManager.getNetworkCount() +
                ", Nodes: " + networkManager.getRegisteredNodeCount());
        }
    }

    /**
     * Simulate a single network.
     */
    private void simulateNetwork(IHVNetwork network) {
        // 1. Allocate power
        PowerAllocator.AllocationResult allocation = powerAllocator.allocate(network);

        // 2. Apply distance loss
        java.util.Map<IHVLoad, Integer> delivered = lossCalculator.applyDistanceLoss(network, allocation.getAllocations());

        // 3. Detect failures
        failureDetector.detectFailures(network);

        // 4. Deliver power to loads
        for (java.util.Map.Entry<IHVLoad, Integer> entry : delivered.entrySet()) {
            IHVLoad load = entry.getKey();
            int current = entry.getValue();

            if (current < load.getRequestedCurrent()) {
                load.onBrownout();
            }

            load.onCurrentReceived(current);
        }

        // 5. Notify sources of accepted current
        for (IHVSource source : network.getSources()) {
            int accepted = calculateAcceptedCurrent(source, allocation.getAllocations());
            source.onCurrentAccepted(accepted);
        }

        // 6. Update network stability
        boolean stable = allocation.isFullySatisfied() && !hasFailures(network);
        ((games.bangplays.hyvoltage.impl.network.HVNetwork) network).setStable(stable);
    }

    /**
     * Calculate current accepted by a source.
     *
     * <p>Sums up the allocated current for all loads that are reachable from this source.</p>
     */
    private int calculateAcceptedCurrent(IHVSource source, java.util.Map<IHVLoad, Integer> allocations) {
        // Find the network this source belongs to
        IHVNetwork sourceNetwork = null;
        for (IHVNetwork network : networkManager.getAllNetworks()) {
            if (network.getSources().contains(source)) {
                sourceNetwork = network;
                break;
            }
        }

        if (sourceNetwork == null) {
            return 0;
        }

        // Get the graph for path finding
        games.bangplays.hyvoltage.impl.network.topology.NetworkGraph graph =
            ((games.bangplays.hyvoltage.impl.network.HVNetwork) sourceNetwork).getGraph();

        int totalAccepted = 0;

        // Sum allocations for loads reachable from this source
        for (java.util.Map.Entry<IHVLoad, Integer> entry : allocations.entrySet()) {
            IHVLoad load = entry.getKey();
            java.util.List<java.util.UUID> path = graph.findShortestPath(
                source.getNodeId(),
                load.getNodeId()
            );

            // If a path exists, this source contributes to this load
            if (path != null && !path.isEmpty()) {
                totalAccepted += entry.getValue();
            }
        }

        return totalAccepted;
    }

    /**
     * Check if network has any failures.
     */
    private boolean hasFailures(IHVNetwork network) {
        for (IHVConnector connector : network.getConnectors()) {
            if (connector.isOvervoltage() || connector.isOvercurrent()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get the current tick counter.
     */
    public int getTickCounter() {
        return tickCounter;
    }

    /**
     * Reset the tick counter.
     */
    public void resetTickCounter() {
        this.tickCounter = 0;
        if (HVLogger.isDebugMode()) {
            HVLogger.debug("Tick counter reset");
        }
    }

    /**
     * Shutdown the tick system.
     */
    public void shutdown() {
        if (shutdown) {
            return;
        }

        HVLogger.info("Shutting down TickSystem (ran for " + tickCounter + " ticks)...");
        shutdown = true;
        HVLogger.info("TickSystem shutdown complete");
    }

    /**
     * Check if tick system is shutdown.
     */
    public boolean isShutdown() {
        return shutdown;
    }
}
