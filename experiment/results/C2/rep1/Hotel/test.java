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
        Room r1 = findRoom(101);
        Room r3 = findRoom(102);
        assertEquals(100.0, r1.getPrice(), 0.0001);
        assertEquals(140.0, r3.getPrice(), 0.0001);
    }

    // ---------- FP-H05 ----------
    @Test
    public void addRoom_advancedRoom_priceTimesOnePointFive() {
        Hotel.addRoom("Advanced Room", 201, 2);
        Room r = findRoom(201);
        // base = 100 + (2-1)*20 = 120; *1.5 = 180
        assertEquals(180.0, r.getPrice(), 0.0001);
    }

    // ---------- FP-H06 ----------
    @Test
    public void addRoom_deluxeRoom_priceTimesTwo() {
        Hotel.addRoom("Deluxe Room", 301, 2);
        Room r = findRoom(301);
        // base = 100 + (2-1)*20 = 120; *2 = 240
        assertEquals(240.0, r.getPrice(), 0.0001);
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
        assertNull(findRoom(101));
        assertNotNull(findRoom(102));
    }

    // ---------- FP-H09 ----------
    @Test
    public void getFreeRooms_onlyReturnsFreeRooms() {
        Hotel.addRoom("Standard Room", 101, 1);
        Hotel.addRoom("Standard Room", 102, 1);
        Hotel.addRoom("Standard Room", 103, 1);
        findRoom(102).book();
        findRoom(103).checkIn();

        List<Room> free = Hotel.getFreeRooms();
        assertEquals(1, free.size());
        assertEquals(101, free.get(0).getRoomCode());
    }

    // ---------- FP-H10 ----------
    @Test
    public void getFreeRooms_sortedByTypePriority() {
        Hotel.addRoom("Standard Room", 101, 1);
        Hotel.addRoom("Advanced Room", 201, 1);
        Hotel.addRoom("Deluxe Room", 301, 1);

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
    public void printAllRoomsInfo_orderedByStateThenTypeThenPriceThenCode() {
        Hotel.addRoom("Standard Room", 101, 1); // Free, price 100
        Hotel.addRoom("Deluxe Room", 301, 1);   // Free, price 200
        Hotel.addRoom("Standard Room", 102, 1); // will be Booked
        Hotel.addRoom("Standard Room", 103, 1); // will be CheckIn
        findRoom(102).book();
        findRoom(103).checkIn();

        String out = captureOutput(Hotel::printAllRoomsInfo);

        int idxDeluxe = out.indexOf("RoomCode: 301");
        int idxStd101 = out.indexOf("RoomCode: 101");
        int idxBooked = out.indexOf("RoomCode: 102");
        int idxCheckIn = out.indexOf("RoomCode: 103");

        assertTrue(idxDeluxe >= 0 && idxStd101 >= 0 && idxBooked >= 0 && idxCheckIn >= 0,
                "all rooms should be printed");
        // Free rooms first: Deluxe (higher type priority) before Standard
        assertTrue(idxDeluxe < idxStd101, "Deluxe free room should come before Standard free room");
        // Free before Booked before CheckIn
        assertTrue(idxStd101 < idxBooked, "Free rooms should come before Booked room");
        assertTrue(idxBooked < idxCheckIn, "Booked room should come before CheckIn room");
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
    public void free_unsubscribe_throwsIllegalState() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::unsubscribe);
        assertTrue(ex.getMessage().contains("RoomState: Free"),
                "message should contain current state, was: " + ex.getMessage());
    }

    @Test
    public void free_checkOut_throwsIllegalState() {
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
    public void booked_book_throwsIllegalState() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.book();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::book);
        assertTrue(ex.getMessage().contains("RoomState: Booked"),
                "message should contain current state, was: " + ex.getMessage());
    }

    @Test
    public void booked_checkOut_throwsIllegalState() {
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
    public void checkIn_book_throwsIllegalState() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::book);
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"),
                "message should contain current state, was: " + ex.getMessage());
    }

    @Test
    public void checkIn_unsubscribe_throwsIllegalState() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::unsubscribe);
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"),
                "message should contain current state, was: " + ex.getMessage());
    }

    @Test
    public void checkIn_checkIn_throwsIllegalState() {
        Room room = new Room(101, "Standard Room", 1, 100.0);
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::checkIn);
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"),
                "message should contain current state, was: " + ex.getMessage());
    }

    // ---------- Manager integration ----------
    @Test
    public void manager_checkIn_discountsByDays() {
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
    public void manager_checkIn_roomNotExist_throwsNullPointer() {
        Manager manager = new Manager();
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> manager.checkIn(2, 999));
        assertTrue(ex.getMessage().contains("Room not exists: 999"),
                "message should contain room code, was: " + ex.getMessage());
    }

    @Test
    public void manager_transferPrice_romanConversion() {
        Manager manager = new Manager();
        assertEquals("MCMXCIV", manager.transferPrice(1994));
        assertEquals("IV", manager.transferPrice(4));
        assertNull(manager.transferPrice(4000));
    }

    private Room findRoom(int code) {
        for (Room r : Hotel.rooms) {
            if (r.getRoomCode() == code) {
                return r;
            }
        }
        return null;
    }
}
