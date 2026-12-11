import javax.swing.*;
import java.io.IOException;
import java.util.Random;

public class ClientMain {
    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 30121;
        String name = args.length > 2 ? args[2] : "Table" + (new Random().nextInt(90) + 10);

        OrderTracker tracker = new OrderTracker();
        MasterConnection connection = new MasterConnection(host, port);
        ClientWindow window = new ClientWindow(name, tracker, connection);

        SwingUtilities.invokeAndWait(window::show);

        try {
            connection.connect(name);
            connection.startListening(window);
        } catch (IOException e) {
            window.onDisconnected("Could not connect to " + host + ":" + port + " - " + e.getMessage());
        }
    }
}
