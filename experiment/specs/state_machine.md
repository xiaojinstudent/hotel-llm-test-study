# 状态迁移规格（房间 Room）

房间对象在任一时刻处于三种状态之一，状态只能通过 `Room` 的四个公开操作驱动：

| 当前状态 | book() | unsubscribe() | checkIn() | checkOut() |
|---|---|---|---|---|
| 空闲 Free | 成功 → Booked | 抛 IllegalStateException | 成功 → CheckIn | 抛 IllegalStateException |
| 预订 Booked | 抛 IllegalStateException | 成功 → Free | 成功 → CheckIn | 抛 IllegalStateException |
| 入住 CheckIn | 抛 IllegalStateException | 抛 IllegalStateException | 抛 IllegalStateException | 成功 → Free |

补充规则：
1. 新建的 `Room` 处于空闲 Free 状态。
2. 非法迁移抛出 `IllegalStateException`，消息中包含当前状态名（如 `RoomState: Free`）。
3. 合法的状态迁移是不可跳级的：Free 不能直接 checkOut，CheckIn 不能直接 book。
4. 状态名由 `RoomState.toString()` 给出，取值恰好是 `RoomState: Free`、`RoomState: Booked`、`RoomState: CheckIn` 三种。

## 测试隔离规则

1. `Hotel.rooms` 是 `public static List<Room>`，被所有测试共享；每个测试方法执行前必须在 `@BeforeEach` 中把它重置为一个新的空列表（`Hotel.rooms = new ArrayList<>();`），否则上一个用例添加的房间会影响下一个用例。
2. `Hotel.addRoom` 会把房间加入这个静态列表，`Manager.checkIn` 会按房间号在该列表中查找房间，因此涉及 `Manager` 的用例必须先自行准备房间数据。
3. 不要用 `setState` 直接把房间设为目标状态来"走捷径"测试某条迁移，必须通过 `book()` / `checkIn()` / `unsubscribe()` / `checkOut()` 真实驱动。
4. 被测类的部分方法会向标准输出打印内容，测试可以在需要时用 `System.setOut` 捕获输出，但必须在用例结束前恢复原来的输出流，避免影响其他用例。
