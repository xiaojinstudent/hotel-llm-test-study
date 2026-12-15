package net.mooctest.generated;

import net.mooctest.Hotel;
import net.mooctest.Room;
import net.mooctest.RoomType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class Gen_C2_RoomTypeTest {

    @BeforeEach
    public void setUp() {
        Hotel.rooms = new ArrayList<>();
    }

    // ---------- FP-T01: 三个合法类型常量返回 true ----------

    @Test
    public void testIsRoomTypeStandardReturnsTrue() {
        assertTrue(RoomType.isRoomType(RoomType.STANDARD));
    }

    @Test
    public void testIsRoomTypeAdvancedReturnsTrue() {
        assertTrue(RoomType.isRoomType(RoomType.ADVANCED));
    }

    @Test
    public void testIsRoomTypeDeluxeReturnsTrue() {
        assertTrue(RoomType.isRoomType(RoomType.DELUXE));
    }

    @Test
    public void testIsRoomTypeLiteralStandardStringReturnsTrue() {
        assertTrue(RoomType.isRoomType("Standard Room"));
    }

    @Test
    public void testIsRoomTypeLiteralAdvancedStringReturnsTrue() {
        assertTrue(RoomType.isRoomType("Advanced Room"));
    }

    @Test
    public void testIsRoomTypeLiteralDeluxeStringReturnsTrue() {
        assertTrue(RoomType.isRoomType("Deluxe Room"));
    }

    // ---------- FP-T02: 任何其他字符串返回 false（不抛异常） ----------

    @Test
    public void testIsRoomTypeNullReturnsFalse() {
        assertFalse(RoomType.isRoomType(null));
    }

    @Test
    public void testIsRoomTypeEmptyStringReturnsFalse() {
        assertFalse(RoomType.isRoomType(""));
    }

    @Test
    public void testIsRoomTypeUnknownTypeReturnsFalse() {
        assertFalse(RoomType.isRoomType("Suite Room"));
    }

    @Test
    public void testIsRoomTypeCaseSensitiveReturnsFalse() {
        assertFalse(RoomType.isRoomType("standard room"));
    }

    @Test
    public void testIsRoomTypeWithWhitespaceReturnsFalse() {
        assertFalse(RoomType.isRoomType(" Standard Room "));
    }

    @Test
    public void testIsRoomTypePartialNameReturnsFalse() {
        assertFalse(RoomType.isRoomType("Standard"));
    }

    // ---------- 状态迁移规格：初始状态 ----------

    @Test
    public void testNewRoomIsFreeState() {
        Room room = new Room(101, RoomType.STANDARD, 2, 120.0);
        assertEquals("RoomState: Free", room.getState().toString());
    }

    // ---------- 状态迁移规格：Free 状态 ----------

    @Test
    public void testFreeBookTransitionsToBooked() {
        Room room = new Room(101, RoomType.STANDARD, 2, 120.0);
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    @Test
    public void testFreeCheckInTransitionsToCheckIn() {
        Room room = new Room(101, RoomType.STANDARD, 2, 120.0);
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testFreeUnsubscribeThrowsIllegalStateException() {
        Room room = new Room(101, RoomType.STANDARD, 2, 120.0);
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::unsubscribe);
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }

    @Test
    public void testFreeCheckOutThrowsIllegalStateException() {
        Room room = new Room(101, RoomType.STANDARD, 2, 120.0);
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::checkOut);
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }

    // ---------- 状态迁移规格：Booked 状态 ----------

    @Test
    public void testBookedUnsubscribeTransitionsToFree() {
        Room room = new Room(101, RoomType.STANDARD, 2, 120.0);
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
        room.unsubscribe();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testBookedCheckInTransitionsToCheckIn() {
        Room room = new Room(101, RoomType.STANDARD, 2, 120.0);
        room.book();
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testBookedBookThrowsIllegalStateException() {
        Room room = new Room(101, RoomType.STANDARD, 2, 120.0);
        room.book();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::book);
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
    }

    @Test
    public void testBookedCheckOutThrowsIllegalStateException() {
        Room room = new Room(101, RoomType.STANDARD, 2, 120.0);
        room.book();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::checkOut);
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
    }

    // ---------- 状态迁移规格：CheckIn 状态 ----------

    @Test
    public void testCheckInCheckOutTransitionsToFree() {
        Room room = new Room(101, RoomType.STANDARD, 2, 120.0);
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
        room.checkOut();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testCheckInBookThrowsIllegalStateException() {
        Room room = new Room(101, RoomType.STANDARD, 2, 120.0);
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::book);
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    @Test
    public void testCheckInUnsubscribeThrowsIllegalStateException() {
        Room room = new Room(101, RoomType.STANDARD, 2, 120.0);
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::unsubscribe);
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    @Test
    public void testCheckInCheckInThrowsIllegalStateException() {
        Room room = new Room(101, RoomType.STANDARD, 2, 120.0);
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::checkIn);
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    // ---------- 连续操作序列：完整循环 ----------

    @Test
    public void testFullCycleFreeBookCheckInCheckOutFree() {
        Room room = new Room(101, RoomType.STANDARD, 2, 120.0);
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
    public void testBookedUnsubscribeThenCheckInFromFree() {
        Room room = new Room(101, RoomType.STANDARD, 2, 120.0);
        room.book();
        room.unsubscribe();
        assertEquals("RoomState: Free", room.getState().toString());
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }
}
