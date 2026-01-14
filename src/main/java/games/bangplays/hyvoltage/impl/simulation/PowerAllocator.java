package games.bangplays.hyvoltage.impl.simulation;

import games.bangplays.hyvoltage.api.electrical.IHVLoad;
import games.bangplays.hyvoltage.api.electrical.IHVSource;
import games.bangplays.hyvoltage.api.network.IHVNetwork;

import java.util.*;

/**
 * Allocates current from sources to loads.
 *
 * <p>Strategy: Proportional allocation</p>
 */
public class PowerAllocator {

    public AllocationResult allocate(IHVNetwork network) {
        int totalOffered = network.getSources().stream()
            .filter(s -> s.isActive())
            .mapToInt(IHVSource::getOfferedCurrent)
            .sum();

        int totalRequested = network.getLoads().stream()
            .filter(l -> l.isActive())
            .mapToInt(IHVLoad::getRequestedCurrent)
            .sum();

        Map<IHVLoad, Integer> allocations = new HashMap<>();

        if (totalOffered >= totalRequested || totalRequested == 0) {
            // Full satisfaction (or no demand)
            for (IHVLoad load : network.getLoads()) {
                if (load.isActive()) {
                    allocations.put(load, load.getRequestedCurrent());
                }
            }
            return new AllocationResult(allocations, true);
        } else {
            // Proportional allocation
            float ratio = (float) totalOffered / totalRequested;
            for (IHVLoad load : network.getLoads()) {
                if (load.isActive()) {
                    int allocated = (int) (load.getRequestedCurrent() * ratio);
                    allocations.put(load, allocated);
                }
            }
            return new AllocationResult(allocations, false);
        }
    }

    public static class AllocationResult {
        private final Map<IHVLoad, Integer> allocations;
        private final boolean fullySatisfied;

        public AllocationResult(Map<IHVLoad, Integer> allocations, boolean fullySatisfied) {
            this.allocations = allocations;
            this.fullySatisfied = fullySatisfied;
        }

        public Map<IHVLoad, Integer> getAllocations() {
            return allocations;
        }

        public boolean isFullySatisfied() {
            return fullySatisfied;
        }
    }
}
