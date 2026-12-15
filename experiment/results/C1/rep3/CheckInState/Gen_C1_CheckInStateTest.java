package net.mooctest.generated;

import net.mooctest.CheckInState;
import net.mooctest.FreeTimeState;
import net.mooctest.Room;
import net.mooctest.RoomState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

public class Gen_C1_CheckInStateTest {

    private CheckInState state;
    private Room room;
    private PrintStream originalOut;
    private ByteArrayOutputStream captured;

    @BeforeEach
    public void setUp() {
        state = new CheckInState();
        room = new Room(101, "Standard Room", 2, 100.0);
        room.setState(state);
        originalOut = System.out;
        captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));
    }

    private void restoreOut() {
        System.setOut(originalOut);
    }

    @Test
    public void testToStringReturnsCheckInStateName() {
        assertEquals("RoomState: CheckIn", state.toString());
    }

    @Test
    public void testBookThrowsIllegalStateExceptionWithMessage() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> state.book(room));
        assertTrue(ex.getMessage().contains("Cannot book under current state"));
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    @Test
    public void testUnsubscribeThrowsIllegalStateExceptionWithMessage() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> state.unsubscribe(room));
        assertTrue(ex.getMessage().contains("Cannot unsubscribe under current state"));
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    @Test
    public void testCheckInThrowsIllegalStateExceptionWithMessage() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> state.checkIn(room));
        assertTrue(ex.getMessage().contains("Cannot check in under current state"));
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    @Test
    public void testCheckOutTransitionsRoomToFreeTimeState() {
        state.checkOut(room);
        restoreOut();
        assertTrue(room.getState() instanceof FreeTimeState);
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testCheckOutPrintsSuccessMessageWithRoomCode() {
        state.checkOut(room);
        restoreOut();
        String output = captured.toString();
        assertTrue(output.contains("Operation: Check Out"));
        assertTrue(output.contains("Room: 101"));
        assertTrue(output.contains("Result: Success"));
    }

    @Test
    public void testCheckOutOnRoomWithDifferentCodePrintsThatCode() {
        Room other = new Room(205, "Deluxe Room", 3, 200.0);
        other.setState(state);
        state.checkOut(other);
        restoreOut();
        String output = captured.toString();
        assertTrue(output.contains("Room: 205"));
        assertTrue(output.contains("Result: Success"));
        assertTrue(other.getState() instanceof FreeTimeState);
    }

    @Test
    public void testCheckOutTwiceSecondCallFailsBecauseStateChanged() {
        state.checkOut(room);
        RoomState newState = room.getState();
        assertTrue(newState instanceof FreeTimeState);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> newState.checkOut(room));
        restoreOut();
        assertTrue(ex.getMessage().contains("Cannot check out under current state"));
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }

    @Test
    public void testBookDoesNotChangeRoomState() {
        assertThrows(IllegalStateException.class, () -> state.book(room));
        restoreOut();
        assertSame(state, room.getState());
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testUnsubscribeDoesNotChangeRoomState() {
        assertThrows(IllegalStateException.class, () -> state.unsubscribe(room));
        restoreOut();
        assertSame(state, room.getState());
    }

    @Test
    public void testCheckInDoesNotChangeRoomState() {
        assertThrows(IllegalStateException.class, () -> state.checkIn(room));
        restoreOut();
        assertSame(state, room.getState());
    }

    @Test
    public void testCheckOutProducesNoOutputOnFailurePaths() {
        assertThrows(IllegalStateException.class, () -> state.book(room));
        assertThrows(IllegalStateException.class, () -> state.unsubscribe(room));
        assertThrows(IllegalStateException.class, () -> state.checkIn(room));
        restoreOut();
        assertEquals("", captured.toString());
    }
}
