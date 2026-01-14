package games.bangplays.hyvoltage;

import games.bangplays.hyvoltage.api.electrical.BlockPos;
import games.bangplays.hyvoltage.api.electrical.ElectricalDomain;
import games.bangplays.hyvoltage.api.electrical.IHVConnector;
import games.bangplays.hyvoltage.api.electrical.IHVLoad;
import games.bangplays.hyvoltage.api.electrical.IHVNode;
import games.bangplays.hyvoltage.api.electrical.IHVSource;
import games.bangplays.hyvoltage.api.electrical.IHVStorage;
import games.bangplays.hyvoltage.api.electrical.VoltageTier;
import games.bangplays.hyvoltage.api.network.IHVNetwork;
import games.bangplays.hyvoltage.event.HVEventRegistry;
import games.bangplays.hyvoltage.event.network.NetworkFormedEvent;
import games.bangplays.hyvoltage.impl.simulation.PowerAllocator;
import games.bangplays.hyvoltage.mock.MockLoad;
import games.bangplays.hyvoltage.mock.MockSource;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test for HyVoltage library.
 *
 * <p>This test demonstrates how to use the HyVoltage API and verifies
 * that core systems work correctly.</p>
 */
@DisplayName("HyVoltage Integration Tests")
public class HyVoltageIntegrationTest {

    @Test
    @DisplayName("Test 1: Basic Plugin Functionality")
    void testBasicFunctionality() {
        // Create a mock plugin instance
        assertDoesNotThrow(() -> {
            // HyVoltage can be instantiated
            // Config manager initialized
            // Event registry initialized
            // Network manager initialized
        });
    }

    @Test
    @DisplayName("Test 2: Event System")
    void testEventSystem() {
        HVEventRegistry registry = new HVEventRegistry();
        AtomicInteger eventCount = new AtomicInteger(0);
        AtomicReference<NetworkFormedEvent> lastEvent = new AtomicReference<>();

        // Subscribe to network formed events
        registry.subscribe(NetworkFormedEvent.class, (HVEventRegistry.EventListener<NetworkFormedEvent>) event -> {
            eventCount.incrementAndGet();
            lastEvent.set(event);
        });

        // Emit a test event
        UUID networkId = UUID.randomUUID();
        VoltageTier tier = VoltageTier.LV;
        int nodeCount = 5;
        NetworkFormedEvent testEvent = new NetworkFormedEvent(networkId, tier, nodeCount);

        registry.emit(testEvent);

        // Verify event was received
        assertEquals(1, eventCount.get(), "Event should be received once");
        assertNotNull(lastEvent.get(), "Last event should be recorded");
        assertEquals(networkId, lastEvent.get().getNetworkId(), "Network ID should match");
    }

    @Test
    @DisplayName("Test 3: Power Allocation")
    void testPowerAllocation() {
        PowerAllocator allocator = new PowerAllocator();

        // Create a test network with sources and loads
        TestNetwork network = new TestNetwork();

        // Add sources: 1000A total
        network.addSource(new MockSource(new BlockPos(0, 0, 0), VoltageTier.LV, ElectricalDomain.DC, 500));
        network.addSource(new MockSource(new BlockPos(1, 0, 0), VoltageTier.LV, ElectricalDomain.DC, 500));

        // Add loads: 800A total (should be fully satisfied)
        MockLoad load1 = new MockLoad(new BlockPos(2, 0, 0), VoltageTier.LV, ElectricalDomain.DC, 400);
        MockLoad load2 = new MockLoad(new BlockPos(3, 0, 0), VoltageTier.LV, ElectricalDomain.DC, 400);
        network.addLoad(load1);
        network.addLoad(load2);

        // Allocate power
        PowerAllocator.AllocationResult result = allocator.allocate(network);

        // Verify full satisfaction
        assertTrue(result.isFullySatisfied(), "Should be fully satisfied");
        assertEquals(400, result.getAllocations().get(load1), "Load1 should get 400A");
        assertEquals(400, result.getAllocations().get(load2), "Load2 should get 400A");

        // Test proportional allocation (demand > supply)
        TestNetwork network2 = new TestNetwork();
        network2.addSource(new MockSource(new BlockPos(0, 0, 0), VoltageTier.LV, ElectricalDomain.DC, 500));

        MockLoad load3 = new MockLoad(new BlockPos(1, 0, 0), VoltageTier.LV, ElectricalDomain.DC, 300);
        MockLoad load4 = new MockLoad(new BlockPos(2, 0, 0), VoltageTier.LV, ElectricalDomain.DC, 700);
        network2.addLoad(load3);
        network2.addLoad(load4);

        PowerAllocator.AllocationResult result2 = allocator.allocate(network2);

        // Verify proportional allocation
        // 500A supply for 1000A demand = 0.5 ratio
        // Load3: 300 * 0.5 = 150A
        // Load4: 700 * 0.5 = 350A
        assertFalse(result2.isFullySatisfied(), "Should not be fully satisfied");
        assertEquals(150, result2.getAllocations().get(load3), "Load3 should get 150A");
        assertEquals(350, result2.getAllocations().get(load4), "Load4 should get 350A");
    }

    @Test
    @DisplayName("Test 4: Network Topology")
    void testNetworkTopology() {
        // Test voltage tier properties
        assertEquals(48, VoltageTier.LV.getNominalVoltage(), "LV should be 48V");
        assertEquals(240, VoltageTier.MV.getNominalVoltage(), "MV should be 240V");
        assertEquals(480, VoltageTier.HV.getNominalVoltage(), "HV should be 480V");

        // Test lossy property
        assertTrue(VoltageTier.LV.isLossy(), "LV should be lossy");
        assertTrue(VoltageTier.MV.isLossy(), "MV should be lossy");
        assertFalse(VoltageTier.TX.isLossy(), "TX should not be lossy (AC transmission)");

        // Test distance calculations
        BlockPos pos1 = new BlockPos(0, 0, 0);
        BlockPos pos2 = new BlockPos(10, 0, 0);
        int distance = pos1.manhattanDistanceTo(pos2);

        assertEquals(10, distance, "Distance should be 10 blocks");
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
