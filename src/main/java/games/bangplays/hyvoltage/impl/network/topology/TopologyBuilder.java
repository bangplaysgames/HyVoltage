package games.bangplays.hyvoltage.impl.network.topology;

import games.bangplays.hyvoltage.api.electrical.*;
import games.bangplays.hyvoltage.impl.network.HVNetwork;

import java.util.*;

/**
 * Builds power network topology from registered nodes.
 */
public class TopologyBuilder {

    /**
     * Rebuild all networks from scratch.
     */
    public List<HVNetwork> buildNetworks(List<IHVNode> allNodes) {
        // Group by (tier, domain)
        Map<TierDomainKey, List<IHVNode>> groupedNodes = new HashMap<>();

        for (IHVNode node : allNodes) {
            TierDomainKey key = new TierDomainKey(
                node.getVoltageTier(),
                node.getDomain()
            );
            groupedNodes.computeIfAbsent(key, k -> new ArrayList<>()).add(node);
        }

        // Build network for each group
        List<HVNetwork> networks = new ArrayList<>();

        for (Map.Entry<TierDomainKey, List<IHVNode>> entry : groupedNodes.entrySet()) {
            List<HVNetwork> tierNetworks = buildNetworksForTier(
                entry.getKey().tier,
                entry.getKey().domain,
                entry.getValue()
            );
            networks.addAll(tierNetworks);
        }

        return networks;
    }

    /**
     * Build networks for a specific voltage tier and domain.
     */
    private List<HVNetwork> buildNetworksForTier(
        VoltageTier tier,
        ElectricalDomain domain,
        List<IHVNode> nodes
    ) {
        NetworkGraph graph = new NetworkGraph();

        // Add all nodes
        for (IHVNode node : nodes) {
            graph.addNode(node);
        }

        // Add edges based on spatial adjacency
        buildEdges(graph, nodes);

        // Find connected components
        List<Set<UUID>> components = findConnectedComponents(graph);

        // Create HVNetwork for each component
        List<HVNetwork> networks = new ArrayList<>();
        for (Set<UUID> component : components) {
            HVNetwork network = new HVNetwork(
                UUID.randomUUID(),
                tier,
                domain,
                graph,
                component
            );
            networks.add(network);
        }

        return networks;
    }

    /**
     * Build edges based on spatial adjacency.
     */
    private void buildEdges(NetworkGraph graph, List<IHVNode> nodes) {
        for (int i = 0; i < nodes.size(); i++) {
            for (int j = i + 1; j < nodes.size(); j++) {
                IHVNode node1 = nodes.get(i);
                IHVNode node2 = nodes.get(j);

                if (areAdjacent(node1.getPosition(), node2.getPosition())) {
                    graph.addConnection(node1.getNodeId(), node2.getNodeId());
                }
            }
        }
    }

    /**
     * Check if two positions are adjacent.
     */
    private boolean areAdjacent(BlockPos pos1, BlockPos pos2) {
        return pos1.isAdjacentTo(pos2);
    }

    /**
     * Find all connected components in the graph.
     */
    private List<Set<UUID>> findConnectedComponents(NetworkGraph graph) {
        Set<UUID> visited = new HashSet<>();
        List<Set<UUID>> components = new ArrayList<>();

        for (UUID node : graph.getNodes().stream().map(IHVNode::getNodeId).toList()) {
            if (!visited.contains(node)) {
                Set<UUID> component = graph.findConnectedComponent(node);
                components.add(component);
                visited.addAll(component);
            }
        }

        return components;
    }

    /**
     * Key for grouping nodes by (tier, domain).
     */
    private static class TierDomainKey {
        final VoltageTier tier;
        final ElectricalDomain domain;

        TierDomainKey(VoltageTier tier, ElectricalDomain domain) {
            this.tier = tier;
            this.domain = domain;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            TierDomainKey that = (TierDomainKey) o;
            return tier == that.tier && domain == that.domain;
        }

        @Override
        public int hashCode() {
            return Objects.hash(tier, domain);
        }
    }
}
