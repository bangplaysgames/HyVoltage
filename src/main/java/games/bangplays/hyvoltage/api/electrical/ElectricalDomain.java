package games.bangplays.hyvoltage.api.electrical;

/**
 * Electrical domain - Direct Current or Alternating Current.
 *
 * <h2>DC (Direct Current)</h2>
 * <p>Used for LV, MV, HV, and EHV tiers. All devices and storage operate on DC.</p>
 *
 * <h2>AC (Alternating Current)</h2>
 * <p>Used only for TX transmission tier. Requires DC↔AC conversion to connect to devices.</p>
 *
 * <p>Components on different domains cannot be directly connected - they must use
 * conversion devices (inverters, rectifiers).</p>
 */
public enum ElectricalDomain {

    /**
     * Direct Current.
     * <p>Used for LV, MV, HV, EHV tiers and all storage devices.</p>
     */
    DC("Direct Current"),

    /**
     * Alternating Current.
     * <p>Used only for TX transmission tier.</p>
     */
    AC("Alternating Current");

    private final String displayName;

    ElectricalDomain(String displayName) {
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
     * Get the opposite domain.
     *
     * @return opposite domain (DC ↔ AC)
     */
    public ElectricalDomain opposite() {
        return this == DC ? AC : DC;
    }

    @Override
    public String toString() {
        return name();
    }
}
