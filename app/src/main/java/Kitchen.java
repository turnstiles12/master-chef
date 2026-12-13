import java.util.ArrayList;
import java.util.List;

// The master's shared memory: every cook, their jobs, and their waiting lines.
// Many threads use this at the same time (one per client and slave connection),
// so every public method is synchronized. That's our lock: only one thread can be
// inside the kitchen at once, so the cook list and job lines never get mixed up.
public class Kitchen {
    private final List<SlaveInfo> slaves = new ArrayList<>();
    private int nextJobId = 1;

    public synchronized void addSlave(SlaveInfo slave) {
        slaves.add(slave);
        Log.say("Cook " + slave.getName() + " (type " + slave.getType() + ") joined. Cooks working: " + slaves.size());
    }

    // A cook disconnected. Hand their jobs to the other cooks.
    public synchronized void removeSlave(SlaveInfo slave) {
        if (!slaves.remove(slave))
            return;
        Log.say("Cook " + slave.getName() + " left. Cooks working: " + slaves.size());

        for (Job job : slave.takeAllJobs()) {
            if (slaves.isEmpty()) {
                job.client().send(MasterProtocol.error("no cooks left, " + job.item()
                        + " from order #" + job.orderId() + " can't be made"));
                Log.say("No cooks left for job " + job.id() + ", told " + job.client().name());
            } else {
                Log.say("Moving job " + job.id() + " to another cook");
                assign(job);
            }
        }
    }

    // A client sent an order. Each item becomes its own job.
    public synchronized void placeOrder(ClientInfo client, int orderId, List<String> items) {
        Log.say("Received order #" + orderId + " from " + client.name() + ": " + String.join(", ", items));

        // check the whole order first, so we never start half of a bad order
        if (items.isEmpty()) {
            client.send(MasterProtocol.error("order #" + orderId + " is empty"));
            return;
        }
        for (String item : items) {
            if (Menu.typeOf(item) == null) {
                client.send(MasterProtocol.error("order #" + orderId + " not accepted, we don't make " + item));
                Log.say("Rejected order #" + orderId + ", " + item + " is not on the menu");
                return;
            }
        }
        if (slaves.isEmpty()) {
            client.send(MasterProtocol.error("order #" + orderId + " not accepted, no cooks are working right now"));
            Log.say("Rejected order #" + orderId + ", no cooks connected");
            return;
        }

        client.send(MasterProtocol.ack(orderId, items.size()));

        for (String item : items) {
            Job job = new Job(nextJobId, Menu.typeOf(item), item, client, orderId);
            nextJobId++;
            assign(job);
        }
    }

    // A cook says they finished a job.
    public synchronized void finishJob(SlaveInfo slave, int jobId) {
        Job job = slave.getCurrentJob();
        if (job == null || job.id() != jobId) {
            Log.say("Ignored DONE for job " + jobId + " from " + slave.getName() + ", that's not its current job");
            return;
        }
        Log.say("Cook " + slave.getName() + " finished job " + jobId + " (" + job.item() + ")");
        slave.setCurrentJob(null);

        ClientInfo client = job.client();
        client.send(MasterProtocol.ready(job.orderId(), job.item(), slave.getName()));
        Log.say("Told " + client.name() + " that " + job.item() + " from order #" + job.orderId() + " is ready");

        if (!orderStillCooking(client, job.orderId())) {
            client.send(MasterProtocol.complete(job.orderId()));
            Log.say("Told " + client.name() + " that order #" + job.orderId() + " is complete");
        }

        startNextJob(slave);
    }

    // Picks the best cook for the job. Sends it now if the cook is free, otherwise it waits in that cook's line.
    private void assign(Job job) {
        SlaveInfo slave = LoadBalancer.chooseSlave(job.type(), slaves);
        Log.say("Job " + job.id() + " (" + job.item() + ", type " + job.type() + ") goes to "
                + slave.getName() + ". Finish times: " + finishTimes(job.type()));

        if (slave.isBusy()) {
            slave.addToLine(job);
            Log.say(slave.getName() + " is busy, job " + job.id() + " is number "
                    + slave.lineLength() + " in its line");
        } else {
            sendJob(slave, job);
        }
    }

    private void sendJob(SlaveInfo slave, Job job) {
        slave.setCurrentJob(job);
        slave.send(MasterProtocol.job(job.id(), job.type(), job.item()));
        Log.say("Sent job " + job.id() + " to " + slave.getName());
    }

    private void startNextJob(SlaveInfo slave) {
        Job next = slave.takeNextFromLine();
        if (next != null)
            sendJob(slave, next);
    }

    private boolean orderStillCooking(ClientInfo client, int orderId) {
        for (SlaveInfo slave : slaves) {
            if (slave.hasJobFor(client, orderId))
                return true;
        }
        return false;
    }

    // e.g. "cookA=4s, cookB=10s", so the log shows why a cook was picked
    private String finishTimes(JobType type) {
        List<String> parts = new ArrayList<>();
        for (SlaveInfo slave : slaves)
            parts.add(slave.getName() + "=" + LoadBalancer.finishTime(slave, type) + "s");
        return String.join(", ", parts);
    }
}
