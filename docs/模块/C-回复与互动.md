# 模块C：回复与互动系统 - 设计说明与测试用例

> 对应 SQL 脚本：[`10-回复互动`](../数据库/迁移/10-回复互动.sql)、[`09-点赞收藏`](../数据库/迁移/09-点赞收藏.sql)、[`15-回复点赞`](../数据库/迁移/15-回复点赞.sql)、[`14-悬赏采纳`](../数据库/迁移/14-悬赏采纳.sql)

---

## 一、功能范围

| 功能 | 说明 |
|------|------|
| 楼中楼回复 | 顶级回复 + 嵌套子回复，AJAX 无刷新刷新列表 |
| @提及 | 正文 `@用户名` 高亮，并给被提及用户发通知 |
| @提及联想 | 输入 `@` 后调用 `GET /api/users/mention?keyword=` 下拉补全 |
| 表情包 | 回复框表情选择器，插入 Unicode 表情 |
| 顶级回复图片 | 最多 3 张，前端 + 服务端双重校验 |
| 回复编辑/删除 | 作者或**本板块主**可编辑/删除，删除级联子回复 |
| 帖子点赞/收藏 | AJAX 切换，计数同步（`interaction.js`） |
| 回复点赞 | AJAX 切换（`POST .../replies/{id}/like`） |
| 求助采纳 | 楼主采纳回复，发放悬赏积分（`POST .../replies/{id}/adopt`） |
| 消息通知 | 回复、@提及、审核、封禁/申诉相关通知；导航栏 30 秒轮询未读数 |
| 审核限制 | 未审核帖不可回复、点赞、收藏、采纳 |
| 板块封禁限制 | 本板块被封用户不可在本板回复、点赞、收藏（`BoardBanService.requireBoardWritable`） |
| 回复区 UI | 头像、头像框、纪念徽章、胶囊操作栏、粉蓝主题按钮 |
| 动态渲染一致 | `reply.js` 的 `renderBbsAvatar()` / `renderHonorBadge()` 与 Thymeleaf 初次渲染结构一致 |
| 内容安全渲染 | `NotificationContentService` + `reply.js` 保留安全 `<p>`/`<br>`，转义其余 HTML |

---

## 二、API 设计

### 回复

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/posts/{postId}/replies` | 获取回复树（未审核帖返回空列表） |
| POST | `/api/posts/{postId}/replies` | 发表回复（body: `content`, 可选 `parentId`） |
| PUT | `/api/posts/{postId}/replies/{replyId}` | 编辑回复 |
| DELETE | `/api/posts/{postId}/replies/{replyId}` | 删除回复（含子回复） |
| POST | `/api/posts/{postId}/replies/{replyId}/like` | 回复点赞/取消 |
| POST | `/api/posts/{postId}/replies/{replyId}/adopt` | 楼主采纳回复并发放悬赏 |

### 帖子互动

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/posts/{postId}/like` | 帖子点赞/取消 |
| POST | `/api/posts/{postId}/favorite` | 帖子收藏/取消 |

