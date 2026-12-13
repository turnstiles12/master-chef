import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

public class TestSlave {
    @Test 
    public void testSlaveMain() {
        SlaveA slave = new SlaveA();
        Assertions.assertTrue(slave.isSlaveRunning());
    }
}
