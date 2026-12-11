public interface KitchenListener {

    void onOrderAccepted(int orderId, int itemCount);

    void onItemReady(int orderId, String item, String cookName);

    void onOrderComplete(int orderId);

    void onError(String text);

    void onDisconnected(String reason);
}
