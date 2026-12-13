// One item from an order. Each item is cooked as its own job.
public class Job {
    private final int id;            // given by the master, unique across the whole system
    private final JobType type;
    private final String item;
    private final ClientInfo client; // who ordered it
    private final int orderId;       // the client's own order number

    public Job(int id, JobType type, String item, ClientInfo client, int orderId) {
        this.id = id;
        this.type = type;
        this.item = item;
        this.client = client;
        this.orderId = orderId;
    }

    public int getId() {
        return id;
    }

    public JobType getType() {
        return type;
    }

    public String getItem() {
        return item;
    }

    public ClientInfo getClient() {
        return client;
    }

    public int getOrderId() {
        return orderId;
    }
}
