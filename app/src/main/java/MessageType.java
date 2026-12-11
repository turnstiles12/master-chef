public enum MessageType {
    HELLO("HELLO|<clientName>"),
    ORDER("ORDER|<orderId>|<item1>,<item2>,..."),
    QUIT("QUIT"),

    ACK("ACK|<orderId>|<itemCount>"),
    READY("READY|<orderId>|<item>|<cookName>"),
    COMPLETE("COMPLETE|<orderId>"),
    ERROR("ERROR|<message>"),

    UNKNOWN("");

    private final String format;

    MessageType(String format) {
        this.format = format;
    }

    public String getFormat() {
        return format;
    }
}
