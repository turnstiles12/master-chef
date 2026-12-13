import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class KitchenTest {

    // A fake connection that just remembers every line sent to it.
    static class RecordingSender implements Sender {
        final List<String> lines = new ArrayList<>();

        @Override
        public void send(String line) {
            lines.add(line);
        }

        String last() {
            return lines.get(lines.size() - 1);
        }

        // job id from the most recent JOB|id|type|item line
        int lastJobId() {
            return MasterProtocol.toNumber(MasterProtocol.split(last())[1]);
        }
    }

    private Kitchen kitchen;
    private RecordingSender toTable, toCookA, toCookB;
    private ClientInfo table;
    private SlaveInfo cookA, cookB;

    @BeforeEach
    public void setUp() {
        kitchen = new Kitchen();
        toTable = new RecordingSender();
        toCookA = new RecordingSender();
        toCookB = new RecordingSender();
        table = new ClientInfo("table1", toTable);
        cookA = new SlaveInfo("cookA", JobType.A, toCookA);
        cookB = new SlaveInfo("cookB", JobType.B, toCookB);
    }

    private void addBothCooks() {
        kitchen.addSlave(cookA);
        kitchen.addSlave(cookB);
    }

    @Test
    public void orderGoesToMatchingCook() {
        addBothCooks();
        kitchen.placeOrder(table, 1, List.of("burger", "salad"));

        assertEquals("ACK|1|2", toTable.lines.get(0));
        assertEquals(1, toCookA.lines.size());
        assertTrue(toCookA.last().matches("JOB\\|\\d+\\|A\\|burger"));
        assertEquals(1, toCookB.lines.size());
        assertTrue(toCookB.last().matches("JOB\\|\\d+\\|B\\|salad"));
    }

    @Test
    public void busyCookQueues() {
        addBothCooks();
        kitchen.placeOrder(table, 1, List.of("burger", "burger", "burger"));

        // all three stay with cook A (2, 4, 6 seconds all beat 10), but only one is sent right away
        assertEquals(1, toCookA.lines.size());
        assertEquals(0, toCookB.lines.size());
        assertEquals(2, cookA.lineLength());

        kitchen.finishJob(cookA, toCookA.lastJobId());
        assertEquals(2, toCookA.lines.size());
        assertEquals(1, cookA.lineLength());
    }

    @Test
    public void readyThenComplete() {
        addBothCooks();
        kitchen.placeOrder(table, 1, List.of("burger", "salad"));

        kitchen.finishJob(cookA, toCookA.lastJobId());
        assertEquals("READY|1|burger|cookA", toTable.last());

        kitchen.finishJob(cookB, toCookB.lastJobId());
        assertEquals("READY|1|salad|cookB", toTable.lines.get(2));
        assertEquals("COMPLETE|1", toTable.last());
        assertEquals(4, toTable.lines.size());
    }

    @Test
    public void twoClientsSameOrderId() {
        addBothCooks();
        RecordingSender toTable2 = new RecordingSender();
        ClientInfo table2 = new ClientInfo("table2", toTable2);

        kitchen.placeOrder(table, 1, List.of("burger"));
        int firstJob = toCookA.lastJobId();
        kitchen.placeOrder(table2, 1, List.of("burger"));

        kitchen.finishJob(cookA, firstJob);
        assertEquals("COMPLETE|1", toTable.last());
        assertEquals(1, toTable2.lines.size()); // only its ACK so far

        kitchen.finishJob(cookA, toCookA.lastJobId());
        assertEquals("COMPLETE|1", toTable2.last());
        assertEquals(3, toTable.lines.size()); // nothing extra went to table1
    }

    @Test
    public void unknownItemRejected() {
        addBothCooks();
        kitchen.placeOrder(table, 1, List.of("burger", "pizza"));

        assertTrue(toTable.last().startsWith("ERROR|"));
        assertEquals(0, toCookA.lines.size());
        assertEquals(0, toCookB.lines.size());
    }

    @Test
    public void noSlavesGivesError() {
        kitchen.placeOrder(table, 1, List.of("burger"));
        assertEquals(1, toTable.lines.size());
        assertTrue(toTable.last().startsWith("ERROR|"));
    }

    @Test
    public void slaveLeavesJobsMove() {
        addBothCooks();
        kitchen.placeOrder(table, 1, List.of("burger", "burger"));
        assertEquals(0, toCookB.lines.size());

        kitchen.removeSlave(cookA);

        // cook B gets the first job now, the second waits in its line
        assertEquals(1, toCookB.lines.size());
        assertEquals(1, cookB.lineLength());
    }

    @Test
    public void lastSlaveLeavesClientGetsError() {
        kitchen.addSlave(cookA);
        kitchen.placeOrder(table, 1, List.of("burger"));
        kitchen.removeSlave(cookA);
        assertTrue(toTable.last().startsWith("ERROR|"));
    }

    @Test
    public void wrongDoneIgnored() {
        addBothCooks();
        kitchen.placeOrder(table, 1, List.of("burger"));

        kitchen.finishJob(cookA, 999);
        kitchen.finishJob(cookB, toCookA.lastJobId()); // right job, wrong cook

        assertEquals(1, toTable.lines.size()); // still only the ACK
        assertTrue(cookA.isBusy());
    }
}
