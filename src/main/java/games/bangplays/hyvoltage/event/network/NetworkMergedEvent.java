package games.bangplays.hyvoltage.event.network;

import java.util.List;
import java.util.UUID;

/**
 * Emitted when multiple networks merge into one.
 */
public class NetworkMergedEvent {

    private final long timestamp;
    private final List<UUID> mergedNetworks;
    private final UUID resultingNetworkId;

    public NetworkMergedEvent(List<UUID> mergedNetworks, UUID resultingNetworkId) {
        this.timestamp = System.currentTimeMillis();
        this.mergedNetworks = mergedNetworks;
        this.resultingNetworkId = resultingNetworkId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public List<UUID> getMergedNetworks() {
        return mergedNetworks;
    }

    public UUID getResultingNetworkId() {
        return resultingNetworkId;
    }

    @Override
    public String toString() {
        return "NetworkMergedEvent{" +
            "merged=" + mergedNetworks +
            ", into=" + resultingNetworkId +
            '}';
    }
}
