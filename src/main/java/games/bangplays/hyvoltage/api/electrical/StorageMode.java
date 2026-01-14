package games.bangplays.hyvoltage.api.electrical;

/**
 * Operating mode for storage devices.
 *
 * <p>Storage devices (batteries) can act as either sources or loads depending on their mode.
 * This allows for flexible energy management systems.</p>
 */
public enum StorageMode {

    /**
     * Charging - accepting power from the network.
     * <p>The storage acts as a load, consuming power to store energy.</p>
     */
    CHARGE("Charging"),

    /**
     * Discharging - providing power to the network.
     * <p>The storage acts as a source, releasing stored energy.</p>
     */
    DISCHARGE("Discharging"),

    /**
     * Idle - not participating in power transfer.
     * <p>The storage neither charges nor discharges.</p>
     */
    IDLE("Idle");

    private final String displayName;

    StorageMode(String displayName) {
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
     * Check if this mode consumes power.
     *
     * @return true if mode acts as a load
     */
    public boolean isConsumer() {
        return this == CHARGE;
    }

    /**
     * Check if this mode provides power.
     *
     * @return true if mode acts as a source
     */
    public boolean isProvider() {
        return this == DISCHARGE;
    }

    /**
     * Check if this mode is passive.
     *
     * @return true if mode neither consumes nor provides power
     */
    public boolean isPassive() {
        return this == IDLE;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
