import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MasterProtocolTest {
    @Test
    public void buildsClientMessages() {
        assertEquals("ACK|3|2", MasterProtocol.ack(3, 2));
        assertEquals("READY|3|burger|cookA", MasterProtocol.ready(3, "burger", "cookA"));
        assertEquals("COMPLETE|3", MasterProtocol.complete(3));
        assertEquals("ERROR|oops", MasterProtocol.error("oops"));
    }

    @Test
    public void buildsSlaveMessage() {
        assertEquals("JOB|7|A|burger", MasterProtocol.job(7, JobType.A, "burger"));
    }

    @Test
    public void splitsLines() {
        String[] parts = MasterProtocol.split("ORDER|1|burger,salad");
        assertEquals(3, parts.length);
        assertEquals("burger,salad", parts[2]);
    }

    @Test
    public void badNumber() {
        assertEquals(12, MasterProtocol.toNumber("12"));
        assertEquals(-1, MasterProtocol.toNumber("x"));
    }
}
