import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.io.IOException;

// Cook B: preparing cold dishes (type B jobs) is its optimal job.
public class SlaveB {
    private static final JobType TYPE = JobType.B;
    private static final String NAME = "cookB";

    private boolean isRunning = true;
    private SlaveInfo slaveInfo; // this slave's own copy of its state, updated as it works

    public static void main(String[] args) {
        new SlaveB();
    }

    public SlaveB() {
        createSocketConnection();
    }
    private void createSocketConnection() {
        String masterHost = "127.0.0.1"; // Replace with Master's IP address
        int masterPort = MasterMain.SLAVE_PORT; // Must match Master's listening port

        try (
            Socket socket = new Socket(masterHost, masterPort);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))
        ) {
            slaveInfo = new SlaveInfo(NAME, TYPE, out::println);

            // Notify Master that Slave is ready to receive tasks (HELLO|B|cookB)
            out.println(MasterProtocol.slaveHello(TYPE, NAME));

            // Wait for tasks from Master, one at a time, until the Master hangs up
            String task;
            while ((task = in.readLine()) != null) {
                completeTask(task, out);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // task looks like JOB|jobId|A or B|item
    private void completeTask(String task, PrintWriter out) {
        System.out.println("Received task from Master: " + task);
        String[] parts = MasterProtocol.split(task);
        if (parts.length < 4 || !parts[0].equals("JOB") || !(parts[2].equals("A") || parts[2].equals("B"))) {
            System.out.println("Unknown task received: " + task);
            return;
        }
        // The slave doesn't know which client ordered it, so client is null and orderId is -1
        Job job = new Job(MasterProtocol.toNumber(parts[1]), JobType.valueOf(parts[2]), parts[3], null, -1);
        slaveInfo.setCurrentJob(job);
        notifyTaskStart();

        if (job.type() == slaveInfo.getType()) {
            performOptimalTask(out);
        } else {
            performNonOptimalTask(out);
        }
    }
    private void performNonOptimalTask(PrintWriter out) {
        isRunning = true;
        // Simulate task processing
        try {
            Thread.sleep(SlaveInfo.SLOW_SECONDS * 1000L); // Simulating task processing time of 10s
            notifyTaskCompletion();
            System.out.println("Grilled dish is ready to serve: " + slaveInfo.getCurrentJob().item());
            finishJob(out);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        isRunning = false;
    }
    private void performOptimalTask(PrintWriter out) {
        isRunning = true;
        // Simulate task processing
        try {
            Thread.sleep(SlaveInfo.FAST_SECONDS * 1000L); // Simulating task processing time of 2s
            notifyTaskCompletion();
            System.out.println("Cold dish is ready to serve: " + slaveInfo.getCurrentJob().item());
            finishJob(out);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        isRunning = false;
    }

    // Marks this slave free in its SlaveInfo and tells the Master the job is done (DONE|jobId)
    private void finishJob(PrintWriter out) {
        Job job = slaveInfo.getCurrentJob();
        slaveInfo.setCurrentJob(null);
        out.println(MasterProtocol.done(job.id()));
    }

    public  boolean isSlaveRunning() {
        return isRunning;
    }

    public SlaveInfo getSlaveInfo() {
        return slaveInfo;
    }
    /**
     * Notifies system that slave has received task from Master and has begun
     */
    private void notifyTaskStart() {
        System.out.println("Task received from Master. Performing task in Slave...");
    }
    private void notifyTaskCompletion() {
        System.out.println("Task completed in Slave. Notifying Master...");
    }
}
