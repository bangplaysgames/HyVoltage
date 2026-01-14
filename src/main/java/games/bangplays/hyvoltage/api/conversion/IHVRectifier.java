package games.bangplays.hyvoltage.api.conversion;

import games.bangplays.hyvoltage.api.electrical.ElectricalDomain;
import games.bangplays.hyvoltage.api.electrical.VoltageTier;

/**
 * An AC-to-DC power rectifier.
 *
 * <p>Rectifiers convert alternating current (AC) to direct current (DC).
 * In the HyVoltage system, this is used to connect TX (transmission) AC lines
 * to DC distribution networks.</p>
 *
 * <h3>Use Cases</h3>
 * <ul>
 *   <li>Connecting long-distance TX transmission to DC distribution networks</li>
 *   <li>Converting grid AC power for DC-based machines and storage</li>
 *   <li>Interface between AC transmission and DC microgrids</li>
 * </ul>
 *
 * <h3>Conversion Formula</h3>
 * <pre>
 * OutputPower = InputPower × Efficiency
 * OutputCurrent = OutputPower / OutputVoltage
 * </pre>
 *
 * <h3>Implementation Notes</h3>
 * <p>Rectifiers should:</p>
 * <ul>
 *   <li>Have input domain = AC, output domain = DC</li>
 *   <li>Typically step down from TX AC to EHV/HV DC for distribution</li>
 *   <li>Be registered in both the TX AC network and a DC distribution network</li>
 *   <li>Maintain separate network contexts for input and output sides</li>
 * </ul>
 *
 * <h3>Real-World Context</h3>
 * <p>In real electrical grids, rectifiers are essential for:</p>
 * <ul>
 *   <li> HVDC (High Voltage Direct Current) transmission lines</li>
 *   <li>Battery charging from AC grid power</li>
 *   <li>DC motor drives from AC supply</li>
 *   <li>Electrolysis processes (hydrogen production, etc.)</li>
 * </ul>
 *
 * <h3>Rectifier Types</h3>
 * <ul>
 *   <li><strong>Half-wave:</strong> Simple, inefficient, poor quality DC</li>
 *   <li><strong>Full-wave bridge:</strong> Better efficiency, smoother output</li>
 *   <li><strong>Three-phase:</strong> Industrial grade, very smooth DC output</li>
 * </ul>
 */
public interface IHVRectifier extends IHVConverter {

    /**
     * The type of rectifier circuit.
     */
    enum RectifierType {
        /**
         * Half-wave rectifier - simplest, lowest efficiency (~40-50%).
         */
        HALF_WAVE,

        /**
         * Full-wave center-tap - moderate efficiency (~75-80%).
         */
        FULL_WAVE_CENTER_TAP,

        /**
         * Full-wave bridge - good efficiency (~80-90%).
         */
        FULL_WAVE_BRIDGE,

        /**
         * Three-phase rectifier - industrial grade, high efficiency (~95-98%).
         */
        THREE_PHASE
    }

    /**
     * Get the input voltage tier (AC side).
     *
     * <p>Typically TX (11,000V AC) from transmission lines.</p>
     *
     * @return input voltage tier (AC)
     */
    @Override
    VoltageTier getInputTier();

    /**
     * Get the output voltage tier (DC side).
     *
     * <p>Typically EHV or HV for distribution to lower-tier networks.</p>
     *
     * @return output voltage tier (DC)
     */
    @Override
    VoltageTier getOutputTier();

    /**
     * Get the input electrical domain.
     *
     * <p>Always AC for rectifiers.</p>
     *
     * @return {@link ElectricalDomain#AC}
     */
    @Override
    default ElectricalDomain getInputDomain() {
        return ElectricalDomain.AC;
    }

    /**
     * Get the output electrical domain.
     *
     * <p>Always DC for rectifiers.</p>
     *
     * @return {@link ElectricalDomain#DC}
     */
    @Override
    default ElectricalDomain getOutputDomain() {
        return ElectricalDomain.DC;
    }

    /**
     * Get the rectifier type.
     *
     * <p>The type affects efficiency, power quality, and cost.</p>
     *
     * @return rectifier type
     */
    RectifierType getRectifierType();

    /**
     * Set the rectifier type.
     *
     * @param type rectifier type
     */
    void setRectifierType(RectifierType type);

    /**
     * Get the input AC frequency in Hz.
     *
     * <p>This must match the TX network frequency (typically 50Hz or 60Hz).</p>
     *
     * @return input AC frequency in Hz
     */
    int getInputFrequency();

    /**
     * Set the input AC frequency.
     *
     * <p>Called when connecting to an AC network to track the grid frequency.</p>
     *
     * @param frequency frequency in Hz
     */
    void setInputFrequency(int frequency);

    /**
     * Get the DC output ripple voltage.
     *
     * <p>Ripple is the AC component remaining on the DC output.
     * Lower ripple indicates better quality DC output.</p>
     *
     * @return ripple voltage in HyVolts
     */
    int getRippleVoltage();

    /**
     * Set the DC output ripple voltage.
     *
     * <p>Called by simulation to update ripple based on rectifier type and load.</p>
     *
     * @param ripple ripple voltage in HyVolts
     */
    void setRippleVoltage(int ripple);

    /**
     * Check if this rectifier includes filtering.
     *
     * <p>Filtering (capacitors, inductors) reduces ripple for cleaner DC output.</p>
     *
     * @return true if filtered
     */
    boolean hasFiltering();

    /**
     * Set whether this rectifier includes filtering.
     *
     * @param filtered true if filtered output
     */
    void setFiltering(boolean filtered);

    /**
     * Get the estimated efficiency based on rectifier type.
     *
     * <p>This is a baseline efficiency before considering other factors.</p>
     *
     * @return baseline efficiency percentage (0-100)
     */
    default int getBaseEfficiency() {
        switch (getRectifierType()) {
            case HALF_WAVE:
                return 45;
            case FULL_WAVE_CENTER_TAP:
                return 78;
            case FULL_WAVE_BRIDGE:
                return 85;
            case THREE_PHASE:
                return 96;
            default:
                return 80;
        }
    }
}
