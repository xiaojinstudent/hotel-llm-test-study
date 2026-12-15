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

public class Gen_C0_FreeTimeStateTest {

    private FreeTimeState state;
    private Room room;
    private PrintStream originalOut;
    private ByteArrayOutputStream captured;

    @BeforeEach
    public void setUp() {
        state = new FreeTimeState();
        room = new Room(101, "Standard Room", 2, 100.0);
        originalOut = System.out;
        captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));
    }

    private void restoreOut() {
        System.setOut(originalOut);
    }

    @Test
    public void testToStringReturnsFreeStateDescription() {
        assertEquals("RoomState: Free", state.toString());
    }

    @Test
    public void testBookTransitionsRoomToBookedState() {
        state.book(room);
        restoreOut();
        assertTrue(room.getState() instanceof BookedState);
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    @Test
    public void testBookPrintsSuccessMessageWithRoomCode() {
        state.book(room);
        restoreOut();
        String output = captured.toString();
        assertTrue(output.contains("Operation: Book Room"));
        assertTrue(output.contains("Room: 101"));
        assertTrue(output.contains("Result: Success"));
    }

    @Test
    public void testCheckInTransitionsRoomToCheckInState() {
        state.checkIn(room);
        restoreOut();
        assertTrue(room.getState() instanceof CheckInState);
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testCheckInPrintsSuccessMessageWithRoomCode() {
        state.checkIn(room);
        restoreOut();
        String output = captured.toString();
        assertTrue(output.contains("Operation: Check In"));
        assertTrue(output.contains("Room: 101"));
        assertTrue(output.contains("Result: Success"));
    }

    @Test
    public void testUnsubscribeThrowsIllegalStateException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> state.unsubscribe(room));
        restoreOut();
        assertEquals("Cannot unsubscribe under current state, RoomState: Free", ex.getMessage());
    }

    @Test
    public void testUnsubscribeDoesNotChangeRoomState() {
        assertThrows(IllegalStateException.class, () -> state.unsubscribe(room));
        restoreOut();
        assertTrue(room.getState() instanceof FreeTimeState);
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testCheckOutThrowsIllegalStateException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> state.checkOut(room));
        restoreOut();
        assertEquals("Cannot check out under current state, RoomState: Free", ex.getMessage());
    }

    @Test
    public void testCheckOutDoesNotChangeRoomState() {
        assertThrows(IllegalStateException.class, () -> state.checkOut(room));
        restoreOut();
        assertTrue(room.getState() instanceof FreeTimeState);
    }

    @Test
    public void testBookThenCheckInFromBookedState() {
        state.book(room);
        RoomState booked = room.getState();
        booked.checkIn(room);
        restoreOut();
        assertTrue(room.getState() instanceof CheckInState);
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testBookThenUnsubscribeReturnsToFreeState() {
        state.book(room);
        room.getState().unsubscribe(room);
        restoreOut();
        assertTrue(room.getState() instanceof FreeTimeState);
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testCheckInThenCheckOutReturnsToFreeState() {
        state.checkIn(room);
        room.getState().checkOut(room);
        restoreOut();
        assertTrue(room.getState() instanceof FreeTimeState);
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testBookOnRoomWithDifferentCodePrintsThatCode() {
        Room other = new Room(205, "Deluxe Room", 3, 200.0);
        state.book(other);
        restoreOut();
        String output = captured.toString();
        assertTrue(output.contains("Room: 205"));
        assertTrue(other.getState() instanceof BookedState);
    }

    @Test
    public void testCheckInOnRoomWithDifferentCodePrintsThatCode() {
        Room other = new Room(305, "Advanced Room", 4, 150.0);
        state.checkIn(other);
        restoreOut();
        String output = captured.toString();
        assertTrue(output.contains("Room: 305"));
        assertTrue(other.getState() instanceof CheckInState);
    }

    @Test
    public void testBookTwiceThrowsOnSecondCall() {
        state.book(room);
        RoomState booked = room.getState();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> booked.book(room));
        restoreOut();
        assertEquals("Cannot book under current state, RoomState: Booked", ex.getMessage());
    }

    @Test
    public void testCheckInTwiceThrowsOnSecondCall() {
        state.checkIn(room);
        RoomState checkIn = room.getState();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> checkIn.checkIn(room));
        restoreOut();
        assertEquals("Cannot check in under current state, RoomState: CheckIn", ex.getMessage());
    }
}
