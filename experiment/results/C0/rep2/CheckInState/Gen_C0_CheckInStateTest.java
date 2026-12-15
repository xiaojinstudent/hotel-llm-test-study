package net.mooctest.generated;

import net.mooctest.BookedState;
import net.mooctest.CheckInState;
import net.mooctest.FreeTimeState;
import net.mooctest.Room;
import net.mooctest.RoomState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

public class Gen_C0_CheckInStateTest {

    private CheckInState state;
    private Room room;

    @BeforeEach
    public void setUp() {
        state = new CheckInState();
        room = new Room(101, "Standard Room", 2, 100.0);
        room.setState(state);
    }

    @Test
    public void testToStringReturnsCheckInStateName() {
        assertEquals("RoomState: CheckIn", state.toString());
    }

    @Test
    public void testBookThrowsIllegalStateExceptionWithMessage() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> state.book(room));
        assertEquals("Cannot book under current state, RoomState: CheckIn", ex.getMessage());
    }

    @Test
    public void testUnsubscribeThrowsIllegalStateExceptionWithMessage() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> state.unsubscribe(room));
        assertEquals("Cannot unsubscribe under current state, RoomState: CheckIn", ex.getMessage());
    }

    @Test
    public void testCheckInThrowsIllegalStateExceptionWithMessage() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> state.checkIn(room));
        assertEquals("Cannot check in under current state, RoomState: CheckIn", ex.getMessage());
    }

    @Test
    public void testCheckOutTransitionsRoomToFreeTimeState() {
        state.checkOut(room);
        assertTrue(room.getState() instanceof FreeTimeState);
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testCheckOutPrintsSuccessMessage() {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(out));
            state.checkOut(room);
        } finally {
            System.setOut(originalOut);
        }
        String printed = out.toString();
        String sep = System.getProperty("line.separator");
        assertEquals("Operation: Check Out" + sep
                + "Room: 101" + sep
                + "Result: Success" + sep, printed);
    }

    @Test
    public void testCheckOutOnRoomWithDifferentCodePrintsThatCode() {
        Room other = new Room(205, "Deluxe Room", 3, 200.0);
        other.setState(state);
        PrintStream originalOut = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(out));
            state.checkOut(other);
        } finally {
            System.setOut(originalOut);
        }
        String printed = out.toString();
        String sep = System.getProperty("line.separator");
        assertEquals("Operation: Check Out" + sep
                + "Room: 205" + sep
                + "Result: Success" + sep, printed);
        assertTrue(other.getState() instanceof FreeTimeState);
    }

    @Test
    public void testBookDoesNotChangeRoomState() {
        assertThrows(IllegalStateException.class, () -> state.book(room));
        assertSame(state, room.getState());
    }

    @Test
    public void testUnsubscribeDoesNotChangeRoomState() {
        assertThrows(IllegalStateException.class, () -> state.unsubscribe(room));
        assertSame(state, room.getState());
    }

    @Test
    public void testCheckInDoesNotChangeRoomState() {
        assertThrows(IllegalStateException.class, () -> state.checkIn(room));
        assertSame(state, room.getState());
    }

    @Test
    public void testCheckOutTwiceSecondCallFailsBecauseStateChanged() {
        state.checkOut(room);
        RoomState newState = room.getState();
        assertTrue(newState instanceof FreeTimeState);
        assertThrows(IllegalStateException.class, () -> newState.checkOut(room));
    }

    @Test
    public void testCheckOutThenBookTransitionsToBookedState() {
        state.checkOut(room);
        room.book();
        assertTrue(room.getState() instanceof BookedState);
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    @Test
    public void testCheckOutThenCheckInTransitionsBackToCheckInState() {
        state.checkOut(room);
        room.checkIn();
        assertTrue(room.getState() instanceof CheckInState);
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testCheckOutWithNullRoomThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> state.checkOut(null));
    }

    @Test
    public void testBookWithNullRoomStillThrowsIllegalStateException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> state.book(null));
        assertEquals("Cannot book under current state, RoomState: CheckIn", ex.getMessage());
    }

    @Test
    public void testUnsubscribeWithNullRoomStillThrowsIllegalStateException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> state.unsubscribe(null));
        assertEquals("Cannot unsubscribe under current state, RoomState: CheckIn", ex.getMessage());
    }

    @Test
    public void testCheckInWithNullRoomStillThrowsIllegalStateException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> state.checkIn(null));
        assertEquals("Cannot check in under current state, RoomState: CheckIn", ex.getMessage());
    }

    @Test
    public void testStateIsInstanceOfRoomState() {
        assertTrue(state instanceof RoomState);
    }
}
