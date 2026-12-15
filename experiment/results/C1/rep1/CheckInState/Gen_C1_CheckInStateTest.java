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
        RoomState newState = room.getState();
        assertTrue(newState instanceof FreeTimeState);
        assertEquals("RoomState: Free", newState.toString());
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
    public void testCheckOutTwiceThrowsBecauseStateChanged() {
        state.checkOut(room);
        restoreOut();
        assertTrue(room.getState() instanceof FreeTimeState);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.checkOut());
        assertTrue(ex.getMessage().contains("Cannot check out under current state"));
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }

    @Test
    public void testBookAfterCheckOutThrowsBecauseRoomIsFree() {
        state.checkOut(room);
        restoreOut();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.book());
        assertTrue(ex.getMessage().contains("Cannot book under current state"));
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }

    @Test
    public void testCheckInAfterCheckOutThrowsBecauseRoomIsFree() {
        state.checkOut(room);
        restoreOut();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.checkIn());
        assertTrue(ex.getMessage().contains("Cannot check in under current state"));
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }

    @Test
    public void testCheckOutDoesNotChangeRoomCodeOrPrice() {
        state.checkOut(room);
        restoreOut();
        assertEquals(101, room.getRoomCode());
        assertEquals(100.0, room.getPrice(), 0.0001);
        assertEquals("Standard Room", room.getType());
        assertEquals(2, room.getCapacity());
    }

    @Test
    public void testCheckOutOnRoomWithNullStateIsNotAffectedByStateField() {
        Room fresh = new Room(301, "Advanced Room", 4, 150.0);
        fresh.setState(state);
        state.checkOut(fresh);
        restoreOut();
        assertTrue(fresh.getState() instanceof FreeTimeState);
        assertEquals("RoomState: Free", fresh.getState().toString());
    }
}
