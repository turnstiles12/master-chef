import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SlaveInfoTest {
    @Test
    public void secondsDependOnType() {
        SlaveInfo cook = new SlaveInfo("cookA", JobType.A, line -> {});
        assertEquals(2, cook.secondsFor(JobType.A));
        assertEquals(10, cook.secondsFor(JobType.B));
    }

    @Test
    public void secondsOfWorkCountsCurrentAndLine() {
        SlaveInfo cook = new SlaveInfo("cookA", JobType.A, line -> {});
        ClientInfo table = new ClientInfo("table1", line -> {});
        cook.setCurrentJob(new Job(1, JobType.A, "burger", table, 1));
        cook.addToLine(new Job(2, JobType.B, "salad", table, 1));
        cook.addToLine(new Job(3, JobType.B, "wrap", table, 1));

        assertEquals(22, cook.secondsOfWork());
        assertEquals(2, cook.lineLength());
        assertTrue(cook.isBusy());
    }
}
