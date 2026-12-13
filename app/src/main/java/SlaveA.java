import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.io.IOException;

public class SlaveA {
    private boolean isRunning = true;
    public SlaveA() {
        notifyTaskStart();
        createSocketConnection();
    }
    private void createSocketConnection() {
        String masterHost = "127.0.0.1"; // Replace with Master's IP address
        int masterPort = 5000;           // Must match Master's listening port

        try (
            Socket socket = new Socket(masterHost, masterPort);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))
        ) {
            // Notify Master that Slave is ready to receive tasks
            out.println("Slave ready to receive tasks.");

            // Wait for task from Master
            String task = in.readLine();
            if (task != null) {
                completeTask(task, out);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void completeTask(String task, PrintWriter out) {
        System.out.println("Received task from Master: " + task);
        if (task.equals("optimalTask")) {
            performOptimalTask(out);
        } else if (task.equals("nonoptimalTask")) {
            performNonOptimalTask(out);
        } else {
            System.out.println("Unknown task received: " + task);
        }
        
    }
    private void performOptimalTask(PrintWriter out) {
        isRunning = true;
        // Simulate task processing
        try {
            Thread.sleep(2000); // Simulating task processing time of 2s
            notifyTaskCompletion();
            out.println("Grilled dish is ready to serve.");
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        isRunning = false;
    }
    private void performNonOptimalTask(PrintWriter out) {
        isRunning = true;
        // Simulate task processing
        try {
            Thread.sleep(10000); // Simulating task processing time of 10s
            notifyTaskCompletion();
            out.println("Cold dish is ready to serve.");
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        isRunning = false;
    }
    
    public  boolean isSlaveRunning() {
        return isRunning;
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
