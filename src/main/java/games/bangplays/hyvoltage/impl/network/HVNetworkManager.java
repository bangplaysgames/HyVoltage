package games.bangplays.hyvoltage.impl.network;

import games.bangplays.hyvoltage.api.electrical.BlockPos;
import games.bangplays.hyvoltage.api.electrical.ElectricalDomain;
import games.bangplays.hyvoltage.api.electrical.IHVConnector;
import games.bangplays.hyvoltage.api.electrical.IHVLoad;
import games.bangplays.hyvoltage.api.electrical.IHVNode;
import games.bangplays.hyvoltage.api.electrical.IHVSource;
import games.bangplays.hyvoltage.api.electrical.IHVStorage;
import games.bangplays.hyvoltage.api.electrical.VoltageTier;
import games.bangplays.hyvoltage.api.network.IHVNetwork;
import games.bangplays.hyvoltage.api.network.IHVNetworkManager;
import games.bangplays.hyvoltage.event.HVEventRegistry;
import games.bangplays.hyvoltage.event.network.NetworkFormedEvent;
import games.bangplays.hyvoltage.event.network.NetworkMergedEvent;
import games.bangplays.hyvoltage.event.network.NetworkSplitEvent;
import games.bangplays.hyvoltage.impl.network.topology.NetworkGraph;
import games.bangplays.hyvoltage.impl.network.topology.TopologyBuilder;
import games.bangplays.hyvoltage.util.HVLogger;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Central registry and lifecycle manager for power networks.
 *
 * <p>Responsibilities:</p>
 * <ul>
 *   <li>Track all active networks</li>
 *   <li>Detect topology changes</li>
 *   <li>Rebuild networks when topology changes</li>
 *   <li>Emit network lifecycle events</li>
 * </ul>
 *
 * <h2>Topology Rebuilding</h2>
 * <p>Networks are rebuilt only when topology is dirty (nodes added/removed).
 * The rebuild process:</p>
 * <ol>
 *   <li>Group all registered nodes by (voltage tier, domain)</li>
 *   <li>Build network graph for each group</li>
 *   <li>Find connected components (BFS/DFS)</li>
 *   <li>Create network for each component</li>
 *   <li>Detect changes (form, merge, split)</li>
 *   <li>Emit appropriate events</li>
 * </ol>
 */
public class HVNetworkManager implements IHVNetworkManager {

    private final Map<UUID, IHVNetwork> networks;
    private final Map<BlockPos, IHVNode> registeredNodes;
    private final Map<UUID, IHVNode> nodesById;
    private final HVEventRegistry eventRegistry;
    private final TopologyBuilder topologyBuilder;
    private final Set<UUID> dirtyNodes;
    private boolean topologyDirty;
    private boolean shutdown;

    public HVNetworkManager(HVEventRegistry eventRegistry) {
        this.networks = new ConcurrentHashMap<>();
        this.registeredNodes = new ConcurrentHashMap<>();
        this.nodesById = new ConcurrentHashMap<>();
        this.eventRegistry = eventRegistry;
        this.topologyBuilder = new TopologyBuilder();
        this.dirtyNodes = new HashSet<>();
        this.topologyDirty = false;
        this.shutdown = false;

        HVLogger.info("NetworkManager initialized");
    }

    // ===== Node Registration (Public API) =====

    /**
     * Register a node with the network manager.
     *
     * Called by mods when their blocks are placed.
     */
    public void registerNode(IHVNode node) {
        if (shutdown) {
            HVLogger.warn("Attempted to register node after shutdown");
            return;
        }

        registeredNodes.put(node.getPosition(), node);
        nodesById.put(node.getNodeId(), node);
        dirtyNodes.add(node.getNodeId());
        topologyDirty = true;

        if (HVLogger.isDebugMode()) {
            HVLogger.debug("Registered node at " + node.getPosition() +
                " (tier: " + node.getVoltageTier() + ", domain: " + node.getDomain() + ")");
        }
    }

    /**
     * Unregister a node from the network manager.
     *
     * Called by mods when their blocks are removed.
     */
    public void unregisterNode(UUID nodeId) {
        IHVNode node = nodesById.remove(nodeId);
        if (node != null) {
            registeredNodes.remove(node.getPosition());
            dirtyNodes.add(nodeId);
            topologyDirty = true;

            if (HVLogger.isDebugMode()) {
                HVLogger.debug("Unregistered node: " + nodeId);
            }
        }
    }

