# typing-app · 微服务化打字练习应用

边练打字，边学 **Java / Python** 编程语言，边背 **英语六级 / 考研** 词汇，也能打 **中文经典**。
微服务架构，后续新增功能只需增加新服务，不影响现有模块。

## 界面预览

| 首页仪表盘 | 编程语言练习列表 |
|:---:|:---:|
| ![首页](docs/screenshots/home.png) | ![编程练习列表](docs/screenshots/code-list.png) |

| 编程打字 · 语法高亮对照 | 词汇打字 · 看释义拼写 | 排行榜 |
|:---:|:---:|:---:|
| ![编程打字](docs/screenshots/code-typing.png) | ![词汇打字](docs/screenshots/word-typing.png) | ![排行榜](docs/screenshots/leaderboard.png) |

| 中文 · 常用字字库（350 字 / 14 单元） | 常用字打字 · 看拼音组词写字 | 中文文章打字 · 实时 CPM |
|:---:|:---:|:---:|
| ![常用字字库](docs/screenshots/chinese-char-library.png) | ![常用字打字](docs/screenshots/char-typing.png) | ![中文文章打字](docs/screenshots/chinese-typing.png) |

## 一、功能总览

| 模块 | 功能 |
|------|------|
| 模块一 · 编程语言 | 按编程语言的真实打字习惯训练，三种模式：**符号专项**（括号配对 / 运算符 / 标点 / 关键字 / 代码结构，Java 51 + Python 47 组，附指法提示）、**代码补全**（真实代码留出关键位置，照着骨架补全）、**整段抄写**（Java 32 + Python 36 题，语法高亮对照）。后两种模式支持**括号/引号自动补全**与 **Tab 一键补全缩进**，贴近真实 IDE 手感 |
| 模块二 · 英文词汇 | 看释义拼写单词，内置六级（1111 词）与考研（5384 词）词汇库，按单元推进或随机测验，配有音标与词根记忆提示 |
| 模块三 · 中文 | **文章练习**：古诗词 / 名言警句 / 经典古文 / 散文名篇（116 篇公有领域经典），逐字照打（**中文标点同样要输入**），按难度筛选或随机抽取；**常用字练习**：350 个最常用汉字，14 单元 × 25 字，按 ★入门 / ★★进阶 / ★★★高级分级，看拼音 + 组词写汉字（直接调用中文输入法），支持按单元、随机 25 字、错字重练。两种模式速度均按 **CPM（字/分）** 评定 |
| 通用能力 | 实时 WPM / CPM / 正确率、S-D 等级评定、成绩历史曲线（ECharts）、错题本自动收集（重练通过 2 次即掌握）、排行榜（日/周/总，中文类按 CPM 排名）、每日打卡、8 种成就徽章、JWT 登录体系 |

## 二、架构设计

```
                        ┌────────────────────────────┐
                        │   typing-gateway  :8080    │
                        │  JWT 鉴权 / 路由 / 静态托管  │
                        └───────────┬────────────────┘
        ┌───────────────┬───────────┼───────────────┬────────────────┐
        ▼               ▼           ▼               ▼                ▼
┌──────────────┐┌─────────────┐┌──────────────┐┌──────────────┐┌──────────────┐
│ user-service ││  content    ││  practice    ││    rank      ││  Vue3 前端    │
│   :8081      ││  :8082      ││   :8083      ││   :8084      ││  (dist 静态)  │
├──────────────┤├─────────────┤├──────────────┤├──────────────┤┤──────────────┤
│注册/登录/JWT  ││代码片段题库  ││打字会话       ││速度排行榜     ││登录注册       │
│用户信息       ││词汇/汉字题库││成绩记录       ││每日打卡       ││首页仪表盘     │
│H2: user-db   ││H2: content-db││错题本        ││成就徽章       ││代码/单词练习  │
│              ││             ││H2: practice-db││H2: rank-db  ││历史/错题/排行 │
└──────────────┘└─────────────┘└──────────────┘└──────────────┘└──────────────┘
        │                                 │
        └── 签发 JWT ──────────────────────┼── 完成练习后 HTTP 上报成绩 ──► rank-service
                                          │
                        typing-web（Vite 构建产物由网关托管于 /static）
```

