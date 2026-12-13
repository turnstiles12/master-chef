// Builds and splits the text messages the master sends and receives.
// The client side of this is Avi's Protocol class, so we use the same separator.
//
// Client -> master:  HELLO|name   ORDER|orderId|item1,item2   QUIT
// Master -> client:  ACK|orderId|itemCount   READY|orderId|item|cook   COMPLETE|orderId   ERROR|text
// Slave  -> master:  HELLO|A or B|cookName   DONE|jobId
// Master -> slave:   JOB|jobId|A or B|item
public final class MasterProtocol {
    private static final String SEP = Protocol.SEP;

    private MasterProtocol() {}

    public static String ack(int orderId, int itemCount) {
        return "ACK" + SEP + orderId + SEP + itemCount;
    }

    public static String ready(int orderId, String item, String cookName) {
        return "READY" + SEP + orderId + SEP + item + SEP + cookName;
    }

    public static String complete(int orderId) {
        return "COMPLETE" + SEP + orderId;
    }

    public static String error(String text) {
        return "ERROR" + SEP + text;
    }

    public static String job(int jobId, JobType type, String item) {
        return "JOB" + SEP + jobId + SEP + type + SEP + item;
    }

    // Used by the slaves (SlaveA / SlaveB) to talk to the master.
    public static String slaveHello(JobType type, String cookName) {
        return "HELLO" + SEP + type + SEP + cookName;
    }

    public static String done(int jobId) {
        return "DONE" + SEP + jobId;
    }

    public static String[] split(String line) {
        return line.split("\\|");
    }

    // Returns -1 if the text isn't a number.
    public static int toNumber(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
