package games.bangplays.hyvoltage.api.electrical;

import java.util.List;

/**
 * Represents a cable or wire that connects electrical nodes.
 *
 * <p>Connectors have voltage and current ratings. Exceeding these ratings
 * can cause failure events.</p>
 *
 * <h2>Connector Properties</h2>
 * <ul>
 *   <li>{@link #getMaxVoltage()} - Maximum voltage the cable can handle</li>
 *   <li>{@link #getMaxCurrent()} - Maximum current (ampacity)</li>
 *   <li>{@link #getConnectedPositions()} - Positions this cable connects to</li>
 * </ul>
 *
 * <h2>Failure Modes</h2>
 * <ul>
 *   <li><b>Overvoltage</b> - Network voltage exceeds max voltage rating</li>
 *   <li><b>Overcurrent</b> - Current through cable exceeds ampacity</li>
 *   <li><b>Burnout</b> - Sustained overcurrent causes permanent damage</li>
 * </ul>
 *
 * <h2>Implementation Notes</h2>
 * <p>When {@link #onFailure(FailureType)} is called, the implementing mod decides
 * what happens:</p>
 * <ul>
 *   <li>Remove the cable from the world</li>
 *   <li>Replace with a "burnt cable" block</li>
 *   <li>Spawn particles/sounds</li>
 *   <li>Damage nearby entities</li>
 * </ul>
 *
 * <p>HyVoltage only emits the event; it does not enforce consequences.</p>
 *
 * @see IHVNode
 * @see FailureType
 */
public interface IHVConnector extends IHVNode {

    /**
     * Get the positions this connector connects to.
     *
     * <p>This defines the topology of the network. Each position represents
     * a block that this cable connects to.</p>
     *
     * <p>The list may be empty if this connector doesn't connect to anything yet.</p>
     *
     * @return list of connected block positions
     */
    List<BlockPos> getConnectedPositions();

    /**
     * Get the maximum voltage this connector can handle.
     *
     * <p>If network voltage exceeds this rating, overvoltage failure will occur.</p>
     *
     * @return maximum rated voltage in HyVolts
     */
    int getMaxVoltage();

    /**
     * Get the maximum current this connector can carry (ampacity).
     *
     * <p>If current through this connector exceeds this value, overcurrent
     * failure will occur. Sustained overcurrent leads to burnout.</p>
     *
     * @return maximum current in HyAmps
     */
    int getMaxCurrent();

    /**
     * Check if this connector is currently experiencing overvoltage.
     *
     * <p>Returns true if network voltage > {@link #getMaxVoltage()}.</p>
     *
     * @return true if voltage exceeds rating
     */
    boolean isOvervoltage();

    /**
     * Check if this connector is currently experiencing overcurrent.
     *
     * <p>Returns true if current through connector > {@link #getMaxCurrent()}.</p>
     *
     * @return true if current exceeds ampacity
     */
    boolean isOvercurrent();

    /**
     * Check if failure mechanics are enabled for this connector.
     *
     * <p>When disabled, the connector will not fail from overvoltage or overcurrent,
     * though the isOvervoltage() and isOvercurrent() methods will still report true.
     * This allows mods to implement custom failure logic or disable failures entirely.</p>
     *
     * @return true if failure mechanics are enabled (default)
     */
    boolean isFailureEnabled();

    /**
     * Enable or disable failure mechanics for this connector.
     *
     * <p>When disabled, the connector will not call onFailure() even when experiencing
     * overvoltage or overcurrent. This is useful for:</p>
     * <ul>
     *   <li>Implementing custom failure logic in the mod</li>
     *   <li>Creating indestructible cables for creative mode</li>
     *   <li>Debugging power networks without interruption</li>
     * </ul>
     *
     * @param enabled true to enable failure mechanics, false to disable
     */
    void setFailureEnabled(boolean enabled);

    /**
     * Called when this connector fails.
     *
     * <p>This is called by HyVoltage when a failure condition is detected,
     * but only if {@link #isFailureEnabled()} returns true.</p>
     *
     * <p>The mod implementing this interface decides what happens:</p>
     *
     * <h3>Overvoltage Response</h3>
     * <ul>
     *   <li>Immediate failure - cable breaks or explodes</li>
     *   <li>Visual effects - sparks, particles</li>
     *   <li>Sound effects</li>
     * </ul>
     *
     * <h3>Overcurrent Response</h3>
     * <ul>
     *   <li>Warning state - cable glows, emits smoke</li>
     *   <li>Damage accumulation - approaches burnout</li>
     * </ul>
     *
     * <h3>Burnout Response</h3>
     * <ul>
     *   <li>Permanent damage - cable is destroyed</li>
     *   <li>Replace with "burnt cable" block</li>
     *   <li>Explosion effects</li>
     * </ul>
     *
     * @param type the type of failure that occurred
     * @see FailureType
     */
    void onFailure(FailureType type);
}
