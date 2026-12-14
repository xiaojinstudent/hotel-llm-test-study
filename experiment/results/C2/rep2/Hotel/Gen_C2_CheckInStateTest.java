package net.mooctest.generated;

import net.mooctest.CheckInState;
import net.mooctest.Hotel;
import net.mooctest.Room;
import net.mooctest.RoomState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class Gen_C2_CheckInStateTest {

    private Room room;

    @BeforeEach
    public void setUp() {
        Hotel.rooms = new ArrayList<>();
        room = new Room(101, "Standard Room", 2, 100.0);
    }

    private void driveToCheckIn() {
        room.checkIn();
    }

    @Test
    public void testToStringReturnsCheckInStateName() {
        CheckInState state = new CheckInState();
        assertEquals("RoomState: CheckIn", state.toString());
    }

    @Test
    public void testBookInCheckInStateThrowsIllegalStateException() {
        driveToCheckIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.book());
        assertTrue(ex.getMessage().contains("Cannot book under current state"));
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    @Test
    public void testUnsubscribeInCheckInStateThrowsIllegalStateException() {
        driveToCheckIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.unsubscribe());
        assertTrue(ex.getMessage().contains("Cannot unsubscribe under current state"));
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    @Test
    public void testCheckInAgainInCheckInStateThrowsIllegalStateException() {
        driveToCheckIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.checkIn());
        assertTrue(ex.getMessage().contains("Cannot check in under current state"));
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    @Test
    public void testCheckOutInCheckInStateReturnsToFree() {
        driveToCheckIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
        room.checkOut();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testCheckOutPrintsSuccessMessage() {
        driveToCheckIn();
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(captured));
            room.checkOut();
        } finally {
            System.setOut(originalOut);
        }
        String output = captured.toString();
        assertTrue(output.contains("Operation: Check Out"));
        assertTrue(output.contains("Room: 101"));
        assertTrue(output.contains("Result: Success"));
    }

    @Test
    public void testNewRoomIsFreeAndCannotCheckOut() {
        assertEquals("RoomState: Free", room.getState().toString());
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.checkOut());
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }

    @Test
    public void testFreeToBookedTransition() {
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    @Test
    public void testFreeToCheckInTransition() {
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testFreeUnsubscribeThrowsIllegalStateException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.unsubscribe());
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }

    @Test
    public void testBookedToFreeViaUnsubscribe() {
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
        room.unsubscribe();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testBookedToCheckInTransition() {
        room.book();
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testBookedBookThrowsIllegalStateException() {
        room.book();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.book());
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
    }

    @Test
    public void testBookedCheckOutThrowsIllegalStateException() {
        room.book();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.checkOut());
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
    }

    @Test
    public void testFullCycleFreeBookedCheckInFree() {
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
        room.checkOut();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testCheckInStateDirectlyOnRoomStateInstance() {
        RoomState state = new CheckInState();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> state.book(room));
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }
}
