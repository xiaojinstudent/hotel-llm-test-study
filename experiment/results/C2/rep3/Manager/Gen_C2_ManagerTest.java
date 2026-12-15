package net.mooctest.generated;

import net.mooctest.Hotel;
import net.mooctest.Manager;
import net.mooctest.Room;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class Gen_C2_ManagerTest {

    private Manager manager;

    @BeforeEach
    public void setUp() {
        Hotel.rooms = new ArrayList<>();
        manager = new Manager();
    }

    // ---------- FP-M01 ----------

    @Test
    public void checkIn_roomNotExists_throwsNullPointerException() {
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> manager.checkIn(3, 101));
        assertTrue(ex.getMessage().contains("Room not exists: 101"));
    }

    // ---------- FP-M02 ----------

    @Test
    public void checkIn_daysGreaterThanSeven_appliesTwentyPercentDiscount() {
        Hotel.addRoom("Standard Room", 101, 1); // price 100
        double result = manager.checkIn(8, 101);
        assertEquals(100 * 8 * 0.8, result, 1e-9);
    }

    @Test
    public void checkIn_daysTen_appliesTwentyPercentDiscount() {
        Hotel.addRoom("Standard Room", 102, 1); // price 100
        double result = manager.checkIn(10, 102);
        assertEquals(100 * 10 * 0.8, result, 1e-9);
    }

    // ---------- FP-M03 ----------

    @Test
    public void checkIn_daysFour_appliesTenPercentDiscount() {
        Hotel.addRoom("Standard Room", 103, 1); // price 100
        double result = manager.checkIn(4, 103);
        assertEquals(100 * 4 * 0.9, result, 1e-9);
    }

    @Test
    public void checkIn_daysSeven_appliesTenPercentDiscount() {
        Hotel.addRoom("Standard Room", 104, 1); // price 100
        double result = manager.checkIn(7, 104);
        assertEquals(100 * 7 * 0.9, result, 1e-9);
    }

    // ---------- FP-M04 ----------

    @Test
    public void checkIn_daysOne_chargesFullPrice() {
        Hotel.addRoom("Standard Room", 105, 1); // price 100
        double result = manager.checkIn(1, 105);
        assertEquals(100 * 1, result, 1e-9);
    }

    @Test
    public void checkIn_daysThree_chargesFullPrice() {
        Hotel.addRoom("Standard Room", 106, 1); // price 100
        double result = manager.checkIn(3, 106);
        assertEquals(100 * 3, result, 1e-9);
    }

    // ---------- FP-M05 ----------

    @Test
    public void checkIn_daysZero_throwsIllegalArgumentException() {
        Hotel.addRoom("Standard Room", 107, 1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> manager.checkIn(0, 107));
        assertTrue(ex.getMessage().contains("Days should larger than zero"));
    }

    @Test
    public void checkIn_daysNegative_throwsIllegalArgumentException() {
        Hotel.addRoom("Standard Room", 108, 1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> manager.checkIn(-5, 108));
        assertTrue(ex.getMessage().contains("Days should larger than zero"));
    }

    // ---------- FP-M06 ----------

    @Test
    public void transferPrice_roundsAndConvertsToRoman() {
        assertEquals("M", manager.transferPrice(1000));
        assertEquals("CMXCIX", manager.transferPrice(999));
        assertEquals("IV", manager.transferPrice(4));
        assertEquals("I", manager.transferPrice(1));
    }

    @Test
    public void transferPrice_roundsHalfUpBeforeConversion() {
        // 4.5 rounds to 5 -> V
        assertEquals("V", manager.transferPrice(4.5));
        // 3.4 rounds to 3 -> III
        assertEquals("III", manager.transferPrice(3.4));
    }

    // ---------- FP-M07 ----------

    @Test
    public void transferPrice_outOfRange_returnsNull() {
        assertNull(manager.transferPrice(-1));
        assertNull(manager.transferPrice(4000));
    }

    @Test
    public void transferPrice_boundaryValues() {
        assertEquals("", manager.transferPrice(0));
        assertEquals("MMMCMXCIX", manager.transferPrice(3999));
    }

    // ---------- State transitions ----------

    @Test
    public void newRoom_isInFreeState() {
        Room room = new Room(101, "Standard Room", 1, 100);
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void freeState_book_transitionsToBooked() {
        Room room = new Room(101, "Standard Room", 1, 100);
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    @Test
    public void freeState_checkIn_transitionsToCheckIn() {
        Room room = new Room(101, "Standard Room", 1, 100);
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void freeState_unsubscribe_throwsIllegalStateException() {
        Room room = new Room(101, "Standard Room", 1, 100);
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::unsubscribe);
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }

    @Test
    public void freeState_checkOut_throwsIllegalStateException() {
        Room room = new Room(101, "Standard Room", 1, 100);
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::checkOut);
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }

    @Test
    public void bookedState_unsubscribe_transitionsToFree() {
        Room room = new Room(101, "Standard Room", 1, 100);
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
        room.unsubscribe();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void bookedState_checkIn_transitionsToCheckIn() {
        Room room = new Room(101, "Standard Room", 1, 100);
        room.book();
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void bookedState_book_throwsIllegalStateException() {
        Room room = new Room(101, "Standard Room", 1, 100);
        room.book();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::book);
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
    }

    @Test
    public void bookedState_checkOut_throwsIllegalStateException() {
        Room room = new Room(101, "Standard Room", 1, 100);
        room.book();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::checkOut);
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
    }

    @Test
    public void checkInState_checkOut_transitionsToFree() {
        Room room = new Room(101, "Standard Room", 1, 100);
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
        room.checkOut();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void checkInState_book_throwsIllegalStateException() {
        Room room = new Room(101, "Standard Room", 1, 100);
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::book);
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    @Test
    public void checkInState_unsubscribe_throwsIllegalStateException() {
        Room room = new Room(101, "Standard Room", 1, 100);
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::unsubscribe);
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    @Test
    public void checkInState_checkIn_throwsIllegalStateException() {
        Room room = new Room(101, "Standard Room", 1, 100);
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::checkIn);
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    @Test
    public void fullCycle_book_checkIn_checkOut_returnsToFree() {
        Room room = new Room(101, "Standard Room", 1, 100);
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
        room.checkOut();
        assertEquals("RoomState: Free", room.getState().toString());
    }
}
