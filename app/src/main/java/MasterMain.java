import java.io.IOException;

// Starts the master (head chef).
// Usage: java MasterMain [clientPort] [slavePort]
public class MasterMain {
    public static final int CLIENT_PORT = 30121; // the port Avi's client connects to
    public static final int SLAVE_PORT = 30122;

    public static void main(String[] args) throws IOException {
        int clientPort = (args.length > 0) ? Integer.parseInt(args[0]) : CLIENT_PORT;
        int slavePort = (args.length > 1) ? Integer.parseInt(args[1]) : SLAVE_PORT;

        Kitchen kitchen = new Kitchen();
        new Listener(clientPort, "client", kitchen).start();
        new Listener(slavePort, "slave", kitchen).start();
    }
}
