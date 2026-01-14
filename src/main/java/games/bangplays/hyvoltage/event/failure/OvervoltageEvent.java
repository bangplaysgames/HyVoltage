package games.bangplays.hyvoltage.event.failure;

import games.bangplays.hyvoltage.api.electrical.IHVConnector;

import java.util.UUID;

/**
 * Emitted when a connector experiences overvoltage.
 *
 * <p>Overvoltage occurs when the voltage in a network exceeds the connector's rated voltage.
 * This can happen when:</p>
 * <ul>
 *   <li>A higher-tier source is connected to a lower-tier network</li>
 *   <li>Multiple sources push voltage beyond safe limits</li>
 *   <li>A voltage converter fails and passes through unchecked voltage</li>
 * </ul>
 *
 * <p>Connectors in sustained overvoltage condition may eventually fail (see ComponentFailureEvent).</p>
 */
public class OvervoltageEvent {

    private final long timestamp;
    private final UUID networkId;
    private final IHVConnector connector;
    private final int actualVoltage;
    private final int ratedVoltage;
    private final int overvoltageAmount;

    /**
     * Create a new overvoltage event.
     *
     * @param networkId the network experiencing overvoltage
     * @param connector the affected connector
     * @param actualVoltage the actual voltage measured
     * @param ratedVoltage the connector's rated maximum voltage
     */
    public OvervoltageEvent(UUID networkId, IHVConnector connector, int actualVoltage, int ratedVoltage) {
        this.timestamp = System.currentTimeMillis();
        this.networkId = networkId;
        this.connector = connector;
        this.actualVoltage = actualVoltage;
        this.ratedVoltage = ratedVoltage;
        this.overvoltageAmount = actualVoltage - ratedVoltage;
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
     * Get the network ID where overvoltage occurred.
     *
     * @return network UUID
     */
    public UUID getNetworkId() {
        return networkId;
    }

    /**
     * Get the connector that experienced overvoltage.
     *
     * @return the affected connector
     */
    public IHVConnector getConnector() {
        return connector;
    }

    /**
     * Get the actual voltage measured.
     *
     * @return actual voltage in HyVolts
     */
    public int getActualVoltage() {
        return actualVoltage;
    }

    /**
     * Get the connector's rated maximum voltage.
     *
     * @return rated voltage in HyVolts
     */
    public int getRatedVoltage() {
        return ratedVoltage;
    }

    /**
     * Get the amount by which voltage exceeds the rated value.
     *
     * @return overvoltage amount in HyVolts
     */
    public int getOvervoltageAmount() {
        return overvoltageAmount;
    }

    /**
     * Get the severity of the overvoltage as a percentage.
     *
     * <p>Severity = (overvoltage / rated voltage) * 100</p>
     *
     * @return severity percentage (0-100+)
     */
    public int getSeverityPercentage() {
        if (ratedVoltage == 0) {
            return 100; // Avoid division by zero, treat as maximum severity
        }
        return (overvoltageAmount * 100) / ratedVoltage;
    }

    @Override
    public String toString() {
        return "OvervoltageEvent{" +
            "networkId=" + networkId +
            ", connector=" + connector.getNodeId() +
            ", actual=" + actualVoltage + "V" +
            ", rated=" + ratedVoltage + "V" +
            ", over=" + overvoltageAmount + "V" +
            ", severity=" + getSeverityPercentage() + "%" +
            '}';
    }
}
