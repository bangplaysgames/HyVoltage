package games.bangplays.hyvoltage.api.network;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import games.bangplays.hyvoltage.api.electrical.BlockPos;

/**
 * Manages all power networks in the world.
 */
public interface IHVNetworkManager {

    /**
     * Get a network by ID.
     */
    Optional<IHVNetwork> getNetwork(UUID networkId);

    /**
     * Get the network at a specific position.
     */
    Optional<IHVNetwork> getNetworkAt(BlockPos position);

    /**
     * Get all networks.
     */
    Collection<IHVNetwork> getAllNetworks();
}
