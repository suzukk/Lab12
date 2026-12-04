
package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ExplorerTest {

    private static final int MAX_DEPTH = 5;

    private static final int[] STARTING_GUMBALLS = {0, 1, 3};

    private enum Event {
        INSERT_COIN("insertCoin"),
        EJECT_COIN("ejectCoin"),
        TURN_CRANK("turnCrank"),
        REFILL("refill(2)");

        private final String label;

        Event(String label) {
            this.label = label;
        }

        void apply(GumballMachine machine) {
            switch (this) {
                case INSERT_COIN -> machine.insertCoin();
                case EJECT_COIN -> machine.ejectCoin();
                case TURN_CRANK -> machine.turnCrank();
                case REFILL -> machine.refill(2);
            }
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static final Event[] EVENTS = Event.values();

    @Test
    void exploreAllEventSequencesAndCheckInvariants() {

        int checkedExecutions = 0;
        int violatingExecutions = 0;
        String firstCounterexample = null;

        // Iterative deepening: check shorter sequences first.
        for (int depth = 0; depth <= MAX_DEPTH; depth++) {

            int sequenceCount = (int) Math.pow(EVENTS.length, depth);

            for (int initialGumballs : STARTING_GUMBALLS) {

                for (int code = 0; code < sequenceCount; code++) {

                    List<Event> sequence = generateSequence(code, depth);
                    GumballMachine machine =
                            new GumballMachine(initialGumballs);

                    checkedExecutions++;

                    boolean valid = checkInvariants(machine);

                    for (Event event : sequence) {
                        if (!valid) {
                            break;
                        }

                        event.apply(machine);
                        valid = checkInvariants(machine);
                    }

                    if (!valid) {
                        violatingExecutions++;

                        if (firstCounterexample == null) {
                            firstCounterexample =
                                    "Initial gumballs: " + initialGumballs
                                    + "\nSequence: " + sequence
                                    + "\nFinal state: " + machine.getState()
                                    + "\nRemaining gumballs: "
                                    + machine.getGumballs()
                                    + "\nHas coin: " + machine.hasCoin()
                                    + "\nViolated invariant: "
                                    + violatedInvariant(machine);
                        }
                    }
                }
            }
        }

        System.out.println("\n===== MINI MODEL CHECKER RESULTS =====");
        System.out.println("Maximum depth: " + MAX_DEPTH);
        System.out.println("Starting gumballs: 0, 1, 3");
        System.out.println("Events: insertCoin, ejectCoin, turnCrank, refill(2)");
        System.out.println("Total executions checked: " + checkedExecutions);
        System.out.println("Violating executions: " + violatingExecutions);

        if (firstCounterexample != null) {
            System.out.println("\nFirst counterexample:");
            System.out.println(firstCounterexample);
        } else {
            System.out.println("No invariant violations found.");
        }

        System.out.println("======================================");

        assertEquals(0, violatingExecutions,
                "Model checker found invariant violations. "
                + "First counterexample:\n" + firstCounterexample);
    }

    private List<Event> generateSequence(int code, int depth) {

        List<Event> sequence = new ArrayList<>();
        int value = code;

        for (int i = 0; i < depth; i++) {
            sequence.add(EVENTS[value % EVENTS.length]);
            value /= EVENTS.length;
        }

        return sequence;
    }

    private boolean checkInvariants(GumballMachine machine) {

        boolean i1 = machine.getGumballs() >= 0;

        boolean i2 = (machine.getState() == GumballMachine.State.SOLD_OUT)
                == (machine.getGumballs() == 0);

        boolean i3 = machine.hasCoin()
                == (machine.getState() == GumballMachine.State.READY);

        return i1 && i2 && i3;
    }

    private String violatedInvariant(GumballMachine machine) {

        if (machine.getGumballs() < 0) {
            return "I1: gumballs >= 0";
        }

        if ((machine.getState() == GumballMachine.State.SOLD_OUT)
                != (machine.getGumballs() == 0)) {
            return "I2: SOLD_OUT iff gumballs == 0";
        }

        if (machine.hasCoin()
                != (machine.getState() == GumballMachine.State.READY)) {
            return "I3: hasCoin() iff state == READY";
        }

        return "Unknown";
    }
}
