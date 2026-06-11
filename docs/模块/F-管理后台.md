# 模块F：管理后台与数据可视化 - 设计说明与测试用例

> 数据库：[`数据库/完整建表-最新版.sql`](../数据库/完整建表-最新版.sql)（全新部署）  
> 旧库升级：[`13-审核状态`](../数据库/迁移/13-审核状态.sql)、[`16-板块主绑定`](../数据库/迁移/16-板块主绑定.sql)、[`17-板块主角色`](../数据库/迁移/17-板块主角色.sql)  
> 内容审核已下放至板块主，见 [`B-板块与内容.md`](B-板块与内容.md) 与 `BoardOwnerController`

---

## 一、双层治理模型

本系统采用 **总管理员 + 板块主** 双层治理，职责分离：

| 角色 | 后台入口 | 职责 |
|------|----------|------|
| 总管理员 `ADMIN` | `/admin/**` | 用户治理、板块 CRUD、任命板块主、帖子只读浏览、操作日志、数据大屏 |
| 板块主 `BOARD_OWNER` | `/board-owner/**` | 本板块审核、封禁/申诉、置顶/加精/删帖、本板块回复管理 |

> 原 `admin/audit.html` 已删除；审核功能在 `board-owner/audit.html`。

---

## 二、总管理员功能范围

| 功能 | 说明 |
|------|------|
| 数据概览 | 用户/帖子/今日登录统计 + ECharts 真实数据 |
| 用户管理 | 分页 + 关键词/角色/状态筛选，封禁、改积分（`UserAdminService`） |
| 全站申诉审核 | `/admin/appeals`，侧栏待办角标 |
| 帖子浏览 | 分页 + 标题/板块/审核状态筛选，**只读**（无置顶/加精/删除） |
| 板块管理 | CRUD + 任命/更换板块主，有帖子时禁止删除；任命/更换时发送版主消息通知 |
| 操作日志 | 分页 + 关键词/类型/表名筛选 |
| 积分规则 | `/admin/point-rules` 配置各场景分值与开关 |
| 商城商品 | `/admin/shop` 商品增删改、上下架 |
| 后台布局复用 | `layouts/admin-layout.html` 统一侧栏与分页 |
| 系统监控 | Spring Boot Actuator（`/actuator/health`） |

---

## 三、板块主功能范围（F 模块关联部分）

| 功能 | 说明 |
|------|------|
| 审核队列 | `/board-owner/audit` 本板块待审帖分页列表 |
| 审核操作 | 通过/驳回，写入操作日志，发送通知 |
| 帖子管理 | 详情页置顶/加精/删帖（`PostModerationController`） |
| 待审角标 | `/board-owner/api/pending-audit-count` + 导航轮询 |
| 板块封禁管理 | `/board-owner/bans` 封禁/解封 + 板块申诉审核 |
| 板块申诉待办 | 消息中心面板 + 侧栏角标（`pendingBoardBanAppealCount`） |

---

## 四、帖子审核流程

```
普通用户发帖 → audit_status=0（待审核）
             → 通知板块主 AUDIT_PENDING
             → 板块主在 /board-owner/audit 审核
             → 通过(1)：板块列表/首页可见
             → 驳回(2)：通知作者 AUDIT_REJECT，悬赏退还，清理回复/点赞等

板块主/管理员在本板块发帖 → audit_status=1（直接通过）

作者收到驳回通知 → 通知中心「修改并重新提交」→ 编辑页 → audit_status 重置为 0
```

---

## 五、后台路由

### 总管理员 `/admin/**`

| 路径 | 说明 |
|------|------|
| GET `/admin` | 数据概览 + ECharts |
| GET `/admin/users` | 用户列表（`keyword`,`role`,`status`,`page`） |
| POST `/admin/users/{id}/toggle` | 封禁/解封用户（`UserAdminService`） |
| POST `/admin/users/{id}/points` | 修改用户积分 |
| GET `/admin/appeals` | 全站封禁申诉审核队列 |
| POST `/admin/appeals/{id}/approve` | 通过申诉并解封 |
| POST `/admin/appeals/{id}/reject` | 驳回申诉 |
| GET `/admin/posts` | 帖子只读浏览（`keyword`,`boardId`,`auditStatus`,`page`） |
| GET `/admin/logs` | 操作日志（`keyword`,`operationType`,`tableName`,`page`） |
| GET `/admin/boards` | 板块管理 |
| POST `/admin/boards` | 创建板块（需 `ownerUsername`） |
| POST `/admin/boards/{id}/update` | 更新板块 + 更换板块主 |
| POST `/admin/boards/{id}/delete` | 删除板块（无帖子时） |
| GET `/admin/point-rules` | 积分规则列表与编辑 |
| POST `/admin/point-rules/{id}` | 更新规则分值/开关 |
| GET `/admin/shop` | 商城商品管理 |
| POST `/admin/shop` | 新增/编辑商品 |
| GET `/actuator/health` | 应用健康检查 |

### 板块主 `/board-owner/**`

| 路径 | 说明 |
|------|------|
| GET `/board-owner/audit` | 待审核队列 |
| POST `/board-owner/posts/{id}/approve` | 审核通过 |
| POST `/board-owner/posts/{id}/reject` | 审核驳回 |
| GET `/board-owner/api/pending-audit-count` | 待审核数量 API |
| GET `/board-owner/bans` | 板块封禁列表 + 申诉审核 |
| POST `/board-owner/bans` | 封禁用户 |
| POST `/board-owner/bans/{userId}/unban` | 解封 |
| POST `/board-owner/ban-appeals/{id}/approve` | 通过板块申诉 |
| POST `/board-owner/ban-appeals/{id}/reject` | 驳回板块申诉 |

