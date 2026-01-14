package games.bangplays.hyvoltage.network;

import games.bangplays.hyvoltage.api.electrical.BlockPos;
import games.bangplays.hyvoltage.impl.network.topology.NetworkGraph;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Unit tests for NetworkGraph.
 */
public class NetworkGraphTest {

    public static void main(String[] args) {
        NetworkGraphTest test = new NetworkGraphTest();
        test.runAllTests();
    }

    public void runAllTests() {
        System.out.println("Running NetworkGraph Tests...\n");

        testEmptyGraph();
        testAddNode();
        testAddEdge();
        testPathFinding();
        testConnectedComponents();
        testPathDistance();

        System.out.println("\nAll tests completed!");
    }

    private void testEmptyGraph() {
        System.out.println("Test: Empty Graph");

        NetworkGraph graph = new NetworkGraph();

        assert graph.getNodeCount() == 0 : "New graph should have 0 nodes";
        assert graph.getEdgeCount() == 0 : "New graph should have 0 edges";

        System.out.println("  ✓ Empty graph test passed\n");
    }

    private void testAddNode() {
        System.out.println("Test: Add Node");

        NetworkGraph graph = new NetworkGraph();
        UUID node1 = UUID.randomUUID();
        BlockPos pos1 = new BlockPos(0, 0, 0);

        graph.addNode(node1, pos1);

        assert graph.getNodeCount() == 1 : "Graph should have 1 node";
        assert graph.containsNode(node1) : "Graph should contain the node";
        assert graph.getPosition(node1).equals(pos1) : "Position should match";

        System.out.println("  ✓ Add node test passed\n");
    }

    private void testAddEdge() {
        System.out.println("Test: Add Edge");

        NetworkGraph graph = new NetworkGraph();
        UUID node1 = UUID.randomUUID();
        UUID node2 = UUID.randomUUID();

        graph.addNode(node1, new BlockPos(0, 0, 0));
        graph.addNode(node2, new BlockPos(1, 0, 0));
        graph.addEdge(node1, node2);

        assert graph.getEdgeCount() == 1 : "Graph should have 1 edge";
        assert graph.hasEdge(node1, node2) : "Graph should have edge between nodes";
        assert graph.hasEdge(node2, node1) : "Edge should be bidirectional";

        System.out.println("  ✓ Add edge test passed\n");
    }

    private void testPathFinding() {
        System.out.println("Test: Path Finding");

        NetworkGraph graph = new NetworkGraph();
        UUID node1 = UUID.randomUUID();
        UUID node2 = UUID.randomUUID();
        UUID node3 = UUID.randomUUID();

        graph.addNode(node1, new BlockPos(0, 0, 0));
        graph.addNode(node2, new BlockPos(1, 0, 0));
        graph.addNode(node3, new BlockPos(2, 0, 0));

        // Create path: node1 -> node2 -> node3
        graph.addEdge(node1, node2);
        graph.addEdge(node2, node3);

        // Find path from node1 to node3
        List<UUID> path = graph.findShortestPath(node1, node3);

        assert path != null : "Path should exist";
        assert path.size() == 3 : "Path should have 3 nodes";
        assert path.get(0).equals(node1) : "Path should start at node1";
        assert path.get(2).equals(node3) : "Path should end at node3";

        System.out.println("  ✓ Path finding test passed\n");
    }

    private void testConnectedComponents() {
        System.out.println("Test: Connected Components");

        NetworkGraph graph = new NetworkGraph();

        // Create first component: 3 connected nodes
        UUID comp1Node1 = UUID.randomUUID();
        UUID comp1Node2 = UUID.randomUUID();
        UUID comp1Node3 = UUID.randomUUID();

        graph.addNode(comp1Node1, new BlockPos(0, 0, 0));
        graph.addNode(comp1Node2, new BlockPos(1, 0, 0));
        graph.addNode(comp1Node3, new BlockPos(2, 0, 0));

        graph.addEdge(comp1Node1, comp1Node2);
        graph.addEdge(comp1Node2, comp1Node3);

        // Create second component: 2 connected nodes
        UUID comp2Node1 = UUID.randomUUID();
        UUID comp2Node2 = UUID.randomUUID();

        graph.addNode(comp2Node1, new BlockPos(10, 0, 0));
        graph.addNode(comp2Node2, new BlockPos(11, 0, 0));

        graph.addEdge(comp2Node1, comp2Node2);

        // Create isolated node
        UUID isolatedNode = UUID.randomUUID();
        graph.addNode(isolatedNode, new BlockPos(20, 0, 0));

        List<List<UUID>> components = graph.findConnectedComponents();

        assert components.size() == 3 : "Should have 3 connected components";

        // Check sizes
        List<Integer> sizes = new ArrayList<>();
        for (List<UUID> component : components) {
            sizes.add(component.size());
        }

        assert sizes.contains(3) : "Should have a component of size 3";
        assert sizes.contains(2) : "Should have a component of size 2";
        assert sizes.contains(1) : "Should have a component of size 1";

        System.out.println("  ✓ Connected components test passed\n");
    }

    private void testPathDistance() {
        System.out.println("Test: Path Distance");

        NetworkGraph graph = new NetworkGraph();
        UUID node1 = UUID.randomUUID();
        UUID node2 = UUID.randomUUID();
        UUID node3 = UUID.randomUUID();

        // Create path with positions: (0,0,0) -> (1,0,0) -> (3,0,0)
        // Distance should be 3: |1-0| + |3-1| = 1 + 2 = 3
        graph.addNode(node1, new BlockPos(0, 0, 0));
        graph.addNode(node2, new BlockPos(1, 0, 0));
        graph.addNode(node3, new BlockPos(3, 0, 0));

        graph.addEdge(node1, node2);
        graph.addEdge(node2, node3);

        List<UUID> path = graph.findShortestPath(node1, node3);
        int distance = graph.calculatePathDistance(path);

        assert distance == 3 : "Path distance should be 3, got " + distance;

        System.out.println("  ✓ Path distance test passed\n");
    }
}
