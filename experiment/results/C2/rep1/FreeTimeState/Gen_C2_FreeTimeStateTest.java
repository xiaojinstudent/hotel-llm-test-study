package net.mooctest.generated;

import net.mooctest.FreeTimeState;
import net.mooctest.Hotel;
import net.mooctest.Room;
import net.mooctest.RoomState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class Gen_C2_FreeTimeStateTest {

    private Room room;

    @BeforeEach
    public void setUp() {
        Hotel.rooms = new ArrayList<>();
        room = new Room(101, "Standard Room", 2, 100.0);
    }

    // ---------- 功能规格 ----------

    @Test
    public void testFreeStateBookChangesStateToBooked() {
        assertTrue(room.getState() instanceof FreeTimeState);
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    @Test
    public void testFreeStateUnsubscribeThrowsIllegalStateException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.unsubscribe());
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }

    @Test
    public void testFreeStateCheckInChangesStateToCheckIn() {
        assertTrue(room.getState() instanceof FreeTimeState);
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testFreeStateCheckOutThrowsIllegalStateException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.checkOut());
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }

    @Test
    public void testFreeTimeStateToString() {
        FreeTimeState state = new FreeTimeState();
        assertEquals("RoomState: Free", state.toString());
    }

    @Test
    public void testFreeStateBookPrintsSuccessOutput() {
        PrintStream original = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(out));
            room.book();
        } finally {
            System.setOut(original);
        }
        String printed = out.toString();
        assertTrue(printed.contains("Operation: Book Room"));
        assertTrue(printed.contains("Room: 101"));
        assertTrue(printed.contains("Result: Success"));
    }

    @Test
    public void testFreeStateCheckInPrintsSuccessOutput() {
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

    // ---------- 状态迁移规格 ----------

    @Test
    public void testNewRoomIsFree() {
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testFreeToBookedThenUnsubscribeBackToFree() {
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
        room.unsubscribe();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testFreeToBookedThenCheckInToCheckIn() {
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testFreeToCheckInThenCheckOutBackToFree() {
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
        room.checkOut();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testBookedStateBookThrows() {
        room.book();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.book());
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
    }

    @Test
    public void testBookedStateCheckOutThrows() {
        room.book();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.checkOut());
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
    }

    @Test
    public void testCheckInStateBookThrows() {
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.book());
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    @Test
    public void testCheckInStateUnsubscribeThrows() {
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.unsubscribe());
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    @Test
    public void testCheckInStateCheckInThrows() {
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.checkIn());
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    @Test
    public void testFreeCannotDirectlyCheckOut() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.checkOut());
        assertTrue(ex.getMessage().contains("RoomState: Free"));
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
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    @Test
    public void testStateNamesAreExactlyThreeValues() {
        RoomState free = new FreeTimeState();
        assertEquals("RoomState: Free", free.toString());
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
        room.unsubscribe();
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }
}