    /**
     * Unregister a node at a specific position.
     */
    public void unregisterNodeAt(BlockPos position) {
        IHVNode node = registeredNodes.remove(position);
        if (node != null) {
            UUID nodeId = node.getNodeId();
            nodesById.remove(nodeId);
            dirtyNodes.add(nodeId);
            topologyDirty = true;

            if (HVLogger.isDebugMode()) {
                HVLogger.debug("Unregistered node at " + position);
            }
        }
    }

    // ===== Topology Management =====

    /**
     * Rebuild network topology if dirty.
     *
     * Called during tick system. Only rebuilds if topology has changed.
     */
    public void rebuildTopology() {
        if (!topologyDirty || shutdown) {
            return;
        }

        long startTime = System.currentTimeMillis();

        // Build new networks from all registered nodes
        List<HVNetwork> newNetworks = topologyBuilder.buildNetworks(
            new ArrayList<>(registeredNodes.values())
        );

        // Detect changes and emit events
        detectNetworkChanges(new HashSet<>(networks.values()), newNetworks);

        // Update network registry
        networks.clear();
        for (HVNetwork network : newNetworks) {
            networks.put(network.getNetworkId(), network);
        }

        // Clear dirty flags
        topologyDirty = false;
        dirtyNodes.clear();

        long duration = System.currentTimeMillis() - startTime;
        if (HVLogger.isDebugMode()) {
            HVLogger.debug("Network topology rebuilt in " + duration + "ms - " +
                newNetworks.size() + " networks from " + registeredNodes.size() + " nodes");
        }
    }

    /**
     * Detect network changes and emit appropriate events.
     *
     * @param oldNetworks previous set of networks
     * @param newNetworks newly built networks
     */
    private void detectNetworkChanges(Set<IHVNetwork> oldNetworks, List<HVNetwork> newNetworks) {
        // Track which old networks have been accounted for
        Set<UUID> accountedOldNetworks = new HashSet<>();
        Set<UUID> accountedNewNetworks = new HashSet<>();

        // Detect new networks and merges
        for (HVNetwork newNetwork : newNetworks) {
            boolean isNew = true;
            UUID mergedInto = null;
            List<UUID> mergedFrom = new ArrayList<>();

            for (IHVNetwork oldNetwork : oldNetworks) {
                if (hasOverlap(oldNetwork, newNetwork)) {
                    isNew = false;
                    accountedOldNetworks.add(oldNetwork.getNetworkId());
                    accountedNewNetworks.add(newNetwork.getNetworkId());

                    if (!oldNetwork.getNetworkId().equals(newNetwork.getNetworkId())) {
                        // Network merged or formed from multiple
                        if (mergedInto == null) {
                            mergedInto = oldNetwork.getNetworkId();
                        }
                        mergedFrom.add(oldNetwork.getNetworkId());
                    }
                }
            }

            if (isNew) {
                // Completely new network
                eventRegistry.emit(new NetworkFormedEvent(
                    newNetwork.getNetworkId(),
                    newNetwork.getVoltageTier(),
                    newNetwork.getNodes().size()
                ));

                if (HVLogger.isDebugMode()) {
                    HVLogger.debug("New network formed: " + newNetwork.getNetworkId() +
                        " (" + newNetwork.getVoltageTier() + ", " + newNetwork.getNodes().size() + " nodes)");
                }
            } else if (mergedFrom.size() > 1) {
                // Networks merged
                eventRegistry.emit(new NetworkMergedEvent(
                    mergedFrom,
                    newNetwork.getNetworkId()
                ));

                if (HVLogger.isDebugMode()) {
                    HVLogger.debug("Networks merged: " + mergedFrom + " -> " + newNetwork.getNetworkId());
                }
            }
        }

        // Detect split networks
        for (IHVNetwork oldNetwork : oldNetworks) {
            if (!accountedOldNetworks.contains(oldNetwork.getNetworkId())) {
                // This old network was split or destroyed
                List<UUID> resultingNetworks = newNetworks.stream()
                    .filter(n -> hasAnyOverlapNode(oldNetwork, n))
                    .map(IHVNetwork::getNetworkId)
                    .collect(Collectors.toList());

                eventRegistry.emit(new NetworkSplitEvent(
                    oldNetwork.getNetworkId(),
                    resultingNetworks
                ));

                if (HVLogger.isDebugMode()) {
                    HVLogger.debug("Network split: " + oldNetwork.getNetworkId() +
                        " -> " + resultingNetworks);
                }
            }
        }
    }

