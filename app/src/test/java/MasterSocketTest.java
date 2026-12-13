import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Runs the real master with real sockets: two fake cooks and one fake client.
public class MasterSocketTest {

    // A cook that answers every JOB right away instead of sleeping.
    private void startFakeCook(int port, String type, String name) throws Exception {
        Socket socket = new Socket("localhost", port);
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out.println("HELLO|" + type + "|" + name);

        Thread cook = new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) {
                    String jobId = line.split("\\|")[1]; // JOB|id|type|item
                    out.println("DONE|" + jobId);
                }
            } catch (Exception ignored) {
            }
        });
        cook.setDaemon(true);
        cook.start();
    }

    @Test
    public void fullOrderRoundTrip() throws Exception {
        Kitchen kitchen = new Kitchen();
        Listener clients = new Listener(0, "client", kitchen); // port 0 = any free port
        Listener slaves = new Listener(0, "slave", kitchen);
        clients.start();
        slaves.start();

        try {
            startFakeCook(slaves.getPort(), "A", "cookA");
            startFakeCook(slaves.getPort(), "B", "cookB");
            Thread.sleep(500); // give the cooks time to say HELLO

            try (Socket socket = new Socket("localhost", clients.getPort())) {
                socket.setSoTimeout(5000); // fail instead of hanging forever if something is broken
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                out.println("HELLO|table1");
                out.println("ORDER|1|burger,salad");

                List<String> received = new ArrayList<>();
                String line;
                do {
                    line = in.readLine();
                    received.add(line);
                } while (line != null && !line.equals("COMPLETE|1"));

                assertEquals("ACK|1|2", received.get(0));
                assertTrue(received.contains("READY|1|burger|cookA"));
                assertTrue(received.contains("READY|1|salad|cookB"));
                assertEquals("COMPLETE|1", received.get(received.size() - 1));
            }
        } finally {
            clients.stopListening();
            slaves.stopListening();
        }
    }
}
