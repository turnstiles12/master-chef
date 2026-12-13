// One item from an order. Each item is cooked as its own job.
//   id      - given by the master, unique across the whole system
//   client  - who ordered it
//   orderId - the client's own order number
public record Job(int id, JobType type, String item, ClientInfo client, int orderId) {
}
