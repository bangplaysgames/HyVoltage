package games.bangplays.hyvoltage.util;

import games.bangplays.hyvoltage.api.electrical.VoltageTier;

/**
 * Electrical calculation utilities.
 *
 * <p>All calculations use integer arithmetic to avoid floating-point drift
 * and ensure deterministic behavior across different systems.</p>
 *
 * <h2>Units</h2>
 * <ul>
 *   <li><b>Power</b>: HyWatts (W)</li>
 *   <li><b>Voltage</b>: HyVolts (V)</li>
 *   <li><b>Current</b>: HyAmps (A)</li>
 *   <li><b>Energy</b>: HyWattHours (HyWH)</li>
 *   <li><b>Charge</b>: HyAmpHours (HyAh) - derived, not stored</li>
 * </ul>
 *
 * <h2>Formulas</h2>
 * <ul>
 *   <li>Power = Voltage × Current</li>
 *   <li>Energy = Power × Time</li>
 *   <li>AmpHours = WattHours / Voltage</li>
 * </ul>
 */
public final class HVMath {

    private HVMath() {
        // Utility class - no instantiation
    }

    // ===== Basic Electrical Calculations =====

    /**
     * Calculate power from voltage and current.
     *
     * <p>P = V × I</p>
     *
     * @param voltage voltage in HyVolts
     * @param current current in HyAmps
     * @return power in HyWatts
     */
    public static long calculatePower(int voltage, int current) {
        return (long) voltage * current;
    }

    /**
     * Calculate current from power and voltage.
     *
     * <p>I = P / V</p>
     *
     * @param power power in HyWatts
     * @param voltage voltage in HyVolts
     * @return current in HyAmps
     */
    public static int calculateCurrent(long power, int voltage) {
        if (voltage == 0) {
            return 0;
        }
        return (int) (power / voltage);
    }

    /**
     * Calculate voltage from power and current.
     *
     * <p>V = P / I</p>
     *
     * @param power power in HyWatts
     * @param current current in HyAmps
     * @return voltage in HyVolts
     */
    public static int calculateVoltage(long power, int current) {
        if (current == 0) {
            return 0;
        }
        return (int) (power / current);
    }

    // ===== Energy Calculations =====

    /**
     * Calculate amp-hours from watt-hours and voltage.
     *
     * <p>Ah = Wh / V</p>
     *
     * <p>Note: Amp-hours are derived at runtime, not stored.
     * Batteries store energy in HyWH, not HyAh.</p>
     *
     * @param wattHours energy in HyWattHours
     * @param voltage voltage in HyVolts
     * @return current in HyAmpHours
     */
    public static int calculateAmpHours(int wattHours, int voltage) {
        if (voltage == 0) {
            return 0;
        }
        return wattHours / voltage;
    }

    /**
     * Calculate watt-hours from amp-hours and voltage.
     *
     * <p>Wh = Ah × V</p>
     *
     * @param ampHours charge in HyAmpHours
     * @param voltage voltage in HyVolts
     * @return energy in HyWattHours
     */
    public static int calculateWattHours(int ampHours, int voltage) {
        return ampHours * voltage;
    }

    // ===== Distance Loss Calculations =====

    /**
     * Apply distance loss to current.
     *
     * <p>Loss formula (PRD): For every 10 blocks of cable, 1 HyAmp is lost.</p>
     *
     * <p>I_delivered = max(0, I_allocated - floor(distance / 10))</p>
     *
     * <p>TX tier is lossless (lossy parameter = false).</p>
     *
     * @param current allocated current in HyAmps
     * @param distanceBlocks distance in blocks
     * @param lossy true if tier has distance loss (all except TX)
     * @return delivered current in HyAmps
     */
    public static int calculateDistanceLoss(int current, int distanceBlocks, boolean lossy) {
        if (!lossy) {
            return current;
        }

        int loss = distanceBlocks / 10;
        return Math.max(0, current - loss);
    }

    /**
     * Calculate distance loss for a specific voltage tier.
     *
     * @param current allocated current in HyAmps
     * @param distanceBlocks distance in blocks
     * @param tier voltage tier
     * @return delivered current in HyAmps
     */
    public static int calculateDistanceLoss(int current, int distanceBlocks, VoltageTier tier) {
        return calculateDistanceLoss(current, distanceBlocks, tier.isLossy());
    }

    /**
     * Calculate the distance at which all current is lost.
     *
     * <p>Returns the distance where delivered current would be 0.</p>
     *
     * @param current starting current in HyAmps
     * @param lossy true if tier has distance loss
     * @return distance in blocks where current is fully lost
     */
    public static int calculateMaxDistance(int current, boolean lossy) {
        if (!lossy || current == 0) {
            return Integer.MAX_VALUE;
        }
        return current * 10;
    }

    // ===== Energy Transfer Calculations =====

    /**
     * Calculate energy from current, voltage, and time.
     *
     * <p>E = (V × I × t) / 1000  (convert to HyWH)</p>
     *
     * @param current current in HyAmps
     * @param voltage voltage in HyVolts
     * @param tickFraction fraction of a tick (0.0 to 1.0)
     * @return energy in HyWattHours
     */
    public static int calculateEnergyFromCurrent(int current, int voltage, double tickFraction) {
        if (current == 0 || voltage == 0 || tickFraction == 0) {
            return 0;
        }

        long power = (long) voltage * current;
        long energy = (long) (power * tickFraction);
        return (int) (energy / 1000);
    }