    /**
     * Check if two networks have overlapping nodes.
     */
    private boolean hasOverlap(IHVNetwork network1, IHVNetwork network2) {
        for (IHVNode node : network1.getNodes()) {
            if (network2.containsPosition(node.getPosition())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Check if an old network has any nodes that exist in a new network.
     */
    private boolean hasAnyOverlapNode(IHVNetwork oldNetwork, HVNetwork newNetwork) {
        for (IHVNode node : oldNetwork.getNodes()) {
            if (newNetwork.containsPosition(node.getPosition())) {
                return true;
            }
        }
        return false;
    }

    // ===== IHVNetworkManager Implementation =====

    @Override
    public Optional<IHVNetwork> getNetwork(UUID networkId) {
        return Optional.ofNullable(networks.get(networkId));
    }

    @Override
    public Optional<IHVNetwork> getNetworkAt(BlockPos position) {
        return networks.values().stream()
            .filter(network -> network.containsPosition(position))
            .findFirst();
    }

    @Override
    public Collection<IHVNetwork> getAllNetworks() {
        return Collections.unmodifiableCollection(networks.values());
    }

    // ===== Internal Methods =====

    /**
     * Get the number of registered nodes.
     */
    public int getRegisteredNodeCount() {
        return registeredNodes.size();
    }

    /**
     * Get the number of active networks.
     */
    public int getNetworkCount() {
        return networks.size();
    }

    /**
     * Check if topology is dirty (needs rebuild).
     */
    public boolean isTopologyDirty() {
        return topologyDirty;
    }

    /**
     * Get all registered nodes.
     */
    public Collection<IHVNode> getAllRegisteredNodes() {
        return Collections.unmodifiableCollection(registeredNodes.values());
    }

    /**
     * Get statistics about current networks.
     */
    public NetworkStatistics getStatistics() {
        Map<VoltageTier, Integer> nodesByTier = new EnumMap<>(VoltageTier.class);
        Map<VoltageTier, Integer> networksByTier = new EnumMap<>(VoltageTier.class);
        int totalSources = 0;
        int totalLoads = 0;
        int totalStorage = 0;
        int totalConnectors = 0;

        for (IHVNetwork network : networks.values()) {
            VoltageTier tier = network.getVoltageTier();
            networksByTier.put(tier, networksByTier.getOrDefault(tier, 0) + 1);

            for (IHVNode node : network.getNodes()) {
                nodesByTier.put(node.getVoltageTier(), nodesByTier.getOrDefault(node.getVoltageTier(), 0) + 1);

                if (node instanceof IHVSource) totalSources++;
                if (node instanceof IHVLoad) totalLoads++;
                if (node instanceof IHVStorage) totalStorage++;
                if (node instanceof IHVConnector) totalConnectors++;
            }
        }

        return new NetworkStatistics(
            networks.size(),
            registeredNodes.size(),
            nodesByTier,
            networksByTier,
            totalSources,
            totalLoads,
            totalStorage,
            totalConnectors
        );
    }

    /**
     * Shutdown the network manager.
     */
    public void shutdown() {
        if (shutdown) {
            return;
        }

        HVLogger.info("Shutting down NetworkManager...");

        shutdown = true;
        networks.clear();
        registeredNodes.clear();
        nodesById.clear();
        dirtyNodes.clear();
        topologyDirty = false;

        HVLogger.info("NetworkManager shutdown complete");
    }

    /**
     * Network statistics.
     */
    public static class NetworkStatistics {
        public final int networkCount;
        public final int nodeCount;
        public final Map<VoltageTier, Integer> nodesByTier;
        public final Map<VoltageTier, Integer> networksByTier;
        public final int sourceCount;
        public final int loadCount;
        public final int storageCount;
        public final int connectorCount;

        public NetworkStatistics(
            int networkCount,
            int nodeCount,
            Map<VoltageTier, Integer> nodesByTier,
            Map<VoltageTier, Integer> networksByTier,
            int sourceCount,
            int loadCount,
            int storageCount,
            int connectorCount
        ) {
            this.networkCount = networkCount;
            this.nodeCount = nodeCount;
            this.nodesByTier = nodesByTier;
            this.networksByTier = networksByTier;
            this.sourceCount = sourceCount;
            this.loadCount = loadCount;
            this.storageCount = storageCount;
            this.connectorCount = connectorCount;
        }

        @Override
        public String toString() {
            return "NetworkStatistics{" +
                "networks=" + networkCount +
                ", nodes=" + nodeCount +
                ", sources=" + sourceCount +
                ", loads=" + loadCount +
                ", storage=" + storageCount +
                ", connectors=" + connectorCount +
                '}';
        }
    }
}
