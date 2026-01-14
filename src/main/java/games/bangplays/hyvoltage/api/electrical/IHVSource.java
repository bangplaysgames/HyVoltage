package games.bangplays.hyvoltage.api.electrical;

/**
 * Represents a power generator or source.
 *
 * <p>Sources offer current to the network. The network simulator will
 * call {@link #getOfferedCurrent()} each tick to determine how much power
 * this source can provide.</p>
 *
 * <h2>Implementation Examples</h2>
 * <ul>
     *   <li>Generators (coal, solar, nuclear, etc.)</li>
 *   <li>Energy storage devices (when discharging)</li>
 *   <li>Conversion devices (output side)</li>
 * </ul>
 *
 * <h2>Lifecycle</h2>
 * <ol>
 *   <li>Each tick, Hytale calls {@link #getOfferedCurrent()}</li>
 *   <li>Network allocates power based on supply vs demand</li>
 *   <li>If current is accepted, {@link #onCurrentAccepted(int)} is called</li>
 *   <li>Source deducts fuel/energy accordingly</li>
 * </ol>
 *
 * <h2>Thread Safety</h2>
 * <p>Implementations must be thread-safe. Methods may be called from
 * the network simulation thread.</p>
 *
 * @see IHVNode
 * @see IHVLoad
 */
public interface IHVSource extends IHVNode {

    /**
     * Get the current this source can offer this tick.
     *
     * <p>This is called every tick during the power allocation phase.
     * The source can return different values each tick based on
     * internal state (e.g., fuel level, sun position for solar panels).</p>
     *
     * <h3>Examples</h3>
     * <ul>
     *   <li>Coal generator: Returns current based on fuel remaining</li>
     *   <li>Solar panel: Returns current based on time of day and weather</li>
     *   <li>Battery (discharging): Returns current based on stored energy</li>
     * </ul>
     *
     * <p>Return 0 if the source cannot provide power this tick (e.g., no fuel,
     * nighttime, battery empty, etc.).</p>
     *
     * @return offered current in HyAmps
     */
    int getOfferedCurrent();

    /**
     * Get the output voltage of this source.
     *
     * <p>This should match the source's voltage tier.
     * Most implementations return {@code getVoltageTier().getNominalVoltage()}.</p>
     *
     * @return output voltage in HyVolts
     */
    int getVoltage();

    /**
     * Called when the network accepts current from this source.
     *
     * <p>This notifies the source that its offered current was accepted.
     * The source should deduct fuel/energy accordingly.</p>
     *
     * <h3>Side Effects</h3>
     * <ul>
     *   <li>Consume fuel (coal, uranium, etc.)</li>
     *   <li>Discharge battery</li>
     *   <li>Update state (e.g., generator heat)</li>
     * </ul>
     *
     * <p>The accepted current may be less than offered if supply exceeds demand.
     * Implementations should only deduct what was actually accepted.</p>
     *
     * @param current the accepted current in HyAmps
     */
    void onCurrentAccepted(int current);
}
