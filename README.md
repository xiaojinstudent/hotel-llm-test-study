# 给 LLM 更多规格，它会写出更好的测试吗？

> 软件测试与分析 · 实验一 Research Hackathon　|　**第六组：靳蕙伊、杨若童、秦乔雨**　|　被测对象：Hotel（房间预订 / 入住管理，源码未改动）
>
> 63 次真实 LLM 生成 + 62 次有效变异测量（C1 有 1 次编译失败），数据与报告均在仓库内。

## 一句话结论

**在 Hotel 这种规模（8 个源文件：7 个类 + `RoomState` 接口，506 行）的代码上，常用指标已经饱和：把注释和规格清单喂给 LLM，
功能覆盖率、行覆盖率、变异得分都没有提升（变异得分反而略降），token 增加 47%，用例通过率下降 14 个百分点。
规格唯一买得到的能力是「写出能揭出需求偏差的断言」——C2 三次重复都检出了 `printAllRoomsInfo` 的排序错误，
而 C0/C1 六次一次也没有；但这件事在五个常用指标里没有任何一个能正向反映。**

## RQ

在**代码可见性完全相同**的前提下，把供给 LLM 的规格从「无」提升到「源码注释」再到「结构化规格清单」，
它生成的 JUnit 5 测试在功能覆盖率（指标 1）、JaCoCo 行/分支覆盖率（指标 2）、PIT 变异得分（指标 3）、
编译与执行通过率（指标 4）、token 消耗（指标 5）上相差多少？通过率下降时，失败用例是「测试写错」还是「发现了实现与规格的不一致」？

## 实验设计：只改一个变量——规格信息量

三个条件看到的**代码文件与顺序完全一致**（7 个类全量源码），差别只在注释与规格：

| 条件 | 输入 | 想回答什么 |
|---|---|---|
| **C0 无注释源码** | 用 `strip_comments()` 删除全部 `//` 与 `/* */`，只剩实现 | 只看实现，模型能把测试写成什么样？ |
| **C1 含 Javadoc** | 原始源码，注释里写着各类约定 | 注释里的规格会被用上吗？ |
| **C2 +结构化规格** | 源码 + 功能规格清单（全量 40 条，每次给出被测类对应的 2~12 条）+ 12 条状态×事件规则（5 合法迁移 + 7 非法）+ 测试隔离规则 | 显式清单比散落注释强吗？ |

之所以把「代码可见性」拉平：最初的设计是 C0 只给被测类源码，结果模型看不到 `RoomType.STANDARD = "Standard Room"`，
在 `@BeforeEach` 里臆造了一个 `"Single"`，20 个用例全部报错——那样测到的是「猜不猜得中魔法字符串」，
而不是「有没有规格」。给全量代码后，任何条件都能构造合法对象，比较的才是规格。

## 五个指标怎么采

| 指标 | 采集方式 | 代码位置 |
|---|---|---|
| 1 功能覆盖率 | `data/functional_points.csv` 的 40 条功能点由 LLM 从文档注释中提取、再逐条人工核查，每条绑定「证据代码行」，这些行被执行即算覆盖。**只判定有指令的行**（签名行、右花括号 JaCoCo 记 `ci=0`，一并要求会把功能点永久判成未覆盖）。属上界估计：执行 ≠ 验证 | `run.py: jacoco_of()` / `recompute_fp.py` |
| 2 行/分支覆盖率 | `mvn test jacoco:report` → 解析 `target/site/jacoco/jacoco.xml` 的 `LINE`/`BRANCH` counter | 同上 |
| 3 变异得分 | `pitest-maven:mutationCoverage`，killed ÷ (killed+survived+no_coverage)，`TIMED_OUT` 单列不进分母 | `run.py: run_pit()` |
| 4 编译 / 通过率 | 编译通过且全部用例通过才算通过；用 `-Dmaven.test.failure.ignore=true` 保证用例失败也能产出覆盖率。原项目 `HotelTest` 为 JUnit 4，pom 同时保留 JUnit 4 与 JUnit 5 依赖，LLM 生成统一用 JUnit 5 | `run.py: run_mvn_test()` |
| 5 token | API 返回的 `usage.prompt_tokens` / `completion_tokens`，分开记录 | `run.py: call_model()` |

**红套件怎么测变异**：某次生成若有失败用例，PIT 无法得到有意义的基线（红用例会把所有 mutant 误杀）。
脚本会剔除失败方法、只对**通过用例子集**测变异得分，并记录 `dropped_tests`。
副作用是 C2 中那些「按规格写但因实现偏差而失败」的强断言被剔除，故 C2 的变异得分是**保守下界**——这一点写进了报告局限。

## 结果（63 次生成，每条件 21 次）

