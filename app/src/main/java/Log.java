import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

// Prints a master message with the time, e.g. "[MASTER 14:03:22] Received order #1 from table12: burger"
public final class Log {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private Log() {}

    public static void say(String message) {
        System.out.println("[MASTER " + LocalTime.now().format(TIME) + "] " + message);
    }
}
