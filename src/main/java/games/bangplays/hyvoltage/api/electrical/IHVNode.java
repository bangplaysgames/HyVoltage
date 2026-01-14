package games.bangplays.hyvoltage.api.electrical;

import java.util.UUID;

/**
 * Base interface for all electrical nodes in a power network.
 *
 * <p>Any object that can be part of a power network (sources, loads, storage,
 * cables, converters) must implement this interface.</p>
 *
 * <h2>Implementation Requirements</h2>
 * <ul>
 *   <li>Each node must have a unique {@link UUID}</li>
 *   <li>Each node must have a fixed {@link BlockPos} in the world</li>
 *   <li>Each node must declare its {@link VoltageTier} and {@link ElectricalDomain}</li>
 *   <li>Nodes can be active or inactive (inactive nodes don't participate in power transfer)</li>
 * </ul>
 *
 * <h2>Thread Safety</h2>
 * <p>Implementations must be thread-safe. Methods may be called from multiple threads
 * during network simulation.</p>
 *
 * @see IHVSource
 * @see IHVLoad
 * @see IHVStorage
 * @see IHVConnector
 */
public interface IHVNode {

    /**
     * Get the unique identifier for this node.
     *
     * <p>This ID must be:
     * <ul>
     *   <li>Unique across all nodes in the world</li>
     *   <li>Stable - the same node always returns the same ID</li>
     *   <li>Consistent - doesn't change during the node's lifetime</li>
     * </ul>
     *
     * @return unique node ID
     */
    UUID getNodeId();

    /**
     * Get the position of this node in the world.
     *
     * <p>This position must:
     * <ul>
     *   <li>Be the block position where this component is located</li>
     *   <li>Remain constant during the node's lifetime</li>
     *   <li>Be used for topology detection and pathfinding</li>
     * </ul>
     *
     * @return block position
     */
    BlockPos getPosition();

    /**
     * Get the voltage tier this node operates at.
     *
     * <p>All nodes on the same network must operate at the same voltage tier.
     * Attempting to connect nodes of different tiers will either fail or
     * require a conversion device.</p>
     *
     * @return voltage tier
     */
    VoltageTier getVoltageTier();

    /**
     * Get the electrical domain (DC or AC).
     *
     * <p>All nodes on the same network must operate in the same domain.
     * DC and AC components cannot be directly connected.</p>
     *
     * @return electrical domain
     */
    ElectricalDomain getDomain();

    /**
     * Check if this node is currently active.
     *
     * <p>An inactive node is still part of the network topology but does not
     * participate in power transfer. Examples of inactive nodes:</p>
     * <ul>
     *   <li>A machine that's turned off</li>
     *   <li>A generator with no fuel</li>
 *   *   <li>A battery in IDLE mode</li>
     * </ul>
     *
     * @return true if active, false otherwise
     */
    boolean isActive();

    /**
     * Get the current actual voltage at this node.
     *
     * <p>This may differ from the nominal voltage tier due to network conditions.
     * For example, brownouts can cause voltage drops.</p>
     *
     * @return current voltage in HyVolts
     */
    int getCurrentVoltage();
}
