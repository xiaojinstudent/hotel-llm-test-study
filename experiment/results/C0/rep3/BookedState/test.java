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

public class Gen_C0_BookedStateTest {

    private BookedState bookedState;
    private Room room;
    private PrintStream originalOut;
    private ByteArrayOutputStream captured;

    @BeforeEach
    public void setUp() {
        bookedState = new BookedState();
        room = new Room(101, "Standard Room", 2, 100.0);
        room.setState(bookedState);
        originalOut = System.out;
        captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));
    }

    private void restoreOut() {
        System.setOut(originalOut);
    }

    @Test
    public void testToStringReturnsBookedStateName() {
        assertEquals("RoomState: Booked", bookedState.toString());
    }

    @Test
    public void testBookThrowsIllegalStateExceptionWithMessage() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> bookedState.book(room));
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
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> bookedState.checkOut(room));
        assertTrue(ex.getMessage().contains("Cannot check out under current state"));
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
    }

    @Test
    public void testCheckOutDoesNotChangeRoomState() {
        assertThrows(IllegalStateException.class, () -> bookedState.checkOut(room));
        assertSame(bookedState, room.getState());
    }

    @Test
    public void testUnsubscribeTransitionsToFreeTimeState() {
        bookedState.unsubscribe(room);
        restoreOut();
        assertTrue(room.getState() instanceof FreeTimeState);
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testUnsubscribePrintsSuccessMessage() {
        bookedState.unsubscribe(room);
        restoreOut();
        String output = captured.toString();
        assertTrue(output.contains("Operation: Unsubscribe"));
        assertTrue(output.contains("Room: 101"));
        assertTrue(output.contains("Result: Success"));
    }

    @Test
    public void testCheckInTransitionsToCheckInState() {
        bookedState.checkIn(room);
        restoreOut();
        assertTrue(room.getState() instanceof CheckInState);
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testCheckInPrintsSuccessMessage() {
        bookedState.checkIn(room);
        restoreOut();
        String output = captured.toString();
        assertTrue(output.contains("Operation: Check In"));
        assertTrue(output.contains("Room: 101"));
        assertTrue(output.contains("Result: Success"));
    }

    @Test
    public void testUnsubscribeThenBookAgainThrows() {
        bookedState.unsubscribe(room);
        restoreOut();
        RoomState freeState = room.getState();
        assertTrue(freeState instanceof FreeTimeState);
        freeState.book(room);
        assertTrue(room.getState() instanceof BookedState);
    }

    @Test
    public void testCheckInThenCheckOutReturnsToFree() {
        bookedState.checkIn(room);
        restoreOut();
        RoomState checkInState = room.getState();
        assertTrue(checkInState instanceof CheckInState);
        checkInState.checkOut(room);
        assertTrue(room.getState() instanceof FreeTimeState);
    }

    @Test
    public void testBookedStateImplementsRoomState() {
        assertTrue(bookedState instanceof RoomState);
    }
}
