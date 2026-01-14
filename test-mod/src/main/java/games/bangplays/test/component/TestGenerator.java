package games.bangplays.test.component;

import games.bangplays.hyvoltage.api.electrical.BlockPos;
import games.bangplays.hyvoltage.api.electrical.ElectricalDomain;
import games.bangplays.hyvoltage.api.electrical.IHVSource;
import games.bangplays.hyvoltage.api.electrical.VoltageTier;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Test generator that produces constant power.
 *
 * <p>This is a simple generator for testing HyVoltage integration.
 * It produces a constant amount of power each tick.</p>
 */
public class TestGenerator implements IHVSource {

    private final UUID nodeId;
    private final BlockPos position;
    private final VoltageTier voltageTier;
    private final int outputCurrent;

    private final AtomicInteger currentVoltage = new AtomicInteger();
    private volatile boolean active = true;

    /**
     * Create a test generator.
     *
     * @param position the block position
     * @param voltageTier the voltage tier
     * @param outputCurrent the output current in HyAmps
     */
    public TestGenerator(BlockPos position, VoltageTier voltageTier, int outputCurrent) {
        this.nodeId = UUID.randomUUID();
        this.position = position;
        this.voltageTier = voltageTier;
        this.outputCurrent = outputCurrent;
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
    public int getOfferedCurrent() {
        return active ? outputCurrent : 0;
    }

    @Override
    public int getVoltage() {
        return voltageTier.getNominalVoltage();
    }

    @Override
    public void onCurrentAccepted(int current) {
        // Update current voltage based on load
        currentVoltage.set(voltageTier.getNominalVoltage());
    }

    /**
     * Set whether this generator is active.
     *
     * @param active true to enable, false to disable
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * Get the output current this generator provides.
     *
     * @return output current in HyAmps
     */
    public int getOutputCurrent() {
        return outputCurrent;
    }
}
