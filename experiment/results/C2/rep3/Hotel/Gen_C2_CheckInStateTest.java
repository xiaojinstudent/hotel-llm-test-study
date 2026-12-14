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

    // ---------- 功能规格 ----------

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
        PrintStream original = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(out));
            room.checkOut();
        } finally {
            System.setOut(original);
        }
        String printed = out.toString();
        assertTrue(printed.contains("Operation: Check Out"));
        assertTrue(printed.contains("Room: 101"));
        assertTrue(printed.contains("Result: Success"));
    }

    @Test
    public void testCheckInStateToString() {
        CheckInState state = new CheckInState();
        assertEquals("RoomState: CheckIn", state.toString());
    }

    // ---------- 状态迁移规格 ----------

    @Test
    public void testNewRoomIsFree() {
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testFreeToBooked() {
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    @Test
    public void testFreeToCheckIn() {
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testFreeUnsubscribeThrows() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.unsubscribe());
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }

    @Test
    public void testFreeCheckOutThrows() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.checkOut());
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
    public void testBookedToCheckIn() {
        room.book();
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testBookedBookThrows() {
        room.book();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.book());
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
    }

    @Test
    public void testBookedCheckOutThrows() {
        room.book();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.checkOut());
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
    }

    @Test
    public void testCheckInToFreeViaCheckOut() {
        room.checkIn();
        room.checkOut();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testCheckInBookThrows() {
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.book());
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    @Test
    public void testCheckInUnsubscribeThrows() {
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.unsubscribe());
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    @Test
    public void testCheckInCheckInThrows() {
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.checkIn());
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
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
    public void testStateNamesAreExactlyThreeValues() {
        RoomState free = room.getState();
        assertEquals("RoomState: Free", free.toString());
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }
}
