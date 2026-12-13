// A client (customer table) that is connected to the master.
public record ClientInfo(String name, Sender sender) {

    public void send(String line) {
        sender.send(line);
    }
}
