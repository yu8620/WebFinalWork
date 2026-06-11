# Thymeleaf 模板目录

> 路径：`src/main/resources/templates/`  
> Controller 返回值即相对本目录的路径（不含 `.html`）

---

## 目录结构

```
templates/
├── README.md           ← 本文件
├── layouts/            公共布局片段（head、顶栏、侧栏、分页）
│   ├── app-chrome.html   前台 chrome（顶栏 + 侧栏 + 轮询脚本）
│   ├── admin-layout.html 管理后台布局
│   ├── sidebar.html      板块导航、标签筛选、分页片段
│   └── site-nav.html     管理员/板块主入口、审核横幅
├── site/               前台页面
│   ├── index.html        首页
│   ├── login.html        登录
│   ├── register.html     注册
│   ├── board.html        板块帖子列表
│   ├── post-new.html     发帖
│   ├── post-detail.html  帖子详情 + 回复区
│   ├── post-edit.html    编辑帖子
│   ├── profile.html      个人中心
│   ├── notifications.html 消息通知
│   ├── search.html       帖子搜索
│   └── error.html        统一错误页
├── admin/              总管理员后台
│   ├── index.html        数据概览
│   ├── users.html        用户管理
│   ├── posts.html        帖子浏览（只读）
│   ├── boards.html       板块管理
│   └── logs.html         操作日志
└── board-owner/        板块主工作台
    └── audit.html        本板块审核队列
```

---

## Controller 与模板对照

| Controller | 返回值 | 页面 |
|------------|--------|------|
| `HomeController` | `site/index` | 首页 |
| `UserController` | `site/login` / `site/register` | 登录 / 注册 |
| `BoardController` | `site/board` / `site/post-new` | 板块 / 发帖 |
| `PostController` | `site/post-detail` / `site/post-edit` | 详情 / 编辑 |
| `UserProfileController` | `site/profile` | 个人中心 |
| `NotificationController` | `site/notifications` | 通知中心 |
| `SearchController` | `site/search` | 帖子搜索 |
| `AdminController` | `admin/*` | 管理后台 |
| `BoardOwnerController` | `board-owner/audit` | 板块审核 |
| `GlobalExceptionHandler` | `site/error` | 错误页 |

---

## 布局片段用法

```html
<!-- 前台页面 head -->
<head th:replace="~{layouts/app-chrome :: head-base('页面标题')}"></head>

<!-- 内页顶栏 + 侧栏 -->
<div th:replace="~{layouts/app-chrome :: top-navbar}"></div>
<div th:replace="~{layouts/app-chrome :: left-sidebar('home', ${boardId})}"></div>

<!-- 管理后台 -->
<head th:replace="~{layouts/admin-layout :: head (pageTitle='用户管理')}"></head>
```

---

## 静态资源

样式与脚本位于 `src/main/resources/static/`：

- `css/theme.css` — 粉蓝主题
- `css/layout.css` — 布局
- `js/reply.js` / `interaction.js` / `notification-poll.js`

---

**变更说明（v2.0）**：原根目录平铺页面迁入 `site/`；`fragments/` 重命名为 `layouts/`；已删除无路由的 `admin/audit.html`。
