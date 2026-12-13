import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

// A thread that waits for new connections on one port, forever.
// Because it never stops accepting, any number of clients or slaves can join, even in the middle of a run.
public class Listener extends Thread {
    private final ServerSocket server;
    private final String what; // "client" or "slave"
    private final Kitchen kitchen;

    public Listener(int port, String what, Kitchen kitchen) throws IOException {
        this.server = new ServerSocket(port);
        this.what = what;
        this.kitchen = kitchen;
        setName(what + "-listener");
    }

    public int getPort() {
        return server.getLocalPort();
    }

    @Override
    public void run() {
        Log.say("Waiting for " + what + "s on port " + getPort());
        while (true) {
            try {
                Socket socket = server.accept(); // blocks until someone connects
                if (what.equals("client"))
                    new ClientHandler(socket, kitchen).start();
                else
                    new SlaveHandler(socket, kitchen).start();
            } catch (IOException e) {
                Log.say("Stopped waiting for " + what + "s");
                return;
            }
        }
    }

    public void stopListening() {
        try {
            server.close();
        } catch (IOException ignored) {
        }
    }
}
