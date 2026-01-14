package games.bangplays.hyvoltage.mock;

import games.bangplays.hyvoltage.api.electrical.BlockPos;
import games.bangplays.hyvoltage.api.electrical.ElectricalDomain;
import games.bangplays.hyvoltage.api.electrical.IHVLoad;
import games.bangplays.hyvoltage.api.electrical.VoltageTier;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Mock load for testing.
 */
public class MockLoad implements IHVLoad {

    private final UUID nodeId;
    private final BlockPos position;
    private final VoltageTier tier;
    private final ElectricalDomain domain;
    private final int requestedCurrent;
    private final int minVoltage;
    private final int currentVoltage;

    private final AtomicBoolean active;
    private final AtomicInteger receivedCurrent;
    private final AtomicInteger brownoutCount;

    public MockLoad(BlockPos position, VoltageTier tier, ElectricalDomain domain, int requestedCurrent) {
        this.nodeId = UUID.randomUUID();
        this.position = position;
        this.tier = tier;
        this.domain = domain;
        this.requestedCurrent = requestedCurrent;
        this.minVoltage = (int) (tier.getNominalVoltage() * 0.8); // 80% of nominal
        this.currentVoltage = tier.getNominalVoltage();

        this.active = new AtomicBoolean(true);
        this.receivedCurrent = new AtomicInteger(0);
        this.brownoutCount = new AtomicInteger(0);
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
    public int getRequestedCurrent() {
        return requestedCurrent;
    }

    @Override
    public int getMinVoltage() {
        return minVoltage;
    }

    @Override
    public void onCurrentReceived(int current) {
        this.receivedCurrent.set(current);
    }

    @Override
    public void onBrownout() {
        this.brownoutCount.incrementAndGet();
    }

    @Override
    public boolean isActive() {
        return active.get();
    }

    public void setActive(boolean active) {
        this.active.set(active);
    }

    public int getReceivedCurrent() {
        return receivedCurrent.get();
    }

    public int getBrownoutCount() {
        return brownoutCount.get();
    }

    public void resetBrownoutCount() {
        this.brownoutCount.set(0);
    }

    @Override
    public int getCurrentVoltage() {
        return currentVoltage;
    }

    @Override
    public String toString() {
        return "MockLoad{" +
            "tier=" + tier +
            ", domain=" + domain +
            ", requested=" + requestedCurrent + "A" +
            ", received=" + receivedCurrent.get() + "A" +
            ", brownouts=" + brownoutCount.get() +
            '}';
    }
}
