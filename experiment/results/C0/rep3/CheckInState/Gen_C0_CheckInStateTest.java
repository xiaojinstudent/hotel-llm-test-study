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
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream original = System.out;
        System.setOut(new PrintStream(out));
        try {
            state.checkOut(room);
        } finally {
            System.setOut(original);
        }
        String printed = out.toString();
        assertTrue(printed.contains("Operation: Check Out"));
        assertTrue(printed.contains("Room: 101"));
        assertTrue(printed.contains("Result: Success"));
    }

    @Test
    public void testCheckOutOnRoomWithDifferentCodePrintsThatCode() {
        Room other = new Room(205, "Deluxe Room", 3, 200.0);
        other.setState(state);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream original = System.out;
        System.setOut(new PrintStream(out));
        try {
            state.checkOut(other);
        } finally {
            System.setOut(original);
        }
        String printed = out.toString();
        assertTrue(printed.contains("Room: 205"));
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
    public void testCheckOutTwiceThrowsOnSecondCall() {
        state.checkOut(room);
        RoomState freeState = room.getState();
        assertTrue(freeState instanceof FreeTimeState);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> freeState.checkOut(room));
        assertEquals("Cannot check out under current state, RoomState: Free", ex.getMessage());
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
    public void testCheckOutDoesNotAlterRoomAttributes() {
        state.checkOut(room);
        assertEquals(101, room.getRoomCode());
        assertEquals("Standard Room", room.getType());
        assertEquals(2, room.getCapacity());
        assertEquals(100.0, room.getPrice(), 0.0001);
    }
}
