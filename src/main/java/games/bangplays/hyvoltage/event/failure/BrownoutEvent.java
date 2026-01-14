package games.bangplays.hyvoltage.event.failure;

import games.bangplays.hyvoltage.api.electrical.IHVLoad;

import java.util.UUID;

/**
 * Emitted when a load receives less current than requested.
 *
 * <p>Brownout occurs when:</p>
 * <ul>
 *   <li>Total power demand exceeds total supply in the network</li>
 *   <li>Distance loss significantly reduces delivered current</li>
 *   <li>Storage devices are depleted and can't supplement demand</li>
 * </ul>
 *
 * <p>During brownout, loads receive only a fraction of their requested power.
 * Machine processes slow down,暂停, or may fail entirely depending on the severity.</p>
 *
 * <p>Unlike overcurrent/overvoltage, brownout is not a failure condition but a normal
 * operational state when supply is insufficient. Mods should handle this gracefully
 * (e.g., machines slow down rather than exploding).</p>
 */
public class BrownoutEvent {

    private final long timestamp;
    private final UUID networkId;
    private final IHVLoad load;
    private final int requestedCurrent;
    private final int deliveredCurrent;
    private final int deficitCurrent;
    private final int satisfactionPercentage;

    /**
     * Create a new brownout event.
     *
     * @param networkId the network experiencing brownout
     * @param load the affected load
     * @param requestedCurrent the current the load requested
     * @param deliveredCurrent the current actually delivered
     */
    public BrownoutEvent(UUID networkId, IHVLoad load, int requestedCurrent, int deliveredCurrent) {
        this.timestamp = System.currentTimeMillis();
        this.networkId = networkId;
        this.load = load;
        this.requestedCurrent = requestedCurrent;
        this.deliveredCurrent = deliveredCurrent;
        this.deficitCurrent = requestedCurrent - deliveredCurrent;
        this.satisfactionPercentage = requestedCurrent > 0
            ? (deliveredCurrent * 100) / requestedCurrent
            : 100;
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
     * Get the network ID where brownout occurred.
     *
     * @return network UUID
     */
    public UUID getNetworkId() {
        return networkId;
    }

    /**
     * Get the load that experienced brownout.
     *
     * @return the affected load
     */
    public IHVLoad getLoad() {
        return load;
    }

    /**
     * Get the current that the load requested.
     *
     * @return requested current in HyAmps
     */
    public int getRequestedCurrent() {
        return requestedCurrent;
    }

    /**
     * Get the current actually delivered to the load.
     *
     * @return delivered current in HyAmps
     */
    public int getDeliveredCurrent() {
        return deliveredCurrent;
    }

    /**
     * Get the current deficit (requested - delivered).
     *
     * @return deficit in HyAmps
     */
    public int getDeficitCurrent() {
        return deficitCurrent;
    }

    /**
     * Get the satisfaction percentage.
     *
     * <p>This is what percentage of the requested current was actually delivered.
     * A value of 50 means the load is operating at half power.</p>
     *
     * @return satisfaction percentage (0-100)
     */
    public int getSatisfactionPercentage() {
        return satisfactionPercentage;
    }

    /**
     * Check if this is a severe brownout (less than 25% satisfaction).
     *
     * @return true if severe
     */
    public boolean isSevere() {
        return satisfactionPercentage < 25;
    }

    /**
     * Check if this is a moderate brownout (25-75% satisfaction).
     *
     * @return true if moderate
     */
    public boolean isModerate() {
        return satisfactionPercentage >= 25 && satisfactionPercentage < 75;
    }

    /**
     * Check if this is a minor brownout (75-99% satisfaction).
     *
     * @return true if minor
     */
    public boolean isMinor() {
        return satisfactionPercentage >= 75 && satisfactionPercentage < 100;
    }

    @Override
    public String toString() {
        return "BrownoutEvent{" +
            "networkId=" + networkId +
            ", load=" + load.getNodeId() +
            ", requested=" + requestedCurrent + "A" +
            ", delivered=" + deliveredCurrent + "A" +
            ", deficit=" + deficitCurrent + "A" +
            ", satisfaction=" + satisfactionPercentage + "%" +
            '}';
    }
}
