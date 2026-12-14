package net.mooctest.generated;

import net.mooctest.Hotel;
import net.mooctest.Room;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class Gen_C0_HotelTest {

    @BeforeEach
    public void setUp() {
        new Hotel();
        Hotel.rooms.clear();
    }

    @Test
    public void testAddRoomStandardPrice() {
        Hotel.addRoom("Standard Room", 101, 1);
        assertEquals(1, Hotel.rooms.size());
        Room room = Hotel.rooms.get(0);
        assertEquals(101, room.getRoomCode());
        assertEquals("Standard Room", room.getType());
        assertEquals(1, room.getCapacity());
        assertEquals(100.0, room.getPrice(), 0.0001);
    }

    @Test
    public void testAddRoomAdvancedPrice() {
        Hotel.addRoom("Advanced Room", 102, 3);
        Room room = Hotel.rooms.get(0);
        // price = 100 + (3-1)*20 = 140, *1.5 = 210
        assertEquals(210.0, room.getPrice(), 0.0001);
    }

    @Test
    public void testAddRoomDeluxePrice() {
        Hotel.addRoom("Deluxe Room", 103, 2);
        Room room = Hotel.rooms.get(0);
        // price = 100 + (2-1)*20 = 120, *2 = 240
        assertEquals(240.0, room.getPrice(), 0.0001);
    }

    @Test
    public void testAddRoomDuplicateThrows() {
        Hotel.addRoom("Standard Room", 104, 1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Hotel.addRoom("Standard Room", 104, 2));
        assertTrue(ex.getMessage().contains("Room Exist:104"));
    }

    @Test
    public void testAddRoomInvalidTypeThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Hotel.addRoom("Unknown Room", 105, 1));
        assertTrue(ex.getMessage().contains("Type not exists"));
    }

    @Test
    public void testAddRoomInvalidRoomCodeThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Hotel.addRoom("Standard Room", 100, 1));
        assertTrue(ex.getMessage().contains("Illegal RoomCode"));
    }

    @Test
    public void testAddRoomInvalidCapacityThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Hotel.addRoom("Standard Room", 106, 11));
        assertTrue(ex.getMessage().contains("Capacity should between"));
    }

    @Test
    public void testQueryRoomExisting() {
        Hotel.addRoom("Standard Room", 107, 1);
        assertDoesNotThrow(() -> Hotel.queryRoom(107));
    }

    @Test
    public void testQueryRoomNotExistThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Hotel.queryRoom(999));
        assertTrue(ex.getMessage().contains("Room not exist:999"));
    }

    @Test
    public void testRemoveRoomFromList() {
        Hotel.addRoom("Standard Room", 108, 1);
        Hotel.addRoom("Standard Room", 109, 1);
        Hotel.removeRoomFromList(108);
        assertEquals(1, Hotel.rooms.size());
        assertEquals(109, Hotel.rooms.get(0).getRoomCode());
    }

    @Test
    public void testRemoveRoomNotExistThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Hotel.removeRoomFromList(110));
        assertTrue(ex.getMessage().contains("Room not Exist:110"));
    }

    @Test
    public void testGetFreeRoomsReturnsOnlyFree() {
        Hotel.addRoom("Standard Room", 111, 1);
        Hotel.addRoom("Standard Room", 112, 1);
        Hotel.rooms.get(1).book();
        List<Room> free = Hotel.getFreeRooms();
        assertEquals(1, free.size());
        assertEquals(111, free.get(0).getRoomCode());
    }

    @Test
    public void testGetFreeRoomsEmpty() {
        Hotel.addRoom("Standard Room", 113, 1);
        Hotel.rooms.get(0).checkIn();
        List<Room> free = Hotel.getFreeRooms();
        assertTrue(free.isEmpty());
    }

    @Test
    public void testGetFreeRoomsSortedByValue2() {
        Hotel.addRoom("Standard Room", 114, 1);
        Hotel.addRoom("Deluxe Room", 115, 1);
        List<Room> free = Hotel.getFreeRooms();
        assertEquals(2, free.size());
        // Deluxe has higher roomType2 value (3) than Standard (1), so Deluxe first
        assertEquals("Deluxe Room", free.get(0).getType());
        assertEquals("Standard Room", free.get(1).getType());
    }

    @Test
    public void testPrintAllRoomsInfoNoException() {
        Hotel.addRoom("Standard Room", 116, 1);
        Hotel.addRoom("Advanced Room", 117, 2);
        assertDoesNotThrow(() -> Hotel.printAllRoomsInfo());
    }

    @Test
    public void testPrintAllRoomsInfoEmpty() {
        assertDoesNotThrow(() -> Hotel.printAllRoomsInfo());
        assertEquals(0, Hotel.rooms.size());
    }
}
