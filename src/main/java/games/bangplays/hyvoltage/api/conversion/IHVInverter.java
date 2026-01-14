package games.bangplays.hyvoltage.api.conversion;

import games.bangplays.hyvoltage.api.electrical.ElectricalDomain;
import games.bangplays.hyvoltage.api.electrical.VoltageTier;

/**
 * A DC-to-AC power inverter.
 *
 * <p>Inverters convert direct current (DC) to alternating current (AC).
 * In the HyVoltage system, this is primarily used to connect DC power sources
 * to the TX (transmission) tier, which is AC-based.</p>
 *
 * <h3>Use Cases</h3>
 * <ul>
 *   <li>Connecting DC generators (solar, battery) to long-distance TX transmission lines</li>
 *   <li>Powering AC-specific loads from DC storage</li>
 *   <li>Interface between DC distribution and AC transmission</li>
 * </ul>
 *
 * <h3>Conversion Formula</h3>
 * <pre>
 * OutputPower = InputPower × Efficiency
 * OutputCurrent = OutputPower / OutputVoltage
 * </pre>
 *
 * <h3>Implementation Notes</h3>
 * <p>Inverters should:</p>
 * <ul>
 *   <li>Have input domain = DC, output domain = AC</li>
 *   <li>Typically step up from EHV DC to TX AC for transmission</li>
 *   <li>Be registered in both a DC network and the TX AC network</li>
 *   <li>Maintain separate network contexts for input and output sides</li>
 * </ul>
 *
 * <h3>Real-World Context</h3>
 * <p>In real electrical grids, inverters are essential for:</p>
 * <ul>
 *   <li>Solar farms feeding into the AC grid</li>
 *   <li>Battery energy storage systems (BESS) outputting to AC transmission</li>
 *   <li>Variable frequency drives (VFDs) for motor control</li>
 * </ul>
 */
public interface IHVInverter extends IHVConverter {

    /**
     * Get the input voltage tier (DC side).
     *
     * <p>Typically EHV for inverters feeding into TX transmission.</p>
     *
     * @return input voltage tier (DC)
     */
    @Override
    VoltageTier getInputTier();

    /**
     * Get the output voltage tier (AC side).
     *
     * <p>Typically TX (11,000V AC) for long-distance transmission.</p>
     *
     * @return output voltage tier (AC)
     */
    @Override
    VoltageTier getOutputTier();

    /**
     * Get the input electrical domain.
     *
     * <p>Always DC for inverters.</p>
     *
     * @return {@link ElectricalDomain#DC}
     */
    @Override
    default ElectricalDomain getInputDomain() {
        return ElectricalDomain.DC;
    }

    /**
     * Get the output electrical domain.
     *
     * <p>Always AC for inverters.</p>
     *
     * @return {@link ElectricalDomain#AC}
     */
    @Override
    default ElectricalDomain getOutputDomain() {
        return ElectricalDomain.AC;
    }

    /**
     * Get the output AC frequency in Hz.
     *
     * <p>In HyVoltage, this is typically 50Hz or 60Hz depending on configuration.
     * Mods can use this for simulation or display purposes.</p>
     *
     * @return AC frequency in Hz
     */
    int getOutputFrequency();

    /**
     * Set the output AC frequency.
     *
     * <p>Most grid-tied inverters operate at fixed frequency (50Hz or 60Hz).</p>
     *
     * @param frequency frequency in Hz
     */
    void setOutputFrequency(int frequency);

    /**
     * Check if this inverter is grid-synced.
     *
     * <p>Grid-synced inverters match their output phase and frequency to the AC network.
     * This is required for connecting to TX transmission lines.</p>
     *
     * @return true if synced to the AC network
     */
    boolean isGridSynced();

    /**
     * Set the grid-synced state.
     *
     * @param synced true if synced to the AC network
     */
    void setGridSynced(boolean synced);

    /**
     * Get the total harmonic distortion (THD) of the output waveform.
     *
     * <p>Lower THD indicates cleaner AC output. THD is measured as a percentage.</p>
     *
     * @return THD percentage (0-100)
     */
    int getTHD();

    /**
     * Set the total harmonic distortion.
     *
     * <p>Called by simulation to update THD based on load and inverter quality.</p>
     *
     * @param thd THD percentage
     */
    void setTHD(int thd);
}