| 条件 | 编译通过率 | 用例全通过率 | 功能覆盖率 | 行覆盖率 | 分支覆盖率 | 变异得分（有效运行均值） | 平均 token |
|---|---|---|---|---|---|---|---|
| C0 无注释源码 | 100.0% | 85.7% | 100.0% | 96.3% | 98.0% | 92.3% | 4573 |
| C1 含 Javadoc | 95.2% | 85.7% | 100.0% | 96.1% | 98.0% | 88.7%（n=20） | 5083 |
| C2 +结构化规格 | 100.0% | 71.4% | 100.0% | 96.3% | 99.0% | 90.8% | 6704 |

功能覆盖率、行覆盖率与变异得分只计有效运行（C1 剔除 1 次编译失败，n=20；其余 n=21）；分支覆盖率只统计 4 个含分支的类（n=12/条件）。
按 mutant 总数加权后变异得分为 78.5% / 74.0% / 75.8%；在仍有存活 mutant 的 4 个类上（Hotel / Room / Manager / BookedState），
C0 均不低于其它条件（逐类均值 Hotel 52.5 vs 44.1/50.8，Room 96.9 vs 96.9/90.6，Manager 96.7 vs 96.7/94.4，BookedState 100 vs 80.0/100.0）。

**失败归因（15 条失败方法，逐条取证见 `report/failures_detail.md`）**

三个条件合计 11 次红套件（C0 3 / C1 2 / C2 6）、15 条失败方法，逐条取自 `report/triage.md`：

- 真阳性 3 条（均在 C2）：三次重复都断言 `printAllRoomsInfo` 应按「空闲→预定→入住」输出，而 `getValue` 取
  `Free=3 / CheckIn=2 / Booked=1`，实际排成「空闲→入住→预定」——注释与实现确实不一致。
- 模型自身错误 12 条：
  - C0 3 条：臆测异常消息格式（断言 `"Room not exist:999"`，实现实际输出 `"Room not exist: 999"`，冒号后有空格）；
  - C1 3 条：误判状态迁移（`checkOut` 后房间已回到 Free 却断言 `book()`/`checkIn()` 抛异常，`book()` 后已到 Booked 却断言 `checkIn()` 抛异常，均为合法迁移）；
  - C2 6 条：对已 CheckIn 的房间重复 `checkIn`（3）、断言 `setRoomCode(500)` 合法而规格写明含「00」须抛异常（3）。

也就是说：**15 条失败里 80% 是噪声、20% 是信号**，把通过率当质量指标会同时犯两个方向的错。

另有 1 次编译失败（C1 / rep1 / BookedState）：测试代码使用了 `RoomState` 却漏写 `import net.mooctest.RoomState`，
javac 报「找不到符号」，原日志存于 `experiment/results/C1/rep1/BookedState/mvn_test.log`。

## 为什么选 Hotel

8 个源文件（7 个类 + `RoomState` 接口）、506 行，却同时具备三种让 LLM 容易翻车的结构：

1. **状态机**：`Room` 在 Free / Booked / CheckIn 间迁移，3 状态 × 4 操作共 12 条规则，其中 5 条是合法迁移、7 条是「应当抛异常」的非法操作；
2. **静态全局状态**：`Hotel.rooms` 是 `public static`，用例之间天然互相污染；
3. **注释与实现不一致**（本实验的信号源）：
   - `printAllRoomsInfo` 注释要求「空闲→预定→入住」，`getValue` 里 `roomState` 取 `Free=3 / CheckIn=2 / Booked=1`，实际「空闲→入住→预定」；
   - `removeRoomFromList` 注释承诺「非空闲状态抛异常」，实现没有状态检查；
   - `addRoom` 注释限定「4 人以内」，`setCapacity` 允许 1~10（该条经核对为过时注释：随包 `HotelTest` 以 `addRoom(RoomType.ADVANCED,122,7)` 断言成功）。

## 目录