**设计要点**

- **网关统一鉴权**：白名单（注册/登录/题库/排行榜）之外的请求校验 `Authorization: Bearer <token>`，通过后把 `X-User-Id` / `X-User-Name` 写入 Header 转发给下游服务；下游服务通过公共模块的 `UserContextFilter` 读取当前用户。
- **数据独立**：每个服务一个 H2 文件库（`./data/<service>-db`），零安装本地直接跑；后期切换 MySQL 只需改各服务 `application.yml` 的数据源。
- **服务间通信**：练习服务完成成绩后通过 HTTP 上报排行服务（失败仅记日志，不影响练习主流程）。
- **公共模块 typing-common**：统一响应体 `Result`、JWT 工具、全局异常处理、用户上下文过滤器，供所有服务复用。

## 三、目录结构

```
typing-app/
├── pom.xml                     # 父 POM（Spring Boot 3.2.5 + Spring Cloud 2023.0.1）
├── typing-common/              # 公共模块
├── typing-user-service/        # 用户服务 :8081
├── typing-content-service/     # 内容服务 :8082（题库在 src/main/resources/data/*.json）
├── typing-practice-service/    # 练习服务 :8083
├── typing-rank-service/        # 排行服务 :8084
├── typing-gateway/             # 网关 :8080（托管前端静态资源）
├── typing-web/                 # Vue3 + Vite 前端
│   ├── src/views/              # 10 个页面（登录/首页/代码/单词/中文/打字/历史/错题/排行/个人）
│   ├── src/api/                # API 封装
│   └── dist/                   # 构建产物（由网关托管）
├── docs/screenshots/           # README 使用的界面截图
├── scripts/                    # 浏览器实测脚本（E2E 回归 + 截图生成）
├── data/                       # 运行时生成的 H2 数据库文件
├── 一键启动.bat                # 一键启动（缺 jar 自动构建 + 启 5 服务 + 开浏览器）
├── 一键停止.bat                # 一键停止全部服务（按端口结束进程）
└── 一键推送.bat                # 一键推送到 GitHub
```

## 四、快速开始

### 环境要求
- JDK 17+、Maven 3.8+、Node 18+（仅构建前端需要）

### 1. 编译后端（首次）
```bash
cd typing-app
mvn clean package -DskipTests
```

### 2. 构建前端（首次，或前端有更新时）
```bash
cd typing-web
npm install
npm run build
# 构建产物 dist/ 需复制到网关静态目录：
#   typing-gateway/src/main/resources/static/
# 然后重新执行 mvn package 打包网关（或直接用下方说明的方式运行）
```

### 3. 启动（一键）
双击 **`一键启动.bat`** 即可。脚本会自动完成：

1. 检查 jar，缺失时执行 `mvn clean package -DskipTests`
2. 依次启动 5 个微服务（窗口最小化，`--server.port` 显式指定端口）
3. 轮询等待网关就绪
4. 自动打开浏览器 **http://localhost:8080**

已运行的服务会自动跳过。停止：双击 **`一键停止.bat`**（按 8080-8084 端口定位进程并结束，不依赖已被 Win11 移除的 `wmic`）。

### 4. 开发模式（前端热更新）
```bash
cd typing-web
npm run dev     # http://localhost:5173，已配置 /api 代理到 8080
```

### 5. 自动化实测（可选）
`scripts/` 下是浏览器端实测脚本，用无头 Chrome 跑真实交互、断言页面状态，不依赖人工点选：

```bash
cd scripts
npm install                 # 安装 playwright-core
node e2e-chinese.js         # 中文模块 E2E：31 项断言（文章/常用字/错题/榜单/回归）
node screenshots.js         # 重新生成 docs/screenshots 下的中文模块截图
```

脚本默认连 `http://localhost:8080` 与系统 Chrome，可用环境变量 `BASE`、`CHROME_PATH` 覆盖
（例如 Linux/macOS：`CHROME_PATH=/usr/bin/google-chrome node e2e-chinese.js`）。

### 6. 推送到 GitHub
仓库地址：<https://github.com/peterliu0620/Typing-Practice-App>

首次推送双击 **`一键推送.bat`**（会先探测远端仓库是否存在，不存在则引导创建），
或手动执行：

