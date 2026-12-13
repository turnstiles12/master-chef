import java.net.Socket;

// Handles the messages from one connected slave (cook).
public class SlaveHandler implements LineHandler {
    private final Connection connection;
    private final Kitchen kitchen;
    private SlaveInfo slave = null; // set once the slave says HELLO

    public SlaveHandler(Socket socket, Kitchen kitchen) {
        this.connection = new Connection(socket, "slave");
        this.kitchen = kitchen;
    }

    public void start() {
        connection.start(this);
    }

    @Override
    public void onLine(String line) {
        String[] parts = MasterProtocol.split(line);
        switch (parts[0]) {
            case "HELLO" -> hello(parts);
            case "DONE" -> done(parts);
            default -> Log.say("Ignored unknown message from a slave: " + line);
        }
    }

    @Override
    public void onClosed() {
        if (slave == null)
            Log.say("A slave disconnected before saying HELLO");
        else
            kitchen.removeSlave(slave);
    }

    // HELLO|A|cookName  or  HELLO|B|cookName
    private void hello(String[] parts) {
        if (slave != null)
            return; // already said hello
        if (parts.length < 3 || !(parts[1].equals("A") || parts[1].equals("B"))) {
            Log.say("Bad HELLO from a slave, closing it");
            connection.close();
            return;
        }
        slave = new SlaveInfo(parts[2], JobType.valueOf(parts[1]), connection);
        kitchen.addSlave(slave);
    }

    // DONE|jobId
    private void done(String[] parts) {
        if (slave == null || parts.length < 2) {
            Log.say("Ignored bad DONE message");
            return;
        }
        kitchen.finishJob(slave, MasterProtocol.toNumber(parts[1]));
    }
}
