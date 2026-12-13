// A client (customer table) that is connected to the master.
public class ClientInfo {
    private final String name;
    private final Sender sender;

    public ClientInfo(String name, Sender sender) {
        this.name = name;
        this.sender = sender;
    }

    public String getName() {
        return name;
    }

    public void send(String line) {
        sender.send(line);
    }
}
