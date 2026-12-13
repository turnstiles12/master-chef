import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MenuTest {
    @Test
    public void knownItemsHaveTypes() {
        assertEquals(JobType.A, Menu.typeOf("burger"));
        assertEquals(JobType.B, Menu.typeOf("salad"));
    }

    @Test
    public void unknownItemIsNull() {
        assertNull(Menu.typeOf("pizza"));
    }
}
