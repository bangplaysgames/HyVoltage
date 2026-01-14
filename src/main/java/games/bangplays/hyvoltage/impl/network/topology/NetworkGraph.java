package games.bangplays.hyvoltage.impl.network.topology;

import games.bangplays.hyvoltage.api.electrical.BlockPos;
import games.bangplays.hyvoltage.api.electrical.IHVNode;

import java.util.*;

/**
 * Graph data structure for power network topology.
 *
 * Nodes are electrical components. Edges represent cable connections.
 */
public class NetworkGraph {

    private final Map<UUID, IHVNode> nodes;
    private final Map<UUID, List<UUID>> adjacencyList;
    private final Map<BlockPos, UUID> positionMap;
    private final Map<UUID, BlockPos> nodePositionMap;

    public NetworkGraph() {
        this.nodes = new HashMap<>();
        this.adjacencyList = new HashMap<>();
        this.positionMap = new HashMap<>();
        this.nodePositionMap = new HashMap<>();
    }

    /**
     * Add a node to the graph.
     */
    public void addNode(IHVNode node) {
        nodes.put(node.getNodeId(), node);
        BlockPos pos = node.getPosition();
        positionMap.put(pos, node.getNodeId());
        nodePositionMap.put(node.getNodeId(), pos);
        adjacencyList.putIfAbsent(node.getNodeId(), new ArrayList<>());
    }

    /**
     * Remove a node from the graph.
     */
    public void removeNode(UUID nodeId) {
        IHVNode node = nodes.remove(nodeId);
        if (node != null) {
            BlockPos pos = node.getPosition();
            positionMap.remove(pos);
            nodePositionMap.remove(nodeId);
        }

        List<UUID> neighbors = adjacencyList.remove(nodeId);
        if (neighbors != null) {
            for (UUID neighbor : neighbors) {
                List<UUID> neighborEdges = adjacencyList.get(neighbor);
                if (neighborEdges != null) {
                    neighborEdges.remove(nodeId);
                }
            }
        }
    }

    /**
     * Add an undirected edge between two nodes.
     */
    public void addConnection(UUID node1, UUID node2) {
        adjacencyList.computeIfAbsent(node1, k -> new ArrayList<>()).add(node2);
        adjacencyList.computeIfAbsent(node2, k -> new ArrayList<>()).add(node1);
    }

    /**
     * Remove an edge between two nodes.
     */
    public void removeConnection(UUID node1, UUID node2) {
        List<UUID> edges1 = adjacencyList.get(node1);
        if (edges1 != null) {
            edges1.remove(node2);
        }

        List<UUID> edges2 = adjacencyList.get(node2);
        if (edges2 != null) {
            edges2.remove(node1);
        }
    }

    /**
     * Find the shortest path between two nodes using BFS.
     */
    public List<UUID> findShortestPath(UUID from, UUID to) {
        if (!nodes.containsKey(from) || !nodes.containsKey(to)) {
            return null;
        }

        if (from.equals(to)) {
            return Collections.singletonList(from);
        }

        Queue<UUID> queue = new LinkedList<>();
        Map<UUID, UUID> parent = new HashMap<>();
        Set<UUID> visited = new HashSet<>();

        queue.add(from);
        visited.add(from);

        while (!queue.isEmpty()) {
            UUID current = queue.poll();

            if (current.equals(to)) {
                List<UUID> path = new ArrayList<>();
                UUID node = to;
                while (node != null) {
                    path.add(node);
                    node = parent.get(node);
                }
                Collections.reverse(path);
                return path;
            }

            List<UUID> neighbors = adjacencyList.get(current);
            if (neighbors != null) {
                for (UUID neighbor : neighbors) {
                    if (!visited.contains(neighbor)) {
                        visited.add(neighbor);
                        parent.put(neighbor, current);
                        queue.add(neighbor);
                    }
                }
            }
        }

        return null;
    }

    /**
     * Calculate the distance (in blocks) along a path.
     */
    public int calculatePathDistance(List<UUID> path) {
        if (path == null || path.size() < 2) {
            return 0;
        }

        int distance = 0;
        for (int i = 0; i < path.size() - 1; i++) {
            BlockPos pos1 = nodePositionMap.get(path.get(i));
            BlockPos pos2 = nodePositionMap.get(path.get(i + 1));
            if (pos1 != null && pos2 != null) {
                distance += calculateBlockDistance(pos1, pos2);
            }
        }
        return distance;
    }

    /**
     * Find all nodes reachable from a start node.
     */
    public Set<UUID> findConnectedComponent(UUID startNode) {
        Set<UUID> visited = new HashSet<>();
        Queue<UUID> queue = new LinkedList<>();

        queue.add(startNode);
        visited.add(startNode);

        while (!queue.isEmpty()) {
            UUID current = queue.poll();

            List<UUID> neighbors = adjacencyList.get(current);
            if (neighbors != null) {
                for (UUID neighbor : neighbors) {
                    if (!visited.contains(neighbor)) {
                        visited.add(neighbor);
                        queue.add(neighbor);
                    }
                }
            }
        }

        return visited;
    }

    /**
     * Get all nodes in the graph.
     */
    public Collection<IHVNode> getNodes() {
        return Collections.unmodifiableCollection(nodes.values());
    }

    /**
     * Get a node by ID.
     */
    public IHVNode getNode(UUID nodeId) {
        return nodes.get(nodeId);
    }

    /**
     * Check if a node exists.
     */
    public boolean containsNode(UUID nodeId) {
        return nodes.containsKey(nodeId);
    }

    /**
     * Get the node at a specific position.
     */
    public IHVNode getNodeAt(BlockPos position) {
        UUID nodeId = positionMap.get(position);
        return nodeId != null ? nodes.get(nodeId) : null;
    }

    /**
     * Clear the graph.
     */
    public void clear() {
        nodes.clear();
        adjacencyList.clear();
        positionMap.clear();
        nodePositionMap.clear();
    }

    /**
     * Get the number of nodes in the graph.
     */
    public int size() {
        return nodes.size();
    }

    /**
     * Calculate Manhattan distance between two block positions.
     */
    private int calculateBlockDistance(BlockPos pos1, BlockPos pos2) {
        int dx = Math.abs(pos1.getX() - pos2.getX());
        int dy = Math.abs(pos1.getY() - pos2.getY());
        int dz = Math.abs(pos1.getZ() - pos2.getZ());
        return dx + dy + dz;
    }
}
