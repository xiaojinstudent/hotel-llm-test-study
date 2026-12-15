package net.mooctest.generated;

import net.mooctest.Hotel;
import net.mooctest.Room;
import net.mooctest.RoomType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class Gen_C2_RoomTest {

    @BeforeEach
    public void setUp() {
        Hotel.rooms = new ArrayList<>();
    }

    // ---------- FP-R01 ----------

    @Test
    public void testSetRoomCodeAcceptsValidCodes() {
        Room room = new Room();
        room.setRoomCode(101);
        assertEquals(101, room.getRoomCode());
        room.setRoomCode(999);
        assertEquals(999, room.getRoomCode());
        room.setRoomCode(500);
        assertEquals(500, room.getRoomCode());
    }

    // ---------- FP-R02 ----------

    @Test
    public void testSetRoomCodeRejectsTooSmall() {
        Room room = new Room();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setRoomCode(100));
        assertTrue(ex.getMessage().contains("Illegal RoomCode"));
        assertThrows(IllegalArgumentException.class, () -> room.setRoomCode(50));
    }

    @Test
    public void testSetRoomCodeRejectsTooLarge() {
        Room room = new Room();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setRoomCode(1000));
        assertTrue(ex.getMessage().contains("Illegal RoomCode"));
    }

    @Test
    public void testSetRoomCodeRejectsDoubleZero() {
        Room room = new Room();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setRoomCode(200));
        assertTrue(ex.getMessage().contains("Illegal RoomCode"));
        assertThrows(IllegalArgumentException.class, () -> room.setRoomCode(300));
    }

    // ---------- FP-R03 ----------

    @Test
    public void testSetTypeAcceptsValidTypes() {
        Room room = new Room();
        room.setType(RoomType.STANDARD);
        assertEquals(RoomType.STANDARD, room.getType());
        room.setType(RoomType.ADVANCED);
        assertEquals(RoomType.ADVANCED, room.getType());
        room.setType(RoomType.DELUXE);
        assertEquals(RoomType.DELUXE, room.getType());
    }

    @Test
    public void testSetTypeRejectsInvalidType() {
        Room room = new Room();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setType("Unknown Room"));
        assertTrue(ex.getMessage().contains("Type not exists"));
        assertThrows(IllegalArgumentException.class, () -> room.setType(null));
    }

    // ---------- FP-R04 ----------

    @Test
    public void testSetCapacityAcceptsBoundaryValues() {
        Room room = new Room();
        room.setCapacity(1);
        assertEquals(1, room.getCapacity());
        room.setCapacity(10);
        assertEquals(10, room.getCapacity());
        room.setCapacity(4);
        assertEquals(4, room.getCapacity());
    }

    @Test
    public void testSetCapacityRejectsOutOfRange() {
        Room room = new Room();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setCapacity(0));
        assertTrue(ex.getMessage().contains("Capacity"));
        assertThrows(IllegalArgumentException.class, () -> room.setCapacity(11));
        assertThrows(IllegalArgumentException.class, () -> room.setCapacity(-3));
    }

    // ---------- FP-R05 ----------

    @Test
    public void testSetPriceRejectsNonPositive() {
        Room room = new Room();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setPrice(0));
        assertTrue(ex.getMessage().contains("Price"));
        assertThrows(IllegalArgumentException.class, () -> room.setPrice(-10.5));
    }

    // ---------- FP-R06 ----------

    @Test
    public void testSetPriceRejectsMoreThanTwoDecimals() {
        Room room = new Room();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setPrice(12.345));
        assertTrue(ex.getMessage().contains("Price length is wrong"));
    }

    @Test
    public void testSetPriceAcceptsTwoDecimals() {
        Room room = new Room();
        room.setPrice(12.34);
        assertEquals(12.34, room.getPrice(), 0.0001);
        room.setPrice(100);
        assertEquals(100.0, room.getPrice(), 0.0001);
    }

    // ---------- FP-R07 ----------

    @Test
    public void testToStringContainsAllFiveFields() {
        Room room = new Room(201, RoomType.DELUXE, 3, 250.5);
        String s = room.toString();
        assertTrue(s.contains("RoomCode: 201"));
        assertTrue(s.contains("RoomType: Deluxe Room"));
        assertTrue(s.contains("Capacity: 3"));
        assertTrue(s.contains("RoomState: Free"));
        assertTrue(s.contains("Price: 250.5"));
    }

    // ---------- 状态迁移：初始状态 ----------

    @Test
    public void testNewRoomIsFree() {
        Room room = new Room();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    // ---------- 状态迁移：Free ----------

    @Test
    public void testFreeBookToBooked() {
        Room room = new Room();
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    @Test
    public void testFreeCheckInToCheckIn() {
        Room room = new Room();
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testFreeUnsubscribeThrows() {
        Room room = new Room();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::unsubscribe);
        assertTrue(ex.getMessage().contains("RoomState: Free"));
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testFreeCheckOutThrows() {
        Room room = new Room();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::checkOut);
        assertTrue(ex.getMessage().contains("RoomState: Free"));
        assertEquals("RoomState: Free", room.getState().toString());
    }

    // ---------- 状态迁移：Booked ----------

    @Test
    public void testBookedUnsubscribeToFree() {
        Room room = new Room();
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
        room.unsubscribe();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testBookedCheckInToCheckIn() {
        Room room = new Room();
        room.book();
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testBookedBookThrows() {
        Room room = new Room();
        room.book();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::book);
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    @Test
    public void testBookedCheckOutThrows() {
        Room room = new Room();
        room.book();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::checkOut);
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    // ---------- 状态迁移：CheckIn ----------

    @Test
    public void testCheckInCheckOutToFree() {
        Room room = new Room();
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
        room.checkOut();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testCheckInBookThrows() {
        Room room = new Room();
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::book);
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testCheckInUnsubscribeThrows() {
        Room room = new Room();
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::unsubscribe);
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testCheckInCheckInThrows() {
        Room room = new Room();
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::checkIn);
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    // ---------- 完整循环 ----------

    @Test
    public void testFullCycleFreeBookedCheckInFree() {
        Room room = new Room();
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
        room.checkOut();
        assertEquals("RoomState: Free", room.getState().toString());
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
        room.unsubscribe();
        assertEquals("RoomState: Free", room.getState().toString());
    }
}
