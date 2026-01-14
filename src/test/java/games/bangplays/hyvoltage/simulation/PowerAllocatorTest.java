package games.bangplays.hyvoltage.simulation;

import games.bangplays.hyvoltage.api.electrical.BlockPos;
import games.bangplays.hyvoltage.api.electrical.ElectricalDomain;
import games.bangplays.hyvoltage.api.electrical.IHVConnector;
import games.bangplays.hyvoltage.api.electrical.IHVLoad;
import games.bangplays.hyvoltage.api.electrical.IHVNode;
import games.bangplays.hyvoltage.api.electrical.IHVSource;
import games.bangplays.hyvoltage.api.electrical.IHVStorage;
import games.bangplays.hyvoltage.api.electrical.VoltageTier;
import games.bangplays.hyvoltage.api.network.IHVNetwork;
import games.bangplays.hyvoltage.impl.simulation.PowerAllocator;
import games.bangplays.hyvoltage.mock.MockLoad;
import games.bangplays.hyvoltage.mock.MockSource;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Unit tests for PowerAllocator.
 */
public class PowerAllocatorTest {

    public static void main(String[] args) {
        PowerAllocatorTest test = new PowerAllocatorTest();
        test.runAllTests();
    }

    public void runAllTests() {
        System.out.println("Running PowerAllocator Tests...\n");

        testFullSatisfaction();
        testProportionalAllocation();
        testNoSources();
        testNoLoads();
        testInactiveNodes();

        System.out.println("\nAll tests completed!");
    }

    private void testFullSatisfaction() {
        System.out.println("Test: Full Satisfaction");

        // Create a simple test network
        TestNetwork network = new TestNetwork();

        // Add sources offering 1000A total
        network.addSource(new MockSource(new BlockPos(0, 0, 0), VoltageTier.LV, ElectricalDomain.DC, 500));
        network.addSource(new MockSource(new BlockPos(1, 0, 0), VoltageTier.LV, ElectricalDomain.DC, 500));

        // Add loads requesting 800A total
        network.addLoad(new MockLoad(new BlockPos(2, 0, 0), VoltageTier.LV, ElectricalDomain.DC, 400));
        network.addLoad(new MockLoad(new BlockPos(3, 0, 0), VoltageTier.LV, ElectricalDomain.DC, 400));

        PowerAllocator allocator = new PowerAllocator();
        PowerAllocator.AllocationResult result = allocator.allocate(network);

        assert result.isFullySatisfied() : "Should be fully satisfied";
        assert result.getAllocations().size() == 2 : "Should allocate to 2 loads";

        for (Map.Entry<IHVLoad, Integer> entry : result.getAllocations().entrySet()) {
            MockLoad load = (MockLoad) entry.getKey();
            int allocated = entry.getValue();
            assert allocated == load.getRequestedCurrent() :
                "Load should receive full requested current (got " + allocated + ", expected " + load.getRequestedCurrent() + ")";
        }

        System.out.println("  ✓ Full satisfaction test passed\n");
    }

    private void testProportionalAllocation() {
        System.out.println("Test: Proportional Allocation");

        TestNetwork network = new TestNetwork();

        // Add source offering 500A
        network.addSource(new MockSource(new BlockPos(0, 0, 0), VoltageTier.LV, ElectricalDomain.DC, 500));

        // Add loads requesting 1000A total
        MockLoad load1 = new MockLoad(new BlockPos(1, 0, 0), VoltageTier.LV, ElectricalDomain.DC, 300);
        MockLoad load2 = new MockLoad(new BlockPos(2, 0, 0), VoltageTier.LV, ElectricalDomain.DC, 700);
        network.addLoad(load1);
        network.addLoad(load2);

        PowerAllocator allocator = new PowerAllocator();
        PowerAllocator.AllocationResult result = allocator.allocate(network);

        assert !result.isFullySatisfied() : "Should not be fully satisfied";

        // With 500A supply for 1000A demand, ratio is 0.5
        // Load1 should get 150A (300 * 0.5)
        // Load2 should get 350A (700 * 0.5)
        int load1Allocated = result.getAllocations().get(load1);
        int load2Allocated = result.getAllocations().get(load2);

        assert load1Allocated == 150 : "Load1 should get 150A, got " + load1Allocated;
        assert load2Allocated == 350 : "Load2 should get 350A, got " + load2Allocated;

        System.out.println("  ✓ Proportional allocation test passed\n");
    }

