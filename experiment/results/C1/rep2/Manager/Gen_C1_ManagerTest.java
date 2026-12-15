package net.mooctest.generated;

import net.mooctest.Hotel;
import net.mooctest.Manager;
import net.mooctest.Room;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Gen_C1_ManagerTest {

    private Manager manager;

    @BeforeEach
    public void setUp() {
        Hotel.rooms.clear();
        manager = new Manager();
    }

    @Test
    public void testCheckInDaysLessThanFourNoDiscount() {
        Hotel.addRoom("Standard Room", 101, 1);
        double result = manager.checkIn(3, 101);
        assertEquals(300.0, result, 0.0001);
    }

    @Test
    public void testCheckInDaysFourToSevenDiscount() {
        Hotel.addRoom("Standard Room", 102, 1);
        double result = manager.checkIn(4, 102);
        assertEquals(360.0, result, 0.0001);
    }

    @Test
    public void testCheckInDaysSevenDiscount() {
        Hotel.addRoom("Standard Room", 103, 1);
        double result = manager.checkIn(7, 103);
        assertEquals(630.0, result, 0.0001);
    }

    @Test
    public void testCheckInDaysGreaterThanSevenDiscount() {
        Hotel.addRoom("Standard Room", 104, 1);
        double result = manager.checkIn(8, 104);
        assertEquals(640.0, result, 0.0001);
    }

    @Test
    public void testCheckInDaysZeroThrowsException() {
        Hotel.addRoom("Standard Room", 105, 1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> manager.checkIn(0, 105));
        assertEquals("Days should larger than zero.", ex.getMessage());
    }

    @Test
    public void testCheckInNegativeDaysThrowsException() {
        Hotel.addRoom("Standard Room", 106, 1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> manager.checkIn(-5, 106));
        assertEquals("Days should larger than zero.", ex.getMessage());
    }

    @Test
    public void testCheckInRoomNotExistsThrowsException() {
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> manager.checkIn(2, 999));
        assertEquals("Room not exists: 999", ex.getMessage());
    }

    @Test
    public void testCheckInChangesRoomStateToCheckIn() {
        Hotel.addRoom("Standard Room", 107, 1);
        manager.checkIn(2, 107);
        Room room = Hotel.rooms.get(0);
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testCheckInAlreadyCheckedInThrowsException() {
        Hotel.addRoom("Standard Room", 108, 1);
        manager.checkIn(2, 108);
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> manager.checkIn(2, 108));
        assertTrue(ex.getMessage().contains("Cannot check in under current state"));
    }

    @Test
    public void testTransferPriceOne() {
        assertEquals("I", manager.transferPrice(1));
    }

    @Test
    public void testTransferPriceFour() {
        assertEquals("IV", manager.transferPrice(4));
    }

    @Test
    public void testTransferPriceNine() {
        assertEquals("IX", manager.transferPrice(9));
    }

    @Test
    public void testTransferPriceForty() {
        assertEquals("XL", manager.transferPrice(40));
    }

    @Test
    public void testTransferPriceNinety() {
        assertEquals("XC", manager.transferPrice(90));
    }

    @Test
    public void testTransferPriceFourHundred() {
        assertEquals("CD", manager.transferPrice(400));
    }

    @Test
    public void testTransferPriceNineHundred() {
        assertEquals("CM", manager.transferPrice(900));
    }

    @Test
    public void testTransferPriceThreeThousandNineHundredNinetyNine() {
        assertEquals("MMMCMXCIX", manager.transferPrice(3999));
    }

    @Test
    public void testTransferPriceZero() {
        assertEquals("", manager.transferPrice(0));
    }

    @Test
    public void testTransferPriceRoundsDecimal() {
        assertEquals("II", manager.transferPrice(1.6));
    }

    @Test
    public void testTransferPriceNegativeReturnsNull() {
        assertNull(manager.transferPrice(-1));
    }

    @Test
    public void testTransferPriceAboveMaxReturnsNull() {
        assertNull(manager.transferPrice(4000));
    }
}
