package games.bangplays.hyvoltage.mock;

import games.bangplays.hyvoltage.api.electrical.BlockPos;
import games.bangplays.hyvoltage.api.electrical.ElectricalDomain;
import games.bangplays.hyvoltage.api.electrical.IHVSource;
import games.bangplays.hyvoltage.api.electrical.VoltageTier;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Mock source for testing.
 */
public class MockSource implements IHVSource {

    private final UUID nodeId;
    private final BlockPos position;
    private final VoltageTier tier;
    private final ElectricalDomain domain;
    private final int offeredCurrent;
    private final int voltage;

    private final AtomicBoolean active;
    private final AtomicInteger acceptedCurrent;

    public MockSource(BlockPos position, VoltageTier tier, ElectricalDomain domain, int offeredCurrent) {
        this.nodeId = UUID.randomUUID();
        this.position = position;
        this.tier = tier;
        this.domain = domain;
        this.offeredCurrent = offeredCurrent;
        this.voltage = tier.getNominalVoltage();

        this.active = new AtomicBoolean(true);
        this.acceptedCurrent = new AtomicInteger(0);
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
        return tier;
    }

    @Override
    public ElectricalDomain getElectricalDomain() {
        return domain;
    }

    @Override
    public int getOfferedCurrent() {
        return offeredCurrent;
    }

    @Override
    public int getVoltage() {
        return voltage;
    }

    @Override
    public void onCurrentAccepted(int accepted) {
        this.acceptedCurrent.set(accepted);
    }

    @Override
    public boolean isActive() {
        return active.get();
    }

    public void setActive(boolean active) {
        this.active.set(active);
    }

    public int getAcceptedCurrent() {
        return acceptedCurrent.get();
    }

    @Override
    public int getCurrentVoltage() {
        return voltage;
    }

    @Override
    public String toString() {
        return "MockSource{" +
            "tier=" + tier +
            ", domain=" + domain +
            ", offered=" + offeredCurrent + "A" +
            ", accepted=" + acceptedCurrent.get() + "A" +
            '}';
    }
}
