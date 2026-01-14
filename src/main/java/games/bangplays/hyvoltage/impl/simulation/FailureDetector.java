package games.bangplays.hyvoltage.impl.simulation;

import games.bangplays.hyvoltage.api.electrical.*;
import games.bangplays.hyvoltage.api.network.IHVNetwork;
import games.bangplays.hyvoltage.event.HVEventRegistry;
import games.bangplays.hyvoltage.util.HVLogger;

import java.util.*;

/**
 * Detects failure conditions in power networks.
 */
public class FailureDetector {

    private final HVEventRegistry eventRegistry;
    private final Map<UUID, Integer> overcurrentTicks = new HashMap<>();
    private final int burnoutThresholdTicks = 100;

    public FailureDetector(HVEventRegistry eventRegistry) {
        this.eventRegistry = eventRegistry;
    }

    public void detectFailures(IHVNetwork network) {
        List<FailureEvent> events = new ArrayList<>();

        events.addAll(detectOvervoltage(network));
        events.addAll(detectOvercurrent(network));
        events.addAll(detectBrownouts(network));

        // Emit all failure events
        for (FailureEvent event : events) {
            eventRegistry.emit(event);
        }
    }

    private List<FailureEvent> detectOvervoltage(IHVNetwork network) {
        List<FailureEvent> events = new ArrayList<>();
        int voltage = network.getNetworkVoltage();

        for (IHVConnector connector : network.getConnectors()) {
            if (!connector.isActive()) continue;

            if (voltage > connector.getMaxVoltage()) {
                events.add(new FailureEvent(
                    FailureType.OVERVOLTAGE,
                    connector.getNodeId(),
                    connector.getPosition(),
                    "Voltage " + voltage + "V exceeds rating " + connector.getMaxVoltage() + "V"
                ));

                connector.onFailure(FailureType.OVERVOLTAGE);
            }
        }

        return events;
    }

    private List<FailureEvent> detectOvercurrent(IHVNetwork network) {
        List<FailureEvent> events = new ArrayList<>();

        // Calculate current through each connector
        // For simplicity, we use network total divided by number of connectors
        List<IHVConnector> activeConnectors = network.getConnectors().stream()
            .filter(IHVNode::isActive)
            .toList();

        if (activeConnectors.isEmpty()) {
            return events;
        }

        int totalCurrent = network.getTotalCurrentOffered();
        int avgCurrentPerConnector = totalCurrent / activeConnectors.size();

        for (IHVConnector connector : activeConnectors) {
            int current = avgCurrentPerConnector; // Simplified calculation

            if (current > connector.getMaxCurrent()) {
                UUID nodeId = connector.getNodeId();
                int ticks = overcurrentTicks.getOrDefault(nodeId, 0) + 1;
                overcurrentTicks.put(nodeId, ticks);

                events.add(new FailureEvent(
                    FailureType.OVERCURRENT,
                    nodeId,
                    connector.getPosition(),
                    "Current " + current + "A exceeds rating " + connector.getMaxCurrent() + "A"
                ));

                // Check for burnout (5 seconds at 20 ticks/sec)
                if (ticks > burnoutThresholdTicks) {
                    events.add(new FailureEvent(
                        FailureType.BURNOUT,
                        nodeId,
                        connector.getPosition(),
                        "Sustained overcurrent caused burnout"
                    ));

                    connector.onFailure(FailureType.BURNOUT);
                    overcurrentTicks.remove(nodeId); // Reset after burnout
                }
            } else {
                overcurrentTicks.remove(connector.getNodeId());
            }
        }

        return events;
    }

    private List<FailureEvent> detectBrownouts(IHVNetwork network) {
        List<FailureEvent> events = new ArrayList<>();

        for (IHVLoad load : network.getLoads()) {
            if (!load.isActive()) continue;

            // TODO: Track delivered current per load
            // For now, we check if network has insufficient supply
            int totalOffered = network.getTotalCurrentOffered();
            int totalRequested = network.getTotalCurrentRequested();

            if (totalOffered < totalRequested) {
                events.add(new FailureEvent(
                    FailureType.BROWNOUT,
                    load.getNodeId(),
                    load.getPosition(),
                    "Insufficient power: " + totalOffered + "A offered, " + totalRequested + "A requested"
                ));

                load.onBrownout();
            }
        }

        return events;
    }

    public void reset() {
        overcurrentTicks.clear();
    }

    public static class FailureEvent {
        private final long timestamp;
        private final FailureType type;
        private final UUID nodeId;
        private final BlockPos position;
        private final String message;

        public FailureEvent(FailureType type, UUID nodeId, BlockPos position, String message) {
            this.timestamp = System.currentTimeMillis();
            this.type = type;
            this.nodeId = nodeId;
            this.position = position;
            this.message = message;
        }

        public long getTimestamp() {
            return timestamp;
        }

        public FailureType getType() {
            return type;
        }

        public UUID getNodeId() {
            return nodeId;
        }

        public BlockPos getPosition() {
            return position;
        }

        public String getMessage() {
            return message;
        }

        @Override
        public String toString() {
            return "FailureEvent{" +
                "type=" + type +
                ", node=" + nodeId +
                ", message='" + message + '\'' +
                '}';
        }
    }
}
