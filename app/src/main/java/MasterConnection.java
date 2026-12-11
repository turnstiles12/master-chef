import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class MasterConnection {
    private final String host;
    private final int port;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    public MasterConnection(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void connect(String clientName) throws IOException {
        this.socket = new Socket(host, port);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);
        out.println(Protocol.buildHello(clientName));
    }

    public void startListening(KitchenListener listener) {
        Thread t = new Thread(() -> listenLoop(listener), "master-listener");
        t.setDaemon(true);
        t.start();
    }

    private void listenLoop(KitchenListener listener) {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                dispatch(Protocol.parse(line), listener);
            }
            listener.onDisconnected("Master closed the connection");
        } catch (IOException e) {
            listener.onDisconnected("Connection lost: " + e.getMessage());
        }
    }

    private void dispatch(Message msg, KitchenListener listener) {
        switch (msg.type()) {
            case ACK      -> listener.onOrderAccepted(msg.orderId(), msg.itemCount());
            case READY    -> listener.onItemReady(msg.orderId(), msg.item(), msg.cookName());
            case COMPLETE -> listener.onOrderComplete(msg.orderId());
            case ERROR    -> listener.onError(msg.text());
            default       -> listener.onError("Unknown: " + msg.text());
        }
    }

    public synchronized void send(String line) {
        if (out != null) {
            out.println(line);
        }
    }

    public void close() {
        if (socket == null)
            return;
        send(Protocol.buildQuit());
        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }

    public boolean isConnected() {
        return socket != null && !socket.isClosed();
    }
}
