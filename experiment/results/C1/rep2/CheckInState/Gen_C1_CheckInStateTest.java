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
    public void testCheckOutPrintsOperationRoomAndResult() {
        state.checkOut(room);
        restoreOut();
        String output = captured.toString();
        String sep = System.getProperty("line.separator");
        assertTrue(output.contains("Operation: Check Out" + sep));
        assertTrue(output.contains("Room: 101" + sep));
        assertTrue(output.contains("Result: Success" + sep));
    }

    @Test
    public void testCheckOutOnRoomWithDifferentCodePrintsThatCode() {
        Room other = new Room(205, "Deluxe Room", 3, 200.0);
        other.setState(state);
        state.checkOut(other);
        restoreOut();
        String output = captured.toString();
        assertTrue(output.contains("Room: 205"));
        assertTrue(other.getState() instanceof FreeTimeState);
    }

    @Test
    public void testCheckOutViaRoomDelegatesToState() {
        room.checkOut();
        restoreOut();
        assertTrue(room.getState() instanceof FreeTimeState);
        assertTrue(captured.toString().contains("Operation: Check Out"));
    }

    @Test
    public void testBookViaRoomDelegatesAndThrows() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.book());
        restoreOut();
        assertTrue(ex.getMessage().contains("Cannot book under current state"));
        assertTrue(room.getState() instanceof CheckInState);
    }

    @Test
    public void testUnsubscribeViaRoomDelegatesAndThrows() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.unsubscribe());
        restoreOut();
        assertTrue(ex.getMessage().contains("Cannot unsubscribe under current state"));
        assertTrue(room.getState() instanceof CheckInState);
    }

    @Test
    public void testCheckInViaRoomDelegatesAndThrows() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.checkIn());
        restoreOut();
        assertTrue(ex.getMessage().contains("Cannot check in under current state"));
        assertTrue(room.getState() instanceof CheckInState);
    }

    @Test
    public void testCheckOutTwiceSecondCallFailsBecauseStateChanged() {
        state.checkOut(room);
        restoreOut();
        assertTrue(room.getState() instanceof FreeTimeState);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.checkOut());
        assertTrue(ex.getMessage().contains("Cannot check out under current state"));
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }

    @Test
    public void testStateIsIndependentOfRoomInstance() {
        Room roomA = new Room(101, "Standard Room", 2, 100.0);
        Room roomB = new Room(102, "Advanced Room", 3, 150.0);
        roomA.setState(state);
        roomB.setState(state);
        state.checkOut(roomA);
        restoreOut();
        assertTrue(roomA.getState() instanceof FreeTimeState);
        assertTrue(roomB.getState() instanceof CheckInState);
    }

    @Test
    public void testCheckOutDoesNotChangeRoomFields() {
        state.checkOut(room);
        restoreOut();
        assertEquals(101, room.getRoomCode());
        assertEquals("Standard Room", room.getType());
        assertEquals(2, room.getCapacity());
        assertEquals(100.0, room.getPrice(), 0.0001);
    }

    @Test
    public void testBookedStateToStringDiffersFromCheckInState() {
        RoomState booked = new BookedState();
        assertNotEquals(booked.toString(), state.toString());
        assertEquals("RoomState: Booked", booked.toString());
    }
}
