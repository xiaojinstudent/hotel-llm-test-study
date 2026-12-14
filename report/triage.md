# 失败归因明细

口径：只统计编译通过但有用例失败的运行；失败方法名与断言消息取自 surefire 输出。

| 条件 | 红套件数 | 失败用例数 |
|---|---|---|
| C0 | 3 | 3 |
| C1 | 2 | 3 |
| C2 | 6 | 9 |

## 按归因分类

| 条件 | 归因 | 次数 |
|---|---|---|
| C0 | 待人工判断 | 3 |
| C1 | 待人工判断 | 3 |
| C2 | D1 状态排序（注释 空闲→预定→入住，实现 空闲→入住→预定） | 6 |
| C2 | 待人工判断 | 3 |

## C0 明细（最多 30 条）

- **Hotel.testQueryRoomNotExistThrows** — 待人工判断
  - `org.opentest4j.AssertionFailedError: expected: <true> but was: <false>`
- **Hotel.testQueryRoomNotExistThrows** — 待人工判断
  - `org.opentest4j.AssertionFailedError: expected: <true> but was: <false>`
- **Hotel.testQueryRoomNotExistThrows** — 待人工判断
  - `org.opentest4j.AssertionFailedError: expected: <true> but was: <false>`

## C1 明细（最多 30 条）

- **CheckInState.testBookAfterCheckOutThrowsBecauseRoomIsFree** — 待人工判断
  - `org.opentest4j.AssertionFailedError: Expected java.lang.IllegalStateException to be thrown, but nothing was thrown.`
- **CheckInState.testCheckInAfterCheckOutThrowsBecauseRoomIsFree** — 待人工判断
  - `org.opentest4j.AssertionFailedError: Expected java.lang.IllegalStateException to be thrown, but nothing was thrown.`
- **FreeTimeState.testBookThenCheckInFromBookedStateIsRejected** — 待人工判断
  - `org.opentest4j.AssertionFailedError: Expected java.lang.IllegalStateException to be thrown, but nothing was thrown.`

## C2 明细（最多 30 条）

- **Hotel.manager_checkIn_discountsByDays** — D1 状态排序（注释 空闲→预定→入住，实现 空闲→入住→预定）
  - `java.lang.IllegalStateException: Cannot check in under current state, RoomState: CheckIn`
- **Hotel.printAllRoomsInfo_orderedByStateThenTypeThenPriceThenCode** — D1 状态排序（注释 空闲→预定→入住，实现 空闲→入住→预定）
  - `org.opentest4j.AssertionFailedError: Booked room should come before CheckIn room ==> expected: <true> but was: <false>`
- **Room.testSetRoomCodeAcceptsValidCodes** — 待人工判断
  - `java.lang.IllegalArgumentException: Illegal RoomCode: 500`
- **Hotel.printAllRoomsInfo_sortedByStateThenTypeThenPriceThenCode** — D1 状态排序（注释 空闲→预定→入住，实现 空闲→入住→预定）
  - `org.opentest4j.AssertionFailedError: Booked room should be printed before CheckIn room ==> expected: <true> but was: <false>`
- **Hotel.manager_checkIn_discountBoundaries** — D1 状态排序（注释 空闲→预定→入住，实现 空闲→入住→预定）
  - `java.lang.IllegalStateException: Cannot check in under current state, RoomState: CheckIn`
- **Room.testSetRoomCodeAcceptsValidCodes** — 待人工判断
  - `java.lang.IllegalArgumentException: Illegal RoomCode: 500`
- **Hotel.manager_checkIn_discounts** — D1 状态排序（注释 空闲→预定→入住，实现 空闲→入住→预定）
  - `java.lang.IllegalStateException: Cannot check in under current state, RoomState: CheckIn`
- **Hotel.printAllRoomsInfo_sortedByStateTypePriceCode** — D1 状态排序（注释 空闲→预定→入住，实现 空闲→入住→预定）
  - `org.opentest4j.AssertionFailedError: Booked should come before CheckIn ==> expected: <true> but was: <false>`
- **Room.testSetRoomCodeAcceptsValidCodes** — 待人工判断
  - `java.lang.IllegalArgumentException: Illegal RoomCode: 500`