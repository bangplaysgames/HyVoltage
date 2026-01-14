package games.bangplays.hyvoltage.mock;

import games.bangplays.hyvoltage.api.electrical.BlockPos;
import games.bangplays.hyvoltage.api.electrical.ElectricalDomain;
import games.bangplays.hyvoltage.api.electrical.FailureType;
import games.bangplays.hyvoltage.api.electrical.IHVConnector;
import games.bangplays.hyvoltage.api.electrical.VoltageTier;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Mock connector for testing.
 */
public class MockConnector implements IHVConnector {

    private final UUID nodeId;
    private final BlockPos position;
    private final VoltageTier tier;
    private final ElectricalDomain domain;
    private final int maxCurrent;
    private final int maxVoltage;

    private final List<BlockPos> connectedPositions;
    private final AtomicBoolean active;
    private final AtomicBoolean overvoltage;
    private final AtomicBoolean overcurrent;
    private final AtomicBoolean failed;
    private final AtomicBoolean failureEnabled;

    public MockConnector(BlockPos position, VoltageTier tier, ElectricalDomain domain, int maxCurrent) {
        this.nodeId = UUID.randomUUID();
        this.position = position;
        this.tier = tier;
        this.domain = domain;
        this.maxCurrent = maxCurrent;
        this.maxVoltage = tier.getNominalVoltage();

        this.connectedPositions = new ArrayList<>();
        this.active = new AtomicBoolean(true);
        this.overvoltage = new AtomicBoolean(false);
        this.overcurrent = new AtomicBoolean(false);
        this.failed = new AtomicBoolean(false);
        this.failureEnabled = new AtomicBoolean(true); // Failure enabled by default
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
    public ElectricalDomain getDomain() {
        return domain;
    }

    @Override
    public List<BlockPos> getConnectedPositions() {
        return connectedPositions;
    }

    public void addConnectedPosition(BlockPos pos) {
        this.connectedPositions.add(pos);
    }

    @Override
    public int getMaxCurrent() {
        return maxCurrent;
    }

    @Override
    public int getMaxVoltage() {
        return maxVoltage;
    }

    @Override
    public boolean isOvervoltage() {
        return overvoltage.get();
    }

    @Override
    public boolean isOvercurrent() {
        return overcurrent.get();
    }

    @Override
    public boolean isFailureEnabled() {
        return failureEnabled.get();
    }

    @Override
    public void setFailureEnabled(boolean enabled) {
        this.failureEnabled.set(enabled);
    }

    @Override
    public void onFailure(FailureType type) {
        if (failureEnabled.get()) {
            this.failed.set(true);
            this.active.set(false);
        }
    }

    @Override
    public boolean isActive() {
        return active.get();
    }

    public void setActive(boolean active) {
        this.active.set(active);
    }

    public void setOvervoltage(boolean overvoltage) {
        this.overvoltage.set(overvoltage);
    }

    public void setOvercurrent(boolean overcurrent) {
        this.overcurrent.set(overcurrent);
    }

    public boolean hasFailed() {
        return failed.get();
    }

    @Override
    public int getCurrentVoltage() {
        return maxVoltage;
    }

    @Override
    public String toString() {
        return "MockConnector{" +
            "tier=" + tier +
            ", domain=" + domain +
            ", max=" + maxCurrent + "A @ " + maxVoltage + "V" +
            ", overvoltage=" + overvoltage.get() +
            ", overcurrent=" + overcurrent.get() +
            ", failed=" + failed.get() +
            ", failureEnabled=" + failureEnabled.get() +
            '}';
    }
}
