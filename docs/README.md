# BBS 论坛 — 项目文档

> Web 程序设计大作业 · Spring Boot + MyBatis + Thymeleaf  
> 文档版本 v5.1 · 2026-06-09（全量代码审查 + 个人资料维护补全）

---

## 目录结构

```
docs/
├── README.md                 ← 总导航（你在这里）
├── 项目/
│   └── 分工方案.md           模块划分、完成度、工作量、交付清单
├── 设计/
│   ├── 需求分析.md           功能与非功能需求
│   ├── 数据库设计.md         ER 与表结构说明
│   └── 系统架构设计.md       分层架构、目录、权限流
├── 模块/
│   ├── A-用户与权限.md       登录、封禁、申诉、个人资料
│   ├── B-板块与内容.md       板块、发帖、审核、板块封禁
│   ├── C-回复与互动.md       回复、通知、点赞
│   ├── D-积分与奖励.md       签到、流水、商城、仓库、等级
│   ├── E-搜索与推荐.md       搜索、热门推荐
│   └── F-管理后台.md         管理员后台、申诉审核
└── 数据库/
    ├── 完整建表-最新版.sql   ★ 新环境一键建库（含积分+仓库+等级）
    ├── 迁移/                 旧库增量升级（06~26）
    ├── 测试数据/             演示/分页测试数据
    └── 归档/                 早期脚本
```

---

## 全量代码审查结论（2026-06-09）

基于 `src/main/java`（**138** 个 Java 文件）、**39** 个 Thymeleaf 模板、**5** 个业务 JS 文件、**21** 个 Mapper 的逐模块核对：

| 维度 | 结论 |
|------|------|
| **整体完成度** | **~93–94%**，六模块均有可演示的端到端闭环 |
| **可答辩演示** | ✅ 注册维护资料、登录发帖审核、双层封禁申诉、互动通知、积分商城、搜索推荐、管理后台 |
| **主要缺口** | 密码未哈希、无业务自动化测试、无 Swagger、搜索为 LIKE 非全文索引、`board_moderators` 表未接入 |
| **架构亮点** | 双层治理（ADMIN + BOARD_OWNER）、门面式 Service 拆分、申诉/通知体系完整 |
| **v5.1 新增** | 注册 + 个人中心完整维护邮箱/手机/工作性质/工作地点/联系方式（`UserMapper.updateProfileDetails`） |

### 各模块完成度

| 模块 | 完成度 | 工作量占比 | 质量评分 | 状态摘要 | 主要缺口 |
|------|--------|------------|----------|----------|----------|
| A 用户与权限 | **~98%** | 18% | **93** | 注册登录、资料维护、双层封禁申诉、CSRF、操作日志 | 明文密码；无自动化测试 |
| B 板块与内容 | **~92%** | 22% | **91** | 富文本发帖、审核、悬赏、板块主治理、版主任命通知 | `board_moderators` 未用；管理员不能删帖（设计如此） |
| C 回复与互动 | **~93%** | 23% | **89** | 楼中楼、@提及、点赞收藏、通知轮询 | 仅轮询无 WebSocket；`reply.js` 体量大 |
| D 积分与奖励 | **~88%** | 20% | **87** | 签到流水商城仓库、等级经验、头像框徽章 | 经验规则硬编码；无管理员调经验 UI |
| E 搜索推荐 | **~87%** | 6% | **79** | LIKE 搜索、首页/本板热门 | 无 ES/全文索引/搜索历史/热词云 |
| F 管理后台 | **~90%** | 11% | **84** | 大屏、用户/板块/申诉/积分规则/日志 | 无 Swagger；管理员无删帖权（设计如此） |

**模块质量排名（高→低）**：A > B > C > D > F > E

---

## 快速开始

### 全新部署

```bash
mysql -u root -p < docs/数据库/完整建表-最新版.sql
mysql -u root -p < docs/数据库/测试数据/论坛种子数据.sql   # 可选
```

### 旧库升级（按编号补跑缺失脚本）

| 脚本 | 内容 |
|------|------|
| `18-封禁申诉.sql` | 全站封禁申诉 `ban_appeals` |
| `19-板块封禁.sql` | 板块封禁 `board_bans` + `board_ban_appeals` |
| `20-通知类型字段加长.sql` | `notifications.type` → VARCHAR(40) |
| `21-积分系统.sql` | 积分规则/流水/签到/商城 |
| `22-修复积分中文.sql` | 修复规则/商品中文乱码 |
| `23-奖励仓库与头像框.sql` | `user_rewards`、`users.avatar_frame`、头像框商品 |
| `24-补全仓库与纪念徽章.sql` | 历史兑换补入库、`users.display_badge` |
| `25-回复积分每日一次.sql` | 更新回复积分规则说明 |
| `26-用户等级经验.sql` | 用户等级/经验字段与 `experience_records` 流水表 |

