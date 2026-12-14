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
        Hotel.addRoom("Deluxe Room", 301, 3);
        // base = 100 + (3-1)*20 = 140; *2 = 280
        assertEquals(280.0, Hotel.rooms.get(0).getPrice(), 0.0001);
    }

    // ---------- FP-H07 ----------
    @Test
    public void removeRoomFromList_notExist_throwsWithMessage() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Hotel.removeRoomFromList(999));
        assertTrue(ex.getMessage().contains("Room not Exist:999"),
                "message should contain 'Room not Exist:999' but was: " + ex.getMessage());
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
        Hotel.addRoom("Standard Room", 101, 1); // price 100
        Hotel.addRoom("Standard Room", 102, 3); // price 140
        Hotel.addRoom("Standard Room", 103, 2); // price 120

        List<Room> free = Hotel.getFreeRooms();
        assertEquals(3, free.size());
        assertEquals(102, free.get(0).getRoomCode());
        assertEquals(103, free.get(1).getRoomCode());
        assertEquals(101, free.get(2).getRoomCode());
    }

    // ---------- FP-H12 ----------
    @Test
    public void printAllRoomsInfo_sortedByStateTypePriceCode() {
        Hotel.addRoom("Standard Room", 101, 1); // Free
        Hotel.addRoom("Deluxe Room", 102, 1);   // Free
        Hotel.addRoom("Standard Room", 103, 1); // will be Booked
        Hotel.addRoom("Standard Room", 104, 1); // will be CheckIn
        Hotel.rooms.get(2).book();
        Hotel.rooms.get(3).checkIn();

        String out = captureOutput(Hotel::printAllRoomsInfo);

        int idxDeluxeFree = out.indexOf("RoomCode: 102");
        int idxStdFree = out.indexOf("RoomCode: 101");
        int idxBooked = out.indexOf("RoomCode: 103");
        int idxCheckIn = out.indexOf("RoomCode: 104");

        assertTrue(idxDeluxeFree >= 0 && idxStdFree >= 0 && idxBooked >= 0 && idxCheckIn >= 0,
                "all rooms should be printed");
        // Free rooms first (Deluxe before Standard), then Booked, then CheckIn
        assertTrue(idxDeluxeFree < idxStdFree, "Deluxe free should come before Standard free");
        assertTrue(idxStdFree < idxBooked, "Free should come before Booked");
        assertTrue(idxBooked < idxCheckIn, "Booked should come before CheckIn");
    }

    // ---------- State transitions ----------
    @Test
    public void newRoom_isFree() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void free_book_successToBooked() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    @Test
    public void free_checkIn_successToCheckIn() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void free_unsubscribe_throws() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::unsubscribe);
        assertTrue(ex.getMessage().contains("RoomState: Free"),
                "message should contain current state, was: " + ex.getMessage());
    }

    @Test
    public void free_checkOut_throws() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::checkOut);
        assertTrue(ex.getMessage().contains("RoomState: Free"),
                "message should contain current state, was: " + ex.getMessage());
    }

    @Test
    public void booked_unsubscribe_successToFree() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
        room.unsubscribe();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void booked_checkIn_successToCheckIn() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.book();
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void booked_book_throws() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.book();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::book);
        assertTrue(ex.getMessage().contains("RoomState: Booked"),
                "message should contain current state, was: " + ex.getMessage());
    }

    @Test
    public void booked_checkOut_throws() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.book();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::checkOut);
        assertTrue(ex.getMessage().contains("RoomState: Booked"),
                "message should contain current state, was: " + ex.getMessage());
    }

    @Test
    public void checkIn_checkOut_successToFree() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
        room.checkOut();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void checkIn_book_throws() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::book);
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"),
                "message should contain current state, was: " + ex.getMessage());
    }

    @Test
    public void checkIn_unsubscribe_throws() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::unsubscribe);
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"),
                "message should contain current state, was: " + ex.getMessage());
    }

    @Test
    public void checkIn_checkIn_throws() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::checkIn);
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"),
                "message should contain current state, was: " + ex.getMessage());
    }

    // ---------- Manager ----------
    @Test
    public void manager_checkIn_discounts() {
        Hotel.addRoom("Standard Room", 101, 1); // price 100
        Manager manager = new Manager();
        assertEquals(300.0, manager.checkIn(3, 101), 0.0001);
        assertEquals(360.0, manager.checkIn(4, 101), 0.0001);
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

    @Test
    public void manager_transferPrice_roman() {
        Manager manager = new Manager();
        assertEquals("MCMXCIV", manager.transferPrice(1994));
        assertEquals("IV", manager.transferPrice(4));
        assertNull(manager.transferPrice(4000));
    }
}
