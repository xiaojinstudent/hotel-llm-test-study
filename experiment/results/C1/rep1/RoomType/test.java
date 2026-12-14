package net.mooctest.generated;

import net.mooctest.RoomType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Gen_C1_RoomTypeTest {

    @Test
    public void testStandardConstantValue() {
        assertEquals("Standard Room", RoomType.STANDARD);
    }

    @Test
    public void testAdvancedConstantValue() {
        assertEquals("Advanced Room", RoomType.ADVANCED);
    }

    @Test
    public void testDeluxeConstantValue() {
        assertEquals("Deluxe Room", RoomType.DELUXE);
    }

    @Test
    public void testIsRoomTypeStandardReturnsTrue() {
        assertTrue(RoomType.isRoomType(RoomType.STANDARD));
    }

    @Test
    public void testIsRoomTypeAdvancedReturnsTrue() {
        assertTrue(RoomType.isRoomType(RoomType.ADVANCED));
    }

    @Test
    public void testIsRoomTypeDeluxeReturnsTrue() {
        assertTrue(RoomType.isRoomType(RoomType.DELUXE));
    }

    @Test
    public void testIsRoomTypeNullReturnsFalse() {
        assertFalse(RoomType.isRoomType(null));
    }

    @Test
    public void testIsRoomTypeEmptyStringReturnsFalse() {
        assertFalse(RoomType.isRoomType(""));
    }

    @Test
    public void testIsRoomTypeUnknownTypeReturnsFalse() {
        assertFalse(RoomType.isRoomType("Suite Room"));
    }

    @Test
    public void testIsRoomTypeCaseSensitiveReturnsFalse() {
        assertFalse(RoomType.isRoomType("standard room"));
    }

    @Test
    public void testIsRoomTypeWithWhitespaceReturnsFalse() {
        assertFalse(RoomType.isRoomType(" Standard Room "));
    }

    @Test
    public void testIsRoomTypePartialMatchReturnsFalse() {
        assertFalse(RoomType.isRoomType("Standard"));
    }
}
