package games.bangplays.hyvoltage.impl.network;

import games.bangplays.hyvoltage.api.electrical.*;
import games.bangplays.hyvoltage.api.network.IHVNetwork;
import games.bangplays.hyvoltage.impl.network.topology.NetworkGraph;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Concrete implementation of a power network.
 */
public class HVNetwork implements IHVNetwork {

    private final UUID networkId;
    private final VoltageTier voltageTier;
    private final ElectricalDomain domain;
    private final NetworkGraph graph;
    private final Set<UUID> componentNodes;

    private final List<IHVConnector> connectors;
    private final List<IHVSource> sources;
    private final List<IHVLoad> loads;
    private final List<IHVStorage> storage;

    private int networkVoltage;
    private boolean stable;

    public HVNetwork(
        UUID networkId,
        VoltageTier voltageTier,
        ElectricalDomain domain,
        NetworkGraph graph,
        Set<UUID> componentNodes
    ) {
        this.networkId = networkId;
        this.voltageTier = voltageTier;
        this.domain = domain;
        this.graph = graph;
        this.componentNodes = componentNodes;

        this.connectors = new ArrayList<>();
        this.sources = new ArrayList<>();
        this.loads = new ArrayList<>();
        this.storage = new ArrayList<>();

        categorizeNodes();
        this.networkVoltage = voltageTier.getNominalVoltage();
        this.stable = true;
    }

    private void categorizeNodes() {
        for (UUID nodeId : componentNodes) {
            IHVNode node = graph.getNode(nodeId);
            if (node == null) continue;

            if (node instanceof IHVConnector) {
                connectors.add((IHVConnector) node);
            }
            if (node instanceof IHVSource) {
                sources.add((IHVSource) node);
            }
            if (node instanceof IHVLoad) {
                loads.add((IHVLoad) node);
            }
            if (node instanceof IHVStorage) {
                storage.add((IHVStorage) node);
            }
        }
    }

    @Override
    public UUID getNetworkId() {
        return networkId;
    }

    @Override
    public VoltageTier getVoltageTier() {
        return voltageTier;
    }

    @Override
    public ElectricalDomain getDomain() {
        return domain;
    }

    @Override
    public Collection<IHVNode> getNodes() {
        List<IHVNode> nodes = new ArrayList<>();
        for (UUID nodeId : componentNodes) {
            IHVNode node = graph.getNode(nodeId);
            if (node != null) {
                nodes.add(node);
            }
        }
        return Collections.unmodifiableCollection(nodes);
    }

    @Override
    public Collection<IHVConnector> getConnectors() {
        return Collections.unmodifiableCollection(connectors);
    }

    @Override
    public Collection<IHVSource> getSources() {
        return Collections.unmodifiableCollection(sources);
    }

    @Override
    public Collection<IHVLoad> getLoads() {
        return Collections.unmodifiableCollection(loads);
    }

    @Override
    public Collection<IHVStorage> getStorage() {
        return Collections.unmodifiableCollection(storage);
    }

    @Override
    public int getTotalCurrentOffered() {
        return sources.stream()
            .filter(IHVNode::isActive)
            .mapToInt(IHVSource::getOfferedCurrent)
            .sum();
    }

    @Override
    public int getTotalCurrentRequested() {
        return loads.stream()
            .filter(IHVNode::isActive)
            .mapToInt(IHVLoad::getRequestedCurrent)
            .sum();
    }

    @Override
    public int getNetworkVoltage() {
        return networkVoltage;
    }

    @Override
    public boolean isStable() {
        return stable;
    }

    @Override
    public boolean containsPosition(BlockPos position) {
        IHVNode node = graph.getNodeAt(position);
        return node != null && componentNodes.contains(node.getNodeId());
    }

    /**
     * Update network voltage.
     */
    public void setNetworkVoltage(int voltage) {
        this.networkVoltage = voltage;
    }

    /**
     * Set network stability.
     */
    public void setStable(boolean stable) {
        this.stable = stable;
    }

    /**
     * Get the internal graph.
     */
    public NetworkGraph getGraph() {
        return graph;
    }

    /**
     * Get the component nodes.
     */
    public Set<UUID> getComponentNodes() {
        return Collections.unmodifiableSet(componentNodes);
    }
}
