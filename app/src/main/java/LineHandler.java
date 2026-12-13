// What to do with the lines that arrive on a connection.
public interface LineHandler {
    void onLine(String line);

    void onClosed();
}
