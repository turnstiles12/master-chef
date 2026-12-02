import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

public class TestSlave {
    @Test 
    public void testSlaveMain() {
        // Call the main method of the Slave class
        Assertions.assertTrue(Slave.isSlaveRunning());
    }
}
