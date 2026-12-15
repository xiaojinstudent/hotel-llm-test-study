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
    public void testCheckInRoomNotExistsThrowsNullPointerException() {
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> manager.checkIn(3, 101));
        assertTrue(ex.getMessage().contains("Room not exists: 101"));
    }

    // ---------- FP-M02 ----------

    @Test
    public void testCheckInDaysGreaterThanSevenGetsTwentyPercentDiscount() {
        Hotel.addRoom("Standard Room", 101, 1);
        double result = manager.checkIn(8, 101);
        assertEquals(100.0 * 8 * 0.8, result, 0.0001);
    }

    @Test
    public void testCheckInDaysTenGetsTwentyPercentDiscount() {
        Hotel.addRoom("Standard Room", 102, 1);
        double result = manager.checkIn(10, 102);
        assertEquals(100.0 * 10 * 0.8, result, 0.0001);
    }

    // ---------- FP-M03 ----------

    @Test
    public void testCheckInDaysFourGetsTenPercentDiscount() {
        Hotel.addRoom("Standard Room", 103, 1);
        double result = manager.checkIn(4, 103);
        assertEquals(100.0 * 4 * 0.9, result, 0.0001);
    }

    @Test
    public void testCheckInDaysSevenGetsTenPercentDiscount() {
        Hotel.addRoom("Standard Room", 104, 1);
        double result = manager.checkIn(7, 104);
        assertEquals(100.0 * 7 * 0.9, result, 0.0001);
    }

    @Test
    public void testCheckInDaysFiveGetsTenPercentDiscount() {
        Hotel.addRoom("Standard Room", 105, 1);
        double result = manager.checkIn(5, 105);
        assertEquals(100.0 * 5 * 0.9, result, 0.0001);
    }

    // ---------- FP-M04 ----------

    @Test
    public void testCheckInDaysOneFullPrice() {
        Hotel.addRoom("Standard Room", 106, 1);
        double result = manager.checkIn(1, 106);
        assertEquals(100.0 * 1, result, 0.0001);
    }

    @Test
    public void testCheckInDaysThreeFullPrice() {
        Hotel.addRoom("Standard Room", 107, 1);
        double result = manager.checkIn(3, 107);
        assertEquals(100.0 * 3, result, 0.0001);
    }

    // ---------- FP-M05 ----------

    @Test
    public void testCheckInDaysZeroThrowsIllegalArgumentException() {
        Hotel.addRoom("Standard Room", 108, 1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> manager.checkIn(0, 108));
        assertTrue(ex.getMessage().contains("Days should larger than zero"));
    }

    @Test
    public void testCheckInDaysNegativeThrowsIllegalArgumentException() {
        Hotel.addRoom("Standard Room", 109, 1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> manager.checkIn(-2, 109));
        assertTrue(ex.getMessage().contains("Days should larger than zero"));
    }

    // ---------- FP-M06 ----------

    @Test
    public void testTransferPriceRoundsAndConvertsToRoman() {
        assertEquals("M", manager.transferPrice(1000.0));
        assertEquals("CM", manager.transferPrice(900.0));
        assertEquals("IV", manager.transferPrice(4.0));
        assertEquals("I", manager.transferPrice(1.0));
    }

    @Test
    public void testTransferPriceRoundsHalfUp() {
        // 4.5 rounds to 5 -> V
        assertEquals("V", manager.transferPrice(4.5));
        // 3.4 rounds to 3 -> III
        assertEquals("III", manager.transferPrice(3.4));
    }

    @Test
    public void testTransferPriceZeroReturnsEmptyString() {
        assertEquals("", manager.transferPrice(0.0));
    }

    // ---------- FP-M07 ----------

    @Test
    public void testTransferPriceOutOfRangeReturnsNull() {
        assertNull(manager.transferPrice(4000.0));
        assertNull(manager.transferPrice(-1.0));
    }

    @Test
    public void testTransferPriceBoundaryValues() {
        assertEquals("MMMCMXCIX", manager.transferPrice(3999.0));
        assertNull(manager.transferPrice(3999.6));
    }

    // ---------- 状态迁移规格 ----------

    @Test
    public void testNewRoomIsFreeState() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testFreeToBookedTransition() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    @Test
    public void testFreeToCheckInTransition() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testFreeUnsubscribeThrowsIllegalStateException() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::unsubscribe);
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }

    @Test
    public void testFreeCheckOutThrowsIllegalStateException() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::checkOut);
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }

    @Test
    public void testBookedToFreeTransition() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.book();
        room.unsubscribe();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testBookedToCheckInTransition() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.book();
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testBookedBookThrowsIllegalStateException() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.book();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::book);
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
    }

    @Test
    public void testBookedCheckOutThrowsIllegalStateException() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.book();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::checkOut);
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
    }

    @Test
    public void testCheckInToFreeTransition() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.checkIn();
        room.checkOut();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testCheckInBookThrowsIllegalStateException() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::book);
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    @Test
    public void testCheckInUnsubscribeThrowsIllegalStateException() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::unsubscribe);
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    @Test
    public void testCheckInCheckInThrowsIllegalStateException() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::checkIn);
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    @Test
    public void testFullCycleFreeBookedCheckInFree() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
        room.checkOut();
        assertEquals("RoomState: Free", room.getState().toString());
    }
}
