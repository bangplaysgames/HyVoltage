package games.bangplays.hyvoltage.impl.conversion;

import games.bangplays.hyvoltage.api.conversion.IHVConverter;
import games.bangplays.hyvoltage.api.electrical.BlockPos;
import games.bangplays.hyvoltage.api.electrical.ElectricalDomain;
import games.bangplays.hyvoltage.api.electrical.VoltageTier;
import games.bangplays.hyvoltage.util.HVLogger;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Base implementation of a converter node.
 *
 * <p>This class provides the core functionality for power converters.
 * Mods can extend this class to create specific converter implementations.</p>
 *
 * <h3>Usage Example</h3>
 * <pre>{@code
 * public class LVToMVConverter extends HVConverterNode implements IHVDCDCConverter {
 *     public LVToMVConverter(BlockPos pos) {
 *         super(pos, VoltageTier.LV, VoltageTier.MV, 9000); // 90% efficiency
 *     }
 * }
 * }</pre>
 *
 * <h3>Thread Safety</h3>
 * <p>This implementation is thread-safe using atomic integers for mutable state.</p>
 */
public abstract class HVConverterNode implements IHVConverter {

    private final UUID nodeId;
    private final BlockPos position;
    private final VoltageTier inputTier;
    private final VoltageTier outputTier;
    private final int efficiency;
    private final int maxPower;

    private final AtomicInteger currentPower;
    private final AtomicInteger temperature;
    private final AtomicInteger temperatureThreshold;
    private volatile boolean active;
    private volatile boolean failed;
    private volatile boolean failureEnabled;

    /**
     * Create a new converter node.
     *
     * @param position the block position
     * @param inputTier the input voltage tier
     * @param outputTier the output voltage tier
     * @param efficiency the conversion efficiency (0-10000)
     */
    public HVConverterNode(BlockPos position, VoltageTier inputTier, VoltageTier outputTier, int efficiency) {
        this(position, inputTier, outputTier, efficiency, 10000); // Default 10k max power
    }

    /**
     * Create a new converter node with custom max power.
     *
     * @param position the block position
     * @param inputTier the input voltage tier
     * @param outputTier the output voltage tier
     * @param efficiency the conversion efficiency (0-10000)
     * @param maxPower the maximum power in HyWatts
     */
    public HVConverterNode(BlockPos position, VoltageTier inputTier, VoltageTier outputTier, int efficiency, int maxPower) {
        this.nodeId = UUID.randomUUID();
        this.position = position;
        this.inputTier = inputTier;
        this.outputTier = outputTier;
        this.efficiency = Math.max(0, Math.min(10000, efficiency)); // Clamp to 0-10000
        this.maxPower = maxPower;

        this.currentPower = new AtomicInteger(0);
        this.temperature = new AtomicInteger(0);
        this.temperatureThreshold = new AtomicInteger(100); // Default threshold of 100
        this.active = true;
        this.failed = false;
        this.failureEnabled = true; // Failure enabled by default

        if (HVLogger.isDebugMode()) {
            HVLogger.debug("Created converter: " + inputTier + " -> " + outputTier +
                " at " + position + " with efficiency " + (this.efficiency / 100.0) + "%");
        }
    }

    @Override
    public UUID getNodeId() {
        return nodeId;
    }

    @Override
    public BlockPos getPosition() {
        return position;
    }

    @Override
    public VoltageTier getVoltageTier() {
        // For converters, voltage tier is ambiguous since we have two tiers
        // Return input tier by convention
        return inputTier;
    }

    @Override
    public ElectricalDomain getElectricalDomain() {
        // For converters, domain is ambiguous since we may span domains
        // Return input domain by convention
        return getInputDomain();
    }

    @Override
    public int getEfficiency() {
        return efficiency;
    }

    @Override
    public VoltageTier getInputTier() {
        return inputTier;
    }

    @Override
    public VoltageTier getOutputTier() {
        return outputTier;
    }

    @Override
    public int getMaxPower() {
        return maxPower;
    }

    @Override
    public int getCurrentPower() {
        return currentPower.get();
    }

    /**
     * Set the current power flowing through the converter.
     *
     * <p>This is called by the simulation system during power allocation.</p>
     *
     * @param power the current power in HyWatts
     */
    public void setCurrentPower(int power) {
        this.currentPower.set(power);

        // Update temperature based on load
        updateTemperature();
    }

    @Override
    public boolean isAtMaxCapacity() {
        int power = currentPower.get();
        return power >= maxPower;
    }

    @Override
    public boolean isOverloaded() {
        int power = currentPower.get();
        return power > maxPower;
    }

    @Override
    public int getTemperature() {
        return temperature.get();
    }

    @Override
    public void setTemperature(int temp) {
        this.temperature.set(Math.max(0, temp)); // No upper clamp - allow temperature to exceed 100

        // Check for thermal failure using threshold (0 = disabled)
        // Only fail if failure mechanics are enabled
        int threshold = temperatureThreshold.get();
        if (failureEnabled && threshold > 0 && this.temperature.get() >= threshold && !failed) {
            fail();
            HVLogger.warn("Converter at " + position + " failed due to overheating (temp=" +
                this.temperature.get() + ", threshold=" + threshold + ")");
        }
    }

