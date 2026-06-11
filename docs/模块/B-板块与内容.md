# 模块B：板块与内容管理 - 设计说明与测试用例

> 对应建表脚本：[`数据库/完整建表-最新版.sql`](../数据库/完整建表-最新版.sql)  
> 增量迁移：[`13-审核状态`](../数据库/迁移/13-审核状态.sql)、[`14-悬赏采纳`](../数据库/迁移/14-悬赏采纳.sql)、[`16-板块主绑定`](../数据库/迁移/16-板块主绑定.sql)、[`17-板块主角色`](../数据库/迁移/17-板块主角色.sql)

---

## 一、功能范围

| 功能 | 说明 |
|------|------|
| 板块展示 | 侧栏动态板块列表 + 粉蓝渐变字母徽标（`BoardModelAdvice` + `layouts/sidebar.html`） |
| 发帖 | WangEditor 5 富文本 + 本地上传图片 |
| 帖子标签 | 求助、分享、讨论、公告、技术（`FIND_IN_SET` 筛选） |
| 悬赏积分 | 仅含「求助」标签可设悬赏；发帖预扣积分；楼主采纳后发放；驳回/删帖退还 |
| 分页 | 板块帖子列表复用 `layouts/sidebar :: pagination`（自研 `PageResult`） |
| 内容安全 | 正文 `HtmlSanitizeService.sanitize()`；标题 `sanitizePlainText()` |
| 审核流程 | 普通用户 `audit_status=0`；板块主/管理员在本板块发帖自动通过 |
| 板块主审核 | `/board-owner/audit` 通过/驳回，通知作者 |
| 帖子管理 | 板块主在详情页置顶/加精/删帖（`PostModerationController`） |
| 帖子编辑 | 仅作者可编辑；驳回帖可重提；板块主审核预览不可编辑 |
| 板块后台 | `/admin/boards` 增删改 + 任命板块主，有帖子时禁止删除 |
| 版主任命通知 | 新建板块通知新任版主；更换版主时通知新任与前任（`BoardService` → `NotificationService`） |
| 互动限制 | 未审核帖（`audit_status≠1`）不可回复、点赞、收藏 |
| 板块封禁 | 板块主 `/board-owner/bans` 封禁用户；仅本板块禁发帖/回复/点赞/收藏（`BoardBanService`） |
| 板块申诉 | 用户 `/board-ban-appeal/{boardId}`；板块主同页审核 |

---

## 二、审核状态

| `audit_status` | 含义 | 可见性 |
|----------------|------|--------|
| 0 | 待审核 | 仅作者、本板块主可查看 |
| 1 | 已通过 | 板块列表/首页公开展示 |
| 2 | 已驳回 | 仅作者、本板块主可查看；作者可编辑重提 |

---

## 三、发帖 PRG 流程

```
POST /boards/{id}/posts
  ├─ 悬赏积分不足 → flash error → 回发帖页
  ├─ 板块主或管理员在本板块发帖 → autoApprove=true → redirect:/posts/{id}
  └─ 普通用户 → autoApprove=false
        → 通知板块主 AUDIT_PENDING
        → redirect:/boards/{id} +「等待板块主审核」提示
```

---

## 四、悬赏积分流程

```
发帖（含「求助」标签 + reward_points > 0）
  → 校验楼主积分充足 → 预扣积分 → bounty_claimed=0

楼主在详情页「采纳」某条回复
  → 悬赏发放给被采纳者 → bounty_claimed=1 → replies.is_adopted=1

板块主驳回 / 删帖（悬赏未发放）
  → 退还积分给楼主
```

---

## 五、核心类与路由

| 路径/类 | 说明 |
|---------|------|
| `BoardController` | 板块列表、发帖、标签筛选 |
| `PostController` | 帖子详情、编辑、驳回重提 |
| `BoardOwnerController` | `/board-owner/audit`、审核通过/驳回 |
| `PostModerationController` | `/posts/{id}/moderate/top\|essence\|delete` |
| `PostService` | 发帖/编辑门面，委托 `PostAuditService` / `PostBountyService` / `PostQueryService` |
| `PostAuditService` | 审核通过/驳回、关联清理 |
| `PostBountyService` | 悬赏预扣/退还/发放 |
| `PostQueryService` | 帖子列表/详情查询 |
| `BoardService` | 板块 CRUD、任命板块主、`canModerateBoard` |
| `HtmlSanitizeService` | 富文本消毒 + 标题纯文本消毒 |
| `UploadPathResolver` | 上传目录统一到项目根 `uploads/` |

