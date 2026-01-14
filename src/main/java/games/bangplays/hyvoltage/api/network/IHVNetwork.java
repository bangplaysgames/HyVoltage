package games.bangplays.hyvoltage.api.network;

import games.bangplays.hyvoltage.api.electrical.*;

import java.util.Collection;
import java.util.UUID;

/**
 * Represents a power network.
 *
 * <p>A network is a connected graph of nodes and connectors operating
 * at a single voltage tier and domain.</p>
 */
public interface IHVNetwork {

    /**
     * Get the unique identifier for this network.
     */
    UUID getNetworkId();

    /**
     * Get the voltage tier of this network.
     */
    VoltageTier getVoltageTier();

    /**
     * Get the electrical domain (DC or AC).
     */
    ElectricalDomain getDomain();

    /**
     * Get all nodes in this network.
     */
    Collection<IHVNode> getNodes();

    /**
     * Get all connectors (cables) in this network.
     */
    Collection<IHVConnector> getConnectors();

    /**
     * Get all power sources in this network.
     */
    Collection<IHVSource> getSources();

    /**
     * Get all power consumers in this network.
     */
    Collection<IHVLoad> getLoads();

    /**
     * Get all storage devices in this network.
     */
    Collection<IHVStorage> getStorage();

    /**
     * Get the total current offered by all sources this tick.
     */
    int getTotalCurrentOffered();

    /**
     * Get the total current requested by all loads this tick.
     */
    int getTotalCurrentRequested();

    /**
     * Get the current network voltage.
     */
    int getNetworkVoltage();

    /**
     * Check if the network is stable.
     */
    boolean isStable();

    /**
     * Check if this network contains a specific position.
     */
    boolean containsPosition(BlockPos position);
}
