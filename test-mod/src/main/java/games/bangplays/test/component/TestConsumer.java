package games.bangplays.test.component;

import games.bangplays.hyvoltage.api.electrical.BlockPos;
import games.bangplays.hyvoltage.api.electrical.ElectricalDomain;
import games.bangplays.hyvoltage.api.electrical.IHVLoad;
import games.bangplays.hyvoltage.api.electrical.VoltageTier;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Test consumer that consumes constant power.
 *
 * <p>This is a simple consumer for testing HyVoltage integration.
 * It requests a constant amount of power each tick.</p>
 */
public class TestConsumer implements IHVLoad {

    private final UUID nodeId;
    private final BlockPos position;
    private final VoltageTier voltageTier;
    private final int requestedCurrent;
    private final int minVoltage;

    private final AtomicInteger currentVoltage = new AtomicInteger();
    private final AtomicInteger lastReceivedCurrent = new AtomicInteger();
    private volatile boolean active = true;

    /**
     * Create a test consumer.
     *
     * @param position the block position
     * @param voltageTier the voltage tier
     * @param requestedCurrent the requested current in HyAmps
     */
    public TestConsumer(BlockPos position, VoltageTier voltageTier, int requestedCurrent) {
        this.nodeId = UUID.randomUUID();
        this.position = position;
        this.voltageTier = voltageTier;
        this.requestedCurrent = requestedCurrent;
        this.minVoltage = voltageTier.getNominalVoltage();
        this.currentVoltage.set(voltageTier.getNominalVoltage());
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
        return voltageTier;
    }

    @Override
    public ElectricalDomain getDomain() {
        return ElectricalDomain.DC;
    }

    @Override
    public boolean isActive() {
        return active;
    }

    @Override
    public int getCurrentVoltage() {
        return currentVoltage.get();
    }

    @Override
    public int getRequestedCurrent() {
        return active ? requestedCurrent : 0;
    }

    @Override
    public int getMinVoltage() {
        return minVoltage;
    }

    @Override
    public void onCurrentReceived(int current) {
        lastReceivedCurrent.set(current);
        currentVoltage.set(voltageTier.getNominalVoltage());
    }

    @Override
    public void onBrownout() {
        // Handle brownout - voltage is too low
        currentVoltage.set(minVoltage - 10);
    }

    /**
     * Set whether this consumer is active.
     *
     * @param active true to enable, false to disable
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * Get the last received current.
     *
     * @return received current in HyAmps
     */
    public int getLastReceivedCurrent() {
        return lastReceivedCurrent.get();
    }

    /**
     * Get the requested current constant.
     *
     * @return requested current in HyAmps
     */
    public int getRequestedCurrentConstant() {
        return requestedCurrent;
    }
}
