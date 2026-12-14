package net.mooctest.generated;

import net.mooctest.Hotel;
import net.mooctest.Room;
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
        assertTrue(ex.getMessage().contains("100"));
    }

    @Test
    public void testSetRoomCodeRejectsTooLarge() {
        Room room = new Room();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setRoomCode(1000));
        assertTrue(ex.getMessage().contains("Illegal RoomCode"));
        assertTrue(ex.getMessage().contains("1000"));
    }

    @Test
    public void testSetRoomCodeRejectsCodeContainingDoubleZero() {
        Room room = new Room();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setRoomCode(200));
        assertTrue(ex.getMessage().contains("Illegal RoomCode"));
        assertTrue(ex.getMessage().contains("200"));
    }

    // ---------- FP-R03 ----------

    @Test
    public void testSetTypeAcceptsAllValidTypes() {
        Room room = new Room();
        room.setType("Standard Room");
        assertEquals("Standard Room", room.getType());
        room.setType("Advanced Room");
        assertEquals("Advanced Room", room.getType());
        room.setType("Deluxe Room");
        assertEquals("Deluxe Room", room.getType());
    }

    @Test
    public void testSetTypeRejectsUnknownType() {
        Room room = new Room();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setType("Presidential Suite"));
        assertTrue(ex.getMessage().contains("Type not exists"));
        assertTrue(ex.getMessage().contains("Presidential Suite"));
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
        IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class,
                () -> room.setCapacity(0));
        assertTrue(ex1.getMessage().contains("Capacity should between"));
        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class,
                () -> room.setCapacity(11));
        assertTrue(ex2.getMessage().contains("Capacity should between"));
    }

    // ---------- FP-R05 ----------

    @Test
    public void testSetPriceRejectsNonPositive() {
        Room room = new Room();
        IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class,
                () -> room.setPrice(0));
        assertTrue(ex1.getMessage().contains("Price cannot less than zero"));
        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class,
                () -> room.setPrice(-5.5));
        assertTrue(ex2.getMessage().contains("Price cannot less than zero"));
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
        Room room = new Room(201, "Deluxe Room", 3, 250.5);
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
        Room room2 = new Room(301, "Standard Room", 2, 120);
        assertEquals("RoomState: Free", room2.getState().toString());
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

    // ---------- 完整循环迁移 ----------

    @Test
    public void testFullCycleFreeBookedCheckInFree() {
        Room room = new Room(401, "Advanced Room", 2, 180);
        assertEquals("RoomState: Free", room.getState().toString());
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
