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

    // ---------- FP-M01: 房间不存在时抛出 NullPointerException ----------

    @Test
    public void testCheckInRoomNotExistsThrowsNullPointerException() {
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> manager.checkIn(3, 101));
        assertTrue(ex.getMessage().contains("101"),
                "异常消息应包含不存在的房间号，实际为: " + ex.getMessage());
    }

    @Test
    public void testCheckInRoomNotExistsWhenOtherRoomsPresent() {
        Hotel.addRoom("Standard Room", 101, 1);
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> manager.checkIn(2, 202));
        assertTrue(ex.getMessage().contains("202"),
                "异常消息应包含不存在的房间号，实际为: " + ex.getMessage());
    }

    // ---------- FP-M02: 天数 > 7 打 8 折 ----------

    @Test
    public void testCheckInDaysGreaterThanSevenGetsTwentyPercentDiscount() {
        Hotel.addRoom("Standard Room", 101, 1); // 价格 100
        double result = manager.checkIn(8, 101);
        assertEquals(100 * 8 * 0.8, result, 1e-9);
    }

    @Test
    public void testCheckInDaysTenGetsTwentyPercentDiscount() {
        Hotel.addRoom("Advanced Room", 102, 2); // 价格 (100+20)*1.5 = 180
        double result = manager.checkIn(10, 102);
        assertEquals(180 * 10 * 0.8, result, 1e-9);
    }

    // ---------- FP-M03: 天数 4~7 打 9 折 ----------

    @Test
    public void testCheckInDaysFourGetsTenPercentDiscount() {
        Hotel.addRoom("Standard Room", 101, 1); // 价格 100
        double result = manager.checkIn(4, 101);
        assertEquals(100 * 4 * 0.9, result, 1e-9);
    }

    @Test
    public void testCheckInDaysSevenGetsTenPercentDiscount() {
        Hotel.addRoom("Standard Room", 101, 1); // 价格 100
        double result = manager.checkIn(7, 101);
        assertEquals(100 * 7 * 0.9, result, 1e-9);
    }

    @Test
    public void testCheckInDaysFiveGetsTenPercentDiscount() {
        Hotel.addRoom("Deluxe Room", 103, 3); // 价格 (100+40)*2 = 280
        double result = manager.checkIn(5, 103);
        assertEquals(280 * 5 * 0.9, result, 1e-9);
    }

    // ---------- FP-M04: 天数 1~3 原价 ----------

    @Test
    public void testCheckInDaysOneFullPrice() {
        Hotel.addRoom("Standard Room", 101, 1); // 价格 100
        double result = manager.checkIn(1, 101);
        assertEquals(100.0, result, 1e-9);
    }

    @Test
    public void testCheckInDaysThreeFullPrice() {
        Hotel.addRoom("Standard Room", 101, 1); // 价格 100
        double result = manager.checkIn(3, 101);
        assertEquals(300.0, result, 1e-9);
    }

    // ---------- FP-M05: 天数 <= 0 抛 IllegalArgumentException ----------

    @Test
    public void testCheckInZeroDaysThrowsIllegalArgumentException() {
        Hotel.addRoom("Standard Room", 101, 1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> manager.checkIn(0, 101));
        assertTrue(ex.getMessage().contains("Days"),
                "异常消息应包含 Days 关键字，实际为: " + ex.getMessage());
    }

    @Test
    public void testCheckInNegativeDaysThrowsIllegalArgumentException() {
        Hotel.addRoom("Standard Room", 101, 1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> manager.checkIn(-5, 101));
        assertTrue(ex.getMessage().contains("Days"),
                "异常消息应包含 Days 关键字，实际为: " + ex.getMessage());
    }

    // ---------- FP-M06: transferPrice 四舍五入后转罗马数字 ----------

    @Test
    public void testTransferPriceRoundsUpAndConverts() {
        assertEquals("IV", manager.transferPrice(3.6));
    }

    @Test
    public void testTransferPriceRoundsDownAndConverts() {
        assertEquals("III", manager.transferPrice(3.4));
    }

    @Test
    public void testTransferPriceConvertsComplexNumber() {
        assertEquals("MCMXCIV", manager.transferPrice(1994.0));
    }

    @Test
    public void testTransferPriceZero() {
        assertEquals("", manager.transferPrice(0.0));
    }

    // ---------- FP-M07: 取整后 <0 或 >3999 返回 null ----------

    @Test
    public void testTransferPriceAboveUpperBoundReturnsNull() {
        assertNull(manager.transferPrice(4000.0));
    }

    @Test
    public void testTransferPriceNegativeReturnsNull() {
        assertNull(manager.transferPrice(-1.0));
    }

    @Test
    public void testTransferPriceBoundary3999() {
        assertEquals("MMMCMXCIX", manager.transferPrice(3999.0));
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
        assertTrue(ex.getMessage().contains("RoomState: Free"),
                "异常消息应包含当前状态名，实际为: " + ex.getMessage());
    }

    @Test
    public void testFreeCheckOutThrowsIllegalStateException() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::checkOut);
        assertTrue(ex.getMessage().contains("RoomState: Free"),
                "异常消息应包含当前状态名，实际为: " + ex.getMessage());
    }

    @Test
    public void testBookedToFreeViaUnsubscribe() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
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
        assertTrue(ex.getMessage().contains("RoomState: Booked"),
                "异常消息应包含当前状态名，实际为: " + ex.getMessage());
    }

    @Test
    public void testBookedCheckOutThrowsIllegalStateException() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.book();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::checkOut);
        assertTrue(ex.getMessage().contains("RoomState: Booked"),
                "异常消息应包含当前状态名，实际为: " + ex.getMessage());
    }

    @Test
    public void testCheckInToFreeViaCheckOut() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
        room.checkOut();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testCheckInBookThrowsIllegalStateException() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::book);
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"),
                "异常消息应包含当前状态名，实际为: " + ex.getMessage());
    }

    @Test
    public void testCheckInUnsubscribeThrowsIllegalStateException() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::unsubscribe);
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"),
                "异常消息应包含当前状态名，实际为: " + ex.getMessage());
    }

    @Test
    public void testCheckInCheckInThrowsIllegalStateException() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::checkIn);
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"),
                "异常消息应包含当前状态名，实际为: " + ex.getMessage());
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