```bash
git add -A && git commit -m "feat: ..." && git push -u origin main
```

## 五、核心 API

| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| POST | /api/user/register | 注册 | 否 |
| POST | /api/user/login | 登录，返回 JWT | 否 |
| GET | /api/user/me | 当前用户信息 | 是 |
| GET | /api/content/snippets | 代码片段列表（lang/category/difficulty/keyword） | 否 |
| GET | /api/content/snippets/{id} | 代码片段详情 | 否 |
| GET | /api/content/snippets/{id}/cloze?ratio= | **代码补全**：解析为「可见骨架 + 待输入空位」 | 否 |
| GET | /api/content/snippets/random?lang= | 随机代码片段 | 否 |
| GET | /api/content/symbols | 符号专项列表（lang/category/difficulty） | 否 |
| GET | /api/content/symbols/random?lang=&category=&count= | 随机符号组 | 否 |
| GET | /api/content/symbols/meta | 符号题库元信息 | 否 |
| GET | /api/content/words | 词汇列表（book/unit/keyword） | 否 |
| GET | /api/content/words/random?book=&count= | 随机词汇 | 否 |
| GET | /api/content/chinese/meta | 中文题库元信息 | 否 |
| GET | /api/content/chinese?category=&difficulty=&keyword= | 中文文本列表 | 否 |
| GET | /api/content/chinese/{id} | 中文文本详情 | 否 |
| GET | /api/content/chinese/random?category= | 随机中文文本 | 否 |
| GET | /api/content/chars/meta | 常用字元信息（单元/难度/总字数） | 否 |
| GET | /api/content/chars?unit=&difficulty=&keyword= | 常用字列表（分页，按字频排序） | 否 |
| GET | /api/content/chars/random?unit=&difficulty=&count= | 随机常用字（默认 25 个） | 否 |
| POST | /api/practice/sessions | 开始练习会话 | 是 |
| POST | /api/practice/sessions/{id}/finish | 提交成绩 | 是 |
| GET | /api/practice/records | 成绩历史 | 是 |
| GET | /api/practice/records/chart | 曲线数据 | 是 |
| GET | /api/practice/mistakes | 错题本 | 是 |
| POST | /api/practice/mistakes/{id}/practiced | 错题重练通过 | 是 |
| GET | /api/practice/stats | 个人统计 | 是 |
| GET | /api/rank/leaderboard | 排行榜（type/period） | 否 |
| POST | /api/rank/checkin | 每日打卡 | 是 |
| GET | /api/rank/checkin/my | 我的打卡记录 | 是 |
| GET | /api/rank/achievements/my | 我的成就 | 是 |

## 六、如何扩展（微服务化的意义）

**新增一种题型（如「算法题打字」「中英互译」）**
1. 在 `typing-content-service` 增加实体与题库 JSON（或新建内容服务）；
2. 在 `typing-practice-service` 的会话/记录中扩展 `type` 枚举；
3. 前端 `typing-web` 增加选择页，复用 `TypingView` 打字引擎。

> 参照实现：「中文模块」（chinese）即按此三步落地——内容服务新增 `ChineseText` 实体与
> `/api/content/chinese/**` 接口、练习服务放开 `type=chinese` 并按 CPM 评级、前端新增
> `ChinesePracticeView` 并在 `TypingView` 中扩展 chinese 模式（复用整段字符引擎）。
>
> 第二个范例「常用字练习」（chinese_char）走的是同一套扩展点：内容服务新增 `CommonChar`
> 实体与 `/api/content/chars/**` 接口，练习服务放开 `type=chinese_char`（错题按单字聚合、
> 评级沿用 CPM），前端复用 `TypingView` 并新增 char 面板（拼音 + 组词 + 目标字）。

**新增一个独立服务（如「AI 讲解服务」）**
1. `mvn` 父工程 `<modules>` 加入新模块；
2. 网关 `application.yml` 增加一条路由；
3. 需要登录的接口由网关自动注入 `X-User-Id`，直接读取即可。

**切换 MySQL**
各服务 `application.yml` 数据源改为 MySQL 连接，并把 `spring.jpa.hibernate.ddl-auto` 调整为 `validate`（表结构由 SQL 脚本管理）。

