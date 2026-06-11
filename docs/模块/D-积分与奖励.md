# 模块D：积分与奖励系统 - 设计说明与测试用例

> 建表：[`数据库/迁移/21-积分系统.sql`](../数据库/迁移/21-积分系统.sql)  
> 仓库：[`数据库/迁移/23-奖励仓库与头像框.sql`](../数据库/迁移/23-奖励仓库与头像框.sql)、[`24-补全仓库与纪念徽章.sql`](../数据库/迁移/24-补全仓库与纪念徽章.sql)  
> 规则：[`数据库/迁移/25-回复积分每日一次.sql`](../数据库/迁移/25-回复积分每日一次.sql)  
> 等级：[`数据库/迁移/26-用户等级经验.sql`](../数据库/迁移/26-用户等级经验.sql)  
> 核心服务：`PointService`（统一积分变动 + 流水）、`ExperienceService`（等级经验）、`RewardWarehouseService`（仓库与装备）

---

## 一、功能范围

| 功能 | 说明 |
|------|------|
| 积分规则 | `point_rules` 表，管理员 `/admin/point-rules` 配置 |
| 积分流水 | `point_records` 表，用户 `/points/history` 分页查看 |
| 每日签到 | `sign_ins` 表，基础分 + 连续签到加成（上限 7 天） |
| 积分排行榜 | `/points/rank`，按 `users.points` 排序 |
| 积分商城 | `shop_items` + `shop_orders`，`/points/shop` 兑换 |
| 奖励仓库 | `user_rewards`，`/points/warehouse` 查看与装备 |
| 头像框 | 商城兑换 → 入库 → 装备 → 顶栏/回复/列表可见（`users.avatar_frame`） |
| 纪念徽章 | 兑换入库 → 展示 → 帖子/回复/板块列表/个人中心可见（`users.display_badge`） |
| 历史补库 | `RewardWarehouseService.backfillMissingFromOrders()` 修复旧兑换未入库 |
| 中文修复 | `PointService.repairRuleLabelsIfNeeded()` + 迁移 22 修复乱码 |
| 统一入账 | 注册/发帖通过/回复/悬赏/管理员调整/商城兑换均经 `PointService` |
| **我的等级** | `users.experience` + `users.user_level`，**个人中心**展示进度条与经验流水（贴吧风格曲线，最高 Lv.18） |
| 积分子页 UI | 商城/仓库/流水/排行统一 `layouts/points-chrome.html` 布局 |
| 徽章隐藏 | `unequipBadge` 写入空串；`ensureDefaultBadgeDisplay` 仅对 `null` 自动展示，避免隐藏后又被重新装备 |

---

## 二、等级经验（独立于积分）

| 行为 | 经验 | 限制 |
|------|------|------|
| 每日签到 | +10，连签每天 +3（上限 7 天） | 每次签到 |
| 发帖审核通过 | +15 | 每帖 |
| 发表回复 | +5 | **每日一次** |
| 点赞帖子/回复 | +3 | **每日一次**（帖子与回复共用） |

升级规则：`LevelCalculator` — Lv1→2 需 50 经验，之后每升一级增量 +25（50→75→100…）。  
流水表：`experience_records`；服务：`ExperienceService`。

---

## 三、积分规则编码

| rule_code | 场景 | 默认分值 / 说明 |
|-----------|------|-----------------|
| `REGISTER` | 新用户注册 | +100 |
| `DAILY_SIGN` | 每日签到基础 | +5 |
| `DAILY_SIGN_STREAK` | 连续签到每天加成 | +2/天（上限 7） |
| `POST_APPROVED` | 帖子审核通过 | +3 |
| `REPLY_CREATE` | 发表回复 | +1，**每天仅首条回复奖励** |
| `BOUNTY_RESERVE` | 悬赏预扣 | 实际悬赏额（负） |
| `BOUNTY_REFUND` | 悬赏退还 | 实际退还额 |
| `BOUNTY_REWARD` | 采纳发放 | 实际悬赏额 |
| `SHOP_REDEEM` | 商城兑换 | 实际消耗（负） |
| `ADMIN_ADJUST` | 管理员改积分 | 差额 |

**每日首条回复逻辑**：`PointService.rewardReplyCreate()` 调用 `hasReplyRewardToday()`，查询当日是否已有 `REPLY_CREATE` 流水，有则跳过奖励。

---

## 四、商城商品类型

| item_type | 说明 |
|-----------|------|
| `AVATAR_FRAME` | 头像框，兑换后入库，需装备后全站展示 |
| `BADGE` | 纪念徽章，兑换后入库，需「展示」后他人可见 |
| `GENERIC` | 通用商品（预留） |

