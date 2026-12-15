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

public class Gen_C1_BookedStateTest {

    private BookedState bookedState;
    private Room room;

    @BeforeEach
    public void setUp() {
        bookedState = new BookedState();
        room = new Room(101, "Standard Room", 2, 100.0);
        room.setState(bookedState);
    }

    @Test
    public void testToStringReturnsBookedStateDescription() {
        assertEquals("RoomState: Booked", bookedState.toString());
    }

    @Test
    public void testBookThrowsIllegalStateExceptionWithMessage() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> bookedState.book(room));
        assertTrue(ex.getMessage().contains("Cannot book under current state"));
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
    }

    @Test
    public void testBookDoesNotChangeRoomState() {
        assertThrows(IllegalStateException.class, () -> bookedState.book(room));
        assertSame(bookedState, room.getState());
    }

    @Test
    public void testCheckOutThrowsIllegalStateExceptionWithMessage() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> bookedState.checkOut(room));
        assertTrue(ex.getMessage().contains("Cannot check out under current state"));
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
    }

    @Test
    public void testCheckOutDoesNotChangeRoomState() {
        assertThrows(IllegalStateException.class, () -> bookedState.checkOut(room));
        assertSame(bookedState, room.getState());
    }

    @Test
    public void testUnsubscribeTransitionsRoomToFreeTimeState() {
        bookedState.unsubscribe(room);
        assertTrue(room.getState() instanceof FreeTimeState);
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testUnsubscribePrintsSuccessMessage() {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(out));
            bookedState.unsubscribe(room);
        } finally {
            System.setOut(originalOut);
        }
        String printed = out.toString();
        assertTrue(printed.contains("Operation: Unsubscribe"));
        assertTrue(printed.contains("Room: 101"));
        assertTrue(printed.contains("Result: Success"));
    }

    @Test
    public void testCheckInTransitionsRoomToCheckInState() {
        bookedState.checkIn(room);
        assertTrue(room.getState() instanceof CheckInState);
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testCheckInPrintsSuccessMessage() {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(out));
            bookedState.checkIn(room);
        } finally {
            System.setOut(originalOut);
        }
        String printed = out.toString();
        assertTrue(printed.contains("Operation: Check In"));
        assertTrue(printed.contains("Room: 101"));
        assertTrue(printed.contains("Result: Success"));
    }

    @Test
    public void testBookedStateImplementsRoomState() {
        RoomState state = bookedState;
        assertNotNull(state);
        assertEquals("RoomState: Booked", state.toString());
    }

    @Test
    public void testUnsubscribeThenBookFromFreeStateWorks() {
        bookedState.unsubscribe(room);
        assertTrue(room.getState() instanceof FreeTimeState);
        room.book();
        assertTrue(room.getState() instanceof BookedState);
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    @Test
    public void testCheckInThenCheckOutFromCheckInStateWorks() {
        bookedState.checkIn(room);
        assertTrue(room.getState() instanceof CheckInState);
        room.checkOut();
        assertTrue(room.getState() instanceof FreeTimeState);
        assertEquals("RoomState: Free", room.getState().toString());
    }
}
