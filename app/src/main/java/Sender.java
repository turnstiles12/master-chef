// Anything we can send a line of text to.
// In the real program this is a socket connection. In tests it's a fake that just saves the lines.
public interface Sender {
    void send(String line);
}
