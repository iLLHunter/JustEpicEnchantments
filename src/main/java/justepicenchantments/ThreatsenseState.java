package justepicenchantments;

// common side so the payload handler in Threatsense.register can set it
public final class ThreatsenseState {
    private static volatile float distance = -1f;

    public static void set(float value) {
        distance = value;
    }

    public static void reset() {
        distance = -1f;
    }

    public static float distance() {
        return distance;
    }

    private ThreatsenseState() {}
}
