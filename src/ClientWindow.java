import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public class ClientWindow implements KitchenListener {
    private final String clientName;
    private final OrderTracker tracker;
    private final MasterConnection connection;

    private JTextField orderField;
    private JButton orderButton;
    private JTextArea log;
    private JLabel statusLabel;

    public ClientWindow(String clientName, OrderTracker tracker, MasterConnection connection) {
        this.clientName = clientName;
        this.tracker = tracker;
        this.connection = connection;
    }

    public void show() {
        JFrame frame = new JFrame("Restaurant client - " + clientName);

        JPanel top = new JPanel(new BorderLayout(5, 0));
        top.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        orderField = new JTextField(30);
        orderButton = new JButton("Order");
        top.add(new JLabel("Order:"), BorderLayout.WEST);
        top.add(orderField, BorderLayout.CENTER);
        top.add(orderButton, BorderLayout.EAST);

        log = new JTextArea(15, 40);
        log.setEditable(false);
        log.setLineWrap(true);
        JScrollPane scroll = new JScrollPane(log);

        statusLabel = new JLabel(tracker.getStatusText());
        statusLabel.setBorder(BorderFactory.createEmptyBorder(3, 5, 3, 5));

        frame.setLayout(new BorderLayout());
        frame.add(top, BorderLayout.NORTH);
        frame.add(scroll, BorderLayout.CENTER);
        frame.add(statusLabel, BorderLayout.SOUTH);

        orderButton.addActionListener(_ -> onOrderSubmitted());
        orderField.addActionListener(_ -> onOrderSubmitted());

        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                connection.close();
                System.exit(0);
            }
        });

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void onOrderSubmitted() {
        List<String> items = Protocol.parseItems(orderField.getText());
        if (items.isEmpty())
            return;

        if (!connection.isConnected()) {
            appendLog("!! Not connected - order not sent");
            return;
        }

        Order order = tracker.createOrder(items);
        connection.send(Protocol.buildOrder(order.getId(), items));

        appendLog("-> Sent order #" + order.getId() + ": " + String.join(", ", items));
        orderField.setText("");
        refreshStatus();
    }

    @Override
    public void onOrderAccepted(int orderId, int itemCount) {
        appendLog("<- Kitchen accepted order #" + orderId + " (" + itemCount + " items)");
    }

    @Override
    public void onItemReady(int orderId, String item, String cookName) {
        if (!tracker.markItemReady(orderId, item)) {
            appendLog("!! Kitchen says " + item + " is ready for order #" + orderId
                    + ", but that item wasn't waiting");
            return;
        }
        Order o = tracker.get(orderId);
        String progress = (o != null) ? " (" + o.getProgress() + ")" : "";
        appendLog("<- " + cookName + " finished " + item + " for order #" + orderId + progress);
        refreshStatus();
    }

    @Override
    public void onOrderComplete(int orderId) {
        Order o = tracker.complete(orderId);
        if (o != null && !o.isComplete()) {
            appendLog("!! Order #" + orderId + " marked complete but still missing: " + o.getRemaining());
        }
        appendLog("*** Order #" + orderId + " is complete! ***");
        refreshStatus();
    }

    @Override
    public void onError(String text) {
        appendLog("<- Kitchen error: " + text);
    }

    @Override
    public void onDisconnected(String reason) {
        appendLog("!! Disconnected: " + reason);
        SwingUtilities.invokeLater(() -> {
            orderButton.setEnabled(false);
            orderField.setEnabled(false);
        });
    }

    private void appendLog(String text) {
        SwingUtilities.invokeLater(() -> {
            log.append(text + "\n");
            log.setCaretPosition(log.getDocument().getLength());
        });
    }

    private void refreshStatus() {
        String text = tracker.getStatusText();
        SwingUtilities.invokeLater(() -> statusLabel.setText(text));
    }
}
