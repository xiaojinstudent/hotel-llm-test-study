# 失败用例取证清单

每条包含：条件/重复/被测类、失败方法、断言消息、方法源码。用于人工判定失败性质。

**归因结论（与 `report/triage.md` 一致）**：共 15 条失败方法，其中真阳性 3 条，均为 C2 三次 Hotel 生成对
`printAllRoomsInfo` 排序的断言（下方第 8、10、14 条）；其余 12 条为模型自身错误（C0 3、C1 3、C2 6）。

## 1. C0 / rep1 / Hotel :: `testQueryRoomNotExistThrows`

- 断言消息：`org.opentest4j.AssertionFailedError: expected: <true> but was: <false>`

```java
@Test
    public void testQueryRoomNotExistThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Hotel.queryRoom(999));
        assertTrue(ex.getMessage().contains("Room not exist:999"));
    }
```

## 2. C0 / rep2 / Hotel :: `testQueryRoomNotExistThrows`

- 断言消息：`org.opentest4j.AssertionFailedError: expected: <true> but was: <false>`

```java
@Test
    public void testQueryRoomNotExistThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Hotel.queryRoom(999));
        assertTrue(ex.getMessage().contains("Room not exist:999"));
    }
```

## 3. C0 / rep3 / Hotel :: `testQueryRoomNotExistThrows`

- 断言消息：`org.opentest4j.AssertionFailedError: expected: <true> but was: <false>`

```java
@Test
    public void testQueryRoomNotExistThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Hotel.queryRoom(999));
        assertTrue(ex.getMessage().contains("Room not exist:999"));
    }
```

## 4. C1 / rep1 / CheckInState :: `testBookAfterCheckOutThrowsBecauseRoomIsFree`

- 断言消息：`org.opentest4j.AssertionFailedError: Expected java.lang.IllegalStateException to be thrown, but nothing was thrown.`

```java
@Test
    public void testBookAfterCheckOutThrowsBecauseRoomIsFree() {
        state.checkOut(room);
        restoreOut();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.book());
        assertTrue(ex.getMessage().contains("Cannot book under current state"));
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }
```

## 5. C1 / rep1 / CheckInState :: `testCheckInAfterCheckOutThrowsBecauseRoomIsFree`

- 断言消息：`org.opentest4j.AssertionFailedError: Expected java.lang.IllegalStateException to be thrown, but nothing was thrown.`

```java
@Test
    public void testCheckInAfterCheckOutThrowsBecauseRoomIsFree() {
        state.checkOut(room);
        restoreOut();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> room.checkIn());
        assertTrue(ex.getMessage().contains("Cannot check in under current state"));
        assertTrue(ex.getMessage().contains("RoomState: Free"));
    }
```

## 6. C1 / rep3 / FreeTimeState :: `testBookThenCheckInFromBookedStateIsRejected`

- 断言消息：`org.opentest4j.AssertionFailedError: Expected java.lang.IllegalStateException to be thrown, but nothing was thrown.`

```java
@Test
    public void testBookThenCheckInFromBookedStateIsRejected() {
        state.book(room);
        assertThrows(IllegalStateException.class, () -> room.checkIn());
        restoreOut();
        assertTrue(room.getState() instanceof BookedState,
                "Room should remain Booked after rejected check in");
    }
```

## 7. C2 / rep1 / Hotel :: `manager_checkIn_discountsByDays`

- 断言消息：`java.lang.IllegalStateException: Cannot check in under current state, RoomState: CheckIn`

```java
// ---------- Manager integration ----------
    @Test
    public void manager_checkIn_discountsByDays() {
        Hotel.addRoom("Standard Room", 101, 1); // price 100
        Manager manager = new Manager();
        assertEquals(300.0, manager.checkIn(3, 101), 0.0001);
        assertEquals(360.0, manager.checkIn(4, 101), 0.0001);
        assertEquals(800.0, manager.checkIn(10, 101), 0.0001);
    }
```

