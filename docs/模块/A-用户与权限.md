# 模块A：用户与权限系统 - 设计说明与测试用例

> 对应建表脚本：[`数据库/完整建表-最新版.sql`](../数据库/完整建表-最新版.sql)（`users`、`operation_logs`）  
> 板块主角色迁移：[`数据库/迁移/17-板块主角色.sql`](../数据库/迁移/17-板块主角色.sql)

---

## 一、功能范围

| 功能 | 说明 |
|------|------|
| 注册/登录/退出 | 明文密码校验（本项目范围不引入 BCrypt）；注册可填邮箱、手机、工作性质、工作地点、联系方式 |
| 个人中心 | 头像、简介、修改密码；**基本资料**（邮箱/手机/工作性质/工作地点/联系方式）查看与编辑；我的发帖/收藏/浏览历史、等级进度条与经验流水 |
| 登录拦截 | `@RequireLogin` + `LoginInterceptor`，未登录跳转 `/login` |
| 总管理员权限 | `@RequireAdmin` + `AdminInterceptor`，非 `ADMIN` 禁止访问 `/admin/**` |
| 板块主权限 | `@RequireBoardOwner` + `BoardOwnerInterceptor`，非 `BOARD_OWNER` 禁止访问 `/board-owner/**` |
| Session 安全 | 登录后 Session 仅存用户摘要，不存密码；封禁用户可登录，UI 一致，顶栏常驻警示 + 写操作弹窗拦截 |
| 封禁通知 | 管理员封禁/解禁时写入 `ACCOUNT_BANNED` / `ACCOUNT_UNBANNED` 通知；封禁用户登录时若无封禁通知则补发 |
| 封禁申诉 | 全站封禁：用户 `/appeal` 申诉，管理员 `/admin/appeals` 审核；板块封禁：用户 `/board-ban-appeal/{boardId}` 申诉，板块主 `/board-owner/bans` 审核；均有文字+图片作证与待办提醒 |
| 板块级封禁 | 板块主可在本板块封禁用户（`board_bans`）；被封用户仅在该板块不能发帖/回复/点赞/收藏，其他板块正常；通知类型 `BOARD_BANNED` / `BOARD_UNBANNED` |
| CSRF 防护 | `CsrfInterceptor` 校验 POST 表单 `_csrf` 字段（JSON API 走 `@RestController` 免 CSRF） |
| 操作日志 | 登录成功、登录失败、注册等写入 `operation_logs`（含 IP） |
| 全局异常 | `GlobalExceptionHandler` + 统一错误页 |
| 全站 UI | 粉蓝主题 `theme.css` + 顶栏片段 `layouts/app-chrome.html` |
| 头像框展示 | 顶栏用户区通过 `layouts/avatar` 展示装备的头像框 |

---

## 二、角色体系

| 角色 | 枚举值 | 权限概要 |
|------|--------|----------|
| 普通用户 | `USER` | 发帖、回复、点赞收藏；发帖需板块主审核 |
| 总管理员 | `ADMIN` | `/admin/**`：用户/板块/日志/数据大屏；**不审帖、不置顶加精** |
| 板块主 | `BOARD_OWNER` | `/board-owner/**`：本板块审核；详情页置顶/加精/删帖；本板块发帖自动通过 |

**约束**：
- 管理员账号不能兼任板块主
- 一人只能担任一个板块的板块主（`boards.owner_id` 唯一绑定）
- 板块主由管理员在 `/admin/boards` 任命或更换

---

## 三、核心类与路由

| 类/文件 | 职责 |
|---------|------|
| `UserController` | `/login`、`/register`、`/logout` |
| `UserProfileController` | `/profile` 资料、头像、改密；`POST /profile/update` 维护基本资料 |
| `UserMapper.updateProfileDetails` | 更新 `email`/`phone`/`work_nature`/`work_location`/`contact_info` |
| `AppealController` | `/appeal` 全站封禁申诉 |
| `BoardBanAppealController` | `/board-ban-appeal/{boardId}` 板块封禁申诉 |
| `BanAppealService` | 全站申诉业务 |
| `BoardBanService` | 板块封禁/解封、本板写权限校验 |
| `BoardBanAppealService` | 板块申诉业务 |
| `UserAdminService` | 管理员封禁/改积分 |
| `UserSessionService` | Session、全站封禁校验 |
| `OperationLogService` | 统一操作审计 |
| `DashboardService` | 工作台待办统计 |
| `AppealFormSupport` | 申诉表单校验（support 层） |
| `LoginInterceptor` | 登录态校验 |
| `AdminInterceptor` | 管理员角色校验 |
| `BoardOwnerInterceptor` | 板块主角色校验 |
| `CsrfInterceptor` | POST CSRF Token 校验 |
| `BannedWriteInterceptor` | 全站封禁用户写操作拦截（放行申诉与图片上传） |
| `WebConfig` | 注册上述拦截器 |

