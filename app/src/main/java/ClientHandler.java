import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

// Handles the messages from one connected client.
public class ClientHandler implements LineHandler {
    private final Connection connection;
    private final Kitchen kitchen;
    private ClientInfo client = null; // set once the client says HELLO

    public ClientHandler(Socket socket, Kitchen kitchen) {
        this.connection = new Connection(socket, "client");
        this.kitchen = kitchen;
    }

    public void start() {
        connection.start(this);
    }

    public void onLine(String line) {
        String[] parts = MasterProtocol.split(line);
        switch (parts[0]) {
            case "HELLO" -> hello(parts);
            case "ORDER" -> order(parts);
            case "QUIT" -> connection.close();
            default -> Log.say("Ignored unknown message from a client: " + line);
        }
    }

    public void onClosed() {
        String name = (client == null) ? "A client" : client.getName();
        Log.say(name + " disconnected");
    }

    // HELLO|name
    private void hello(String[] parts) {
        String name = (parts.length > 1) ? parts[1] : "guest";
        client = new ClientInfo(name, connection);
        Log.say("Client " + name + " connected");
    }

    // ORDER|orderId|item1,item2,...
    private void order(String[] parts) {
        if (client == null) {
            connection.send(MasterProtocol.error("say HELLO first"));
            return;
        }
        int orderId = (parts.length > 1) ? MasterProtocol.toNumber(parts[1]) : -1;
        if (orderId <= 0 || parts.length < 3) {
            connection.send(MasterProtocol.error("bad order"));
            Log.say("Bad order message from " + client.getName());
            return;
        }

        List<String> items = new ArrayList<>();
        for (String item : parts[2].split(",")) {
            item = item.trim().toLowerCase();
            if (!item.isEmpty())
                items.add(item);
        }
        kitchen.placeOrder(client, orderId, items);
    }
}
