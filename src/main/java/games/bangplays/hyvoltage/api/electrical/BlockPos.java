package games.bangplays.hyvoltage.api.electrical;

/**
 * Immutable block position in the world.
 *
 * <p>Represents a coordinate in 3D space with integer precision.</p>
 *
 * <p>This class is:</p>
 * <ul>
 *   <li>Immutable - all operations return new instances</li>
 *   <li>Value-based - equality and hashCode are based on coordinates</li>
 *   <li>Serializable - can be used in network packets</li>
 * </ul>
 */
public final class BlockPos {

    private final int x;
    private final int y;
    private final int z;

    /**
     * Create a new block position.
     *
     * @param x X coordinate
     * @param y Y coordinate
     * @param z Z coordinate
     */
    public BlockPos(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    /**
     * Get the X coordinate.
     *
     * @return x coordinate
     */
    public int getX() {
        return x;
    }

    /**
     * Get the Y coordinate.
     *
     * @return y coordinate
     */
    public int getY() {
        return y;
    }

    /**
     * Get the Z coordinate.
     *
     * @return z coordinate
     */
    public int getZ() {
        return z;
    }

    /**
     * Calculate the Manhattan distance to another position.
     *
     * <p>Manhattan distance = |dx| + |dy| + |dz|</p>
     *
     * @param other the other position
     * @return Manhattan distance
     */
    public int manhattanDistanceTo(BlockPos other) {
        int dx = Math.abs(x - other.x);
        int dy = Math.abs(y - other.y);
        int dz = Math.abs(z - other.z);
        return dx + dy + dz;
    }

    /**
     * Check if this position is adjacent to another.
     *
     * <p>Adjacent means Manhattan distance = 1 (directly neighboring).</p>
     *
     * @param other the other position
     * @return true if adjacent
     */
    public boolean isAdjacentTo(BlockPos other) {
        return manhattanDistanceTo(other) == 1;
    }

    /**
     * Add an offset to this position.
     *
     * @param dx X offset
     * @param dy Y offset
     * @param dz Z offset
     * @return new position with offset applied
     */
    public BlockPos add(int dx, int dy, int dz) {
        return new BlockPos(x + dx, y + dy, z + dz);
    }

    /**
     * Get a position relative to this one in a specific direction.
     *
     * @param direction the direction
     * @return position in that direction
     */
    public BlockPos offset(Direction direction) {
        return add(direction.getOffsetX(), direction.getOffsetY(), direction.getOffsetZ());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BlockPos blockPos = (BlockPos) o;
        return x == blockPos.x && y == blockPos.y && z == blockPos.z;
    }

    @Override
    public int hashCode() {
        int result = x;
        result = 31 * result + y;
        result = 31 * result + z;
        return result;
    }

    @Override
    public String toString() {
        return "BlockPos{x=" + x + ", y=" + y + ", z=" + z + "}";
    }

    /**
     * Direction enum for block positions.
     */
    public enum Direction {
        NORTH(0, 0, -1),
        SOUTH(0, 0, 1),
        EAST(1, 0, 0),
        WEST(-1, 0, 0),
        UP(0, 1, 0),
        DOWN(0, -1, 0);

        private final int offsetX;
        private final int offsetY;
        private final int offsetZ;

        Direction(int offsetX, int offsetY, int offsetZ) {
            this.offsetX = offsetX;
            this.offsetY = offsetY;
            this.offsetZ = offsetZ;
        }

        public int getOffsetX() {
            return offsetX;
        }

        public int getOffsetY() {
            return offsetY;
        }

        public int getOffsetZ() {
            return offsetZ;
        }
    }
}