    private void testNoSources() {
        System.out.println("Test: No Sources");

        TestNetwork network = new TestNetwork();

        // Add loads but no sources
        network.addLoad(new MockLoad(new BlockPos(0, 0, 0), VoltageTier.LV, ElectricalDomain.DC, 100));
        network.addLoad(new MockLoad(new BlockPos(1, 0, 0), VoltageTier.LV, ElectricalDomain.DC, 200));

        PowerAllocator allocator = new PowerAllocator();
        PowerAllocator.AllocationResult result = allocator.allocate(network);

        assert !result.isFullySatisfied() : "Should not be fully satisfied";
        assert result.getAllocations().values().stream().allMatch(v -> v == 0) :
            "All loads should receive 0 current";

        System.out.println("  ✓ No sources test passed\n");
    }

    private void testNoLoads() {
        System.out.println("Test: No Loads");

        TestNetwork network = new TestNetwork();

        // Add sources but no loads
        network.addSource(new MockSource(new BlockPos(0, 0, 0), VoltageTier.LV, ElectricalDomain.DC, 100));

        PowerAllocator allocator = new PowerAllocator();
        PowerAllocator.AllocationResult result = allocator.allocate(network);

        assert result.isFullySatisfied() : "Should be fully satisfied (no demand)";
        assert result.getAllocations().isEmpty() : "Should have no allocations";

        System.out.println("  ✓ No loads test passed\n");
    }

    private void testInactiveNodes() {
        System.out.println("Test: Inactive Nodes");

        TestNetwork network = new TestNetwork();

        // Add active source
        MockSource activeSource = new MockSource(new BlockPos(0, 0, 0), VoltageTier.LV, ElectricalDomain.DC, 500);
        network.addSource(activeSource);

        // Add inactive source
        MockSource inactiveSource = new MockSource(new BlockPos(1, 0, 0), VoltageTier.LV, ElectricalDomain.DC, 500);
        inactiveSource.setActive(false);
        network.addSource(inactiveSource);

        // Add loads
        MockLoad activeLoad = new MockLoad(new BlockPos(2, 0, 0), VoltageTier.LV, ElectricalDomain.DC, 300);
        MockLoad inactiveLoad = new MockLoad(new BlockPos(3, 0, 0), VoltageTier.LV, ElectricalDomain.DC, 200);
        inactiveLoad.setActive(false);
        network.addLoad(activeLoad);
        network.addLoad(inactiveLoad);

        PowerAllocator allocator = new PowerAllocator();
        PowerAllocator.AllocationResult result = allocator.allocate(network);

        assert result.isFullySatisfied() : "Should be fully satisfied";
        assert result.getAllocations().size() == 1 : "Should only allocate to active load";
        assert result.getAllocations().containsKey(activeLoad) : "Should allocate to active load";
        assert result.getAllocations().get(activeLoad) == 300 : "Active load should get full request";

        System.out.println("  ✓ Inactive nodes test passed\n");
    }

    /**
     * Simple test network implementation.
     */
    private static class TestNetwork implements IHVNetwork {
        private final List<IHVSource> sources = new ArrayList<>();
        private final List<IHVLoad> loads = new ArrayList<>();
        private final UUID networkId = UUID.randomUUID();

        public void addSource(IHVSource source) {
            sources.add(source);
        }

        public void addLoad(IHVLoad load) {
            loads.add(load);
        }

        @Override
        public UUID getNetworkId() {
            return networkId;
        }

        @Override
        public VoltageTier getVoltageTier() {
            return VoltageTier.LV;
        }

        @Override
        public ElectricalDomain getDomain() {
            return ElectricalDomain.DC;
        }

        @Override
        public Collection<IHVNode> getNodes() {
            List<IHVNode> nodes = new ArrayList<>();
            nodes.addAll(sources);
            nodes.addAll(loads);
            return nodes;
        }

        @Override
        public Collection<IHVConnector> getConnectors() {
            return new ArrayList<>();
        }

        @Override
        public Collection<IHVSource> getSources() {
            return sources;
        }

        @Override
        public Collection<IHVLoad> getLoads() {
            return loads;
        }

        @Override
        public Collection<IHVStorage> getStorage() {
            return new ArrayList<>();
        }

        @Override
        public int getTotalCurrentOffered() {
            return sources.stream()
                .filter(s -> s.isActive())
                .mapToInt(IHVSource::getOfferedCurrent)
                .sum();
        }

        @Override
        public int getTotalCurrentRequested() {
            return loads.stream()
                .filter(l -> l.isActive())
                .mapToInt(IHVLoad::getRequestedCurrent)
                .sum();
        }

        @Override
        public int getNetworkVoltage() {
            return VoltageTier.LV.getNominalVoltage();
        }

        @Override
        public boolean isStable() {
            return true;
        }

        @Override
        public boolean containsPosition(BlockPos position) {
            return false;
        }
    }
}
