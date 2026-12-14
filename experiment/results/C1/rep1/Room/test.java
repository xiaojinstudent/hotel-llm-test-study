package net.mooctest.generated;

import net.mooctest.Room;
import net.mooctest.RoomState;
import net.mooctest.RoomType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Gen_C1_RoomTest {

    private Room room;

    @BeforeEach
    public void setUp() {
        room = new Room(101, RoomType.STANDARD, 2, 120.0);
    }

    @Test
    public void testDefaultConstructorInitializesFreeState() {
        Room r = new Room();
        assertNotNull(r.getState());
        assertEquals("RoomState: Free", r.getState().toString());
    }

    @Test
    public void testParameterizedConstructorSetsFields() {
        assertEquals(101, room.getRoomCode());
        assertEquals(RoomType.STANDARD, room.getType());
        assertEquals(2, room.getCapacity());
        assertEquals(120.0, room.getPrice(), 0.0001);
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testSetRoomCodeValidBoundaries() {
        room.setRoomCode(101);
        assertEquals(101, room.getRoomCode());
        room.setRoomCode(999);
        assertEquals(999, room.getRoomCode());
    }

    @Test
    public void testSetRoomCodeTooLowThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setRoomCode(100));
        assertTrue(ex.getMessage().contains("Illegal RoomCode"));
    }

    @Test
    public void testSetRoomCodeTooHighThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setRoomCode(1000));
        assertTrue(ex.getMessage().contains("Illegal RoomCode"));
    }

    @Test
    public void testSetRoomCodeContainingDoubleZeroThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setRoomCode(200));
        assertTrue(ex.getMessage().contains("Illegal RoomCode"));
    }

    @Test
    public void testSetTypeValid() {
        room.setType(RoomType.DELUXE);
        assertEquals(RoomType.DELUXE, room.getType());
        room.setType(RoomType.ADVANCED);
        assertEquals(RoomType.ADVANCED, room.getType());
    }

    @Test
    public void testSetTypeInvalidThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setType("Unknown Room"));
        assertTrue(ex.getMessage().contains("Type not exists"));
    }

    @Test
    public void testSetCapacityValidBoundaries() {
        room.setCapacity(1);
        assertEquals(1, room.getCapacity());
        room.setCapacity(10);
        assertEquals(10, room.getCapacity());
    }

    @Test
    public void testSetCapacityTooLowThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setCapacity(0));
        assertTrue(ex.getMessage().contains("Capacity should between"));
    }

    @Test
    public void testSetCapacityTooHighThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setCapacity(11));
        assertTrue(ex.getMessage().contains("Capacity should between"));
    }

    @Test
    public void testSetPriceValid() {
        room.setPrice(99.99);
        assertEquals(99.99, room.getPrice(), 0.0001);
        room.setPrice(100.0);
        assertEquals(100.0, room.getPrice(), 0.0001);
    }

    @Test
    public void testSetPriceZeroOrNegativeThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setPrice(0));
        assertTrue(ex.getMessage().contains("Price cannot less than zero"));
        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class,
                () -> room.setPrice(-5.0));
        assertTrue(ex2.getMessage().contains("Price cannot less than zero"));
    }

    @Test
    public void testSetPriceTooManyDecimalsThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setPrice(12.345));
        assertTrue(ex.getMessage().contains("Price length is wrong"));
    }

    @Test
    public void testBookFromFreeStateTransitionsToBooked() {
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    @Test
    public void testCheckInFromFreeStateTransitionsToCheckIn() {
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testUnsubscribeFromFreeStateThrows() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> room.unsubscribe());
        assertTrue(ex.getMessage().contains("Cannot unsubscribe"));
    }

    @Test
    public void testCheckOutFromFreeStateThrows() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> room.checkOut());
        assertTrue(ex.getMessage().contains("Cannot check out"));
    }

    @Test
    public void testBookedStateTransitions() {
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> room.book());
        assertTrue(ex.getMessage().contains("Cannot book"));

        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testBookedStateUnsubscribeReturnsToFree() {
        room.book();
        room.unsubscribe();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testBookedStateCheckOutThrows() {
        room.book();
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> room.checkOut());
        assertTrue(ex.getMessage().contains("Cannot check out"));
    }

    @Test
    public void testCheckInStateCheckOutReturnsToFree() {
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
        room.checkOut();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testCheckInStateInvalidOperationsThrow() {
        room.checkIn();
        assertThrows(IllegalStateException.class, () -> room.book());
        assertThrows(IllegalStateException.class, () -> room.unsubscribe());
        assertThrows(IllegalStateException.class, () -> room.checkIn());
    }

    @Test
    public void testSetStateDirectly() {
        RoomState free = room.getState();
        room.setState(new net.mooctest.BookedState());
        assertEquals("RoomState: Booked", room.getState().toString());
        room.setState(free);
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testToStringContainsAllFields() {
        String s = room.toString();
        String sep = System.getProperty("line.separator");
        assertTrue(s.contains("RoomCode: 101"));
        assertTrue(s.contains("RoomType: " + RoomType.STANDARD));
        assertTrue(s.contains("Capacity: 2"));
        assertTrue(s.contains("RoomState: Free"));
        assertTrue(s.contains("Price: 120.0"));
        assertTrue(s.contains(sep));
    }
}
