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
| C0 | 模型错误：臆测异常消息文本（实现为 'Room not exist: 999'，冒号后有空格） | 3 |
| C1 | 模型错误：误判状态迁移（checkOut 后已回 Free、book 后已到 Booked，均属合法迁移） | 3 |
| C2 | 模型错误：对已 CheckIn 的房间重复 checkIn | 3 |
| C2 | 真阳性 D1：printAllRoomsInfo 排序与注释不符 | 3 |
| C2 | 模型错误：误判房间号 500 合法（规格写明含 00 非法） | 3 |

合计：红套件 11 次、失败方法 15 条；其中真阳性 3 条（均为 C2 的 printAllRoomsInfo 排序断言），模型自身错误 12 条。

## C0 明细（最多 30 条）

- **Hotel.testQueryRoomNotExistThrows** — 模型错误：臆测异常消息文本（实现为 'Room not exist: 999'，冒号后有空格）
  - `org.opentest4j.AssertionFailedError: expected: <true> but was: <false>`
- **Hotel.testQueryRoomNotExistThrows** — 模型错误：臆测异常消息文本（实现为 'Room not exist: 999'，冒号后有空格）
  - `org.opentest4j.AssertionFailedError: expected: <true> but was: <false>`
- **Hotel.testQueryRoomNotExistThrows** — 模型错误：臆测异常消息文本（实现为 'Room not exist: 999'，冒号后有空格）
  - `org.opentest4j.AssertionFailedError: expected: <true> but was: <false>`

## C1 明细（最多 30 条）

- **CheckInState.testBookAfterCheckOutThrowsBecauseRoomIsFree** — 模型错误：误判状态迁移（checkOut 后已回 Free、book 后已到 Booked，均属合法迁移）
  - `org.opentest4j.AssertionFailedError: Expected java.lang.IllegalStateException to be thrown, but nothing was thrown.`
- **CheckInState.testCheckInAfterCheckOutThrowsBecauseRoomIsFree** — 模型错误：误判状态迁移（checkOut 后已回 Free、book 后已到 Booked，均属合法迁移）
  - `org.opentest4j.AssertionFailedError: Expected java.lang.IllegalStateException to be thrown, but nothing was thrown.`
- **FreeTimeState.testBookThenCheckInFromBookedStateIsRejected** — 模型错误：误判状态迁移（checkOut 后已回 Free、book 后已到 Booked，均属合法迁移）
  - `org.opentest4j.AssertionFailedError: Expected java.lang.IllegalStateException to be thrown, but nothing was thrown.`

## C2 明细（最多 30 条）

- **Hotel.manager_checkIn_discountsByDays** — 模型错误：对已 CheckIn 的房间重复 checkIn
  - `java.lang.IllegalStateException: Cannot check in under current state, RoomState: CheckIn`
- **Hotel.printAllRoomsInfo_orderedByStateThenTypeThenPriceThenCode** — 真阳性 D1：printAllRoomsInfo 排序与注释不符
  - `org.opentest4j.AssertionFailedError: Booked room should come before CheckIn room ==> expected: <true> but was: <false>`
- **Room.testSetRoomCodeAcceptsValidCodes** — 模型错误：误判房间号 500 合法（规格写明含 00 非法）
  - `java.lang.IllegalArgumentException: Illegal RoomCode: 500`
- **Hotel.printAllRoomsInfo_sortedByStateThenTypeThenPriceThenCode** — 真阳性 D1：printAllRoomsInfo 排序与注释不符
  - `org.opentest4j.AssertionFailedError: Booked room should be printed before CheckIn room ==> expected: <true> but was: <false>`
- **Hotel.manager_checkIn_discountBoundaries** — 模型错误：对已 CheckIn 的房间重复 checkIn
  - `java.lang.IllegalStateException: Cannot check in under current state, RoomState: CheckIn`
- **Room.testSetRoomCodeAcceptsValidCodes** — 模型错误：误判房间号 500 合法（规格写明含 00 非法）
  - `java.lang.IllegalArgumentException: Illegal RoomCode: 500`
- **Hotel.manager_checkIn_discounts** — 模型错误：对已 CheckIn 的房间重复 checkIn
  - `java.lang.IllegalStateException: Cannot check in under current state, RoomState: CheckIn`
- **Hotel.printAllRoomsInfo_sortedByStateTypePriceCode** — 真阳性 D1：printAllRoomsInfo 排序与注释不符
  - `org.opentest4j.AssertionFailedError: Booked should come before CheckIn ==> expected: <true> but was: <false>`
- **Room.testSetRoomCodeAcceptsValidCodes** — 模型错误：误判房间号 500 合法（规格写明含 00 非法）
  - `java.lang.IllegalArgumentException: Illegal RoomCode: 500`