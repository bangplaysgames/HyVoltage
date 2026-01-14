package games.bangplays.hyvoltage.api.conversion;

import games.bangplays.hyvoltage.api.electrical.ElectricalDomain;
import games.bangplays.hyvoltage.api.electrical.VoltageTier;

/**
 * A DC-to-DC voltage converter.
 *
 * <p>DC-DC converters change voltage levels while remaining in the DC domain.
 * They are the most common type of converter, used to:</p>
 *
 * <ul>
 *   <li><strong>Step up:</strong> Low voltage → Medium/High voltage for efficient transmission</li>
 *   <li><strong>Step down:</strong> High voltage → Low voltage for machine operation</li>
 *   <li><strong>Match tiers:</strong> Connect generators and machines of different voltage tiers</li>
 * </ul>
 *
 * <h3>Conversion Formula</h3>
 * <pre>
 * OutputPower = InputPower × Efficiency
 * OutputCurrent = OutputPower / OutputVoltage
 * </pre>
 *
 * <h3>Examples</h3>
 * <ul>
 *   <li>LV → MV: Step up for medium-distance transmission</li>
 *   <li>MV → LV: Step down for machine operation</li>
 *   <li>HV → MV: Step down from transmission to distribution</li>
 * </ul>
 *
 * <h3>Implementation Notes</h3>
 * <p>DC-DC converters should:</p>
 * <ul>
 *   <li>Maintain different voltage tiers on input vs output sides</li>
 *   <li>Have electrical domain = DC on both sides</li>
 *   <li>Be registered in two separate networks (one per tier)</li>
 *   <li>Track power flow and temperature for overload detection</li>
 * </ul>
 */
public interface IHVDCDCConverter extends IHVConverter {

    /**
     * Get the input voltage tier.
     *
     * <p>For DC-DC converters, this can be any DC tier (LV, MV, HV, EHV).</p>
     *
     * @return input voltage tier (DC)
     */
    @Override
    VoltageTier getInputTier();

    /**
     * Get the output voltage tier.
     *
     * <p>Must be a different DC tier than getInputTier().</p>
     *
     * @return output voltage tier (DC)
     */
    @Override
    VoltageTier getOutputTier();

    /**
     * Get the input electrical domain.
     *
     * <p>Always DC for DC-DC converters.</p>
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
     * <p>Always DC for DC-DC converters.</p>
     *
     * @return {@link ElectricalDomain#DC}
     */
    @Override
    default ElectricalDomain getOutputDomain() {
        return ElectricalDomain.DC;
    }

    /**
     * Check if this is a step-up converter (output voltage > input voltage).
     *
     * @return true if stepping up voltage
     */
    default boolean isStepUp() {
        return getOutputTier().getNominalVoltage() > getInputTier().getNominalVoltage();
    }

    /**
     * Check if this is a step-down converter (output voltage < input voltage).
     *
     * @return true if stepping down voltage
     */
    default boolean isStepDown() {
        return getOutputTier().getNominalVoltage() < getInputTier().getNominalVoltage();
    }

    /**
     * Get the voltage conversion ratio.
     *
     * <p>Ratio = OutputVoltage / InputVoltage</p>
     * <p>For step-up: ratio > 1.0</p>
     * <p>For step-down: ratio < 1.0</p>
     *
     * @return voltage conversion ratio
     */
    default float getVoltageRatio() {
        int inputVoltage = getInputTier().getNominalVoltage();
        int outputVoltage = getOutputTier().getNominalVoltage();
        return inputVoltage > 0 ? (float) outputVoltage / inputVoltage : 1.0f;
    }
}