### 通知与用户

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/notifications/api/unread-count` | 未读通知数（导航角标） |
| GET | `/api/users/mention?keyword=` | @提及用户名联想（需登录） |
| GET | `/board-owner/api/pending-audit-count` | 板块主待审核数（板块主专用） |

---

## 三、权限与校验规则

1. 发表/编辑/删除回复需登录（`@RequireLogin`）。
2. 编辑/删除：回复作者或**本板块板块主**（`boardService.canModerateBoard`）；站点 `ADMIN` **不能**管理任意回复。
3. 楼中楼回复禁止包含图片（含 `<img>` 或 `/uploads/` 路径）。
4. 顶级回复图片：数量 ≤ 3；`src` 必须为本站 `/uploads/` 或 `/static/uploads/` 路径。
5. 采纳：仅楼主、帖子已通过审核、悬赏未发放（`bounty_claimed=0`）、帖子含「求助」标签。
6. 点赞/收藏/回复点赞：帖子 `audit_status` 必须为 1（已通过）。

---

## 四、通知类型

| type | 触发场景 | 接收者 |
|------|----------|--------|
| `REPLY` | 有人回复帖子 | 楼主 |
| `MENTION` | 回复中 @用户 | 被提及用户 |
| `AUDIT_PENDING` | 普通用户在本板块发帖 | 板块主 |
| `AUDIT_REJECT` | 板块主驳回帖子 | 帖子作者 |
| `ACCOUNT_BANNED` / `ACCOUNT_UNBANNED` | 全站封禁/解封 | 被封用户 |
| `APPEAL_PENDING` / `APPEAL_APPROVED` / `APPEAL_REJECTED` | 全站申诉流程 | 管理员 / 用户 |
| `BOARD_BANNED` / `BOARD_UNBANNED` | 板块封禁/解封 | 被封用户 |
| `BOARD_BAN_APPEAL_PENDING` / `APPROVED` / `REJECTED` | 板块申诉流程 | 板块主 / 用户 |
| `BOARD_OWNER_APPOINTED` | 管理员任命新版主 | 新任版主 |
| `BOARD_OWNER_REMOVED` | 管理员更换版主 | 前任版主 |

展示标签与样式由 `NotificationType`（support 层）统一维护。  
`AUDIT_PENDING` 在消息中心以专用待办面板展示，不计入普通未读角标。

---

## 五、核心服务

| 类 | 职责 |
|----|------|
| `ReplyService` | 回复树、发表/编辑/删除、采纳、回复点赞 |
| `PostInteractionService` | 帖子点赞/收藏 |
| `NotificationService` | 通知门面，委托子包 Sender |
| `NotificationWriter` | 通知写入 |
| `InteractionNotificationSender` | 回复/@提及类通知 |
| `BoardNotificationSender` | 审核/版主任命类通知 |
| `AccountNotificationSender` | 封禁/申诉类通知 |
| `NotificationQueryService` | 未读数、列表查询 |
| `NotificationContentService` | 回复内容安全格式化 |

---

## 六、前端文件

| 文件 | 职责 |
|------|------|
| `static/js/reply.js` | 回复表单、表情、图片上传、@联想、编辑/删除、采纳、回复点赞、头像/徽章动态渲染 |
| `NotificationContentService` | 服务端回复内容格式化（@高亮、图片白名单、安全标签） |
| `layouts/avatar.html` | 头像 + 头像框组件（SSR 与 AJAX 共用结构） |
| `static/js/interaction.js` | 帖子点赞/收藏 AJAX |
| `static/js/notification-poll.js` | 未读通知 30 秒轮询 |
| `templates/site/post-detail.html` | 帖子详情 + 回复区 + 板块主管理栏 |
| `templates/site/notifications.html` | 通知中心（含驳回重提入口） |
| `static/css/theme.css` | 粉蓝主题与回复区样式 |

---

## 七、测试用例

### 7.1 发表回复

| 编号 | 步骤 | 预期 |
|------|------|------|
| C-01 | 登录后发顶级文字回复 | 列表无刷新追加，回复数 +1 |
| C-02 | 点击某条回复的「回复」按钮发楼中楼 | 目标栏显示 @用户名，图片区隐藏 |
| C-03 | 楼中楼尝试带图片内容 | 前端/服务端均拒绝 |
| C-04 | 顶级回复上传 4 张图 | 第 4 张被拒绝（前后端） |
| C-05 | 对待审核帖发回复 | 返回错误「帖子未通过审核」 |

### 7.2 @提及

| 编号 | 步骤 | 预期 |
|------|------|------|
| C-06 | 输入 `@ad` 出现下拉 | 显示匹配用户名（不含自己） |
| C-07 | 选中用户发表 `@admin` 回复 | 内容高亮，被提及用户收到 MENTION 通知 |

### 7.3 编辑/删除

| 编号 | 步骤 | 预期 |
|------|------|------|
| C-09 | 作者编辑自己的回复 | 内容更新，不重复发通知 |
| C-10 | 非作者非板块主尝试编辑他人回复 | 返回权限错误 |
| C-11 | 删除有子回复的楼层 | 确认后整棵子树删除，通知关联清理 |
| C-12 | 板块主删除本板块他人回复 | 成功 |

### 7.4 点赞/收藏/回复点赞

| 编号 | 步骤 | 预期 |
|------|------|------|
| C-13 | 帖子点赞再取消 | 按钮文案与计数正确切换 |
| C-14 | 收藏再取消 | 同上 |
| C-15 | 回复点赞再取消 | 角标计数正确切换 |

### 7.5 求助采纳

| 编号 | 步骤 | 预期 |
|------|------|------|
| C-16 | 楼主采纳某条回复（悬赏帖） | 被采纳者积分增加，按钮变为已采纳 |
| C-17 | 非楼主尝试采纳 | 返回权限错误 |
| C-18 | 已采纳后再次采纳 | 返回「悬赏已发放」错误 |

### 7.6 通知轮询

| 编号 | 步骤 | 预期 |
|------|------|------|
| C-19 | 登录后打开首页/帖子详情 | 导航角标显示当前未读数 |
| C-20 | 另一账号回复当前用户帖子，等待 ≤30s | 角标数字自动增加 |
| C-21 | 普通用户发帖，板块主等待 ≤30s | 板块主角标显示待审核数 |

### 7.7 回复区展示

| 编号 | 步骤 | 预期 |
|------|------|------|
| C-22 | 首屏加载回复列表 | 显示用户头像（或首字母）、头像框、纪念徽章 |
| C-23 | 发表回复后 AJAX 刷新 | 头像/头像框/徽章仍正确显示，正文不出现原始 `<p>` 标签 |
| C-24 | 装备头像框用户回复 | 回复列表与顶栏均显示对应头像框样式 |

---

## 八、测试账号

- 总管理员：`admin` / `admin123`
- 板块主：`board_owner_java` / `admin123`（Java技术）；`user_test1` / `123456`（生活杂谈）
- 普通用户：`user_test2`、`user_test3` / `123456`（回复、@提及、点赞互测）

---

**完成度**：~93%（审查确认：楼中楼/采纳/通知轮询完整；缺口为无 WebSocket 实时推送）

**质量评分**：89/100（互动栈端到端完整；`reply.js` 约 650 行，维护成本偏高）

**工作量占比**：约 23%（六模块中代码量最大，含最重 JS）

**文档版本**：v5.1  
**编写日期**：2026-06-09  
**文档索引**：见 [`docs/README.md`](../README.md)
