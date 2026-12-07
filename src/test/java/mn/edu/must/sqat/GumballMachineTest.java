
package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GumballMachineTest {

    @Test
    void initial_positiveGumballs_startsInIdle() {
        GumballMachine m = new GumballMachine(3);

        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertFalse(m.hasCoin());
    }

    @Test
    void initial_zeroGumballs_startsInSoldOut() {
        GumballMachine m = new GumballMachine(0);

        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertFalse(m.hasCoin());
    }

    @Test
    void idle_insertCoin_transitionsToReady() {
        GumballMachine m = new GumballMachine(3);

        assertTrue(m.insertCoin());

        assertEquals(GumballMachine.State.READY, m.getState());
        assertTrue(m.hasCoin());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void idle_ejectCoin_ignored() {
        GumballMachine m = new GumballMachine(3);

        assertFalse(m.ejectCoin());

        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertFalse(m.hasCoin());
    }

    @Test
    void idle_turnCrank_ignored() {
        GumballMachine m = new GumballMachine(3);

        assertFalse(m.turnCrank());

        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void idle_refill_positive_remainsIdle() {
        GumballMachine m = new GumballMachine(3);

        assertTrue(m.refill(2));

        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertEquals(5, m.getGumballs());
    }

    @Test
    void ready_insertCoin_ignored() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();

        assertFalse(m.insertCoin());

        assertEquals(GumballMachine.State.READY, m.getState());
        assertTrue(m.hasCoin());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void ready_ejectCoin_returnsToIdle() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();

        assertTrue(m.ejectCoin());

        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertFalse(m.hasCoin());
    }

    @Test
    void ready_turnCrank_gumballsRemain_returnsToIdle() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();

        assertTrue(m.turnCrank());

        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(2, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void ready_turnCrank_lastGumball_transitionsToSoldOut() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();

        assertTrue(m.turnCrank());

        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void ready_refill_positive_remainsReady() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();

        assertTrue(m.refill(2));

        assertEquals(GumballMachine.State.READY, m.getState());
        assertTrue(m.hasCoin());
        assertEquals(5, m.getGumballs());
    }

    @Test
    void soldOut_insertCoin_ignored() {
        GumballMachine m = new GumballMachine(0);

        assertFalse(m.insertCoin());

        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
        assertFalse(m.hasCoin());
    }

    @Test
    void soldOut_ejectCoin_ignored() {
        GumballMachine m = new GumballMachine(0);

        assertFalse(m.ejectCoin());

        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
    }

    @Test
    void soldOut_turnCrank_ignored() {
        GumballMachine m = new GumballMachine(0);

        assertFalse(m.turnCrank());

        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void soldOut_refill_positive_transitionsToIdle() {
        GumballMachine m = new GumballMachine(0);

        assertTrue(m.refill(2));

        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(2, m.getGumballs());
    }
}