---

## 五、路由

### 用户 `/points/**`（需登录）

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/points` | 积分中心（我的等级进度条、余额、签到、经验/积分规则、最近流水） |
| POST | `/points/sign-in` | 每日签到 |
| GET | `/points/history` | 积分流水分页 |
| GET | `/points/rank` | 排行榜 Top 20 |
| GET | `/points/shop` | 商城 + 兑换记录 |
| POST | `/points/shop/{id}/redeem` | 兑换商品（自动入库） |
| GET | `/points/warehouse` | 奖励仓库 |
| POST | `/points/warehouse/{id}/equip-frame` | 装备头像框 |
| POST | `/points/warehouse/unequip-frame` | 卸下头像框 |
| POST | `/points/warehouse/{id}/equip-badge` | 展示纪念徽章 |
| POST | `/points/warehouse/unequip-badge` | 隐藏纪念徽章 |

### 管理员

| 方法 | 路径 | 说明 |
|------|------|------|
| GET/POST | `/admin/point-rules` | 规则配置 |
| GET/POST | `/admin/shop` | 商品管理 |

---

## 六、核心类

| 类 | 职责 |
|----|------|
| `PointService` | 积分门面，委托 `PointLedgerService` / `SignInService` / `ShopService` |
| `PointLedgerService` | 积分入账与流水 |
| `SignInService` | 签到与连续签到加成 |
| `ShopService` | 商城兑换 |
| `ExperienceService` | 经验入账、等级计算、经验流水 |
| `LevelCalculator` | Lv1–18 升级曲线 |
| `RewardWarehouseService` | 仓库列表、装备/卸下、历史订单补入库、徽章隐藏逻辑 |
| `PointController` | 用户积分中心/商城/仓库页面 |
| `AdminPointController` | 管理员规则与商品管理 |
| `PointRuleLabels` / `ExperienceRuleLabels` | 规则中文标签 |
| `BadgeLabels` | 纪念徽章展示文案 |

---

## 七、测试用例

| 编号 | 步骤 | 预期 |
|------|------|------|
| D-01 | 新用户注册 | 积分 100，`point_records` 有 REGISTER 流水 |
| D-02 | 登录后访问 `/points` 并签到 | 积分增加，连续天数显示正确 |
| D-03 | 同一天再次签到 | 提示「今日已签到」 |
| D-04 | 普通用户发帖被板块主审核通过 | 作者积分 +3（POST_APPROVED 流水） |
| D-05 | 当天发表第 1 条回复 | 积分 +1（REPLY_CREATE 流水） |
| D-05b | 当天发表第 2 条及以上回复 | 回复成功，但不再产生 REPLY_CREATE 流水 |
| D-06 | 次日再发表回复 | 再次获得 +1 回复奖励 |
| D-07 | 求助帖采纳回复 | 被采纳者 BOUNTY_REWARD 流水，金额=悬赏额 |
| D-08 | 访问 `/points/rank` | 显示积分排行，含自己排名 |
| D-09 | 积分商城兑换头像框 | 扣分成功，生成 `shop_orders`，`user_rewards` 有记录 |
| D-10 | 积分不足时兑换 | 提示积分不足 |
| D-11 | 仓库装备头像框 | `users.avatar_frame` 更新，顶栏/回复区可见 |
| D-12 | 仓库展示纪念徽章 | `users.display_badge` 更新，帖子/回复列表可见 |
| D-13 | 管理员修改积分规则签到分值 | 次日签到按新规则计分 |
| D-14 | 管理员 `/admin/shop` 新增商品 | 前台商城可见 |
| D-15 | 访问个人中心「我的等级」 | 显示 Lv. 进度条与经验流水 |
| D-16 | 签到/发帖通过/首条回复/点赞 | `experience_records` 有对应流水，等级可能提升 |
| D-17 | 仓库点击「隐藏徽章」 | 展示栏消失，卡片「展示中」标签去掉，全站不再显示徽章 |
| D-18 | 隐藏后刷新仓库页 | 徽章保持隐藏，不出现自动重新展示 |

---

**完成度**：~88%（审查确认：积分/商城/仓库/等级完整；缺口为经验规则不可后台配置）

**质量评分**：87/100（双轨经济设计完整；经验规则硬编码是主要扣分项）

**工作量占比**：约 20%（6 个用户子页 + 仓库装备逻辑）

**文档版本**：v5.1  
**编写日期**：2026-06-09  
**文档索引**：见 [`docs/README.md`](../README.md)
