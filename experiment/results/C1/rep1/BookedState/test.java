package net.mooctest.generated;

import net.mooctest.BookedState;
import net.mooctest.CheckInState;
import net.mooctest.FreeTimeState;
import net.mooctest.Room;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Gen_C1_BookedStateTest {

    private BookedState bookedState;
    private Room room;

    @BeforeEach
    public void setUp() {
        bookedState = new BookedState();
        room = new Room(101, "Standard Room", 2, 100.0);
        room.setState(bookedState);
    }

    @Test
    public void testToStringReturnsBookedDescription() {
        assertEquals("RoomState: Booked", bookedState.toString());
    }

    @Test
    public void testBookThrowsIllegalStateException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> bookedState.book(room));
        assertTrue(ex.getMessage().contains("Cannot book under current state"));
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
    }

    @Test
    public void testBookDoesNotChangeRoomState() {
        assertThrows(IllegalStateException.class, () -> bookedState.book(room));
        assertSame(bookedState, room.getState());
    }

    @Test
    public void testCheckOutThrowsIllegalStateException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> bookedState.checkOut(room));
        assertTrue(ex.getMessage().contains("Cannot check out under current state"));
        assertTrue(ex.getMessage().contains("RoomState: Booked"));
    }

    @Test
    public void testCheckOutDoesNotChangeRoomState() {
        assertThrows(IllegalStateException.class, () -> bookedState.checkOut(room));
        assertSame(bookedState, room.getState());
    }

    @Test
    public void testUnsubscribeTransitionsToFreeTimeState() {
        bookedState.unsubscribe(room);
        assertTrue(room.getState() instanceof FreeTimeState);
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testUnsubscribeReplacesStateInstance() {
        RoomState before = room.getState();
        bookedState.unsubscribe(room);
        assertNotSame(before, room.getState());
    }

    @Test
    public void testCheckInTransitionsToCheckInState() {
        bookedState.checkIn(room);
        assertTrue(room.getState() instanceof CheckInState);
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testCheckInReplacesStateInstance() {
        RoomState before = room.getState();
        bookedState.checkIn(room);
        assertNotSame(before, room.getState());
    }

    @Test
    public void testUnsubscribeThenBookSucceedsThroughRoom() {
        bookedState.unsubscribe(room);
        room.book();
        assertTrue(room.getState() instanceof BookedState);
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    @Test
    public void testCheckInThenCheckOutReturnsToFree() {
        bookedState.checkIn(room);
        room.checkOut();
        assertTrue(room.getState() instanceof FreeTimeState);
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testBookedStateIsIndependentOfRoomInstance() {
        Room otherRoom = new Room(202, "Deluxe Room", 3, 200.0);
        otherRoom.setState(bookedState);
        bookedState.unsubscribe(otherRoom);
        assertTrue(otherRoom.getState() instanceof FreeTimeState);
        assertSame(bookedState, room.getState());
    }
}
