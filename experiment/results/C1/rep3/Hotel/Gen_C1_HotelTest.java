package net.mooctest.generated;

import net.mooctest.Hotel;
import net.mooctest.Room;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class Gen_C1_HotelTest {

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
    public void testAddRoomAdvancedPriceWithCapacity() {
        Hotel.addRoom("Advanced Room", 102, 3);
        Room room = Hotel.rooms.get(0);
        // base 100 + (3-1)*20 = 140, advanced *1.5 = 210
        assertEquals(210.0, room.getPrice(), 0.0001);
    }

    @Test
    public void testAddRoomDeluxePriceWithCapacity() {
        Hotel.addRoom("Deluxe Room", 103, 4);
        Room room = Hotel.rooms.get(0);
        // base 100 + (4-1)*20 = 160, deluxe *2 = 320
        assertEquals(320.0, room.getPrice(), 0.0001);
    }

    @Test
    public void testAddRoomDuplicateCodeThrows() {
        Hotel.addRoom("Standard Room", 101, 1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Hotel.addRoom("Standard Room", 101, 2));
        assertTrue(ex.getMessage().contains("Room Exist:101"));
    }

    @Test
    public void testAddRoomInvalidTypeThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Hotel.addRoom("Unknown Room", 104, 1));
        assertTrue(ex.getMessage().contains("Type not exists"));
    }

    @Test
    public void testAddRoomInvalidCapacityThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Hotel.addRoom("Standard Room", 105, 0));
        assertTrue(ex.getMessage().contains("Capacity should between"));
    }

    @Test
    public void testAddRoomInvalidRoomCodeThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Hotel.addRoom("Standard Room", 100, 1));
        assertTrue(ex.getMessage().contains("Illegal RoomCode"));
    }

    @Test
    public void testQueryRoomExisting() {
        Hotel.addRoom("Standard Room", 101, 1);
        assertDoesNotThrow(() -> Hotel.queryRoom(101));
    }

    @Test
    public void testQueryRoomNotExistThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Hotel.queryRoom(999));
        assertTrue(ex.getMessage().contains("Room not exist: 999"));
    }

    @Test
    public void testRemoveRoomFromListSuccess() {
        Hotel.addRoom("Standard Room", 101, 1);
        Hotel.addRoom("Standard Room", 102, 1);
        Hotel.removeRoomFromList(101);
        assertEquals(1, Hotel.rooms.size());
        assertEquals(102, Hotel.rooms.get(0).getRoomCode());
    }

    @Test
    public void testRemoveRoomFromListNotExistThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Hotel.removeRoomFromList(555));
        assertTrue(ex.getMessage().contains("Room not Exist:555"));
    }

    @Test
    public void testGetFreeRoomsFiltersAndSorts() {
        Hotel.addRoom("Standard Room", 101, 1);
        Hotel.addRoom("Deluxe Room", 102, 1);
        Hotel.addRoom("Advanced Room", 103, 1);
        // book room 101 so it is no longer free
        Hotel.rooms.get(0).book();

        List<Room> free = Hotel.getFreeRooms();
        assertEquals(2, free.size());
        // Deluxe has higher priority than Advanced
        assertEquals("Deluxe Room", free.get(0).getType());
        assertEquals("Advanced Room", free.get(1).getType());
    }

    @Test
    public void testGetFreeRoomsEmpty() {
        List<Room> free = Hotel.getFreeRooms();
        assertTrue(free.isEmpty());
    }

    @Test
    public void testPrintAllRoomsInfoDoesNotThrow() {
        Hotel.addRoom("Standard Room", 101, 1);
        Hotel.addRoom("Deluxe Room", 102, 2);
        assertDoesNotThrow(() -> Hotel.printAllRoomsInfo());
    }
}
