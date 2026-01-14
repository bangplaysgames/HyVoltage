package games.bangplays.hyvoltage.api.electrical;

/**
 * Represents a power consumer (machine, device, etc.).
 *
 * <p>Loads request current from the network each tick.
 * The network simulator attempts to satisfy all requests, but may
 * deliver less if supply is insufficient.</p>
 *
 * <h2>Implementation Examples</h2>
 * <ul>
 *   <li>Electric furnaces, machines</li>
 *   <li>Lighting systems</li>
 *   <li>Energy storage devices (when charging)</li>
 *   <li>Conversion devices (input side)</li>
 * </ul>
 *
 * <h2>Lifecycle</h2>
 * <ol>
 *   <li>Each tick, Hytale calls {@link #getRequestedCurrent()}</li>
 *   <li>Network allocates power based on supply vs demand</li>
 *   <li>If sufficient power, {@link #onCurrentReceived(int)} is called with requested amount</li>
 *   <li>If insufficient power, {@link #onBrownout()} is called</li>
 * </ol>
 *
 * <h2>Thread Safety</h2>
 * <p>Implementations must be thread-safe. Methods may be called from
 * the network simulation thread.</p>
 *
 * @see IHVNode
 * @see IHVSource
 */
public interface IHVLoad extends IHVNode {

    /**
     * Get the current this load requests this tick.
     *
     * <p>Called every tick during power allocation.
     * The load can return different values each tick based on
     * internal state (e.g., processing speed, recipe requirements).</p>
     *
     * <h3>Examples</h3>
     * <ul>
     *   <li>Electric furnace: Requests current based on recipe being smelted</li>
     *   <li>Lighting: Fixed current per light block</li>
     *   <li>Battery (charging): Requests current based on charge rate and capacity</li>
     * </ul>
     *
     * <p>Return 0 if the load doesn't need power this tick (e.g., idle machine).</p>
     *
     * @return requested current in HyAmps
     */
    int getRequestedCurrent();

    /**
     * Get the minimum voltage required to operate.
     *
     * <p>If network voltage drops below this threshold, the load will
     * experience brownout and may not function correctly.</p>
     *
     * <h3>Examples</h3>
     * <ul>
     *   <li>Machine: Requires full voltage (48V for LV)</li>
     *   <li>Light: Can operate at reduced voltage (dims instead of off)</li>
     *   <li>Battery charger: Can charge at lower voltage (slower)</li>
     * </ul>
     *
     * @return minimum voltage in HyVolts
     */
    int getMinVoltage();

    /**
     * Called when current is delivered to this load.
     *
     * <p>This notifies the load of how much current it actually received.
     * This may be less than requested if supply is insufficient.</p>
     *
     * <h3>Side Effects</h3>
     * <ul>
     *   <li>Process recipe (furnace smelts item)</li>
     *   <li>Emit light</li>
     *   <li>Charge battery</li>
     *   <li>Update machine state</li>
     * </ul>
     *
     * <p>If the received current is less than requested, the load should
     * operate at reduced capacity or not at all.</p>
     *
     * @param current delivered current in HyAmps
     */
    void onCurrentReceived(int current);

    /**
     * Called when this load experiences brownout.
     *
     * <p>Brownout occurs when delivered current is less than requested,
     * or when network voltage drops below {@link #getMinVoltage()}.</p>
     *
     * <h3>Brownout Response</h3>
     * <p>The load should respond appropriately:</p>
     * <ul>
     *   <li>Slow down processing (furnace smelts slower)</li>
     *   <li>Stop working (machine pauses)</li>
     *   <li>Dim or turn off (lights)</li>
     *   <li>Show warning UI to players</li>
     * </ul>
     *
     * <p>This method may be called multiple times in a row if brownout persists.</p>
     */
    void onBrownout();
}
