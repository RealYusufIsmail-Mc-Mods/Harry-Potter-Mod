package io.github.realyusufismail.harrypotter.light;

public final class LightSource {
    final float radius;
    final int reach;
    private final int colour;
    final int fadeInMillis;
    final int fadeOutMillis;

    int strength;
    double x, y, z;
    double anchorX, anchorY, anchorZ;
    boolean moved = true;
    boolean blocksChanged;
    boolean strengthChanged;
    boolean stopRequested;

    boolean started;
    boolean stopping;
    boolean updated;
    long updatedAt;
    long fadeStart;
    float fadeFrom;
    float fade;

    boolean lit;
    double lightX, lightY, lightZ;
    int blockX, blockY, blockZ;
    final int[] cells;
    final float[] detours;
    int reached;
    LightEngine.Field field;

    public LightSource(float radius, int strength, int colour, int fadeInMillis, int fadeOutMillis) {
        this.radius = Math.min(radius, LightEngine.MAX_RADIUS);
        this.reach = (int) Math.ceil(this.radius);
        this.strength = Math.clamp(strength, 0, 15);
        this.colour = colour;
        this.fadeInMillis = fadeInMillis;
        this.fadeOutMillis = fadeOutMillis;
        int side = 2 * reach + 1;
        this.cells = new int[side * side * side];
        this.detours = new float[cells.length];
    }

    public void move(double x, double y, double z, double anchorX, double anchorY, double anchorZ) {
        if (x == this.x && y == this.y && z == this.z
                && anchorX == this.anchorX && anchorY == this.anchorY && anchorZ == this.anchorZ) {
            return;
        }
        this.x = x;
        this.y = y;
        this.z = z;
        this.anchorX = anchorX;
        this.anchorY = anchorY;
        this.anchorZ = anchorZ;
        moved = true;
    }

    public void strength(int strength) {
        int clamped = Math.clamp(strength, 0, 15);
        if (clamped != this.strength) {
            this.strength = clamped;
            strengthChanged = true;
        }
    }

    public void stop() {
        stopRequested = true;
    }

    public int colour() {
        return colour;
    }
}