## 8. C2 / rep1 / Hotel :: `printAllRoomsInfo_orderedByStateThenTypeThenPriceThenCode`

- 断言消息：`org.opentest4j.AssertionFailedError: Booked room should come before CheckIn room ==> expected: <true> but was: <false>`

```java
// ---------- FP-H12 ----------
    @Test
    public void printAllRoomsInfo_orderedByStateThenTypeThenPriceThenCode() {
        Hotel.addRoom("Standard Room", 101, 1); // Free, price 100
        Hotel.addRoom("Deluxe Room", 301, 1);   // Free, price 200
        Hotel.addRoom("Standard Room", 102, 1); // will be Booked
        Hotel.addRoom("Standard Room", 103, 1); // will be CheckIn
        findRoom(102).book();
        findRoom(103).checkIn();

        String out = captureOutput(Hotel::printAllRoomsInfo);

        int idxDeluxe = out.indexOf("RoomCode: 301");
        int idxStd101 = out.indexOf("RoomCode: 101");
        int idxBooked = out.indexOf("RoomCode: 102");
        int idxCheckIn = out.indexOf("RoomCode: 103");

        assertTrue(idxDeluxe >= 0 && idxStd101 >= 0 && idxBooked >= 0 && idxCheckIn >= 0,
                "all rooms should be printed");
        // Free rooms first: Deluxe (higher type priority) before Standard
        assertTrue(idxDeluxe < idxStd101, "Deluxe free room should come before Standard free room");
        // Free before Booked before CheckIn
        assertTrue(idxStd101 < idxBooked, "Free rooms should come before Booked room");
        assertTrue(idxBooked < idxCheckIn, "Booked room should come before CheckIn room");
    }
```

## 9. C2 / rep1 / Room :: `testSetRoomCodeAcceptsValidCodes`

- 断言消息：`java.lang.IllegalArgumentException: Illegal RoomCode: 500`

```java
@Test
    public void testSetRoomCodeAcceptsValidCodes() {
        Room room = new Room();
        room.setRoomCode(101);
        assertEquals(101, room.getRoomCode());
        room.setRoomCode(999);
        assertEquals(999, room.getRoomCode());
        room.setRoomCode(500);
        assertEquals(500, room.getRoomCode());
    }
```

## 10. C2 / rep2 / Hotel :: `printAllRoomsInfo_sortedByStateThenTypeThenPriceThenCode`

- 断言消息：`org.opentest4j.AssertionFailedError: Booked room should be printed before CheckIn room ==> expected: <true> but was: <false>`

```java
// ---------- FP-H12 ----------
    @Test
    public void printAllRoomsInfo_sortedByStateThenTypeThenPriceThenCode() {
        Hotel.addRoom("Standard Room", 101, 1); // Free
        Hotel.addRoom("Standard Room", 102, 1); // will be Booked
        Hotel.addRoom("Standard Room", 103, 1); // will be CheckIn
        Hotel.rooms.get(1).book();
        Hotel.rooms.get(2).checkIn();

        String out = captureOutput(Hotel::printAllRoomsInfo);
        int idxFree = out.indexOf("RoomCode: 101");
        int idxBooked = out.indexOf("RoomCode: 102");
        int idxCheckIn = out.indexOf("RoomCode: 103");
        assertTrue(idxFree >= 0 && idxBooked >= 0 && idxCheckIn >= 0, "all rooms should be printed");
        assertTrue(idxFree < idxBooked, "Free room should be printed before Booked room");
        assertTrue(idxBooked < idxCheckIn, "Booked room should be printed before CheckIn room");
    }
```

## 11. C2 / rep2 / Hotel :: `manager_checkIn_discountBoundaries`

- 断言消息：`java.lang.IllegalStateException: Cannot check in under current state, RoomState: CheckIn`

