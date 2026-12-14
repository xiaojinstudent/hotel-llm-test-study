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
    public void testToStringReturnsCheckInState() {
        assertEquals("RoomState: CheckIn", state.toString());
    }

    @Test
    public void testBookThrowsIllegalStateException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> state.book(room));
        assertTrue(ex.getMessage().contains("Cannot book under current state"));
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    @Test
    public void testUnsubscribeThrowsIllegalStateException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> state.unsubscribe(room));
        assertTrue(ex.getMessage().contains("Cannot unsubscribe under current state"));
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    @Test
    public void testCheckInThrowsIllegalStateException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> state.checkIn(room));
        assertTrue(ex.getMessage().contains("Cannot check in under current state"));
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    @Test
    public void testCheckOutTransitionsRoomToFreeTimeState() {
        state.checkOut(room);
        assertInstanceOf(FreeTimeState.class, room.getState());
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testCheckOutPrintsSuccessMessage() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream original = System.out;
        try {
            System.setOut(new PrintStream(out));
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
        try {
            System.setOut(new PrintStream(out));
            state.checkOut(other);
        } finally {
            System.setOut(original);
        }
        String printed = out.toString();
        assertTrue(printed.contains("Room: 205"));
        assertInstanceOf(FreeTimeState.class, other.getState());
    }

    @Test
    public void testCheckOutTwiceThrowsOnSecondCall() {
        state.checkOut(room);
        RoomState newState = room.getState();
        assertInstanceOf(FreeTimeState.class, newState);
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> newState.checkOut(room));
        assertTrue(ex.getMessage().contains("Cannot check out under current state"));
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }

    @Test
    public void testBookDoesNotChangeRoomState() {
        assertThrows(IllegalStateException.class, () -> state.book(room));
        assertSame(state, room.getState());
        assertEquals("RoomState: CheckIn", room.getState().toString());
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
    public void testCheckOutWithNullRoomThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> state.checkOut(null));
    }

    @Test
    public void testBookWithNullRoomStillThrowsIllegalStateException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> state.book(null));
        assertTrue(ex.getMessage().contains("Cannot book under current state"));
    }

    @Test
    public void testCheckOutThenBookTransitionsToBooked() {
        state.checkOut(room);
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
    }
}
