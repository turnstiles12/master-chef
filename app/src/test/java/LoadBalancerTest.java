import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class LoadBalancerTest {
    private final ClientInfo table = new ClientInfo("table1", line -> {});
    private final SlaveInfo cookA = new SlaveInfo("cookA", JobType.A, line -> {});
    private final SlaveInfo cookB = new SlaveInfo("cookB", JobType.B, line -> {});
    private final List<SlaveInfo> both = List.of(cookA, cookB);

    // gives cookA some A jobs: one it's working on, the rest waiting
    private void giveCookAJobs(int count) {
        cookA.setCurrentJob(new Job(100, JobType.A, "burger", table, 1));
        for (int i = 1; i < count; i++)
            cookA.addToLine(new Job(100 + i, JobType.A, "burger", table, 1));
    }

    @Test
    public void idleCooksGetTheirOwnType() {
        assertSame(cookA, LoadBalancer.chooseSlave(JobType.A, both));
        assertSame(cookB, LoadBalancer.chooseSlave(JobType.B, both));
    }

    @Test
    public void shortLineStillGoesToMatchingCook() {
        giveCookAJobs(3); // 6s of work, so 8 vs 10
        assertSame(cookA, LoadBalancer.chooseSlave(JobType.A, both));
    }

    @Test
    public void longLineGoesToOtherCook() {
        giveCookAJobs(5); // 10s of work, so 12 vs 10
        assertSame(cookB, LoadBalancer.chooseSlave(JobType.A, both));
    }

    @Test
    public void tiePrefersMatchingCook() {
        giveCookAJobs(4); // 8s of work, so 10 vs 10
        assertSame(cookA, LoadBalancer.chooseSlave(JobType.A, both));
    }

    @Test
    public void noCooksGivesNull() {
        assertNull(LoadBalancer.chooseSlave(JobType.A, new ArrayList<>()));
    }
}
