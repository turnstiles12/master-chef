import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class Protocol {
    public static final String SEP = "|";
    public static final String ITEM_SEP = ",";

    private Protocol() {}

    public static String buildHello(String clientName) {
        return "HELLO" + SEP + clean(clientName);
    }

    public static String buildOrder(int orderId, List<String> items) {
        if (items == null || items.isEmpty() || orderId <= 0)
            throw new IllegalArgumentException("\"bad order: id=\" + orderId + \" items=\" + items");
        return "ORDER" + SEP + orderId + SEP + String.join(ITEM_SEP, items);
    }

    public static String buildQuit() {
        return "QUIT";
    }

    public static Message parse(String line) {
        Message unknown = new Message(MessageType.UNKNOWN, -1, -1, null, null, line);
        if (line == null || line.isEmpty())
            return unknown;

        String[] f = line.split("\\|", -1);
        try {
            switch (f[0]) {
                case "ACK":
                    if (f.length != 3) return unknown;
                    return new Message(MessageType.ACK,
                            Integer.parseInt(f[1]), Integer.parseInt(f[2]), null, null, null);

                case "READY":
                    if (f.length != 4) return unknown;
                    return new Message(MessageType.READY,
                            Integer.parseInt(f[1]), -1, f[2], f[3], null);

                case "COMPLETE":
                    if (f.length != 2) return unknown;
                    return new Message(MessageType.COMPLETE,
                            Integer.parseInt(f[1]), -1, null, null, null);

                case "ERROR":
                    if (f.length < 2) return unknown;
                    String text = String.join(SEP, Arrays.copyOfRange(f, 1, f.length));
                    return new Message(MessageType.ERROR, -1, -1, null, null, text);

                default:
                    return unknown;
            }
        } catch (NumberFormatException e) {
            return unknown;
        }
    }

    public static String clean(String s) {
        if (s == null)
            return "";
        return s.toLowerCase().replace("\n", "").replace("\r", "").replace(",", "").replace("|", "").trim();
    }

    public static List<String> parseItems(String userText) {
        if (userText == null)
            return new ArrayList<>();
        ArrayList<String> items = new ArrayList<>(Arrays.asList(userText.split(ITEM_SEP)));
        items.replaceAll(Protocol::clean);
        items.removeIf(String::isEmpty);
        return items;
    }
}