> 若已执行 `完整建表-最新版.sql`（v5.0+），则无需再跑 06~26。

### 测试账号（以当前 `bbs_db` 数据为准）

| 账号 | 密码 | 角色 | 说明 |
|------|------|------|------|
| `admin` | `admin123` | 总管理员 | 用户/板块/申诉/积分规则/数据大屏 |
| `board_owner_java` | `admin123` | 板块主 | Java技术（board_id=1） |
| `board_owner_web` | `admin123` | 板块主 | Web前端（board_id=2） |
| `board_owner_cpp` | `admin123` | 板块主 | c++（board_id=5） |
| `user_test1` | `123456` | 板块主 | **生活杂谈**（board_id=3）板块主 |
| `user_test2` | `123456` | 普通用户 | 互动/积分/封禁测试 |
| `user_test3` | `123456` | 普通用户 | 互动/积分/签到测试 |
| `board_owner_life` | `admin123` | 普通用户 | 历史种子发帖账号，**非**生活杂谈板块主 |

> 生活杂谈板块主当前绑定为 `user_test1`；`board_owner_life` 角色为 `USER`，无法进入 `/board-owner/**`。

---

## 已实现核心功能速览

| 领域 | 功能 |
|------|------|
| 注册与资料 | 注册填写邮箱/手机/工作性质/工作地点/联系方式；个人中心查看与编辑（`POST /profile/update`） |
| 全站封禁 | 管理员封禁 → 只读浏览 + 写操作拦截 → `/appeal` 申诉 → `/admin/appeals` 审核 |
| 板块封禁 | 板块主封禁 → 仅本板块禁互动 → `/board-ban-appeal/{id}` 申诉 → `/board-owner/bans` 审核 |
| 双层治理 | ADMIN 管人/板块；BOARD_OWNER 管本板内容与封禁 |
| 内容审核 | 普通用户发帖待审；板块主审核队列 + 待办角标 |
| 版主任命通知 | 新建/更换板块主时，新任与前任版主均收到消息（`BOARD_OWNER_APPOINTED` / `REMOVED`） |
| 互动 | 楼中楼、@提及、点赞收藏、回复点赞、悬赏采纳、消息通知 |
| 积分 | 签到、流水、排行榜、商城；`PointService` 统一入账 |
| 等级经验 | 签到/发帖/回复/点赞获经验，个人中心等级进度条（独立于积分） |
| 奖励 | 兑换入库、装备头像框/纪念徽章，全站展示；隐藏徽章不再被自动重新展示 |
| 前台 UI | 粉蓝主题；积分中心与子页（商城/仓库/流水/排行）统一布局 |

---

## 代码规模（截至 v5.1 审查）

| 类别 | 数量 |
|------|------|
| Java 源文件 | 138 |
| 页面模板 | 39 |
| 业务 JS | 5（`reply.js` / `interaction.js` / `notification-poll.js` / `ban-guard.js` / `board-ban-appeal.js`） |
| Controller | 25（含 `controller/admin/` 子包 5 个） |
| Service | 28（含 `post/`、`point/`、`notification/` 子包） |
| Entity | 20 |
| Mapper | 21 |
| 业务自动化测试 | 1（仅 `contextLoads`） |

**可归属代码量估算**（Java + HTML + JS）：约 **13,000 行**

---

## 阅读路线

| 目的 | 文档 |
|------|------|
| 分工与完成度 | [项目/分工方案.md](项目/分工方案.md) |
| 答辩讲架构 | [设计/系统架构设计.md](设计/系统架构设计.md) |
| 答辩讲数据库 | [设计/数据库设计.md](设计/数据库设计.md) |
| 模块开发与测试 | [模块/](模块/) |
| 建库 / 迁移 | [数据库/](数据库/) |

---

## 代码分层（v4/v5 重构后）

```
controller/          薄控制器（admin 拆至 controller/admin/）
service/             业务门面 + 子服务
  ├── post/          PostAuditService / PostBountyService / PostQueryService
  ├── point/         PointLedgerService / SignInService / ShopService
  └── notification/  NotificationWriter + 分场景 Sender + QueryService
support/             无状态工具（LevelCalculator、PostDetailViewHelper、AdminPageHelper 等）
common/              通用模型（PageResult、Result、规则编码枚举）
dto/                 视图数据传输（LevelProgress、SignInDashboard 等）
mapper/              MyBatis 数据访问
config/              拦截器、ModelAdvice（委托 DashboardService）
```

前端模板：`templates/layouts` · `site` · `admin` · `board-owner`
