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
    public void testToStringReturnsBookedStateDescription() {
        assertEquals("RoomState: Booked", bookedState.toString());
    }

    @Test
    public void testBookThrowsIllegalStateExceptionWithMessage() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> bookedState.book(room));
        assertEquals("Cannot book under current state, RoomState: Booked", ex.getMessage());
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
        assertEquals("Cannot check out under current state, RoomState: Booked", ex.getMessage());
    }

    @Test
    public void testCheckOutDoesNotChangeRoomState() {
        assertThrows(IllegalStateException.class, () -> bookedState.checkOut(room));
        assertSame(bookedState, room.getState());
    }

    @Test
    public void testUnsubscribeTransitionsRoomToFreeTimeState() {
        bookedState.unsubscribe(room);
        restoreOut();
        assertTrue(room.getState() instanceof FreeTimeState);
    }

    @Test
    public void testUnsubscribePrintsSuccessMessageWithRoomCode() {
        bookedState.unsubscribe(room);
        restoreOut();
        String output = captured.toString();
        String sep = System.getProperty("line.separator");
        String expected = "Operation: Unsubscribe" + sep
                + "Room: 101" + sep
                + "Result: Success" + sep;
        assertEquals(expected, output);
    }

    @Test
    public void testCheckInTransitionsRoomToCheckInState() {
        bookedState.checkIn(room);
        restoreOut();
        assertTrue(room.getState() instanceof CheckInState);
    }

    @Test
    public void testCheckInPrintsSuccessMessageWithRoomCode() {
        bookedState.checkIn(room);
        restoreOut();
        String output = captured.toString();
        String sep = System.getProperty("line.separator");
        String expected = "Operation: Check In" + sep
                + "Room: 101" + sep
                + "Result: Success" + sep;
        assertEquals(expected, output);
    }

    @Test
    public void testCheckInThenCheckOutReturnsToFreeState() {
        bookedState.checkIn(room);
        RoomState afterCheckIn = room.getState();
        assertTrue(afterCheckIn instanceof CheckInState);
        afterCheckIn.checkOut(room);
        restoreOut();
        assertTrue(room.getState() instanceof FreeTimeState);
    }

    @Test
    public void testUnsubscribeThenBookReturnsToBookedState() {
        bookedState.unsubscribe(room);
        RoomState freeState = room.getState();
        assertTrue(freeState instanceof FreeTimeState);
        freeState.book(room);
        restoreOut();
        assertTrue(room.getState() instanceof BookedState);
    }

    @Test
    public void testBookedStateIsIndependentOfRoomInstance() {
        Room otherRoom = new Room(202, "Deluxe Room", 3, 200.0);
        otherRoom.setState(bookedState);
        bookedState.unsubscribe(otherRoom);
        restoreOut();
        assertTrue(otherRoom.getState() instanceof FreeTimeState);
        assertSame(bookedState, room.getState());
    }
}
