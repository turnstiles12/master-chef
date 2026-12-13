import java.util.LinkedList;

// A line of messages waiting to be sent on one socket.
// Any thread can put() messages in. The socket's writer thread take()s them out.
// It's shared between threads, so every method is synchronized (only one thread inside at a time).
public class Outbox {
    private final LinkedList<String> messages = new LinkedList<>();
    private boolean closed = false;

    public synchronized void put(String line) {
        if (closed)
            return;
        messages.addLast(line);
        notifyAll(); // wake up the writer thread if it's waiting
    }

    // Waits until there is a message. Returns null once the outbox is closed.
    public synchronized String take() {
        while (messages.isEmpty() && !closed) {
            try {
                wait(); // sleeps and lets go of the lock until put() or close() wakes us
            } catch (InterruptedException e) {
                return null;
            }
        }
        if (messages.isEmpty())
            return null;
        return messages.removeFirst();
    }

    public synchronized void close() {
        closed = true;
        messages.clear();
        notifyAll();
    }
}