```
hotel-llm-test-study/
├── pom.xml                          # 只加构建与测量配置（JaCoCo + PIT + JUnit5），不改源码
├── src/main/java/net/mooctest/      # 被测源码，与原项目逐字节一致（diff 已验证）
├── experiment/
│   ├── config.json                  # 模型、重复次数、被测类清单、上下文规则
│   ├── prompts/                     # base_system + 三个条件的「输入范围」段落 + task_user
│   ├── specs/state_machine.md       # 12 条状态×事件规则（5 合法 + 7 非法）+ 测试隔离规则（仅 C2 出现）
│   ├── data/functional_points.csv    # 40 个功能点（LLM 从文档注释提取 + 人工核查），含证据代码行
│   ├── run.py                       # 调 API → 写测试 → 编译执行 → JaCoCo → PIT → CSV
│   ├── analyze.py                   # 汇总统计 + 出 SVG 图 + 配对符号检验
│   ├── triage.py                    # 失败方法归因（真阳性 / 模型错误）
│   ├── inspect_failures.py          # 导出门失败方法的源码与断言消息（人工归因用）
│   ├── recompute_fp.py              # 用已存 jacoco.xml 离线重算功能覆盖率
│   └── results/                     # 每条件/重复/类的提示词、回复、测试、jacoco.xml、mutations.xml、results.csv
├── report/
│   ├── template.html                # 两页 A4 版式
│   ├── build_report.py              # summary.json + 图 → report.html → 研究报告.pdf
│   ├── tables.md / summary.json     # analyze.py 的产物
│   ├── failures_detail.md           # 失败取证
│   └── 研究报告.pdf                  # 最终两页报告
```

## 复现步骤

```bash
# 0) 前置：JDK 17+、Maven 3.9+、Python 3.10+、Chrome（打印 PDF）
pip install requests pymupdf

# 1) 确认测量链路（会生成 target/site/jacoco/jacoco.xml）
mvn -q test

# 2) 放 key（不要提交）
echo sk-xxxx > .key          # 已在 .gitignore
#   或 export DEEPSEEK_API_KEY=sk-xxxx

# 3) 干跑：只拼提示词，检查三条件只差「输入范围」段
python experiment/run.py --dry-run

# 4) 全量：3 条件 × 3 重复 × 7 类（约 12 分钟，视 PIT 耗时）
python experiment/run.py

# 5) 汇总、出图、归因、出 PDF
python experiment/analyze.py
python experiment/triage.py
python experiment/inspect_failures.py
python report/build_report.py
```

`experiment/results/results.csv` 是唯一原始数据表，报告里每个数字都能在里面查到；
每轮的 `jacoco.xml` 与 `mutations.xml` 也一并保留在仓库里，可直接运行 `python experiment/recompute_fp.py` 离线复核功能覆盖率。

## 四个必须注意的坑

**1. 路径不能有中文。** JaCoCo agent 挂在 `-javaagent:` 的绝对路径上，Windows 下经 `cmd.exe` 传递时中文会按 GBK 解码，
agent 静默失效——`mvn test` 显示 BUILD SUCCESS，但 `target/jacoco.exec` 根本不生成。本实验因此把工程放在
`D:\hotel-study` 这类纯 ASCII 路径下，本地仓库也指到 ASCII 目录。

**2. Windows 上 Python 调 `mvn` 必须用 `mvn.cmd`**，写 `"mvn"` 会报 `WinError 2`。`run.py` 里已处理。

**3. JaCoCo / PIT 版本要能读新 class 文件。** JDK 24+ 编译出的 class 版本（69）会让 JaCoCo 0.8.12、PIT 1.15.8 直接报错；
本仓库用 JaCoCo 0.8.15 + PIT 1.17.2。

**4. 用例失败时 `jacoco:report` 不会执行。** 默认 Maven 在 test 阶段失败即停止，后续 goal 被跳过，
于是读到的是**上一次的旧报告**，红套件的覆盖率会被误记成上一次的值。脚本用
`-Dmaven.test.failure.ignore=true` 让构建继续，并用文件修改时间判断报告是否是本次生成的。

## 局限

- 天花板效应：这个规模下覆盖率与变异得分接近上限，条件间差异被压缩，结论不能外推到大型项目；
- 单一模型与快照（API 实际返回 `deepseek-flash`，请求别名为 `deepseek-chat`，2026-12-14）、单一提示词骨架；
- C2 同时引入「规格清单」与「状态机规则 + 隔离规则」，二者不可分离，也无法与「提示词更长」本身分离；
- 红套件按通过子集测变异，C2 的变异得分偏保守；
- 功能覆盖率以代码行为代理，每类仅 2~12 条功能点，池化结果受大类主导；
- 「唯一被检出的偏差是排序」含人工筛选与清单选择效应：`addRoom` 的 4 人上限与随包 `HotelTest` 冲突，属过时注释；
  C2 清单也未纳入容量规则与 `removeRoomFromList` 的「非空闲抛异常」约定；
- 每条件每类只重复 3 次，逐类配对符号检验 C0 vs C2（3 个有差异类，3:0，n=3）p = 0.25，即便方向一致也未达显著。

## 报告

`report/研究报告.pdf`，两页 A4，严格按任务书五节编号与命名：
1 研究问题与动机、2 实验设计、3 研究结果与指标、4 分析、5 结论、局限与可复现信息。
版式由 `report/template.html` + `build_report.py` 生成，数字全部来自 `summary.json`，改数据后重跑即同步。
