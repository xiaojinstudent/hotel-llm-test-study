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
    public void testCheckInRoomNotExistsThrowsNullPointerException() {
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> manager.checkIn(3, 123));
        assertTrue(ex.getMessage().contains("Room not exists: 123"));
    }

    @Test
    public void testCheckInDaysZeroThrowsIllegalArgumentException() {
        Hotel.addRoom("Standard Room", 101, 1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> manager.checkIn(0, 101));
        assertEquals("Days should larger than zero.", ex.getMessage());
    }

    @Test
    public void testCheckInNegativeDaysThrowsIllegalArgumentException() {
        Hotel.addRoom("Standard Room", 102, 1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> manager.checkIn(-5, 102));
        assertEquals("Days should larger than zero.", ex.getMessage());
    }

    @Test
    public void testCheckInOneDayNoDiscount() {
        Hotel.addRoom("Standard Room", 103, 1);
        double result = manager.checkIn(1, 103);
        assertEquals(100.0, result, 0.0001);
    }

    @Test
    public void testCheckInThreeDaysNoDiscount() {
        Hotel.addRoom("Standard Room", 104, 1);
        double result = manager.checkIn(3, 104);
        assertEquals(300.0, result, 0.0001);
    }

    @Test
    public void testCheckInFourDaysTenPercentDiscount() {
        Hotel.addRoom("Standard Room", 105, 1);
        double result = manager.checkIn(4, 105);
        assertEquals(360.0, result, 0.0001);
    }

    @Test
    public void testCheckInSevenDaysTenPercentDiscount() {
        Hotel.addRoom("Standard Room", 106, 1);
        double result = manager.checkIn(7, 106);
        assertEquals(630.0, result, 0.0001);
    }

    @Test
    public void testCheckInEightDaysTwentyPercentDiscount() {
        Hotel.addRoom("Standard Room", 107, 1);
        double result = manager.checkIn(8, 107);
        assertEquals(640.0, result, 0.0001);
    }

    @Test
    public void testCheckInChangesRoomStateToCheckIn() {
        Hotel.addRoom("Standard Room", 108, 1);
        manager.checkIn(2, 108);
        Room room = Hotel.rooms.get(0);
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testCheckInAdvancedRoomPriceWithDiscount() {
        Hotel.addRoom("Advanced Room", 109, 2);
        // price = (100 + 20) * 1.5 = 180
        double result = manager.checkIn(5, 109);
        assertEquals(180.0 * 5 * 0.9, result, 0.0001);
    }

    @Test
    public void testCheckInDeluxeRoomPriceWithDiscount() {
        Hotel.addRoom("Deluxe Room", 110, 3);
        // price = (100 + 40) * 2 = 280
        double result = manager.checkIn(10, 110);
        assertEquals(280.0 * 10 * 0.8, result, 0.0001);
    }

    @Test
    public void testTransferPriceZeroReturnsEmptyString() {
        assertEquals("", manager.transferPrice(0));
    }

    @Test
    public void testTransferPriceOneReturnsI() {
        assertEquals("I", manager.transferPrice(1));
    }

    @Test
    public void testTransferPriceFourReturnsIV() {
        assertEquals("IV", manager.transferPrice(4));
    }

    @Test
    public void testTransferPriceNineReturnsIX() {
        assertEquals("IX", manager.transferPrice(9));
    }

    @Test
    public void testTransferPriceFortyReturnsXL() {
        assertEquals("XL", manager.transferPrice(40));
    }

    @Test
    public void testTransferPriceNinetyReturnsXC() {
        assertEquals("XC", manager.transferPrice(90));
    }

    @Test
    public void testTransferPriceFourHundredReturnsCD() {
        assertEquals("CD", manager.transferPrice(400));
    }

    @Test
    public void testTransferPriceNineHundredReturnsCM() {
        assertEquals("CM", manager.transferPrice(900));
    }

    @Test
    public void testTransferPrice1994ReturnsMCMXCIV() {
        assertEquals("MCMXCIV", manager.transferPrice(1994));
    }

    @Test
    public void testTransferPrice3999ReturnsMMMCMXCIX() {
        assertEquals("MMMCMXCIX", manager.transferPrice(3999));
    }

    @Test
    public void testTransferPriceRoundsDecimal() {
        assertEquals("C", manager.transferPrice(99.6));
    }

    @Test
    public void testTransferPriceNegativeReturnsNull() {
        assertNull(manager.transferPrice(-1));
    }

    @Test
    public void testTransferPriceAbove3999ReturnsNull() {
        assertNull(manager.transferPrice(4000));
    }
}