**接入 Nacos / Sentinel**（你 banting_app 的经验可直接复用）
网关与各服务引入 `spring-cloud-starter-alibaba-nacos-discovery` 等依赖，把 `uri: http://localhost:808x` 改为 `uri: lb://service-name` 即可。

## 七、题库数据说明

初始题库位于 `typing-content-service/src/main/resources/data/`：

| 文件 | 内容 | 数量 |
|------|------|------|
| java-snippets.json | Java 代码片段（含标题/分类/难度/学习要点） | 32 |
| python-snippets.json | Python 代码片段 | 36 |
| symbols.json | 编程符号 / 代码模式专项（括号/运算符/标点/关键字/结构） | 98 |
| cet6.json | 英语六级词汇（单词/音标/释义/例句） | 1111 |
| kaoyan.json | 考研词汇（覆盖大纲 · 含音标/释义/词根/词频） | 5384 |
| chinese-texts.json | 中文练习文本（古诗词 49 / 名言警句 35 / 经典古文 22 / 散文名篇 10） | 116 |
| common-chars.json | 常用汉字（含拼音/组词/单元/难度） | 350 |

**中文题库说明**：全部选用公有领域（公版）内容——古诗词与古文为古代名篇，散文为朱自清、鲁迅、
徐志摩、郁达夫、许地山等已过保护期作家的名作节选，可放心用于学习练习。字段包括
`title`（标题）、`author`（作者/出处）、`category`（分类：poetry/quote/classic/prose）、
`difficulty`（1 入门 ≤40 字 / 2 进阶 41~100 字 / 3 高级 >100 字，古文生僻字多者上浮一档）、
`content`（正文，含中文标点，逐字输入）、`comment`（一句导读）。
由 `gen_chinese_texts.py` 生成（含字段校验与统计），改完重新运行即可。

**常用字题库说明**：350 个高频汉字，按使用频率排序后每 25 字划为一个单元，共 **14 个单元**；
难度随单元递进（1~5 单元 ★ 入门、6~10 单元 ★★ 进阶、11~14 单元 ★★★ 高级）。
字段包括 `ch`（汉字）、`pinyin`（拼音）、`word`（组词，作为记忆锚点）、`unit`（单元号）、
`difficulty`（1~3）、`sortNo`（字频序）。由 `gen_common_chars.py` 生成，脚本内置
「无重复 / 数量精确 350」断言，改完重新运行即可。

**考研词库说明**：基于考研英语大纲词汇表，融合开源词典 ECDICT 扩充释义，字段包括
`word`（单词）、`phonetic`（国际音标）、`translation`（完整释义，含词性/多义项）、
`root`（词根词缀记忆提示）、`freq`（词频）。按每 25 词划分为 **216 个单元**。

- 服务首次启动且库为空时自动导入（`typing.content.seed-on-start=true`）；
- 想扩充题库：直接编辑 JSON 后删除对应 H2 库文件重启，或等待后续管理接口；
- 词库按每 25 词自动划分单元（`typing.content.words-per-unit`）。

## 八、等级评定标准

| 等级 | 代码 / 词汇（WPM） | 中文文章 / 常用字（CPM） |
|------|------|------|
| S | WPM ≥ 80 且正确率 ≥ 98% | CPM ≥ 100 且正确率 ≥ 98% |
| A | WPM ≥ 60 且正确率 ≥ 95% | CPM ≥ 70 且正确率 ≥ 95% |
| B | WPM ≥ 40 且正确率 ≥ 90% | CPM ≥ 45 且正确率 ≥ 90% |
| C | WPM ≥ 40 或正确率 ≥ 80% | CPM ≥ 30 或正确率 ≥ 80% |
| D | 正确率 < 80% | 正确率 < 80% |

WPM = 字符数 ÷ 5 ÷ 分钟数（国际通用折算）；中文按 **CPM（字/分）**评定——汉字一字一意，
且正常中文打字速度（普通用户 40~60 字/分，熟练 80~120）远低于同数值的英文 WPM，
故单列标准。打字页实时统计与成绩卡会随模式切换显示 WPM 或 CPM（中文文章与常用字均为 CPM），
历史记录、错题本与排行榜同样按行类型选择对应指标，中文类榜单以 CPM 排名。
