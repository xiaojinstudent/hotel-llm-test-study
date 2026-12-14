package net.mooctest.generated;

import net.mooctest.BookedState;
import net.mooctest.CheckInState;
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
    private FreeTimeState freeState;

    @BeforeEach
    public void setUp() {
        Hotel.rooms = new ArrayList<>();
        room = new Room(101, "Standard Room", 2, 100.0);
        freeState = new FreeTimeState();
    }

    // ---------- 功能规格 ----------

    @Test
    public void testBookFromFreeChangesStateToBooked() {
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
        assertTrue(room.getState() instanceof BookedState);
    }

    @Test
    public void testUnsubscribeFromFreeThrowsIllegalStateException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.unsubscribe());
        assertTrue(ex.getMessage().contains("Cannot unsubscribe"));
        assertTrue(ex.getMessage().contains("RoomState: Free"));
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testCheckInFromFreeChangesStateToCheckIn() {
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
        assertTrue(room.getState() instanceof CheckInState);
    }

    @Test
    public void testCheckOutFromFreeThrowsIllegalStateException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.checkOut());
        assertTrue(ex.getMessage().contains("Cannot check out"));
        assertTrue(ex.getMessage().contains("RoomState: Free"));
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testToStringReturnsFreeStateName() {
        assertEquals("RoomState: Free", freeState.toString());
    }

    @Test
    public void testBookPrintsSuccessMessage() {
        PrintStream original = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(out));
            freeState.book(room);
        } finally {
            System.setOut(original);
        }
        String printed = out.toString();
        assertTrue(printed.contains("Operation: Book Room"));
        assertTrue(printed.contains("Room: 101"));
        assertTrue(printed.contains("Result: Success"));
    }

    @Test
    public void testCheckInPrintsSuccessMessage() {
        PrintStream original = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(out));
            freeState.checkIn(room);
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
    public void testBookedCannotBook() {
        room.book();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.book());
        assertTrue(ex.getMessage().contains("Cannot book"));
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    @Test
    public void testBookedCannotCheckOut() {
        room.book();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.checkOut());
        assertTrue(ex.getMessage().contains("Cannot check out"));
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    @Test
    public void testCheckInCannotBook() {
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.book());
        assertTrue(ex.getMessage().contains("Cannot book"));
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testCheckInCannotUnsubscribe() {
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.unsubscribe());
        assertTrue(ex.getMessage().contains("Cannot unsubscribe"));
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testCheckInCannotCheckInAgain() {
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.checkIn());
        assertTrue(ex.getMessage().contains("Cannot check in"));
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
        assertEquals("RoomState: CheckIn", room.getState().toString());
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
        RoomState booked = new BookedState();
        RoomState checkIn = new CheckInState();
        assertEquals("RoomState: Free", free.toString());
        assertEquals("RoomState: Booked", booked.toString());
        assertEquals("RoomState: CheckIn", checkIn.toString());
    }
}