```java
// ---------- Manager 折扣边界 ----------
    @Test
    public void manager_checkIn_discountBoundaries() {
        Hotel.addRoom("Standard Room", 101, 1); // price 100
        Manager manager = new Manager();
        assertEquals(100.0, manager.checkIn(1, 101), 0.0001);
        assertEquals(400.0, manager.checkIn(4, 101), 0.0001);
        assertEquals(700.0, manager.checkIn(7, 101), 0.0001);
        assertEquals(800.0, manager.checkIn(10, 101), 0.0001);
    }
```

## 12. C2 / rep2 / Room :: `testSetRoomCodeAcceptsValidCodes`

- 断言消息：`java.lang.IllegalArgumentException: Illegal RoomCode: 500`

```java
@Test
    public void testSetRoomCodeAcceptsValidCodes() {
        Room room = new Room();
        room.setRoomCode(101);
        assertEquals(101, room.getRoomCode());
        room.setRoomCode(999);
        assertEquals(999, room.getRoomCode());
        room.setRoomCode(500);
        assertEquals(500, room.getRoomCode());
    }
```

## 13. C2 / rep3 / Hotel :: `manager_checkIn_discounts`

- 断言消息：`java.lang.IllegalStateException: Cannot check in under current state, RoomState: CheckIn`

```java
// ---------- Manager ----------
    @Test
    public void manager_checkIn_discounts() {
        Hotel.addRoom("Standard Room", 101, 1); // price 100
        Manager manager = new Manager();
        assertEquals(300.0, manager.checkIn(3, 101), 0.0001);
        assertEquals(360.0, manager.checkIn(4, 101), 0.0001);
        assertEquals(800.0, manager.checkIn(10, 101), 0.0001);
    }
```

## 14. C2 / rep3 / Hotel :: `printAllRoomsInfo_sortedByStateTypePriceCode`

- 断言消息：`org.opentest4j.AssertionFailedError: Booked should come before CheckIn ==> expected: <true> but was: <false>`

```java
// ---------- FP-H12 ----------
    @Test
    public void printAllRoomsInfo_sortedByStateTypePriceCode() {
        Hotel.addRoom("Standard Room", 101, 1); // Free
        Hotel.addRoom("Deluxe Room", 102, 1);   // Free
        Hotel.addRoom("Standard Room", 103, 1); // will be Booked
        Hotel.addRoom("Standard Room", 104, 1); // will be CheckIn
        Hotel.rooms.get(2).book();
        Hotel.rooms.get(3).checkIn();

        String out = captureOutput(Hotel::printAllRoomsInfo);

        int idxDeluxeFree = out.indexOf("RoomCode: 102");
        int idxStdFree = out.indexOf("RoomCode: 101");
        int idxBooked = out.indexOf("RoomCode: 103");
        int idxCheckIn = out.indexOf("RoomCode: 104");

        assertTrue(idxDeluxeFree >= 0 && idxStdFree >= 0 && idxBooked >= 0 && idxCheckIn >= 0,
                "all rooms should be printed");
        // Free rooms first (Deluxe before Standard), then Booked, then CheckIn
        assertTrue(idxDeluxeFree < idxStdFree, "Deluxe free should come before Standard free");
        assertTrue(idxStdFree < idxBooked, "Free should come before Booked");
        assertTrue(idxBooked < idxCheckIn, "Booked should come before CheckIn");
    }
```

## 15. C2 / rep3 / Room :: `testSetRoomCodeAcceptsValidCodes`

- 断言消息：`java.lang.IllegalArgumentException: Illegal RoomCode: 500`

```java
@Test
    public void testSetRoomCodeAcceptsValidCodes() {
        Room room = new Room();
        room.setRoomCode(101);
        assertEquals(101, room.getRoomCode());
        room.setRoomCode(999);
        assertEquals(999, room.getRoomCode());
        room.setRoomCode(500);
        assertEquals(500, room.getRoomCode());
    }
```

共 15 条失败方法。