### 帖子管理（详情页，板块主）

| 路径 | 说明 |
|------|------|
| POST `/posts/{id}/moderate/top` | 置顶/取消置顶 |
| POST `/posts/{id}/moderate/essence` | 加精/取消加精 |
| POST `/posts/{id}/moderate/delete` | 删除帖子 |

---

## 六、操作日志记录范围

| 操作者 | 记录内容 |
|--------|----------|
| 管理员 | 封禁/解封、改积分、板块增删改、全站申诉审核 |
| 板块主 | 审核通过/驳回、板块封禁/解封、板块申诉审核、置顶/加精/删帖 |
| 用户 | 登录/失败、发帖、回复、编辑等（见各模块） |

日志筛选类型：`INSERT` / `UPDATE` / `DELETE` / `LOGIN` / `LOGIN_FAIL`（`admin/logs.html` 下拉已支持）

---

## 七、测试用例

### 7.1 总管理员

| 编号 | 步骤 | 预期 |
|------|------|------|
| F-01 | 非管理员访问 `/admin` | 被拒绝或重定向 |
| F-02 | 管理员打开数据概览 | 统计数字与 ECharts 有数据 |
| F-03 | 用户列表搜索 `admin` | 仅显示匹配用户，分页正常 |
| F-04 | 封禁普通用户 | 状态变「封禁」，日志有记录 |
| F-05 | 帖子浏览按板块筛选 | 仅显示该板块帖子，无管理按钮 |
| F-06 | 操作日志按 DELETE 筛选 | 仅显示删除类日志 |
| F-07 | 5 个后台页侧栏一致 | 数据概览/用户/帖子浏览/板块/日志，**无「内容审核」入口** |
| F-08 | 访问 `/actuator/health` | 返回 UP 状态 JSON |
| F-09 | 创建板块不填板块主 | 操作失败并提示 |
| F-10 | 创建板块并任命 `board_owner_java` | 成功，该用户角色变为 BOARD_OWNER，收到版主任命通知 |
| F-17 | 更换某板块版主为另一用户 | 新任与前任均收到对应通知 |
| F-18 | 仅修改板块名称不改版主 | 不重复发送版主通知 |

### 7.2 板块主审核

| 编号 | 步骤 | 预期 |
|------|------|------|
| F-11 | 普通用户发帖 | 提示待审核，板块列表不显示 |
| F-12 | 板块主审核通过 | 帖子在板块可见，待审核数 -1 |
| F-13 | 板块主驳回帖子 | 作者收到驳回通知，可编辑重提 |
| F-14 | 作者在通知中心点击「修改并重新提交」 | 进入编辑页，提交后变待审核，板块主收到审核提醒 |
| F-15 | 板块主在详情页置顶/加精 | 操作成功，日志有「板块主置顶/加精」记录 |
| F-16 | 普通用户访问 `/admin/audit` | 404（路由不存在，审核在 `/board-owner/audit`） |

---

## 八、部署注意

1. **全新环境**：执行 [`数据库/完整建表-最新版.sql`](../数据库/完整建表-最新版.sql)
2. **旧库升级**（按顺序，详见 [`docs/README.md`](../README.md)）：
   - [`13-审核状态.sql`](../数据库/迁移/13-审核状态.sql)
   - [`14-悬赏采纳.sql`](../数据库/迁移/14-悬赏采纳.sql)
   - [`15-回复点赞.sql`](../数据库/迁移/15-回复点赞.sql)
   - [`16-板块主绑定.sql`](../数据库/迁移/16-板块主绑定.sql)
   - [`17-板块主角色.sql`](../数据库/迁移/17-板块主角色.sql)
   - [`18-封禁申诉.sql`](../数据库/迁移/18-封禁申诉.sql)
   - [`19-板块封禁.sql`](../数据库/迁移/19-板块封禁.sql)
   - [`20-通知类型字段加长.sql`](../数据库/迁移/20-通知类型字段加长.sql)
   - [`21-积分系统.sql`](../数据库/迁移/21-积分系统.sql) ~ [`26-用户等级经验.sql`](../数据库/迁移/26-用户等级经验.sql)

---

**完成度**：~90%（审查确认：治理/大屏/申诉/积分管理完整；缺口为无 Swagger、管理员无删帖权）

**质量评分**：84/100（双层治理展示效果好；独特代码量偏少，高度依赖 A/B/D）

**工作量占比**：约 11%（9 个后台模板 + ECharts 大屏）

### 管理员控制器拆分（v4 重构）

| 类 | 职责 |
|----|------|
| `AdminController` | 数据概览首页 |
| `AdminUserController` | 用户管理、封禁、改积分 |
| `AdminBoardController` | 板块 CRUD、任命板块主 |
| `AdminAppealController` | 全站申诉审核 |
| `AdminPostController` | 帖子只读浏览 |
| `AdminLogController` | 操作日志 |
| `AdminPointController` | 积分规则与商城商品 |

**文档版本**：v5.1  
**编写日期**：2026-06-09  
**文档索引**：见 [`docs/README.md`](../README.md)