    @Override
    public int getTemperatureThreshold() {
        return temperatureThreshold.get();
    }

    @Override
    public void setTemperatureThreshold(int threshold) {
        this.temperatureThreshold.set(Math.max(0, threshold)); // Allow 0 or positive values
    }

    @Override
    public boolean isFailureEnabled() {
        return failureEnabled;
    }

    @Override
    public void setFailureEnabled(boolean enabled) {
        this.failureEnabled = enabled;
    }

    @Override
    public boolean hasFailed() {
        return failed;
    }

    @Override
    public void fail() {
        if (!failed) {
            this.failed = true;
            this.active = false;
            this.currentPower.set(0);

            HVLogger.info("Converter at " + position + " has failed (" +
                inputTier + " -> " + outputTier + ")");
        }
    }

    @Override
    public boolean isActive() {
        return active && !failed;
    }

    /**
     * Set the active state of the converter.
     *
     * <p>Inactive converters don't transfer power but remain registered in networks.</p>
     *
     * @param active true if active
     */
    public void setActive(boolean active) {
        this.active = active;

        if (!active) {
            this.currentPower.set(0);
        }
    }

    @Override
    public int getCurrentVoltage() {
        // Converters operate at their output tier's nominal voltage
        return outputTier.getNominalVoltage();
    }

    /**
     * Update converter temperature based on current load and efficiency.
     *
     * <p>Temperature increases with:</p>
     * <ul>
     *   <li>Higher power throughput</li>
     *   <li>Lower efficiency (more waste heat)</li>
     *   <li>Overload conditions</li>
     * </ul>
     *
     * <p>Temperature decreases over time through cooling.</p>
     */
    protected void updateTemperature() {
        if (failed) {
            return;
        }

        int power = currentPower.get();
        double loadRatio = maxPower > 0 ? (double) power / maxPower : 0;

        // Base heat generation from inefficiency
        int inefficiency = 10000 - efficiency;
        double heatGeneration = (power * inefficiency) / 10000.0;

        // Scale by load ratio (more heat when approaching max capacity)
        heatGeneration *= (1.0 + loadRatio);

        // Overload generates significant extra heat
        if (power > maxPower) {
            double overloadRatio = (double) (power - maxPower) / maxPower;
            heatGeneration *= (1.0 + overloadRatio * 2.0); // 2x heat at 50% overload
        }

        // Apply heat to temperature (0-100 scale)
        int currentTemp = temperature.get();
        int newTemp = (int) (currentTemp + heatGeneration / 100.0);

        // Apply cooling (natural cooling towards ambient temperature of 20)
        int ambientTemp = 20;
        int coolingRate = 1; // 1 degree per tick cooling
        if (newTemp > ambientTemp) {
            newTemp = Math.max(ambientTemp, newTemp - coolingRate);
        }

        setTemperature(newTemp);
    }

    /**
     * Calculate the output power for a given input power.
     *
     * <p>OutputPower = InputPower × Efficiency</p>
     *
     * @param inputPower input power in HyWatts
     * @return output power in HyWatts
     */
    public int calculateOutputPower(int inputPower) {
        return (inputPower * efficiency) / 10000;
    }

    /**
     * Calculate the input current for a given input power.
     *
     * <p>Current = Power / Voltage</p>
     *
     * @param inputPower input power in HyWatts
     * @return input current in HyAmps
     */
    public int calculateInputCurrent(int inputPower) {
        int voltage = inputTier.getNominalVoltage();
        return voltage > 0 ? inputPower / voltage : 0;
    }

    /**
     * Calculate the output current for a given output power.
     *
     * <p>Current = Power / Voltage</p>
     *
     * @param outputPower output power in HyWatts
     * @return output current in HyAmps
     */
    public int calculateOutputCurrent(int outputPower) {
        int voltage = outputTier.getNominalVoltage();
        return voltage > 0 ? outputPower / voltage : 0;
    }

    /**
     * Reset the converter state (for testing or debugging).
     *
     * <p>Clears temperature, power, and failure state.</p>
     */
    public void reset() {
        this.temperature.set(0);
        this.currentPower.set(0);
        this.failed = false;
        this.active = true;

        if (HVLogger.isDebugMode()) {
            HVLogger.debug("Reset converter at " + position);
        }
    }

    @Override
    public String toString() {
        return "HVConverterNode{" +
            "id=" + nodeId +
            ", pos=" + position +
            ", input=" + inputTier +
            ", output=" + outputTier +
            ", efficiency=" + (efficiency / 100.0) + "%" +
            ", power=" + currentPower.get() + "/" + maxPower + "W" +
            ", temp=" + temperature.get() +
            ", failed=" + failed +
            '}';
    }
}
