package net.mooctest.generated;

import net.mooctest.BookedState;
import net.mooctest.CheckInState;
import net.mooctest.FreeTimeState;
import net.mooctest.Hotel;
import net.mooctest.Room;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class Gen_C2_BookedStateTest {

    private Room room;

    @BeforeEach
    public void setUp() {
        Hotel.rooms = new ArrayList<>();
        room = new Room(101, "Standard Room", 2, 100.0);
    }

    private void driveToBooked() {
        room.book();
    }

    private void driveToCheckIn() {
        room.checkIn();
    }

    // ---------- 功能规格 ----------

    @Test
    public void testBookedBookThrowsIllegalStateException() {
        driveToBooked();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.book());
        assertTrue(ex.getMessage().contains("Cannot book under current state"));
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
    }

    @Test
    public void testBookedUnsubscribeReturnsToFree() {
        driveToBooked();
        assertEquals("RoomState: Booked", room.getState().toString());
        room.unsubscribe();
        assertEquals("RoomState: Free", room.getState().toString());
        assertTrue(room.getState() instanceof FreeTimeState);
    }

    @Test
    public void testBookedCheckInMovesToCheckIn() {
        driveToBooked();
        assertEquals("RoomState: Booked", room.getState().toString());
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
        assertTrue(room.getState() instanceof CheckInState);
    }

    @Test
    public void testBookedCheckOutThrowsIllegalStateException() {
        driveToBooked();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.checkOut());
        assertTrue(ex.getMessage().contains("Cannot check out under current state"));
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
    }

    @Test
    public void testBookedStateToString() {
        BookedState state = new BookedState();
        assertEquals("RoomState: Booked", state.toString());
    }

    // ---------- 状态迁移规格 ----------

    @Test
    public void testNewRoomIsFree() {
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testFreeBookMovesToBooked() {
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    @Test
    public void testFreeUnsubscribeThrows() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.unsubscribe());
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }

    @Test
    public void testFreeCheckInMovesToCheckIn() {
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testFreeCheckOutThrows() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.checkOut());
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }

    @Test
    public void testCheckInBookThrows() {
        driveToCheckIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.book());
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    @Test
    public void testCheckInUnsubscribeThrows() {
        driveToCheckIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.unsubscribe());
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    @Test
    public void testCheckInCheckInThrows() {
        driveToCheckIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.checkIn());
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    @Test
    public void testCheckInCheckOutReturnsToFree() {
        driveToCheckIn();
        room.checkOut();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testBookedUnsubscribeThenBookAgain() {
        driveToBooked();
        room.unsubscribe();
        assertEquals("RoomState: Free", room.getState().toString());
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    @Test
    public void testBookedCheckInThenCheckOut() {
        driveToBooked();
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
        room.checkOut();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testBookedUnsubscribePrintsSuccess() {
        driveToBooked();
        PrintStream original = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(out));
            room.unsubscribe();
        } finally {
            System.setOut(original);
        }
        String printed = out.toString();
        assertTrue(printed.contains("Operation: Unsubscribe"));
        assertTrue(printed.contains("Room: 101"));
        assertTrue(printed.contains("Result: Success"));
    }

    @Test
    public void testBookedCheckInPrintsSuccess() {
        driveToBooked();
        PrintStream original = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(out));
            room.checkIn();
        } finally {
            System.setOut(original);
        }
        String printed = out.toString();
        assertTrue(printed.contains("Operation: Check In"));
        assertTrue(printed.contains("Room: 101"));
        assertTrue(printed.contains("Result: Success"));
    }
}
