import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

// One socket to a client or a slave. It runs two threads:
//   reader - waits for incoming lines and passes them to the handler
//   writer - waits for lines in the outbox and sends them
// We need two threads because a thread that is waiting to read can't send anything at the same time.
public class Connection implements Sender {
    private final Socket socket;
    private final String label;
    private final Outbox outbox = new Outbox();

    public Connection(Socket socket, String label) {
        this.socket = socket;
        this.label = label;
    }

    public void start(LineHandler handler) {
        new Thread(() -> readLoop(handler), label + "-reader").start();
        new Thread(this::writeLoop, label + "-writer").start();
    }

    // Doesn't send right away. It puts the line in the outbox and the writer thread sends it.
    @Override
    public void send(String line) {
        outbox.put(line);
    }

    public void close() {
        outbox.close(); // stops the writer thread
        try {
            socket.close(); // stops the reader thread
        } catch (IOException ignored) {
        }
    }

    private void readLoop(LineHandler handler) {
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            String line;
            while ((line = in.readLine()) != null) { // null means the other side hung up
                line = line.trim();
                if (!line.isEmpty())
                    handler.onLine(line);
            }
        } catch (IOException e) {
            // the socket was closed or broke, either way we're done
        }
        close();
        handler.onClosed();
    }

    private void writeLoop() {
        try {
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            String line;
            while ((line = outbox.take()) != null) // null means the outbox was closed
                out.println(line);
        } catch (IOException e) {
            // socket is gone, nothing left to do
        }
    }
}
