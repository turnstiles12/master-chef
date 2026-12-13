import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class OutboxTest {
    @Test
    public void linesComeOutInOrder() {
        Outbox box = new Outbox();
        box.put("a");
        box.put("b");
        assertEquals("a", box.take());
        assertEquals("b", box.take());
    }

    @Test
    public void closeWakesUpWaitingThread() throws Exception {
        Outbox box = new Outbox();
        String[] result = {"not set"};
        Thread waiter = new Thread(() -> result[0] = box.take());
        waiter.start();

        Thread.sleep(100); // let it start waiting
        box.close();
        waiter.join(2000);

        assertFalse(waiter.isAlive());
        assertNull(result[0]);
    }

    @Test
    public void putAfterCloseIsIgnored() {
        Outbox box = new Outbox();
        box.close();
        box.put("late");
        assertNull(box.take());
    }
}
