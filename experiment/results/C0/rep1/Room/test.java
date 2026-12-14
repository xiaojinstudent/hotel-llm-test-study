package net.mooctest.generated;

import net.mooctest.Room;
import net.mooctest.RoomState;
import net.mooctest.RoomType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Gen_C0_RoomTest {

    @Test
    public void testDefaultConstructorInitializesFreeState() {
        Room room = new Room();
        assertNotNull(room.getState());
        assertEquals("RoomState: Free", room.getState().toString());
        assertEquals(0, room.getRoomCode());
        assertNull(room.getType());
        assertEquals(0, room.getCapacity());
        assertEquals(0.0, room.getPrice(), 0.0);
    }

    @Test
    public void testParameterizedConstructorSetsAllFields() {
        Room room = new Room(101, RoomType.STANDARD, 2, 120.5);
        assertEquals(101, room.getRoomCode());
        assertEquals(RoomType.STANDARD, room.getType());
        assertEquals(2, room.getCapacity());
        assertEquals(120.5, room.getPrice(), 0.0);
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testSetRoomCodeValidBoundaries() {
        Room room = new Room();
        room.setRoomCode(101);
        assertEquals(101, room.getRoomCode());
        room.setRoomCode(999);
        assertEquals(999, room.getRoomCode());
    }

    @Test
    public void testSetRoomCodeTooLowThrows() {
        Room room = new Room();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setRoomCode(100));
        assertTrue(ex.getMessage().contains("Illegal RoomCode"));
        assertTrue(ex.getMessage().contains("100"));
    }

    @Test
    public void testSetRoomCodeTooHighThrows() {
        Room room = new Room();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setRoomCode(1000));
        assertTrue(ex.getMessage().contains("Illegal RoomCode"));
        assertTrue(ex.getMessage().contains("1000"));
    }

    @Test
    public void testSetRoomCodeContainingDoubleZeroThrows() {
        Room room = new Room();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setRoomCode(200));
        assertTrue(ex.getMessage().contains("Illegal RoomCode"));
        assertTrue(ex.getMessage().contains("200"));
    }

    @Test
    public void testSetTypeValid() {
        Room room = new Room();
        room.setType(RoomType.ADVANCED);
        assertEquals(RoomType.ADVANCED, room.getType());
        room.setType(RoomType.DELUXE);
        assertEquals(RoomType.DELUXE, room.getType());
    }

    @Test
    public void testSetTypeInvalidThrows() {
        Room room = new Room();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setType("Unknown Room"));
        assertTrue(ex.getMessage().contains("Type not exists"));
        assertTrue(ex.getMessage().contains("Unknown Room"));
    }

    @Test
    public void testSetCapacityValidBoundaries() {
        Room room = new Room();
        room.setCapacity(1);
        assertEquals(1, room.getCapacity());
        room.setCapacity(10);
        assertEquals(10, room.getCapacity());
    }

    @Test
    public void testSetCapacityTooLowThrows() {
        Room room = new Room();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setCapacity(0));
        assertTrue(ex.getMessage().contains("Capacity should between"));
    }

    @Test
    public void testSetCapacityTooHighThrows() {
        Room room = new Room();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setCapacity(11));
        assertTrue(ex.getMessage().contains("Capacity should between"));
    }

    @Test
    public void testSetPriceValid() {
        Room room = new Room();
        room.setPrice(99.99);
        assertEquals(99.99, room.getPrice(), 0.0);
        room.setPrice(100.0);
        assertEquals(100.0, room.getPrice(), 0.0);
    }

    @Test
    public void testSetPriceZeroOrNegativeThrows() {
        Room room = new Room();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setPrice(0.0));
        assertTrue(ex.getMessage().contains("Price cannot less than zero"));
        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class,
                () -> room.setPrice(-5.0));
        assertTrue(ex2.getMessage().contains("Price cannot less than zero"));
    }

    @Test
    public void testSetPriceTooManyDecimalsThrows() {
        Room room = new Room();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setPrice(12.345));
        assertTrue(ex.getMessage().contains("Price length is wrong"));
    }

    @Test
    public void testBookFromFreeStateTransitionsToBooked() {
        Room room = new Room(101, RoomType.STANDARD, 2, 100.0);
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    @Test
    public void testBookFromBookedStateThrows() {
        Room room = new Room(101, RoomType.STANDARD, 2, 100.0);
        room.book();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::book);
        assertTrue(ex.getMessage().contains("Cannot book under current state"));
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
    }

    @Test
    public void testUnsubscribeFromBookedStateTransitionsToFree() {
        Room room = new Room(101, RoomType.STANDARD, 2, 100.0);
        room.book();
        room.unsubscribe();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testUnsubscribeFromFreeStateThrows() {
        Room room = new Room(101, RoomType.STANDARD, 2, 100.0);
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::unsubscribe);
        assertTrue(ex.getMessage().contains("Cannot unsubscribe under current state"));
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }

    @Test
    public void testCheckInFromFreeStateTransitionsToCheckIn() {
        Room room = new Room(101, RoomType.STANDARD, 2, 100.0);
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testCheckInFromBookedStateTransitionsToCheckIn() {
        Room room = new Room(101, RoomType.STANDARD, 2, 100.0);
        room.book();
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testCheckInFromCheckInStateThrows() {
        Room room = new Room(101, RoomType.STANDARD, 2, 100.0);
        room.checkIn();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::checkIn);
        assertTrue(ex.getMessage().contains("Cannot check in under current state"));
        assertTrue(ex.getMessage().contains("RoomState: CheckIn"));
    }

    @Test
    public void testCheckOutFromCheckInStateTransitionsToFree() {
        Room room = new Room(101, RoomType.STANDARD, 2, 100.0);
        room.checkIn();
        room.checkOut();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testCheckOutFromFreeStateThrows() {
        Room room = new Room(101, RoomType.STANDARD, 2, 100.0);
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::checkOut);
        assertTrue(ex.getMessage().contains("Cannot check out under current state"));
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }

    @Test
    public void testCheckOutFromBookedStateThrows() {
        Room room = new Room(101, RoomType.STANDARD, 2, 100.0);
        room.book();
        IllegalStateException ex = assertThrows(IllegalStateException.class, room::checkOut);
        assertTrue(ex.getMessage().contains("Cannot check out under current state"));
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
    }

    @Test
    public void testSetStateReplacesState() {
        Room room = new Room(101, RoomType.STANDARD, 2, 100.0);
        RoomState original = room.getState();
        room.setState(new net.mooctest.BookedState());
        assertNotSame(original, room.getState());
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    @Test
    public void testToStringContainsAllFields() {
        Room room = new Room(101, RoomType.DELUXE, 3, 250.5);
        String sep = System.getProperty("line.separator");
        String expected = "RoomCode: 101" + sep
                + "RoomType: Deluxe Room" + sep
                + "Capacity: 3" + sep
                + "RoomState: Free" + sep
                + "Price: 250.5" + sep;
        assertEquals(expected, room.toString());
    }
}
