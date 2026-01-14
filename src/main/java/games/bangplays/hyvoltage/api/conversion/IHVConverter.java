package games.bangplays.hyvoltage.api.conversion;

import games.bangplays.hyvoltage.api.electrical.IHVNode;

/**
 * A converter that transforms electrical power between different forms.
 *
 * <p>Converters bridge networks of different voltage tiers or electrical domains.
 * They act as both a load (on the input side) and a source (on the output side).</p>
 *
 * <p>Conversion types:</p>
 * <ul>
 *   <li><strong>DC-DC:</strong> Changes voltage tier within DC domain</li>
 *   <li><strong>Inverter:</strong> Converts DC to AC</li>
 *   <li><strong>Rectifier:</strong> Converts AC to DC</li>
 * </ul>
 *
 * <h3>Conversion Efficiency</h3>
 * <p>All converters have efficiency less than 100%. Power is lost during conversion
 * as heat. The efficiency rating determines what percentage of input power becomes
 * output power.</p>
 *
 * <h3>Converter Behavior</h3>
 * <ul>
 *   <li>Converters are registered as TWO separate nodes (input and output)</li>
 *   <li>Each side belongs to a different network (different tier/domain)</li>
 *   <li>The converter maintains the link between its input and output sides</li>
 *   <li>Power flow is unidirectional (input → output)</li>
 * </ul>
 *
 * @see IHVDCDCConverter
 * @see IHVInverter
 * @see IHVRectifier
 */
public interface IHVConverter extends IHVNode {

    /**
     * Get the converter's efficiency rating.
     *
     * <p>Efficiency is the percentage of input power that becomes output power.
     * For example, 0.90 efficiency means 90% of input power is available as output.</p>
     *
     * <p>Efficiency is represented as an integer from 0-10000 where:
     * <ul>
     *   <li>10000 = 100.00% efficiency (perfect conversion)</li>
     *   <li>9000 = 90.00% efficiency</li>
     *   <li>5000 = 50.00% efficiency</li>
     * </ul></p>
     *
     * @return efficiency rating (0-10000)
     */
    int getEfficiency();

    /**
     * Get the efficiency as a floating-point value.
     *
     * <p>This is getEfficiency() / 10000.0 for calculations.</p>
     *
     * @return efficiency as a decimal (0.0-1.0)
     */
    default float getEfficiencyFactor() {
        return getEfficiency() / 10000.0f;
    }

    /**
     * Get the input voltage tier (the side that consumes power).
     *
     * @return input voltage tier
     */
    games.bangplays.hyvoltage.api.electrical.VoltageTier getInputTier();

    /**
     * Get the output voltage tier (the side that produces power).
     *
     * @return output voltage tier
     */
    games.bangplays.hyvoltage.api.electrical.VoltageTier getOutputTier();

    /**
     * Get the input electrical domain.
     *
     * @return input domain
     */
    games.bangplays.hyvoltage.api.electrical.ElectricalDomain getInputDomain();

    /**
     * Get the output electrical domain.
     *
     * @return output domain
     */
    games.bangplays.hyvoltage.api.electrical.ElectricalDomain getOutputDomain();

    /**
     * Get the maximum power this converter can handle.
     *
     * <p>Exceeding this capacity may cause the converter to fail.</p>
     *
     * @return maximum power in HyWatts
     */
    int getMaxPower();

    /**
     * Get the current power flowing through the converter.
     *
     * <p>This is the actual power being converted on the input side.</p>
     *
     * @return current power in HyWatts
     */
    int getCurrentPower();

    /**
     * Check if the converter is operating at maximum capacity.
     *
     * @return true if at or near max power
     */
    boolean isAtMaxCapacity();

    /**
     * Check if the converter is overloaded (exceeding max power).
     *
     * <p>Overloaded converters are at risk of failure.</p>
     *
     * @return true if overloaded
     */
    boolean isOverloaded();

    /**
     * Get the temperature of the converter.
     *
     * <p>Temperature rises during operation, especially when overloaded.
     * Mods can use this for visual effects or thermal shutdown mechanics.</p>
     *
     * @return temperature in arbitrary units (0-100 recommended)
     */
    int getTemperature();

    /**
     * Set the converter's temperature.
     *
     * <p>Called by the simulation system to update temperature based on load and efficiency.</p>
     *
     * @param temperature new temperature
     */
    void setTemperature(int temperature);

    /**
     * Get the temperature failure threshold.
     *
     * <p>When temperature reaches or exceeds this threshold, the converter fails.
     * A threshold of 0 disables temperature-based failure.</p>
     *
     * @return temperature threshold (0 to disable, default is 100)
     */
    int getTemperatureThreshold();

    /**
     * Set the temperature failure threshold.
     *
     * <p>When temperature reaches or exceeds this threshold, the converter fails.
     * Set to 0 to disable temperature-based failure completely.</p>
     *
     * @param threshold temperature threshold (0 to disable, recommended range 0-100)
     */
    void setTemperatureThreshold(int threshold);

    /**
     * Check if failure mechanics are enabled for this converter.
     *
     * <p>When disabled, the converter will not fail from temperature, overload, or stress,
     * though the tracking methods (hasFailed(), isOverloaded(), etc.) will still report true.
     * This allows mods to implement custom failure logic or disable failures entirely.</p>
     *
     * @return true if failure mechanics are enabled (default)
     */
    boolean isFailureEnabled();

    /**
     * Enable or disable failure mechanics for this converter.
     *
     * <p>When disabled, the converter will not call fail() even when experiencing
     * temperature threshold exceeded or overload. This is useful for:</p>
     * <ul>
     *   <li>Implementing custom failure logic in the mod</li>
     *   <li>Creating indestructible converters for creative mode</li>
     *   <li>Debugging power networks without interruption</li>
     * </ul>
     *
     * @param enabled true to enable failure mechanics, false to disable
     */
    void setFailureEnabled(boolean enabled);

    /**
     * Check if the converter has failed due to overload or heat.
     *
     * @return true if failed
     */
    boolean hasFailed();

    /**
     * Mark the converter as failed.
     *
     * <p>Failed converters no longer transfer power and must be replaced.</p>
     */
    void fail();

    /**
     * Get the input node ID (for network registration).
     *
     * <p>This is the same as getNodeId() - converters have one ID but exist in two networks.</p>
     *
     * @return input node UUID
     */
    default java.util.UUID getInputNodeId() {
        return getNodeId();
    }

    /**
     * Get the output node ID (for network registration).
     *
     * <p>For most converters, this is the same as the input node ID.
     * The converter is registered once in each network using the same ID.</p>
     *
     * @return output node UUID
     */
    default java.util.UUID getOutputNodeId() {
        return getNodeId();
    }
}
