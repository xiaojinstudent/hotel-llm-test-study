package net.mooctest.generated;

import net.mooctest.BookedState;
import net.mooctest.CheckInState;
import net.mooctest.FreeTimeState;
import net.mooctest.Room;
import net.mooctest.RoomState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

public class Gen_C0_FreeTimeStateTest {

    private FreeTimeState state;
    private Room room;
    private PrintStream originalOut;
    private ByteArrayOutputStream captured;

    @BeforeEach
    public void setUp() {
        state = new FreeTimeState();
        room = new Room(101, "Standard Room", 2, 100.0);
        originalOut = System.out;
        captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));
    }

    private void restoreOut() {
        System.setOut(originalOut);
    }

    @Test
    public void testToStringReturnsFreeStateDescription() {
        assertEquals("RoomState: Free", state.toString());
    }

    @Test
    public void testBookTransitionsRoomToBookedState() {
        try {
            state.book(room);
            assertTrue(room.getState() instanceof BookedState);
            assertEquals("RoomState: Booked", room.getState().toString());
        } finally {
            restoreOut();
        }
    }

    @Test
    public void testBookPrintsSuccessMessageWithRoomCode() {
        try {
            state.book(room);
            String output = captured.toString();
            assertTrue(output.contains("Operation: Book Room"));
            assertTrue(output.contains("Room: 101"));
            assertTrue(output.contains("Result: Success"));
        } finally {
            restoreOut();
        }
    }

    @Test
    public void testCheckInTransitionsRoomToCheckInState() {
        try {
            state.checkIn(room);
            assertTrue(room.getState() instanceof CheckInState);
            assertEquals("RoomState: CheckIn", room.getState().toString());
        } finally {
            restoreOut();
        }
    }

    @Test
    public void testCheckInPrintsSuccessMessageWithRoomCode() {
        try {
            state.checkIn(room);
            String output = captured.toString();
            assertTrue(output.contains("Operation: Check In"));
            assertTrue(output.contains("Room: 101"));
            assertTrue(output.contains("Result: Success"));
        } finally {
            restoreOut();
        }
    }

    @Test
    public void testUnsubscribeThrowsIllegalStateException() {
        try {
            IllegalStateException ex = assertThrows(IllegalStateException.class,
                    () -> state.unsubscribe(room));
            assertTrue(ex.getMessage().contains("Cannot unsubscribe under current state"));
            assertTrue(ex.getMessage().contains("RoomState: Free"));
        } finally {
            restoreOut();
        }
    }

    @Test
    public void testUnsubscribeDoesNotChangeRoomState() {
        try {
            assertThrows(IllegalStateException.class, () -> state.unsubscribe(room));
            assertTrue(room.getState() instanceof FreeTimeState);
        } finally {
            restoreOut();
        }
    }

    @Test
    public void testCheckOutThrowsIllegalStateException() {
        try {
            IllegalStateException ex = assertThrows(IllegalStateException.class,
                    () -> state.checkOut(room));
            assertTrue(ex.getMessage().contains("Cannot check out under current state"));
            assertTrue(ex.getMessage().contains("RoomState: Free"));
        } finally {
            restoreOut();
        }
    }

    @Test
    public void testCheckOutDoesNotChangeRoomState() {
        try {
            assertThrows(IllegalStateException.class, () -> state.checkOut(room));
            assertTrue(room.getState() instanceof FreeTimeState);
        } finally {
            restoreOut();
        }
    }

    @Test
    public void testBookOnRoomWithDifferentCodePrintsThatCode() {
        Room other = new Room(205, "Deluxe Room", 3, 200.0);
        try {
            state.book(other);
            String output = captured.toString();
            assertTrue(output.contains("Room: 205"));
            assertTrue(other.getState() instanceof BookedState);
        } finally {
            restoreOut();
        }
    }

    @Test
    public void testCheckInOnRoomWithDifferentCodePrintsThatCode() {
        Room other = new Room(305, "Advanced Room", 4, 150.0);
        try {
            state.checkIn(other);
            String output = captured.toString();
            assertTrue(output.contains("Room: 305"));
            assertTrue(other.getState() instanceof CheckInState);
        } finally {
            restoreOut();
        }
    }

    @Test
    public void testBookThenCheckInFromBookedStateSucceeds() {
        try {
            state.book(room);
            RoomState booked = room.getState();
            booked.checkIn(room);
            assertTrue(room.getState() instanceof CheckInState);
        } finally {
            restoreOut();
        }
    }

    @Test
    public void testBookThenUnsubscribeReturnsToFreeState() {
        try {
            state.book(room);
            RoomState booked = room.getState();
            booked.unsubscribe(room);
            assertTrue(room.getState() instanceof FreeTimeState);
            assertEquals("RoomState: Free", room.getState().toString());
        } finally {
            restoreOut();
        }
    }

    @Test
    public void testCheckInThenCheckOutReturnsToFreeState() {
        try {
            state.checkIn(room);
            RoomState checkIn = room.getState();
            checkIn.checkOut(room);
            assertTrue(room.getState() instanceof FreeTimeState);
        } finally {
            restoreOut();
        }
    }

    @Test
    public void testBookOnNullRoomThrowsNullPointerException() {
        try {
            assertThrows(NullPointerException.class, () -> state.book(null));
        } finally {
            restoreOut();
        }
    }

    @Test
    public void testCheckInOnNullRoomThrowsNullPointerException() {
        try {
            assertThrows(NullPointerException.class, () -> state.checkIn(null));
        } finally {
            restoreOut();
        }
    }
}