### 板块主审核路由

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/board-owner/audit` | 本板块待审核队列（分页） |
| POST | `/board-owner/posts/{id}/approve` | 审核通过 |
| POST | `/board-owner/posts/{id}/reject` | 审核驳回（清理回复/点赞等，退还悬赏） |
| GET | `/board-owner/api/pending-audit-count` | 待审核数量（轮询角标） |

### 帖子管理路由（详情页，仅板块主）

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/posts/{id}/moderate/top` | 置顶/取消置顶 |
| POST | `/posts/{id}/moderate/essence` | 加精/取消加精 |
| POST | `/posts/{id}/moderate/delete` | 删除帖子 |

---

## 六、前端与片段

| 文件 | 职责 |
|------|------|
| `templates/site/board.html` | 板块 Hero 头部、标签筛选、本板热门、帖子卡片列表 |
| `templates/site/post-new.html` | WangEditor 发帖表单（含悬赏字段） |
| `templates/site/post-edit.html` | 帖子编辑（含驳回重提） |
| `templates/site/post-detail.html` | 帖子详情（作者区、互动栏、回复区） |
| `templates/board-owner/audit.html` | 板块主审核工作台 |
| `templates/layouts/sidebar.html` | `board-links`、`tag-filter`、`pagination` |
| `templates/layouts/breadcrumb.html` | 板块/帖子三级胶囊面包屑 |
| `templates/layouts/hot-posts.html` | 本板热门卡片网格（搜索无结果页复用） |
| `templates/layouts/avatar.html` | 通用头像 + 头像框组件 |
| `templates/layouts/user-badges.html` | 版主/楼主/纪念徽章 |
| `support/PostPreview.java` | 板块列表帖子摘要（去 HTML 标签） |
| `static/css/theme.css` | 粉蓝全站主题 + 板块页/详情页样式 |

---

## 七、测试用例

| 编号 | 步骤 | 预期 |
|------|------|------|
| B-01 | 打开某板块首页 | 显示帖子列表与侧栏板块（含字母徽标） |
| B-02 | 选择「技术」标签筛选 | URL 带 `tag=技术`，列表仅显示含该标签帖子 |
| B-03 | 帖子超过一页 | 分页组件显示上一页/下一页，总数正确 |
| B-04 | 普通用户正常发帖 | 回板块页，提示待审核，列表不显示该帖 |
| B-05 | 板块主在本板块发帖 | 直接跳转帖子详情，板块立即可见 |
| B-06 | 标题输入 `<script>alert(1)</script>` | 入库标题为纯文本，无脚本 |
| B-07 | 正文插入外链图片 | 消毒后仅保留本站 `/uploads/` 图片 |
| B-08 | 作者编辑自己的帖子 | 保存成功，内容更新 |
| B-09 | 管理员删除板块（仍有帖子） | 操作失败并提示 |
| B-10 | 板块主在 `/board-owner/audit` 通过待审帖 | 帖子在板块可见，作者无驳回通知 |
| B-11 | 板块主驳回待审帖 | 作者收到 `AUDIT_REJECT` 通知，悬赏退还 |
| B-12 | 板块主在详情页置顶帖子 | 板块列表该帖置顶显示 |
| B-13 | 普通用户发求助帖设 50 分悬赏 | 楼主积分 -50，详情显示悬赏信息 |
| B-14 | 待审核帖尝试回复/点赞 | 操作被拒绝 |
| B-15 | 板块主封禁用户后在本板块发帖 | 写操作被拦截，其他板块正常 |
| B-16 | 板块被封用户提交板块申诉 | 板块主待办角标 +1，通过后本板恢复互动 |
| B-17 | 打开板块页 | Hero 头部显示板块名、帖子数、版主；面包屑可返回首页 |
| B-18 | 板块列表帖子 | 显示作者头像、摘要、置顶/精华色条、纪念徽章 |
| B-19 | 打开帖子详情 | 三级面包屑；作者头像+时间+阅读量+板块胶囊 |
| B-20 | 管理员新建板块并任命 `user_test2` 为版主 | `user_test2` 收到 `BOARD_OWNER_APPOINTED` 通知 |
| B-21 | 管理员将板块主从 A 更换为 B | A 收到 `BOARD_OWNER_REMOVED`，B 收到 `BOARD_OWNER_APPOINTED` |

---

**完成度**：~92%（审查确认：审核/悬赏/富文本/版主治理完整；`board_moderators` 表未接入业务）

**质量评分**：91/100（核心内容引擎最扎实；v4 门面拆分清晰）

**工作量占比**：约 22%（六模块中域逻辑最重）

**文档版本**：v5.1  
**编写日期**：2026-06-09  
**文档索引**：见 [`docs/README.md`](../README.md)
