import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class OrderTracker {
    private final AtomicInteger nextId = new AtomicInteger(1);
    private final Map<Integer, Order> openOrders = new ConcurrentHashMap<>();

    public Order createOrder(List<String> items) {
        int id = nextId.getAndIncrement();
        Order order = new Order(id, items);
        openOrders.put(id, order);
        return order;
    }

    public Order get(int orderId) {
        return openOrders.get(orderId);
    }

    public boolean markItemReady(int orderId, String item) {
        Order result = openOrders.get(orderId);
        if (result == null)
            return false;
        return result.markReady(item);
    }

    public Order complete(int orderId) {
        return openOrders.remove(orderId);
    }

    public String getStatusText() {
        List<Order> orders = new ArrayList<>(openOrders.values());
        if (orders.isEmpty())
            return "No orders cooking";

        orders.sort(Comparator.comparingInt(Order::getId));
        StringBuilder sb = new StringBuilder("Cooking:");
        for (Order o : orders) {
            sb.append("  #").append(o.getId()).append(' ').append(o.getProgress());
        }
        return sb.toString();
    }
}
