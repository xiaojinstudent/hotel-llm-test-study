package net.mooctest.generated;

import net.mooctest.Hotel;
import net.mooctest.Manager;
import net.mooctest.Room;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Gen_C0_ManagerTest {

    private Manager manager;

    @BeforeEach
    public void setUp() {
        Hotel.rooms.clear();
        manager = new Manager();
    }

    @Test
    public void testCheckInDaysLessThanFourReturnsFullPrice() {
        Hotel.addRoom("Standard Room", 101, 1);
        double result = manager.checkIn(3, 101);
        assertEquals(100.0 * 3, result, 0.0001);
    }

    @Test
    public void testCheckInDaysFourReturnsNinetyPercent() {
        Hotel.addRoom("Standard Room", 102, 1);
        double result = manager.checkIn(4, 102);
        assertEquals(100.0 * 4 * 0.9, result, 0.0001);
    }

    @Test
    public void testCheckInDaysSevenReturnsNinetyPercent() {
        Hotel.addRoom("Standard Room", 103, 1);
        double result = manager.checkIn(7, 103);
        assertEquals(100.0 * 7 * 0.9, result, 0.0001);
    }

    @Test
    public void testCheckInDaysEightReturnsEightyPercent() {
        Hotel.addRoom("Standard Room", 104, 1);
        double result = manager.checkIn(8, 104);
        assertEquals(100.0 * 8 * 0.8, result, 0.0001);
    }

    @Test
    public void testCheckInDaysOneReturnsFullPrice() {
        Hotel.addRoom("Standard Room", 105, 1);
        double result = manager.checkIn(1, 105);
        assertEquals(100.0, result, 0.0001);
    }

    @Test
    public void testCheckInDaysZeroThrowsIllegalArgumentException() {
        Hotel.addRoom("Standard Room", 106, 1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> manager.checkIn(0, 106));
        assertEquals("Days should larger than zero.", ex.getMessage());
    }

    @Test
    public void testCheckInNegativeDaysThrowsIllegalArgumentException() {
        Hotel.addRoom("Standard Room", 107, 1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> manager.checkIn(-5, 107));
        assertEquals("Days should larger than zero.", ex.getMessage());
    }

    @Test
    public void testCheckInNonExistentRoomThrowsNullPointerException() {
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> manager.checkIn(2, 999));
        assertTrue(ex.getMessage().contains("Room not exists: 999"));
    }

    @Test
    public void testCheckInChangesRoomStateToCheckIn() {
        Hotel.addRoom("Standard Room", 108, 1);
        manager.checkIn(2, 108);
        Room room = Hotel.rooms.get(0);
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testCheckInAlreadyCheckedInRoomThrowsIllegalStateException() {
        Hotel.addRoom("Standard Room", 109, 1);
        manager.checkIn(2, 109);
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> manager.checkIn(2, 109));
        assertTrue(ex.getMessage().contains("Cannot check in under current state"));
    }

    @Test
    public void testTransferPriceOneReturnsI() {
        assertEquals("I", manager.transferPrice(1.0));
    }

    @Test
    public void testTransferPriceFourReturnsIV() {
        assertEquals("IV", manager.transferPrice(4.0));
    }

    @Test
    public void testTransferPriceNineReturnsIX() {
        assertEquals("IX", manager.transferPrice(9.0));
    }

    @Test
    public void testTransferPriceFortyNineReturnsXLIX() {
        assertEquals("XLIX", manager.transferPrice(49.0));
    }

    @Test
    public void testTransferPriceOneThousandNineHundredNinetyFourReturnsMCMXCIV() {
        assertEquals("MCMXCIV", manager.transferPrice(1994.0));
    }

    @Test
    public void testTransferPriceThreeThousandNineHundredNinetyNineReturnsMMMCMXCIX() {
        assertEquals("MMMCMXCIX", manager.transferPrice(3999.0));
    }

    @Test
    public void testTransferPriceZeroReturnsEmptyString() {
        assertEquals("", manager.transferPrice(0.0));
    }

    @Test
    public void testTransferPriceRoundsUp() {
        assertEquals("II", manager.transferPrice(1.6));
    }

    @Test
    public void testTransferPriceRoundsDown() {
        assertEquals("I", manager.transferPrice(1.4));
    }

    @Test
    public void testTransferPriceNegativeReturnsNull() {
        assertNull(manager.transferPrice(-1.0));
    }

    @Test
    public void testTransferPriceAboveRangeReturnsNull() {
        assertNull(manager.transferPrice(4000.0));
    }
}
