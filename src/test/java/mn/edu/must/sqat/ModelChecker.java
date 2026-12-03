
package mn.edu.must.sqat;

import java.util.Arrays;

public class ModelChecker {

    private static final int MAX_DEPTH = 5;
    private static final int[] INITIAL_GUMBALLS = {0, 1, 3};

    private static final String[] EVENTS = {
        "insertCoin",
        "ejectCoin",
        "turnCrank",
        "refill(2)"
    };

    public static class Result {
        int totalExecutions = 0;
        int violationCount = 0;
        String shortestCounterexample = null;
        String shortestViolation = null;
    }

    public static Result run() {
        Result result = new Result();

        // Iterative deepening ensures the first counterexample is shortest.
        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            for (int initial : INITIAL_GUMBALLS) {
                String[] path = new String[depth];
                explore(initial, depth, 0, path, result);
            }
        }

        return result;
    }

    private static void explore(
            int initial,
            int depth,
            int position,
            String[] path,
            Result result) {

        if (position == depth) {
            result.totalExecutions++;

            GumballMachine machine = new GumballMachine(initial);

            for (String event : path) {
                applyEvent(machine, event);
            }

            String violation = checkInvariants(machine);

            if (violation != null) {
                result.violationCount++;

                if (result.shortestCounterexample == null) {
                    result.shortestCounterexample =
                            "Initial gumballs: " + initial
                            + ", sequence: " + Arrays.toString(path);

                    result.shortestViolation = violation;
                }
            }

            return;
        }

        for (String event : EVENTS) {
            path[position] = event;
            explore(initial, depth, position + 1, path, result);
        }
    }

    private static void applyEvent(GumballMachine machine, String event) {
        switch (event) {
            case "insertCoin":
                machine.insertCoin();
                break;
            case "ejectCoin":
                machine.ejectCoin();
                break;
            case "turnCrank":
                machine.turnCrank();
                break;
            case "refill(2)":
                machine.refill(2);
                break;
            default:
                throw new IllegalArgumentException("Unknown event: " + event);
        }
    }

    private static String checkInvariants(GumballMachine machine) {
        // I1: gumballs >= 0
        if (machine.getGumballs() < 0) {
            return "I1 violated: gumballs < 0";
        }

        // I2: SOLD_OUT iff gumballs == 0
        boolean soldOut = machine.getState() == GumballMachine.State.SOLD_OUT;
        boolean noGumballs = machine.getGumballs() == 0;

        if (soldOut != noGumballs) {
            return "I2 violated: SOLD_OUT iff gumballs == 0";
        }

        // I3: hasCoin iff state == READY
        boolean ready = machine.getState() == GumballMachine.State.READY;

        if (machine.hasCoin() != ready) {
            return "I3 violated: hasCoin iff state == READY";
        }

        return null;
    }
}
