package games.bangplays.hyvoltage.event.network;

import java.util.List;
import java.util.UUID;

/**
 * Emitted when a network splits into multiple networks.
 */
public class NetworkSplitEvent {

    private final long timestamp;
    private final UUID originalNetworkId;
    private final List<UUID> resultingNetworkIds;

    public NetworkSplitEvent(UUID originalNetworkId, List<UUID> resultingNetworkIds) {
        this.timestamp = System.currentTimeMillis();
        this.originalNetworkId = originalNetworkId;
        this.resultingNetworkIds = resultingNetworkIds;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public UUID getOriginalNetworkId() {
        return originalNetworkId;
    }

    public List<UUID> getResultingNetworkIds() {
        return resultingNetworkIds;
    }

    @Override
    public String toString() {
        return "NetworkSplitEvent{" +
            "original=" + originalNetworkId +
            ", result=" + resultingNetworkIds +
            '}';
    }
}
