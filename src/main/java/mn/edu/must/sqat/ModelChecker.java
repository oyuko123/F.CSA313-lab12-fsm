package mn.edu.must.sqat;

import java.util.ArrayList;
import java.util.List;

public class ModelChecker {

    private static final int MAX_DEPTH = 5;

    private static final String[] EVENTS = {
            "insertCoin",
            "ejectCoin",
            "turnCrank",
            "refill(2)"
    };

    private static int totalExecutions = 0;
    private static int violationCount = 0;

    private static String shortestCounterexample = null;
    private static int shortestCounterexampleLength = Integer.MAX_VALUE;

    private static String shortestViolation = null;

    public static void main(String[] args) {
        int[] initialGumballs = {0, 1, 3};

        for (int initial : initialGumballs) {
            explore(initial, new ArrayList<>(), 0);
        }

        System.out.println("Maximum depth: " + MAX_DEPTH);
        System.out.println("Total executions: " + totalExecutions);
        System.out.println("Invariant violations: " + violationCount);

        if (shortestCounterexample != null) {
            System.out.println("Shortest counterexample:");
            System.out.println(shortestCounterexample);
            System.out.println("Violated invariant: " + shortestViolation);
        } else {
            System.out.println("No invariant violations found.");
        }
    }

    private static void explore(
            int initialGumballs,
            List<String> sequence,
            int depth) {

        checkSequence(initialGumballs, sequence);

        if (depth == MAX_DEPTH) {
            return;
        }

        for (String event : EVENTS) {
            sequence.add(event);
            explore(initialGumballs, sequence, depth + 1);
            sequence.remove(sequence.size() - 1);
        }
    }

    private static void checkSequence(
            int initialGumballs,
            List<String> sequence) {

        totalExecutions++;

        GumballMachine machine = new GumballMachine(initialGumballs);

        for (String event : sequence) {
            applyEvent(machine, event);

            String violation = checkInvariants(machine);

            if (violation != null) {
                violationCount++;

                if (sequence.size() < shortestCounterexampleLength) {
                    shortestCounterexampleLength = sequence.size();
                    shortestCounterexample =
                            "Initial gumballs: " + initialGumballs
                            + "\nEvent sequence: " + sequence;
                    shortestViolation = violation;
                }
            }
        }
    }

    private static void applyEvent(
            GumballMachine machine,
            String event) {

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
                throw new IllegalArgumentException(
                        "Unknown event: " + event);
        }
    }

    private static String checkInvariants(
            GumballMachine machine) {

        if (machine.getGumballs() < 0) {
            return "I1: gumballs >= 0";
        }

        boolean soldOut =
                machine.getState() == GumballMachine.State.SOLD_OUT;

        if (soldOut != (machine.getGumballs() == 0)) {
            return "I2: state == SOLD_OUT iff gumballs == 0";
        }

        boolean ready =
                machine.getState() == GumballMachine.State.READY;

        if (machine.hasCoin() != ready) {
            return "I3: hasCoin iff state == READY";
        }

        return null;
    }
}