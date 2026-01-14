package games.bangplays.hyvoltage.api.electrical;

/**
 * Represents a battery or energy storage device.
 *
 * <p>Storage can act as either a source or load depending on its mode.
 * This allows batteries to charge (consume power) and discharge (provide power).</p>
 *
 * <h2>Storage Modes</h2>
 * <ul>
 *   <li><b>CHARGE</b> - Acts as a load, consuming power to store energy</li>
 *   <li><b>DISCHARGE</b> - Acts as a source, providing power from stored energy</li>
 *   <li><b>IDLE</b> - Does not participate in power transfer</li>
 * </ul>
 *
 * <h2>Implementation Requirements</h2>
 * <ul>
 *   <li>Storage is DC-only (cannot connect to TX networks)</li>
 *   <li>Must enforce charge/discharge rate limits</li>
 *   <li>Must track energy in HyWattHours (HyWH)</li>
 *   <li>Must prevent overcharge/deep discharge</li>
 * </ul>
 *
 * <h2>Thread Safety</h2>
 * <p>Implementations must be thread-safe. Methods may be called from
 * the network simulation thread.</p>
 *
 * @see IHVSource
 * @see IHVLoad
 * @see StorageMode
 */
public interface IHVStorage extends IHVSource, IHVLoad {

    /**
     * Get the total energy capacity of this storage.
     *
     * <p>This is the maximum energy that can be stored.</p>
     *
     * @return capacity in HyWattHours (HyWH)
     */
    int getCapacity();

    /**
     * Get the currently stored energy.
     *
     * <p>Should be between 0 and {@link #getCapacity()}.</p>
     *
     * @return stored energy in HyWH
     */
    int getStoredEnergy();

    /**
     * Set the stored energy.
     *
     * <p>Used for external modification (e.g., creative mode, initialization).</p>
     *
     * <p>Implementations should clamp to valid range [0, {@link #getCapacity()}].</p>
     *
     * @param energy new energy level in HyWH
     */
    void setStoredEnergy(int energy);

    /**
     * Get the maximum charge current.
     *
     * <p>This is the maximum current that can be used to charge the storage.
     * Attempting to charge faster should be limited by the implementation.</p>
     *
     * <p>When in CHARGE mode, {@link #getRequestedCurrent()} should not exceed this.</p>
     *
     * @return max charge current in HyAmps
     */
    int getMaxChargeCurrent();

    /**
     * Get the maximum discharge current.
     *
     * <p>This is the maximum current that can be drawn from the storage.
     * Attempting to discharge faster should be limited by the implementation.</p>
     *
     * <p>When in DISCHARGE mode, {@link #getOfferedCurrent()} should not exceed this.</p>
     *
     * @return max discharge current in HyAmps
     */
    int getMaxDischargeCurrent();

    /**
     * Get the nominal voltage of this storage.
     *
     * <p>Storage is DC-only and operates at a fixed voltage.</p>
     *
     * <p>This should match the storage's voltage tier.
     * Most implementations return {@code getVoltageTier().getNominalVoltage()}.</p>
     *
     * @return nominal DC voltage in HyVolts
     */
    int getNominalVoltage();

    /**
     * Get the current operating mode.
     *
     * @return storage mode
     * @see StorageMode
     */
    StorageMode getMode();

    /**
     * Set the operating mode.
     *
     * <p>Determines how the storage participates in the network:</p>
     * <ul>
     *   <li>{@link StorageMode#CHARGE} - Acts as load, accepts power</li>
     *   <li>{@link StorageMode#DISCHARGE} - Acts as source, provides power</li>
     *   <li>{@link StorageMode#IDLE} - Does not participate</li>
     * </ul>
     *
     * @param mode new storage mode
     */
    void setMode(StorageMode mode);

    // ===== IHVSource implementation (when in DISCHARGE mode) =====

    /**
     * Get offered current (when discharging).
     *
     * <p>When mode is DISCHARGE, returns current based on stored energy and
     * {@link #getMaxDischargeCurrent()}.</p>
     *
     * <p>When mode is not DISCHARGE, returns 0.</p>
     *
     * @return offered current in HyAmps
     */
    @Override
    default int getOfferedCurrent() {
        if (getMode() == StorageMode.DISCHARGE) {
            // Calculate based on stored energy and max discharge rate
            // Implementation-specific logic here
            return 0; // TODO: Implementation
        }
        return 0;
    }

    /**
     * Get output voltage (when discharging).
     *
     * @return nominal voltage in HyVolts
     */
    @Override
    default int getVoltage() {
        return getNominalVoltage();
    }

    /**
     * Called when current is accepted (when discharging).
     *
     * <p>Deduct stored energy accordingly.</p>
     *
     * @param current accepted current in HyAmps
     */
    @Override
    default void onCurrentAccepted(int current) {
        // Deduct from stored energy
        // Implementation-specific logic here
    }

    // ===== IHVLoad implementation (when in CHARGE mode) =====

    /**
     * Get requested current (when charging).
     *
     * <p>When mode is CHARGE, returns current needed to charge based on
     * remaining capacity and {@link #getMaxChargeCurrent()}.</p>
     *
     * <p>When mode is not CHARGE, returns 0.</p>
     *
     * @return requested current in HyAmps
     */
    @Override
    default int getRequestedCurrent() {
        if (getMode() == StorageMode.CHARGE) {
            // Calculate based on remaining capacity and max charge rate
            // Implementation-specific logic here
            return 0; // TODO: Implementation
        }
        return 0;
    }

    /**
     * Get minimum voltage to operate (charging).
     *
     * <p>Storage can usually charge at lower voltages (slower).</p>
     *
     * @return minimum voltage in HyVolts
     */
    @Override
    default int getMinVoltage() {
        // Can charge at lower voltage (slower)
        return getNominalVoltage() / 2;
    }

    /**
     * Called when current is received (when charging).
     *
     * <p>Add to stored energy accordingly.</p>
     *
     * @param current received current in HyAmps
     */
    @Override
    default void onCurrentReceived(int current) {
        // Add to stored energy
        // Implementation-specific logic here
    }

    /**
     * Called when brownout occurs (while charging).
     *
     * <p>Brownout during charging means the charge will be slower.</p>
     */
    @Override
    default void onBrownout() {
        // Handle brownout (slower charging)
        // Implementation-specific logic here
    }
}
