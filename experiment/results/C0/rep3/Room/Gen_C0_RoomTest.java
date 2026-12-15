package net.mooctest.generated;

import net.mooctest.Room;
import net.mooctest.RoomState;
import net.mooctest.RoomType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Gen_C0_RoomTest {

    private Room room;

    @BeforeEach
    public void setUp() {
        room = new Room(101, RoomType.STANDARD, 2, 100.0);
    }

    @Test
    public void testDefaultConstructorInitializesFreeState() {
        Room r = new Room();
        assertEquals("RoomState: Free", r.getState().toString());
        assertEquals(0, r.getRoomCode());
        assertNull(r.getType());
        assertEquals(0, r.getCapacity());
        assertEquals(0.0, r.getPrice(), 0.0);
    }

    @Test
    public void testParameterizedConstructorSetsFields() {
        assertEquals(101, room.getRoomCode());
        assertEquals(RoomType.STANDARD, room.getType());
        assertEquals(2, room.getCapacity());
        assertEquals(100.0, room.getPrice(), 0.0);
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testSetRoomCodeValidBoundaries() {
        room.setRoomCode(101);
        assertEquals(101, room.getRoomCode());
        room.setRoomCode(999);
        assertEquals(999, room.getRoomCode());
        room.setRoomCode(123);
        assertEquals(123, room.getRoomCode());
    }

    @Test
    public void testSetRoomCodeInvalidTooLow() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setRoomCode(100));
        assertTrue(ex.getMessage().contains("Illegal RoomCode: 100"));
    }

    @Test
    public void testSetRoomCodeInvalidTooHigh() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setRoomCode(1000));
        assertTrue(ex.getMessage().contains("Illegal RoomCode: 1000"));
    }

    @Test
    public void testSetRoomCodeInvalidContainsDoubleZero() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setRoomCode(200));
        assertTrue(ex.getMessage().contains("Illegal RoomCode: 200"));
    }

    @Test
    public void testSetTypeValid() {
        room.setType(RoomType.ADVANCED);
        assertEquals(RoomType.ADVANCED, room.getType());
        room.setType(RoomType.DELUXE);
        assertEquals(RoomType.DELUXE, room.getType());
    }

    @Test
    public void testSetTypeInvalid() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setType("Unknown Room"));
        assertTrue(ex.getMessage().contains("Type not exists: Unknown Room"));
    }

    @Test
    public void testSetTypeNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setType(null));
        assertTrue(ex.getMessage().contains("Type not exists"));
    }

    @Test
    public void testSetCapacityValidBoundaries() {
        room.setCapacity(1);
        assertEquals(1, room.getCapacity());
        room.setCapacity(10);
        assertEquals(10, room.getCapacity());
        room.setCapacity(5);
        assertEquals(5, room.getCapacity());
    }

    @Test
    public void testSetCapacityInvalidTooLow() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setCapacity(0));
        assertTrue(ex.getMessage().contains("Capacity should between 0~10."));
    }

    @Test
    public void testSetCapacityInvalidTooHigh() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setCapacity(11));
        assertTrue(ex.getMessage().contains("Capacity should between 0~10."));
    }

    @Test
    public void testSetPriceValid() {
        room.setPrice(99.99);
        assertEquals(99.99, room.getPrice(), 0.0);
        room.setPrice(1.5);
        assertEquals(1.5, room.getPrice(), 0.0);
    }

    @Test
    public void testSetPriceInvalidNonPositive() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setPrice(0.0));
        assertTrue(ex.getMessage().contains("Price cannot less than zero: 0.0"));
        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class,
                () -> room.setPrice(-5.0));
        assertTrue(ex2.getMessage().contains("Price cannot less than zero: -5.0"));
    }

    @Test
    public void testSetPriceInvalidTooManyDecimals() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setPrice(12.345));
        assertTrue(ex.getMessage().contains("Price length is wrong: 12.345"));
    }

    @Test
    public void testBookFromFreeState() {
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    @Test
    public void testCheckInFromFreeState() {
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testUnsubscribeFromFreeStateThrows() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> room.unsubscribe());
        assertTrue(ex.getMessage().contains("Cannot unsubscribe under current state"));
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }

    @Test
    public void testCheckOutFromFreeStateThrows() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> room.checkOut());
        assertTrue(ex.getMessage().contains("Cannot check out under current state"));
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }

    @Test
    public void testBookedStateTransitions() {
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
        room.checkOut();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testBookedStateUnsubscribeReturnsToFree() {
        room.book();
        room.unsubscribe();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testBookedStateInvalidOperations() {
        room.book();
        IllegalStateException ex1 = assertThrows(IllegalStateException.class, () -> room.book());
        assertTrue(ex1.getMessage().contains("Cannot book under current state"));
        assertTrue(ex1.getMessage().contains("RoomState: Booked"));
        IllegalStateException ex2 = assertThrows(IllegalStateException.class, () -> room.checkOut());
        assertTrue(ex2.getMessage().contains("Cannot check out under current state"));
    }

    @Test
    public void testCheckInStateInvalidOperations() {
        room.checkIn();
        IllegalStateException ex1 = assertThrows(IllegalStateException.class, () -> room.book());
        assertTrue(ex1.getMessage().contains("Cannot book under current state"));
        assertTrue(ex1.getMessage().contains("RoomState: CheckIn"));
        IllegalStateException ex2 = assertThrows(IllegalStateException.class, () -> room.unsubscribe());
        assertTrue(ex2.getMessage().contains("Cannot unsubscribe under current state"));
        IllegalStateException ex3 = assertThrows(IllegalStateException.class, () -> room.checkIn());
        assertTrue(ex3.getMessage().contains("Cannot check in under current state"));
    }

    @Test
    public void testSetStateDirectly() {
        RoomState custom = new RoomState() {
            public void book(Room r) { }
            public void unsubscribe(Room r) { }
            public void checkIn(Room r) { }
            public void checkOut(Room r) { }
            public String toString() { return "RoomState: Custom"; }
        };
        room.setState(custom);
        assertSame(custom, room.getState());
        assertEquals("RoomState: Custom", room.getState().toString());
    }

    @Test
    public void testToStringContainsAllFields() {
        String sep = System.getProperty("line.separator");
        String expected = "RoomCode: 101" + sep
                + "RoomType: Standard Room" + sep
                + "Capacity: 2" + sep
                + "RoomState: Free" + sep
                + "Price: 100.0" + sep;
        assertEquals(expected, room.toString());
    }
}
