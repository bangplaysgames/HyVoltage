package games.bangplays.hyvoltage.impl.simulation;

import games.bangplays.hyvoltage.api.electrical.IHVLoad;
import games.bangplays.hyvoltage.api.electrical.IHVSource;
import games.bangplays.hyvoltage.api.network.IHVNetwork;
import games.bangplays.hyvoltage.impl.network.HVNetwork;
import games.bangplays.hyvoltage.impl.network.topology.NetworkGraph;
import games.bangplays.hyvoltage.util.HVMath;

import java.util.*;

/**
 * Applies distance-based loss to allocated current.
 */
public class LossCalculator {

    public Map<IHVLoad, Integer> applyDistanceLoss(
        IHVNetwork network,
        Map<IHVLoad, Integer> allocations
    ) {
        Map<IHVLoad, Integer> delivered = new HashMap<>();

        NetworkGraph graph = ((HVNetwork) network).getGraph();

        for (Map.Entry<IHVLoad, Integer> entry : allocations.entrySet()) {
            IHVLoad load = entry.getKey();
            int allocatedCurrent = entry.getValue();

            // Find nearest source distance
            int distance = findNearestSourceDistance(load, new ArrayList<>(network.getSources()), graph);

            // Apply loss
            int deliveredCurrent = HVMath.calculateDistanceLoss(
                allocatedCurrent,
                distance,
                network.getVoltageTier().isLossy()
            );

            delivered.put(load, deliveredCurrent);
        }

        return delivered;
    }

    private int findNearestSourceDistance(IHVLoad load, List<IHVSource> sources, NetworkGraph graph) {
        int minDistance = Integer.MAX_VALUE;

        for (IHVSource source : sources) {
            if (!source.isActive()) continue;

            List<UUID> path = graph.findShortestPath(
                source.getNodeId(),
                load.getNodeId()
            );
            if (path != null) {
                int distance = graph.calculatePathDistance(path);
                minDistance = Math.min(minDistance, distance);
            }
        }

        return minDistance;
    }
}
