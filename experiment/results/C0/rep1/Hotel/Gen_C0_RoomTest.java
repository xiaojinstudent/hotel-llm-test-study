package net.mooctest.generated;

import net.mooctest.BookedState;
import net.mooctest.CheckInState;
import net.mooctest.FreeTimeState;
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
        assertTrue(r.getState() instanceof FreeTimeState);
        assertEquals("RoomState: Free", r.getState().toString());
    }

    @Test
    public void testParameterizedConstructorSetsFields() {
        assertEquals(101, room.getRoomCode());
        assertEquals(RoomType.STANDARD, room.getType());
        assertEquals(2, room.getCapacity());
        assertEquals(100.0, room.getPrice(), 0.0001);
        assertTrue(room.getState() instanceof FreeTimeState);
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
        assertTrue(ex.getMessage().contains("Illegal RoomCode: 100"));
    }

    @Test
    public void testSetRoomCodeTooHighThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setRoomCode(1000));
        assertTrue(ex.getMessage().contains("Illegal RoomCode: 1000"));
    }

    @Test
    public void testSetRoomCodeContainingDoubleZeroThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setRoomCode(200));
        assertTrue(ex.getMessage().contains("Illegal RoomCode: 200"));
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
        assertTrue(ex.getMessage().contains("Type not exists: Unknown Room"));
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
        assertTrue(ex.getMessage().contains("Capacity should between 0~10."));
    }

    @Test
    public void testSetCapacityTooHighThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setCapacity(11));
        assertTrue(ex.getMessage().contains("Capacity should between 0~10."));
    }

    @Test
    public void testSetPriceValid() {
        room.setPrice(99.99);
        assertEquals(99.99, room.getPrice(), 0.0001);
        room.setPrice(1.5);
        assertEquals(1.5, room.getPrice(), 0.0001);
    }

    @Test
    public void testSetPriceZeroOrNegativeThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setPrice(0));
        assertTrue(ex.getMessage().contains("Price cannot less than zero: 0.0"));
        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class,
                () -> room.setPrice(-5.0));
        assertTrue(ex2.getMessage().contains("Price cannot less than zero: -5.0"));
    }

    @Test
    public void testSetPriceTooManyDecimalsThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> room.setPrice(12.345));
        assertTrue(ex.getMessage().contains("Price length is wrong: 12.345"));
    }

    @Test
    public void testBookFromFreeStateTransitionsToBooked() {
        room.book();
        assertTrue(room.getState() instanceof BookedState);
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    @Test
    public void testCheckInFromFreeStateTransitionsToCheckIn() {
        room.checkIn();
        assertTrue(room.getState() instanceof CheckInState);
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
        assertTrue(room.getState() instanceof BookedState);

        IllegalStateException bookEx = assertThrows(IllegalStateException.class,
                () -> room.book());
        assertTrue(bookEx.getMessage().contains("Cannot book under current state"));
        assertTrue(bookEx.getMessage().contains("RoomState: Booked"));

        IllegalStateException checkOutEx = assertThrows(IllegalStateException.class,
                () -> room.checkOut());
        assertTrue(checkOutEx.getMessage().contains("Cannot check out under current state"));

        room.checkIn();
        assertTrue(room.getState() instanceof CheckInState);
    }

    @Test
    public void testBookedStateUnsubscribeReturnsToFree() {
        room.book();
        room.unsubscribe();
        assertTrue(room.getState() instanceof FreeTimeState);
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testCheckInStateTransitions() {
        room.checkIn();
        assertTrue(room.getState() instanceof CheckInState);

        IllegalStateException bookEx = assertThrows(IllegalStateException.class,
                () -> room.book());
        assertTrue(bookEx.getMessage().contains("Cannot book under current state"));
        assertTrue(bookEx.getMessage().contains("RoomState: CheckIn"));

        IllegalStateException unsubEx = assertThrows(IllegalStateException.class,
                () -> room.unsubscribe());
        assertTrue(unsubEx.getMessage().contains("Cannot unsubscribe under current state"));

        IllegalStateException checkInEx = assertThrows(IllegalStateException.class,
                () -> room.checkIn());
        assertTrue(checkInEx.getMessage().contains("Cannot check in under current state"));

        room.checkOut();
        assertTrue(room.getState() instanceof FreeTimeState);
    }

    @Test
    public void testSetStateDirectly() {
        RoomState state = new BookedState();
        room.setState(state);
        assertSame(state, room.getState());
        assertEquals("RoomState: Booked", room.getState().toString());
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
