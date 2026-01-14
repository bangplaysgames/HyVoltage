package games.bangplays.hyvoltage.api.electrical;

/**
 * Types of component failure.
 *
 * <p>These represent different failure modes that can occur in electrical components.
 * When a failure is detected, HyVoltage emits an event and calls the component's
 * {@link IHVConnector#onFailure(FailureType)} method.</p>
 *
 * <p>The mod implementing the component decides what happens (e.g., remove cable,
 * spawn particles, damage entities, etc.). HyVoltage only emits the event.</p>
 */
public enum FailureType {

    /**
     * Overvoltage failure.
     * <p>Occurs when network voltage exceeds component's maximum voltage rating.</p>
     * <p>Can cause immediate or rapid failure of the component.</p>
     */
    OVERVOLTAGE("Overvoltage"),

    /**
     * Overcurrent failure.
     * <p>Occurs when current through component exceeds its ampacity (max current).</p>
     * <p>This is a single-tick overcurrent event. Sustained overcurrent leads to BURNOUT.</p>
     */
    OVERCURRENT("Overcurrent"),

    /**
     * Burnout failure.
     * <p>Occurs when sustained overcurrent exceeds the threshold (default: 100 ticks / 5 seconds).</p>
     * <p>Indicates permanent damage to the component.</p>
     */
    BURNOUT("Burnout");

    private final String displayName;

    FailureType(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Get the display name.
     *
     * @return display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Check if this is a voltage-related failure.
     *
     * @return true if overvoltage
     */
    public boolean isVoltageFailure() {
        return this == OVERVOLTAGE;
    }

    /**
     * Check if this is a current-related failure.
     *
     * @return true if overcurrent or burnout
     */
    public boolean isCurrentFailure() {
        return this == OVERCURRENT || this == BURNOUT;
    }

    /**
     * Check if this is a permanent failure.
     *
     * @return true if burnout (permanent damage)
     */
    public boolean isPermanent() {
        return this == BURNOUT;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
