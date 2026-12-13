import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

// What the master knows about one slave (cook).
// This class has no lock of its own. Only the Kitchen uses it, and the Kitchen
// always holds its lock while doing so.
public class SlaveInfo {
    public static final int FAST_SECONDS = 2;  // job matches the cook's type
    public static final int SLOW_SECONDS = 10; // job doesn't match

    private final String name;
    private final JobType type;
    private final Sender sender;

    private Job currentJob = null;                     // null means the cook is free
    private final LinkedList<Job> line = new LinkedList<>(); // jobs waiting for this cook

    public SlaveInfo(String name, JobType type, Sender sender) {
        this.name = name;
        this.type = type;
        this.sender = sender;
    }

    public String getName() {
        return name;
    }

    public JobType getType() {
        return type;
    }

    public void send(String line) {
        sender.send(line);
    }

    // How long this cook takes for a job of the given type.
    public int secondsFor(JobType jobType) {
        if (jobType == type)
            return FAST_SECONDS;
        return SLOW_SECONDS;
    }

    // Total seconds of work this cook already has (current job + waiting line).
    // A job in progress counts as its full time, like the assignment allows.
    public int secondsOfWork() {
        int total = 0;
        if (currentJob != null)
            total += secondsFor(currentJob.getType());
        for (Job job : line)
            total += secondsFor(job.getType());
        return total;
    }

    public boolean isBusy() {
        return currentJob != null;
    }

    public Job getCurrentJob() {
        return currentJob;
    }

    public void setCurrentJob(Job job) {
        currentJob = job;
    }

    public void addToLine(Job job) {
        line.addLast(job);
    }

    // Returns null if nothing is waiting.
    public Job takeNextFromLine() {
        return line.pollFirst();
    }

    public int lineLength() {
        return line.size();
    }

    // True if this cook is working on or holding any job from that client's order.
    public boolean hasJobFor(ClientInfo client, int orderId) {
        if (currentJob != null && currentJob.getClient() == client && currentJob.getOrderId() == orderId)
            return true;
        for (Job job : line) {
            if (job.getClient() == client && job.getOrderId() == orderId)
                return true;
        }
        return false;
    }

    // Removes every job from this cook (used when the cook disconnects).
    public List<Job> takeAllJobs() {
        List<Job> jobs = new ArrayList<>();
        if (currentJob != null)
            jobs.add(currentJob);
        jobs.addAll(line);
        currentJob = null;
        line.clear();
        return jobs;
    }
}
