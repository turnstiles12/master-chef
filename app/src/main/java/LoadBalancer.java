import java.util.List;

// Decides which cook should get a new job.
public final class LoadBalancer {

    private LoadBalancer() {}

    // Picks the cook that would finish this job soonest:
    //   finish time = work the cook already has + time this job takes that cook
    // On a tie we prefer the cook whose type matches the job.
    // Returns null if there are no cooks.
    public static SlaveInfo chooseSlave(JobType type, List<SlaveInfo> slaves) {
        SlaveInfo best = null;
        int bestTime = 0;

        for (SlaveInfo slave : slaves) {
            int time = finishTime(slave, type);
            boolean better = best == null || time < bestTime;
            boolean tieButMatches = best != null && time == bestTime
                    && slave.getType() == type && best.getType() != type;

            if (better || tieButMatches) {
                best = slave;
                bestTime = time;
            }
        }
        return best;
    }

    public static int finishTime(SlaveInfo slave, JobType type) {
        return slave.secondsOfWork() + slave.secondsFor(type);
    }
}