    /**
     * Calculate current from energy, voltage, and time.
     *
     * <p>I = (E × 1000) / (V × t)</p>
     *
     * @param energy energy in HyWattHours
     * @param voltage voltage in HyVolts
     * @param tickFraction fraction of a tick (0.0 to 1.0)
     * @return current in HyAmps
     */
    public static int calculateCurrentFromEnergy(int energy, int voltage, double tickFraction) {
        if (energy == 0 || voltage == 0 || tickFraction == 0) {
            return 0;
        }

        long wattHours = (long) energy * 1000;
        long divisor = (long) (voltage * tickFraction);
        return (int) (wattHours / divisor);
    }

    // ===== Storage Calculations =====

    /**
     * Calculate the energy required to charge a battery.
     *
     * @param currentCharge current energy level in HyWH
     * @param targetCharge target energy level in HyWH
     * @return energy needed in HyWH
     */
    public static int calculateChargeNeeded(int currentCharge, int targetCharge, int capacity) {
        int actualCurrent = Math.min(currentCharge, capacity);
        int actualTarget = Math.min(targetCharge, capacity);
        return Math.max(0, actualTarget - actualCurrent);
    }

    /**
     * Calculate the percentage of battery capacity.
     *
     * @param storedEnergy stored energy in HyWH
     * @param capacity total capacity in HyWH
     * @return percentage (0-100)
     */
    public static int calculateChargePercentage(int storedEnergy, int capacity) {
        if (capacity == 0) {
            return 0;
        }
        return Math.min(100, Math.max(0, (storedEnergy * 100) / capacity));
    }

    /**
     * Calculate stored energy from percentage.
     *
     * @param percentage charge percentage (0-100)
     * @param capacity total capacity in HyWH
     * @return stored energy in HyWH
     */
    public static int calculateEnergyFromPercentage(int percentage, int capacity) {
        return (capacity * Math.min(100, Math.max(0, percentage))) / 100;
    }

    // ===== Power Conversion Calculations =====

    /**
     * Calculate output current after voltage conversion.
     *
     * <p>P_out = P_in × efficiency</p>
     * <p>I_out = (V_in × I_in × efficiency) / V_out</p>
     *
     * @param inputVoltage input voltage in HyVolts
     * @param inputCurrent input current in HyAmps
     * @param outputVoltage output voltage in HyVolts
     * @param efficiency conversion efficiency (0.0 to 1.0)
     * @return output current in HyAmps
     */
    public static int calculateConversionCurrent(
        int inputVoltage,
        int inputCurrent,
        int outputVoltage,
        double efficiency
    ) {
        if (outputVoltage == 0) {
            return 0;
        }

        long inputPower = (long) inputVoltage * inputCurrent;
        long outputPower = (long) (inputPower * efficiency);
        return (int) (outputPower / outputVoltage);
    }

    /**
     * Calculate input current required for desired output.
     *
     * <p>I_in = (V_out × I_out) / (V_in × efficiency)</p>
     *
     * @param outputVoltage output voltage in HyVolts
     * @param outputCurrent desired output current in HyAmps
     * @param inputVoltage input voltage in HyVolts
     * @param efficiency conversion efficiency (0.0 to 1.0)
     * @return required input current in HyAmps
     */
    public static int calculateRequiredInputCurrent(
        int outputVoltage,
        int outputCurrent,
        int inputVoltage,
        double efficiency
    ) {
        if (inputVoltage == 0 || efficiency == 0) {
            return 0;
        }

        long outputPower = (long) outputVoltage * outputCurrent;
        long requiredInputPower = (long) (outputPower / efficiency);
        return (int) ((requiredInputPower + inputVoltage - 1) / inputVoltage); // Round up
    }

    // ===== Utility Methods =====

    /**
     * Clamp a value between minimum and maximum.
     *
     * @param value the value to clamp
     * @param min minimum allowed value
     * @param max maximum allowed value
     * @return clamped value
     */
    public static int clamp(int value, int min, int max) {
        return Math.min(max, Math.max(min, value));
    }

    /**
     * Check if a value is within range (inclusive).
     *
     * @param value the value to check
     * @param min minimum allowed value
     * @param max maximum allowed value
     * @return true if value is in range [min, max]
     */
    public static boolean isInRange(int value, int min, int max) {
        return value >= min && value <= max;
    }

    /**
     * Linear interpolation between two values.
     *
     * @param start start value
     * @param end end value
     * @param progress progress (0.0 to 1.0)
     * @return interpolated value
     */
    public static int lerp(int start, int end, double progress) {
        return (int) (start + (end - start) * Math.max(0, Math.min(1, progress)));
    }

    /**
     * Map a value from one range to another.
     *
     * @param value the value to map
     * @param inMin input range minimum
     * @param inMax input range maximum
     * @param outMin output range minimum
     * @param outMax output range maximum
     * @return mapped value
     */
    public static int map(int value, int inMin, int inMax, int outMin, int outMax) {
        return (int) ((value - inMin) * (outMax - outMin) / (double) (inMax - inMin) + outMin);
    }
}
