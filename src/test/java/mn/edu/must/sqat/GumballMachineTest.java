
package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GumballMachineTest {

    // Initial state: IDLE when gumballs > 0
    @Test
    void constructorWithGumballsStartsIdle() {
        GumballMachine machine = new GumballMachine(3);

        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(3, machine.getGumballs());
    }

    // Initial state: SOLD_OUT when gumballs == 0
    @Test
    void constructorWithZeroGumballsStartsSoldOut() {
        GumballMachine machine = new GumballMachine(0);

        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(0, machine.getGumballs());
    }

    // 1. IDLE + insertCoin -> READY
    @Test
    void idleInsertCoinMovesToReady() {
        GumballMachine machine = new GumballMachine(3);

        boolean result = machine.insertCoin();

        assertTrue(result);
        assertEquals(GumballMachine.State.READY, machine.getState());
        assertTrue(machine.hasCoin());
        assertEquals(3, machine.getGumballs());
    }

    // 2. IDLE + ejectCoin -> ignored
    @Test
    void idleEjectCoinIsIgnored() {
        GumballMachine machine = new GumballMachine(3);

        boolean result = machine.ejectCoin();

        assertFalse(result);
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(3, machine.getGumballs());
    }

    // 3. IDLE + turnCrank -> ignored
    @Test
    void idleTurnCrankIsIgnored() {
        GumballMachine machine = new GumballMachine(3);

        boolean result = machine.turnCrank();

        assertFalse(result);
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertEquals(3, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    // 4. IDLE + refill(n > 0) -> IDLE
    @Test
    void idleRefillAddsGumballs() {
        GumballMachine machine = new GumballMachine(3);

        boolean result = machine.refill(2);

        assertTrue(result);
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertEquals(5, machine.getGumballs());
    }

    // 5. READY + insertCoin -> extra coin returned
    @Test
    void readyInsertCoinReturnsExtraCoin() {
        GumballMachine machine = new GumballMachine(3);
        machine.insertCoin();

        boolean result = machine.insertCoin();

        assertFalse(result);
        assertEquals(GumballMachine.State.READY, machine.getState());
        assertTrue(machine.hasCoin());
        assertEquals(3, machine.getGumballs());
    }

    // 6. READY + ejectCoin -> IDLE
    @Test
    void readyEjectCoinReturnsCoin() {
        GumballMachine machine = new GumballMachine(3);
        machine.insertCoin();

        boolean result = machine.ejectCoin();

        assertTrue(result);
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(3, machine.getGumballs());
    }

    // 7. READY + turnCrank [gumballs > 1] -> IDLE
    @Test
    void readyTurnCrankWithMultipleGumballsDispensesOne() {
        GumballMachine machine = new GumballMachine(3);
        machine.insertCoin();

        boolean result = machine.turnCrank();

        assertTrue(result);
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(2, machine.getGumballs());
        assertEquals(1, machine.getDispensed());
    }

    // 8. READY + turnCrank [gumballs == 1] -> SOLD_OUT
    // Intentionally do not assert hasCoin() here.
    @Test
    void readyTurnCrankWithLastGumballMovesToSoldOut() {
        GumballMachine machine = new GumballMachine(1);
        machine.insertCoin();

        boolean result = machine.turnCrank();

        assertTrue(result);
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertEquals(1, machine.getDispensed());
    }

    // 9. READY + refill(n > 0) -> READY
    @Test
    void readyRefillAddsGumballsAndStaysReady() {
        GumballMachine machine = new GumballMachine(3);
        machine.insertCoin();

        boolean result = machine.refill(2);

        assertTrue(result);
        assertEquals(GumballMachine.State.READY, machine.getState());
        assertTrue(machine.hasCoin());
        assertEquals(5, machine.getGumballs());
    }

    // 10. SOLD_OUT + insertCoin -> coin returned
    @Test
    void soldOutInsertCoinReturnsCoin() {
        GumballMachine machine = new GumballMachine(0);

        boolean result = machine.insertCoin();

        assertFalse(result);
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(0, machine.getGumballs());
    }

    // 11. SOLD_OUT + ejectCoin -> ignored
    @Test
    void soldOutEjectCoinIsIgnored() {
        GumballMachine machine = new GumballMachine(0);

        boolean result = machine.ejectCoin();

        assertFalse(result);
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
    }

    // 12. SOLD_OUT + turnCrank -> ignored
    @Test
    void soldOutTurnCrankIsIgnored() {
        GumballMachine machine = new GumballMachine(0);

        boolean result = machine.turnCrank();

        assertFalse(result);
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    // 13. SOLD_OUT + refill(n > 0) -> IDLE
    @Test
    void soldOutRefillMovesToIdle() {
        GumballMachine machine = new GumballMachine(0);

        boolean result = machine.refill(3);

        assertTrue(result);
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(3, machine.getGumballs());
    }

    // Additional behavior: refill(n <= 0) is ignored
    @Test
    void refillWithZeroOrNegativeValueIsIgnored() {
        GumballMachine machine = new GumballMachine(3);

        assertFalse(machine.refill(0));
        assertFalse(machine.refill(-2));

        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertEquals(3, machine.getGumballs());
    }
}
