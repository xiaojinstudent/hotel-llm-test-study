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
    public void testBookedStateBookThrowsIllegalStateException() {
        driveToBooked();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.book());
        assertTrue(ex.getMessage().contains("Cannot book under current state"));
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
    }

    @Test
    public void testBookedStateUnsubscribeReturnsToFree() {
        driveToBooked();
        assertEquals("RoomState: Booked", room.getState().toString());
        room.unsubscribe();
        assertEquals("RoomState: Free", room.getState().toString());
        assertTrue(room.getState() instanceof FreeTimeState);
    }

    @Test
    public void testBookedStateCheckInBecomesCheckIn() {
        driveToBooked();
        assertEquals("RoomState: Booked", room.getState().toString());
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
        assertTrue(room.getState() instanceof CheckInState);
    }

    @Test
    public void testBookedStateCheckOutThrowsIllegalStateException() {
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

    @Test
    public void testBookedStateDirectBookThrows() {
        BookedState state = new BookedState();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> state.book(room));
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
    }

    @Test
    public void testBookedStateDirectCheckOutThrows() {
        BookedState state = new BookedState();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> state.checkOut(room));
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
    }

    @Test
    public void testBookedStateDirectUnsubscribeSetsFree() {
        BookedState state = new BookedState();
        state.unsubscribe(room);
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testBookedStateDirectCheckInSetsCheckIn() {
        BookedState state = new BookedState();
        state.checkIn(room);
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    // ---------- 状态迁移规格 ----------

    @Test
    public void testNewRoomIsFree() {
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testFreeBookToBooked() {
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    @Test
    public void testFreeUnsubscribeThrows() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.unsubscribe());
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }

    @Test
    public void testFreeCheckInToCheckIn() {
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testFreeCheckOutThrows() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.checkOut());
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }

    @Test
    public void testBookedUnsubscribeToFree() {
        driveToBooked();
        room.unsubscribe();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testBookedCheckInToCheckIn() {
        driveToBooked();
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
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
    public void testCheckInCheckOutToFree() {
        driveToCheckIn();
        room.checkOut();
        assertEquals("RoomState: Free", room.getState().toString());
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
    public void testBookedUnsubscribeThenBookAgain() {
        driveToBooked();
        room.unsubscribe();
        assertEquals("RoomState: Free", room.getState().toString());
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    @Test
    public void testBookedStateUnsubscribePrintsSuccess() {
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
    public void testBookedStateCheckInPrintsSuccess() {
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
