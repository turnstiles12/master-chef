import java.util.ArrayList;
import java.util.List;

public class Order {
    private final int id;
    private final List<String> items;
    private final List<String> waiting;

    public Order(int id, List<String> items) {
        this.id = id;
        this.items = new ArrayList<>(items);
        this.waiting = new ArrayList<>(items);
    }

    public int getId()             { return id; }
    public List<String> getItems() { return new ArrayList<>(items); }
    public int getTotal()          { return items.size(); }

    public synchronized boolean markReady(String item) {
        return waiting.remove(item);
    }

    public synchronized boolean isComplete() {
        return waiting.isEmpty();
    }

    public synchronized String getProgress() {
        return (getTotal() - waiting.size()) + " of " + getTotal();
    }

    public synchronized List<String> getRemaining() {
        return new ArrayList<>(waiting);
    }
}
