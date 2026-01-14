package games.bangplays.hyvoltage.event.failure;

import games.bangplays.hyvoltage.api.electrical.IHVNode;

import java.util.UUID;

/**
 * Emitted when a component fails due to sustained electrical stress.
 *
 * <p>Component failures occur when:</p>
 * <ul>
 *   <li>A connector experiences sustained overcurrent beyond burnout threshold</li>
 *   <li>A connector experiences sustained overvoltage beyond breakdown threshold</li>
 *   <li>A storage device experiences catastrophic failure</li>
 * </ul>
 *
 * <p>When a component fails, it is permanently removed from the network and must be replaced
 * by the player. This event allows mods to trigger visual effects, sounds, or drops.</p>
 */
public class ComponentFailureEvent {

    /**
     * The type of failure that occurred.
     */
    public enum FailureType {
        /**
         * Connector burned out due to sustained overcurrent.
         */
        BURNOUT,

        /**
         * Connector broke down due to sustained overvoltage.
         */
        BREAKDOWN,

        /**
         * Storage unit experienced catastrophic internal failure.
         */
        CATASTROPHIC,

        /**
         * Component failed for an unknown reason.
         */
        UNKNOWN
    }

    private final long timestamp;
    private final UUID networkId;
    private final IHVNode component;
    private final FailureType failureType;
    private final int stressDuration;
    private final int stressMagnitude;

    /**
     * Create a new component failure event.
     *
     * @param networkId the network where the component failed
     * @param component the component that failed
     * @param failureType the type of failure
     * @param stressDuration how long the component was under stress (in ticks)
     * @param stressMagnitude the magnitude of stress (voltage or current over limit)
     */
    public ComponentFailureEvent(UUID networkId, IHVNode component, FailureType failureType, int stressDuration, int stressMagnitude) {
        this.timestamp = System.currentTimeMillis();
        this.networkId = networkId;
        this.component = component;
        this.failureType = failureType;
        this.stressDuration = stressDuration;
        this.stressMagnitude = stressMagnitude;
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
     * Get the network ID where the component failed.
     *
     * @return network UUID
     */
    public UUID getNetworkId() {
        return networkId;
    }

    /**
     * Get the component that failed.
     *
     * <p>After this event, the component should be removed from the network and marked as inactive.</p>
     *
     * @return the failed component
     */
    public IHVNode getComponent() {
        return component;
    }

    /**
     * Get the type of failure that occurred.
     *
     * @return failure type
     */
    public FailureType getFailureType() {
        return failureType;
    }

    /**
     * Get how long the component was under stress before failure.
     *
     * @return stress duration in ticks
     */
    public int getStressDuration() {
        return stressDuration;
    }

    /**
     * Get the magnitude of stress that caused the failure.
     *
     * <p>For burnout: this is the overcurrent amount in HyAmps.</p>
     * <p>For breakdown: this is the overvoltage amount in HyVolts.</p>
     *
     * @return stress magnitude
     */
    public int getStressMagnitude() {
        return stressMagnitude;
    }

    /**
     * Check if this failure was due to overcurrent.
     *
     * @return true if failure was burnout type
     */
    public boolean isBurnout() {
        return failureType == FailureType.BURNOUT;
    }

    /**
     * Check if this failure was due to overvoltage.
     *
     * @return true if failure was breakdown type
     */
    public boolean isBreakdown() {
        return failureType == FailureType.BREAKDOWN;
    }

    /**
     * Check if this failure was catastrophic (storage failure).
     *
     * @return true if failure was catastrophic type
     */
    public boolean isCatastrophic() {
        return failureType == FailureType.CATASTROPHIC;
    }

    @Override
    public String toString() {
        return "ComponentFailureEvent{" +
            "networkId=" + networkId +
            ", component=" + component.getNodeId() +
            ", type=" + failureType +
            ", stressDuration=" + stressDuration + " ticks" +
            ", stressMagnitude=" + stressMagnitude +
            '}';
    }
}
