// Builds and splits the text messages the master sends and receives.
// One message = one line, with fields separated by "|".
//
// Client -> master:  HELLO|name   ORDER|orderId|item1,item2   QUIT
// Master -> client:  ACK|orderId|itemCount   READY|orderId|item|cook   COMPLETE|orderId   ERROR|text
// Slave  -> master:  HELLO|A or B|cookName   DONE|jobId
// Master -> slave:   JOB|jobId|A or B|item
public class MasterProtocol {

    public static String ack(int orderId, int itemCount) {
        return "ACK|" + orderId + "|" + itemCount;
    }

    public static String ready(int orderId, String item, String cookName) {
        return "READY|" + orderId + "|" + item + "|" + cookName;
    }

    public static String complete(int orderId) {
        return "COMPLETE|" + orderId;
    }

    public static String error(String text) {
        return "ERROR|" + text;
    }

    public static String job(int jobId, JobType type, String item) {
        return "JOB|" + jobId + "|" + type + "|" + item;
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
