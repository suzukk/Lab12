
package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class CounterexampleRegressionTest {

    @Test
    void lastGumballShouldNotLeaveCoinInMachine() {

        // Arrange: machine starts with one gumball.
        GumballMachine machine = new GumballMachine(1);

        // Act: reproduce the shortest counterexample.
        machine.insertCoin();
        machine.turnCrank();

        // Assert: machine should be sold out with no coin.
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertFalse(machine.hasCoin(),
                "hasCoin must be false when the machine is SOLD_OUT");
    }
}

