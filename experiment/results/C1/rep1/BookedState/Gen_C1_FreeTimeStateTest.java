package net.mooctest.generated;

import net.mooctest.BookedState;
import net.mooctest.CheckInState;
import net.mooctest.FreeTimeState;
import net.mooctest.Room;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

public class Gen_C1_FreeTimeStateTest {

    private FreeTimeState state;
    private Room room;
    private PrintStream originalOut;
    private ByteArrayOutputStream captured;

    @BeforeEach
    public void setUp() {
        state = new FreeTimeState();
        room = new Room(101, "Standard Room", 1, 100.0);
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
        assertTrue(room.getState() instanceof BookedState,
                "Booking a free room should move it to BookedState");
    }

    @Test
    public void testBookPrintsSuccessMessageWithRoomCode() {
        state.book(room);
        restoreOut();
        String output = captured.toString();
        assertTrue(output.contains("Operation: Book Room"),
                "Book operation should print operation name");
        assertTrue(output.contains("Room: 101"),
                "Book operation should print the room code");
        assertTrue(output.contains("Result: Success"),
                "Book operation should print success result");
    }

    @Test
    public void testCheckInTransitionsRoomToCheckInState() {
        state.checkIn(room);
        restoreOut();
        assertTrue(room.getState() instanceof CheckInState,
                "Checking in a free room should move it to CheckInState");
    }

    @Test
    public void testCheckInPrintsSuccessMessageWithRoomCode() {
        state.checkIn(room);
        restoreOut();
        String output = captured.toString();
        assertTrue(output.contains("Operation: Check In"),
                "Check in operation should print operation name");
        assertTrue(output.contains("Room: 101"),
                "Check in operation should print the room code");
        assertTrue(output.contains("Result: Success"),
                "Check in operation should print success result");
    }

    @Test
    public void testUnsubscribeThrowsIllegalStateException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> state.unsubscribe(room));
        restoreOut();
        assertEquals("Cannot unsubscribe under current state, RoomState: Free", ex.getMessage());
    }

    @Test
    public void testUnsubscribeDoesNotChangeRoomState() {
        assertThrows(IllegalStateException.class, () -> state.unsubscribe(room));
        restoreOut();
        assertTrue(room.getState() instanceof FreeTimeState,
                "Failed unsubscribe should leave room in FreeTimeState");
    }

    @Test
    public void testCheckOutThrowsIllegalStateException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> state.checkOut(room));
        restoreOut();
        assertEquals("Cannot check out under current state, RoomState: Free", ex.getMessage());
    }

    @Test
    public void testCheckOutDoesNotChangeRoomState() {
        assertThrows(IllegalStateException.class, () -> state.checkOut(room));
        restoreOut();
        assertTrue(room.getState() instanceof FreeTimeState,
                "Failed check out should leave room in FreeTimeState");
    }

    @Test
    public void testBookThenCheckInFromBookedState() {
        state.book(room);
        room.checkIn();
        restoreOut();
        assertTrue(room.getState() instanceof CheckInState,
                "A booked room can be checked in and should become CheckInState");
    }

    @Test
    public void testBookThenUnsubscribeReturnsToFreeState() {
        state.book(room);
        room.unsubscribe();
        restoreOut();
        assertTrue(room.getState() instanceof FreeTimeState,
                "Unsubscribing a booked room should return it to FreeTimeState");
    }

    @Test
    public void testCheckInThenCheckOutReturnsToFreeState() {
        state.checkIn(room);
        room.checkOut();
        restoreOut();
        assertTrue(room.getState() instanceof FreeTimeState,
                "Checking out a checked-in room should return it to FreeTimeState");
    }

    @Test
    public void testBookWithDifferentRoomCodePrintsThatCode() {
        Room other = new Room(205, "Deluxe Room", 2, 200.0);
        state.book(other);
        restoreOut();
        String output = captured.toString();
        assertTrue(output.contains("Room: 205"),
                "Book operation should print the actual room code");
        assertTrue(other.getState() instanceof BookedState);
    }

    @Test
    public void testCheckInWithDifferentRoomCodePrintsThatCode() {
        Room other = new Room(305, "Advanced Room", 3, 150.0);
        state.checkIn(other);
        restoreOut();
        String output = captured.toString();
        assertTrue(output.contains("Room: 305"),
                "Check in operation should print the actual room code");
        assertTrue(other.getState() instanceof CheckInState);
    }

    @Test
    public void testBookOnDefaultConstructedRoom() {
        Room defaultRoom = new Room();
        defaultRoom.setRoomCode(150);
        state.book(defaultRoom);
        restoreOut();
        assertTrue(defaultRoom.getState() instanceof BookedState,
                "Default room starts free and should become booked after book");
    }

    @Test
    public void testUnsubscribeMessageContainsStateDescription() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> state.unsubscribe(room));
        restoreOut();
        assertTrue(ex.getMessage().contains("RoomState: Free"),
                "Exception message should include the current state description");
    }

    @Test
    public void testCheckOutMessageContainsStateDescription() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> state.checkOut(room));
        restoreOut();
        assertTrue(ex.getMessage().contains("RoomState: Free"),
                "Exception message should include the current state description");
    }
}
