package games.bangplays.hyvoltage.impl.component;

import games.bangplays.hyvoltage.api.electrical.*;
import games.bangplays.hyvoltage.impl.network.HVNetworkManager;
import games.bangplays.hyvoltage.util.HVLogger;

import java.util.UUID;

/**
 * Registration point for mods to integrate their blocks with HyVoltage.
 *
 * <p>Mods call these methods when their blocks are placed/removed to
 * register them as part of the power network.</p>
 *
 * <p>Usage example:</p>
 * <pre>{@code
 * // When a generator block is placed
 * MyGenerator generator = new MyGenerator(...);
 * HyVoltage.getComponentRegistry().registerSource(blockPos, generator);
 *
 * // When a block is broken
 * HyVoltage.getComponentRegistry().unregisterNode(blockPos);
 * }</pre>
 */
public class HVComponentRegistry {

    private final HVNetworkManager networkManager;
    private boolean shutdown;

    public HVComponentRegistry(HVNetworkManager networkManager) {
        this.networkManager = networkManager;
        this.shutdown = false;

        HVLogger.info("ComponentRegistry initialized - ready for mods to register components");
    }

    /**
     * Register a power source (generator).
     *
     * @param position Block position
     * @param source Source implementation
     * @throws IllegalStateException if registry is shutdown
     */
    public void registerSource(BlockPos position, IHVSource source) {
        checkNotShutdown();
        networkManager.registerNode(source);

        if (HVLogger.isDebugMode()) {
            HVLogger.debug("Registered source at " + position);
        }
    }

    /**
     * Register a power consumer (machine).
     *
     * @param position Block position
     * @param load Load implementation
     * @throws IllegalStateException if registry is shutdown
     */
    public void registerLoad(BlockPos position, IHVLoad load) {
        checkNotShutdown();
        networkManager.registerNode(load);

        if (HVLogger.isDebugMode()) {
            HVLogger.debug("Registered load at " + position);
        }
    }

    /**
     * Register a storage device (battery).
     *
     * @param position Block position
     * @param storage Storage implementation
     * @throws IllegalStateException if registry is shutdown
     */
    public void registerStorage(BlockPos position, IHVStorage storage) {
        checkNotShutdown();
        networkManager.registerNode(storage);

        if (HVLogger.isDebugMode()) {
            HVLogger.debug("Registered storage at " + position);
        }
    }

    /**
     * Register a cable/connector.
     *
     * @param position Block position
     * @param connector Connector implementation
     * @throws IllegalStateException if registry is shutdown
     */
    public void registerConnector(BlockPos position, IHVConnector connector) {
        checkNotShutdown();
        networkManager.registerNode(connector);

        if (HVLogger.isDebugMode()) {
            HVLogger.debug("Registered connector at " + position);
        }
    }

    /**
     * Unregister a node at a specific position.
     *
     * Called when a block is broken/removed.
     *
     * @param position Block position
     * @throws IllegalStateException if registry is shutdown
     */
    public void unregisterNode(BlockPos position) {
        checkNotShutdown();
        networkManager.unregisterNodeAt(position);

        if (HVLogger.isDebugMode()) {
            HVLogger.debug("Unregistered node at " + position);
        }
    }

    /**
     * Unregister a node by ID.
     *
     * @param nodeId Node ID
     * @throws IllegalStateException if registry is shutdown
     */
    public void unregisterNode(UUID nodeId) {
        checkNotShutdown();
        networkManager.unregisterNode(nodeId);

        if (HVLogger.isDebugMode()) {
            HVLogger.debug("Unregistered node: " + nodeId);
        }
    }

    /**
     * Shutdown the component registry.
     *
     * <p>After shutdown, no new components can be registered.</p>
     */
    public void shutdown() {
        if (shutdown) {
            return;
        }

        HVLogger.info("Shutting down ComponentRegistry...");
        shutdown = true;
        HVLogger.info("ComponentRegistry shutdown complete");
    }

    /**
     * Check if registry is shutdown.
     *
     * @return true if shutdown
     */
    public boolean isShutdown() {
        return shutdown;
    }

    /**
     * Verify registry is not shutdown.
     */
    private void checkNotShutdown() {
        if (shutdown) {
            throw new IllegalStateException("ComponentRegistry is shutdown");
        }
    }
}