---

## 四、安全设计说明（答辩要点）

1. **密码存储**：课程演示环境使用明文密码（管理员/板块主账号 `admin123`；`user_test*` 账号 `123456`）。
2. **补偿措施**：HttpSession 鉴权、全站 CSRF、登录/失败操作日志、封禁即时失效、分角色拦截器。
3. **日志审计**：`LOGIN` 记录成功登录；`LOGIN_FAIL` 记录失败尝试（`user_id` 可为空）。
4. **双层治理**：总管理员管「人」和「板块」，板块主管「内容」，职责分离。

---

## 五、测试账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| `admin` | `admin123` | ADMIN |
| `board_owner_java` | `admin123` | BOARD_OWNER（Java技术） |
| `board_owner_web` | `admin123` | BOARD_OWNER（Web前端） |
| `board_owner_cpp` | `admin123` | BOARD_OWNER（c++） |
| `user_test1` | `123456` | BOARD_OWNER（生活杂谈） |
| `user_test2` | `123456` | USER |
| `user_test3` | `123456` | USER |
| `board_owner_life` | `admin123` | USER（普通用户，非生活杂谈板块主） |

---

## 六、测试用例

| 编号 | 步骤 | 预期 |
|------|------|------|
| A-01 | 访问 `/profile` 未登录 | 重定向到 `/login` |
| A-02 | 使用 `admin`/`admin123` 登录 | 跳转首页，Session 有当前用户 |
| A-03 | 错误密码登录 | 页面提示错误，`operation_logs` 有 `LOGIN_FAIL` |
| A-04 | 注册新用户名 | 成功跳转登录页，日志有 `INSERT` |
| A-05 | 重复用户名注册 | 提示「用户名已存在」 |
| A-06 | 修改密码（原密码正确） | 提示成功，新密码可登录 |
| A-07 | 上传 2MB 以内 jpg 头像 | 个人中心显示新头像 |
| A-08 | 普通用户访问 `/admin` | 被拒绝或重定向 |
| A-09 | 管理员登录后访问 `/admin` | 正常进入后台 |
| A-10 | 退出登录 | Session 失效，需重新登录 |
| A-11 | 板块主 `board_owner_java` 访问 `/board-owner/audit` | 正常进入 Java技术 审核队列 |
| A-11b | 板块主 `user_test1`/`123456` 访问 `/board-owner/audit` | 正常进入生活杂谈审核队列 |
| A-12 | 普通用户 `user_test2` 或 `board_owner_life` 访问 `/board-owner/audit` | 提示「权限不足」 |
| A-13 | 封禁用户登录 | 顶栏常驻警示 + 消息通知有角标与封禁通知；交互时弹窗「你的账号已经被封禁，无法进行此操作」 |
| A-14 | 封禁用户访问 `/appeal` 提交申诉（含图片） | 提交成功；管理员收到 `APPEAL_PENDING` 通知，后台「申诉审核」角标 +1 |
| A-15 | 管理员在 `/admin/appeals` 通过申诉 | 用户解封，收到 `APPEAL_APPROVED` 与 `ACCOUNT_UNBANNED` 通知 |
| A-16 | 管理员驳回申诉并填写理由 | 用户收到 `APPEAL_REJECTED`，可重新提交申诉 |
| A-17 | 板块主在 `/board-owner/bans` 封禁用户 | 用户收到 `BOARD_BANNED`；在本板块写操作被拦截，其他板块正常 |
| A-18 | 板块被封用户提交 `/board-ban-appeal/{boardId}` | 板块主收到 `BOARD_BAN_APPEAL_PENDING` 待办；通过后 `BOARD_UNBANNED` |
| A-19 | 注册新用户并填写工作性质/工作地点/联系方式 | `users` 表对应字段有值；个人中心「基本资料」卡片显示 |
| A-20 | 登录后编辑资料，将工作地点改为新值并保存 | 页面提示「资料已保存」，刷新后基本资料与数据库均已更新 |

### 个人资料维护路由

| 方法 | 路径 | 可改字段 |
|------|------|----------|
| POST | `/profile/update` | 用户名、简介、邮箱、手机、工作性质、工作地点、联系方式 |
| POST | `/profile/avatar` | 头像 |
| POST | `/profile/password` | 密码 |

---

**完成度**：~98%（审查确认：注册+维护资料、封禁/申诉/CSRF/日志完整；缺口为明文密码与无自动化测试）

**质量评分**：93/100（六模块最高；拦截器链与申诉体系最完整）

**文档版本**：v5.1  
**编写日期**：2026-06-09  
**文档索引**：见 [`docs/README.md`](../README.md)
