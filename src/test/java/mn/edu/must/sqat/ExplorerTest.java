package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExplorerTest {

    @Test
    void exploresAllSequencesAndChecksInvariants() {
        ModelChecker.Result result = ModelChecker.run();

        System.out.println("Total executions: " + result.totalExecutions);
        System.out.println("Invariant violations: " + result.violationCount);

        if (result.shortestCounterexample != null) {
            System.out.println("Shortest counterexample:");
            System.out.println(result.shortestCounterexample);
            System.out.println("Violated invariant: " + result.shortestViolation);
        }

        assertEquals(0, result.violationCount,
                "Model checker found invariant violations");
    }
}