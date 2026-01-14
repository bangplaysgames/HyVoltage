package games.bangplays.hyvoltage.event.network;

import games.bangplays.hyvoltage.api.electrical.VoltageTier;

import java.util.UUID;

/**
 * Emitted when a new power network is formed.
 */
public class NetworkFormedEvent {

    private final long timestamp;
    private final UUID networkId;
    private final VoltageTier tier;
    private final int nodeCount;

    public NetworkFormedEvent(UUID networkId, VoltageTier tier, int nodeCount) {
        this.timestamp = System.currentTimeMillis();
        this.networkId = networkId;
        this.tier = tier;
        this.nodeCount = nodeCount;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public UUID getNetworkId() {
        return networkId;
    }

    public VoltageTier getTier() {
        return tier;
    }

    public int getNodeCount() {
        return nodeCount;
    }

    @Override
    public String toString() {
        return "NetworkFormedEvent{" +
            "networkId=" + networkId +
            ", tier=" + tier +
            ", nodes=" + nodeCount +
            '}';
    }
}
