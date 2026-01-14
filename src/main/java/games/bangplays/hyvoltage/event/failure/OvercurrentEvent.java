package games.bangplays.hyvoltage.event.failure;

import games.bangplays.hyvoltage.api.electrical.IHVConnector;

import java.util.UUID;

/**
 * Emitted when a connector experiences overcurrent.
 *
 * <p>Overcurrent occurs when the current flowing through a connector exceeds its rated maximum.
 * This can happen when:</p>
 * <ul>
 *   <li>Too many loads are connected on the network</li>
 *   <li>A high-current source is connected without proper cabling</li>
 *   <li>Network topology changes concentrate current through a single path</li>
 * </ul>
 *
 * <p>Connectors in sustained overcurrent condition will heat up and may eventually fail
 * (see ComponentFailureEvent). The FailureDetector tracks how long overcurrent persists.</p>
 */
public class OvercurrentEvent {

    private final long timestamp;
    private final UUID networkId;
    private final IHVConnector connector;
    private final int actualCurrent;
    private final int ratedCurrent;
    private final int overcurrentAmount;
    private final int sustainedTicks;

    /**
     * Create a new overcurrent event.
     *
     * @param networkId the network experiencing overcurrent
     * @param connector the affected connector
     * @param actualCurrent the actual current flowing through the connector
     * @param ratedCurrent the connector's rated maximum current
     * @param sustainedTicks how many ticks this connector has been in overcurrent
     */
    public OvercurrentEvent(UUID networkId, IHVConnector connector, int actualCurrent, int ratedCurrent, int sustainedTicks) {
        this.timestamp = System.currentTimeMillis();
        this.networkId = networkId;
        this.connector = connector;
        this.actualCurrent = actualCurrent;
        this.ratedCurrent = ratedCurrent;
        this.overcurrentAmount = actualCurrent - ratedCurrent;
        this.sustainedTicks = sustainedTicks;
    }

    /**
     * Get the timestamp when this event occurred.
     *
     * @return epoch milliseconds
     */
    public long getTimestamp() {
        return timestamp;
    }

    /**
     * Get the network ID where overcurrent occurred.
     *
     * @return network UUID
     */
    public UUID getNetworkId() {
        return networkId;
    }

    /**
     * Get the connector that experienced overcurrent.
     *
     * @return the affected connector
     */
    public IHVConnector getConnector() {
        return connector;
    }

    /**
     * Get the actual current flowing through the connector.
     *
     * @return actual current in HyAmps
     */
    public int getActualCurrent() {
        return actualCurrent;
    }

    /**
     * Get the connector's rated maximum current.
     *
     * @return rated current in HyAmps
     */
    public int getRatedCurrent() {
        return ratedCurrent;
    }

    /**
     * Get the amount by which current exceeds the rated value.
     *
     * @return overcurrent amount in HyAmps
     */
    public int getOvercurrentAmount() {
        return overcurrentAmount;
    }

    /**
     * Get the severity of the overcurrent as a percentage.
     *
     * <p>Severity = (overcurrent / rated current) * 100</p>
     *
     * @return severity percentage (0-100+)
     */
    public int getSeverityPercentage() {
        if (ratedCurrent == 0) {
            return 100; // Avoid division by zero, treat as maximum severity
        }
        return (overcurrentAmount * 100) / ratedCurrent;
    }

    /**
     * Get how many ticks this connector has been in overcurrent condition.
     *
     * <p>Connectors typically fail after sustained overcurrent for a threshold period.
     * Mods can use this to show warning effects before failure occurs.</p>
     *
     * @return number of ticks of sustained overcurrent
     */
    public int getSustainedTicks() {
        return sustainedTicks;
    }

    /**
     * Check if this overcurrent event indicates imminent failure.
     *
     * <p>Imminent failure is typically when sustained ticks exceed 80% of the burnout threshold.</p>
     *
     * @return true if failure is imminent
     */
    public boolean isImminentFailure() {
        // Default burnout threshold is 100 ticks (5 seconds at 20 TPS)
        // Imminent failure at 80 ticks
        return sustainedTicks >= 80;
    }

    @Override
    public String toString() {
        return "OvercurrentEvent{" +
            "networkId=" + networkId +
            ", connector=" + connector.getNodeId() +
            ", actual=" + actualCurrent + "A" +
            ", rated=" + ratedCurrent + "A" +
            ", over=" + overcurrentAmount + "A" +
            ", severity=" + getSeverityPercentage() + "%" +
            ", sustained=" + sustainedTicks + " ticks" +
            ", imminent=" + isImminentFailure() +
            '}';
    }
}
