package games.bangplays.hyvoltage.api.electrical;

/**
 * Standardized voltage tiers for HyVoltage power networks.
 *
 * <p>Each tier has a nominal voltage and electrical domain.
 * All components on a network must operate at the same voltage tier.</p>
 *
 * <h2>Voltage Tiers</h2>
 * <ul>
 *   <li><b>LV (Low Voltage)</b> - 48V DC, for basic machines and local distribution</li>
 *   <li><b>MV (Medium Voltage)</b> - 240V DC, for intermediate distribution</li>
 *   <li><b>HV (High Voltage)</b> - 480V DC, for main facility distribution</li>
 *   <li><b>EHV (Extra High Voltage)</b> - 4,160V DC, for long-distance DC transmission</li>
 *   <li><b>TX (Transmission)</b> - 11,000V AC, for very long-distance lossless transmission</li>
 * </ul>
 *
 * <h2>Distance Loss</h2>
 * <p>All tiers except TX have distance loss: 1 HyAmp lost per 10 blocks of cable.</p>
 * <p>TX tier is lossless but requires DC↔AC conversion devices.</p>
 */
public enum VoltageTier {

    /**
     * Low Voltage - DC, lossy.
     * <p>Used for basic machines and local distribution.</p>
     */
    LV(48, ElectricalDomain.DC, true),

    /**
     * Medium Voltage - DC, lossy.
     * <p>Used for intermediate distribution.</p>
     */
    MV(240, ElectricalDomain.DC, true),

    /**
     * High Voltage - DC, lossy.
     * <p>Used for main power distribution within a facility.</p>
     */
    HV(480, ElectricalDomain.DC, true),

    /**
     * Extra High Voltage - DC, lossy.
     * <p>Used for long-distance transmission (DC).</p>
     */
    EHV(4160, ElectricalDomain.DC, true),

    /**
     * Transmission - AC, lossless.
     * <p>Used for very long-distance power transmission.</p>
     * <p>Requires DC↔AC conversion to connect to devices.</p>
     */
    TX(11000, ElectricalDomain.AC, false);

    private final int nominalVoltage;
    private final ElectricalDomain domain;
    private final boolean lossy;

    VoltageTier(int nominalVoltage, ElectricalDomain domain, boolean lossy) {
        this.nominalVoltage = nominalVoltage;
        this.domain = domain;
        this.lossy = lossy;
    }

    /**
     * Get the nominal voltage for this tier.
     *
     * @return nominal voltage in HyVolts
     */
    public int getNominalVoltage() {
        return nominalVoltage;
    }

    /**
     * Get the electrical domain (DC or AC).
     *
     * @return electrical domain
     */
    public ElectricalDomain getDomain() {
        return domain;
    }

    /**
     * Check if this tier has distance loss.
     *
     * @return true if distance loss applies, false if lossless (TX only)
     */
    public boolean isLossy() {
        return lossy;
    }

    /**
     * Get voltage tier by name.
     *
     * @param name tier name (case-insensitive)
     * @return voltage tier
     * @throws IllegalArgumentException if name doesn't match a tier
     */
    public static VoltageTier fromName(String name) {
        try {
            return valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown voltage tier: " + name +
                ". Valid tiers are: LV, MV, HV, EHV, TX");
        }
    }

    /**
     * Get the next higher voltage tier.
     *
     * @return next tier, or null if this is the highest tier
     */
    public VoltageTier nextTier() {
        switch (this) {
            case LV: return MV;
            case MV: return HV;
            case HV: return EHV;
            case EHV: return TX;
            case TX: return null;
            default: return null;
        }
    }

    /**
     * Get the next lower voltage tier.
     *
     * @return previous tier, or null if this is the lowest tier
     */
    public VoltageTier previousTier() {
        switch (this) {
            case LV: return null;
            case MV: return LV;
            case HV: return MV;
            case EHV: return HV;
            case TX: return EHV;
            default: return null;
        }
    }

    /**
     * Check if this tier is higher voltage than another.
     *
     * @param other the other tier
     * @return true if this tier has higher voltage
     */
    public boolean isHigherThan(VoltageTier other) {
        return this.ordinal() > other.ordinal();
    }

    /**
     * Check if this tier is lower voltage than another.
     *
     * @param other the other tier
     * @return true if this tier has lower voltage
     */
    public boolean isLowerThan(VoltageTier other) {
        return this.ordinal() < other.ordinal();
    }

    @Override
    public String toString() {
        return name() + " (" + nominalVoltage + "V " + domain + ")";
    }
}
