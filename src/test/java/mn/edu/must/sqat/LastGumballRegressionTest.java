package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LastGumballRegressionTest {

    @Test
    void dispensingLastGumball_clearsCoinAndPreservesInvariants() {
        GumballMachine machine = new GumballMachine(1);

        assertTrue(machine.insertCoin());
        assertTrue(machine.hasCoin());
        assertEquals(GumballMachine.State.READY, machine.getState());

        assertTrue(machine.turnCrank());

        assertEquals(0, machine.getGumballs());
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());

        // Regression assertion: this is expected to fail before the fix.
        assertFalse(machine.hasCoin(),
                "The coin must be cleared after dispensing the last gumball");
    }
}