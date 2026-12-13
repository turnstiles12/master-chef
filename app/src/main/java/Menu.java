import java.util.HashMap;
import java.util.Map;

// Which station each menu item belongs to.
// A = grill station (hot food), B = cold station.
public final class Menu {
    private static final Map<String, JobType> items = new HashMap<>();

    static {
        items.put("burger", JobType.A);
        items.put("steak", JobType.A);
        items.put("chicken", JobType.A);
        items.put("hotdog", JobType.A);

        items.put("salad", JobType.B);
        items.put("sandwich", JobType.B);
        items.put("wrap", JobType.B);
        items.put("fruit", JobType.B);
    }

    private Menu() {}

    // Returns null if the item is not on the menu.
    public static JobType typeOf(String item) {
        return items.get(item);
    }
}
