package net.mooctest.generated;

import net.mooctest.Hotel;
import net.mooctest.Manager;
import net.mooctest.Room;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class Gen_C2_HotelTest {

    private PrintStream originalOut;

    @BeforeEach
    public void setUp() {
        Hotel.rooms = new ArrayList<>();
        originalOut = System.out;
    }

    private String captureOutput(Runnable action) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        System.setOut(ps);
        try {
            action.run();
        } finally {
            System.setOut(originalOut);
        }
        return baos.toString();
    }

    // ---------- FP-H01 ----------
    @Test
    public void queryRoom_notExist_throwsWithMessage() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Hotel.queryRoom(123));
        assertTrue(ex.getMessage().contains("Room not exist: 123"),
                "message should contain 'Room not exist: 123' but was: " + ex.getMessage());
    }

    // ---------- FP-H02 ----------
    @Test
    public void queryRoom_exist_printsRoomInfo() {
        Hotel.addRoom("Standard Room", 101, 1);
        String out = captureOutput(() -> Hotel.queryRoom(101));
        assertTrue(out.contains("RoomCode: 101"), "output should contain room code, was: " + out);
        assertTrue(out.contains("RoomType: Standard Room"), "output should contain room type, was: " + out);
        assertTrue(out.contains("RoomState: Free"), "output should contain state, was: " + out);
    }

    // ---------- FP-H03 ----------
    @Test
    public void addRoom_duplicateCode_throwsWithMessage() {
        Hotel.addRoom("Standard Room", 101, 1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Hotel.addRoom("Standard Room", 101, 2));
        assertTrue(ex.getMessage().contains("Room Exist:101"),
                "message should contain 'Room Exist:101' but was: " + ex.getMessage());
    }

    // ---------- FP-H04 ----------
    @Test
    public void addRoom_standardRoom_priceBasePlusCapacity() {
        Hotel.addRoom("Standard Room", 101, 1);
        Hotel.addRoom("Standard Room", 102, 3);
        assertEquals(100.0, Hotel.rooms.get(0).getPrice(), 0.0001);
        assertEquals(140.0, Hotel.rooms.get(1).getPrice(), 0.0001);
    }

    // ---------- FP-H05 ----------
    @Test
    public void addRoom_advancedRoom_priceTimesOnePointFive() {
        Hotel.addRoom("Advanced Room", 201, 2);
        // base = 100 + (2-1)*20 = 120; *1.5 = 180
        assertEquals(180.0, Hotel.rooms.get(0).getPrice(), 0.0001);
    }

    // ---------- FP-H06 ----------
    @Test
    public void addRoom_deluxeRoom_priceTimesTwo() {
        Hotel.addRoom("Deluxe Room", 301, 2);
        // base = 100 + (2-1)*20 = 120; *2 = 240
        assertEquals(240.0, Hotel.rooms.get(0).getPrice(), 0.0001);
    }

    // ---------- FP-H07 ----------
    @Test
    public void removeRoomFromList_notExist_throwsWithMessage() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Hotel.removeRoomFromList(555));
        assertTrue(ex.getMessage().contains("Room not Exist:555"),
                "message should contain 'Room not Exist:555' but was: " + ex.getMessage());
    }

    // ---------- FP-H08 ----------
    @Test
    public void removeRoomFromList_exist_removesRoom() {
        Hotel.addRoom("Standard Room", 101, 1);
        Hotel.addRoom("Standard Room", 102, 1);
        assertEquals(2, Hotel.rooms.size());
        Hotel.removeRoomFromList(101);
        assertEquals(1, Hotel.rooms.size());
        assertEquals(102, Hotel.rooms.get(0).getRoomCode());
    }

    // ---------- FP-H09 ----------
    @Test
    public void getFreeRooms_onlyReturnsFreeRooms() {
        Hotel.addRoom("Standard Room", 101, 1);
        Hotel.addRoom("Standard Room", 102, 1);
        Hotel.addRoom("Standard Room", 103, 1);
        // 102 -> Booked, 103 -> CheckIn
        Hotel.rooms.get(1).book();
        Hotel.rooms.get(2).checkIn();

        List<Room> free = Hotel.getFreeRooms();
        assertEquals(1, free.size());
        assertEquals(101, free.get(0).getRoomCode());
    }

    // ---------- FP-H10 ----------
    @Test
    public void getFreeRooms_sortedByTypePriority() {
        Hotel.addRoom("Standard Room", 101, 1);
        Hotel.addRoom("Advanced Room", 102, 1);
        Hotel.addRoom("Deluxe Room", 103, 1);

        List<Room> free = Hotel.getFreeRooms();
        assertEquals(3, free.size());
        assertEquals("Deluxe Room", free.get(0).getType());
        assertEquals("Advanced Room", free.get(1).getType());
        assertEquals("Standard Room", free.get(2).getType());
    }

    // ---------- FP-H11 ----------
    @Test
    public void getFreeRooms_sameTypeSortedByPriceDesc() {
        Hotel.addRoom("Standard Room", 101, 1); // 100
        Hotel.addRoom("Standard Room", 102, 3); // 140
        Hotel.addRoom("Standard Room", 103, 2); // 120

        List<Room> free = Hotel.getFreeRooms();
        assertEquals(3, free.size());
        assertEquals(102, free.get(0).getRoomCode());
        assertEquals(103, free.get(1).getRoomCode());
        assertEquals(101, free.get(2).getRoomCode());
    }

    // ---------- FP-H12 ----------
    @Test
    public void printAllRoomsInfo_sortedByStateThenTypeThenPriceThenCode() {
        Hotel.addRoom("Standard Room", 101, 1); // Free
        Hotel.addRoom("Standard Room", 102, 1); // will be Booked
        Hotel.addRoom("Standard Room", 103, 1); // will be CheckIn
        Hotel.rooms.get(1).book();
        Hotel.rooms.get(2).checkIn();

        String out = captureOutput(Hotel::printAllRoomsInfo);
        int idxFree = out.indexOf("RoomCode: 101");
        int idxBooked = out.indexOf("RoomCode: 102");
        int idxCheckIn = out.indexOf("RoomCode: 103");
        assertTrue(idxFree >= 0 && idxBooked >= 0 && idxCheckIn >= 0, "all rooms should be printed");
        assertTrue(idxFree < idxBooked, "Free room should be printed before Booked room");
        assertTrue(idxBooked < idxCheckIn, "Booked room should be printed before CheckIn room");
    }

    // ---------- 状态迁移：Free -> Booked ----------
    @Test
    public void stateTransition_freeToBooked() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        assertEquals("RoomState: Free", room.getState().toString());
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    // ---------- 状态迁移：Free -> CheckIn ----------
    @Test
    public void stateTransition_freeToCheckIn() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    // ---------- 状态迁移：Free 非法操作 ----------
    @Test
    public void stateTransition_freeUnsubscribe_throws() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::unsubscribe);
        assertTrue(ex.getMessage().contains("RoomState: Free"),
                "message should contain current state, was: " + ex.getMessage());
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void stateTransition_freeCheckOut_throws() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::checkOut);
        assertTrue(ex.getMessage().contains("RoomState: Free"),
                "message should contain current state, was: " + ex.getMessage());
        assertEquals("RoomState: Free", room.getState().toString());
    }

    // ---------- 状态迁移：Booked -> Free ----------
    @Test
    public void stateTransition_bookedToFree() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
        room.unsubscribe();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    // ---------- 状态迁移：Booked -> CheckIn ----------
    @Test
    public void stateTransition_bookedToCheckIn() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.book();
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    // ---------- 状态迁移：Booked 非法操作 ----------
    @Test
    public void stateTransition_bookedBook_throws() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.book();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::book);
        assertTrue(ex.getMessage().contains("RoomState: Booked"),
                "message should contain current state, was: " + ex.getMessage());
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    @Test
    public void stateTransition_bookedCheckOut_throws() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.book();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::checkOut);
        assertTrue(ex.getMessage().contains("RoomState: Booked"),
                "message should contain current state, was: " + ex.getMessage());
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    // ---------- 状态迁移：CheckIn -> Free ----------
    @Test
    public void stateTransition_checkInToFree() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
        room.checkOut();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    // ---------- 状态迁移：CheckIn 非法操作 ----------
    @Test
    public void stateTransition_checkInBook_throws() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::book);
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"),
                "message should contain current state, was: " + ex.getMessage());
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void stateTransition_checkInUnsubscribe_throws() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::unsubscribe);
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"),
                "message should contain current state, was: " + ex.getMessage());
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void stateTransition_checkInCheckIn_throws() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::checkIn);
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"),
                "message should contain current state, was: " + ex.getMessage());
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    // ---------- 边界值：Room 构造参数校验 ----------
    @Test
    public void room_setRoomCode_boundaryAndIllegal() {
        Room room = new Room();
        assertThrows(IllegalArgumentException.class, () -> room.setRoomCode(100));
        assertThrows(IllegalArgumentException.class, () -> room.setRoomCode(1000));
        assertThrows(IllegalArgumentException.class, () -> room.setRoomCode(200));
        room.setRoomCode(101);
        assertEquals(101, room.getRoomCode());
    }

    // ---------- Manager 折扣边界 ----------
    @Test
    public void manager_checkIn_discountBoundaries() {
        Hotel.addRoom("Standard Room", 101, 1); // price 100
        Manager manager = new Manager();
        assertEquals(100.0, manager.checkIn(1, 101), 0.0001);
        assertEquals(400.0, manager.checkIn(4, 101), 0.0001);
        assertEquals(700.0, manager.checkIn(7, 101), 0.0001);
        assertEquals(800.0, manager.checkIn(10, 101), 0.0001);
    }

    @Test
    public void manager_checkIn_nonPositiveDays_throws() {
        Hotel.addRoom("Standard Room", 101, 1);
        Manager manager = new Manager();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> manager.checkIn(0, 101));
        assertTrue(ex.getMessage().contains("Days should larger than zero"),
                "message should mention days, was: " + ex.getMessage());
    }

    @Test
    public void manager_checkIn_roomNotExist_throws() {
        Manager manager = new Manager();
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> manager.checkIn(2, 999));
        assertTrue(ex.getMessage().contains("Room not exists: 999"),
                "message should contain room code, was: " + ex.getMessage());
    }

    // ---------- Manager 罗马数字转换 ----------
    @Test
    public void manager_transferPrice_romanConversion() {
        Manager manager = new Manager();
        assertEquals("I", manager.transferPrice(1));
        assertEquals("IV", manager.transferPrice(4));
        assertEquals("IX", manager.transferPrice(9));
        assertEquals("XL", manager.transferPrice(40));
        assertEquals("CM", manager.transferPrice(900));
        assertEquals("MMMCMXCIX", manager.transferPrice(3999));
        assertNull(manager.transferPrice(4000));
        assertNull(manager.transferPrice(-1));
    }
}
