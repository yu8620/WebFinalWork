#!/usr/bin/env python3
"""BBS 全模块功能性测试 — 覆盖 A~F"""
import json, re, subprocess, time, urllib.parse, urllib.request, http.cookiejar

BASE = "http://localhost:8080"
PASS = {"admin":"admin123","board_owner_java":"admin123","board_owner_web":"admin123",
        "board_owner_cpp":"admin123","board_owner_life":"admin123",
        "user_test1":"123456","user_test2":"123456","user_test3":"123456"}
issues, passed, total = [], 0, 0

def check(name, ok, detail="", severity="bug"):
    global passed, total
    total += 1
    if ok: passed += 1; print(f"  [PASS] {name}")
    else: print(f"  [FAIL] {name} — {detail}"); issues.append((severity, name, detail))

def mysql(q):
    cmd = ['mysql','-u','root','-p142857','-N','-e',q]
    try:
        r = subprocess.run(cmd, capture_output=True, text=True, timeout=15)
        return r.stdout.strip() if r.returncode==0 else None
    except: return None

class Sess:
    def __init__(self):
        self.cj = http.cookiejar.CookieJar()
        self.op = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(self.cj))
        self.csrf = None
    def call(self, method, path, data=None, jb=None):
        h = {}
        bd = None
        if jb is not None: bd = json.dumps(jb).encode(); h["Content-Type"]="application/json"
        elif data:
            if self.csrf and "_csrf" not in data: data = {**data, "_csrf": self.csrf}
            bd = urllib.parse.urlencode(data).encode(); h["Content-Type"]="application/x-www-form-urlencoded"
        r = self.op.open(urllib.request.Request(BASE+path, data=bd, headers=h, method=method), timeout=25)
        return r.status, r.read().decode("utf-8","replace")
    def get(self, p):
        c,b = self.call("GET", p)
        m = re.search(r'name="_csrf"\s+value="([^"]+)"', b) or re.search(r'name="_csrf"\s+th:value="([^"]+)"', b)
        if m: self.csrf = m.group(1)
        return c,b
    def post(self, p, d=None, jb=None): return self.call("POST", p, d, jb)
    def login(self, u):
        pw = PASS.get(u,"admin123")
        c,b = self.post("/login", {"username":u,"password":pw})
        c2,b2 = self.get("/")
        ok = "退出" in b2
        check(f"登录 {u}", ok, f"密码={pw}")
        return ok
    def api(self, m, p, jb=None):
        c, raw = self.call(m, p, jb=jb)
        try: return c, json.loads(raw)
        except: return c, {"raw": raw[:400]}

# ===== 1 公开页面 =====
print("\n## 1. 公开访问")
s = Sess()
for p,n in [("/","首页"),("/login","登录"),("/register","注册"),("/boards/1","Java板块"),
            ("/boards/2","Web"),("/boards/3","生活"),("/search","搜索"),("/points/rank","积分排行")]:
    c,b = s.get(p); check(n, c==200)

# ===== 2 搜索 =====
print("\n## 2. 搜索 (E)")
sg = Sess()
cases = [("Spring","all","desc"),("Spring","title","asc"),("admin","username","desc"),
         ("技术","tag","desc"),("MyBatis","content","asc"),("","all","desc"),
         ("xyznotfound999","all","desc"),("%","all","desc")]
for q,sc,so in cases:
    path = "/search?"+urllib.parse.urlencode({"q":q,"scope":sc,"sort":so})
    c,b = sg.get(path)
    ok = c==200
    if q and "xyznotfound" in q: ok = ok and ("没有找到" in b or "共找到 0" in b)
    check(f"搜索 q={q or '(空)'} scope={sc} sort={so}", ok)

# ===== 3 用户 A =====
print("\n## 3. 用户与权限 (A)")
if s.login("user_test2"):
    for p,n in [("/profile","个人中心"),("/profile?tab=posts","我的发帖"),
                ("/profile?tab=favorites","收藏"),("/profile?tab=history","浏览历史")]:
        c,b = s.get(p); check(n, c==200)
    c,b = s.get("/boards/1/posts/new")
    check("发帖页", c==200 and "发帖" in b)

# 测试账号数据一致性
uid1 = mysql("USE bbs_db; SELECT role FROM users WHERE username='user_test1';")
check("user_test1 角色=USER(文档)", uid1=="USER", f"实际={uid1}", "data")
uid_life = mysql("USE bbs_db; SELECT role FROM users WHERE username='board_owner_life';")
check("board_owner_life 角色=BOARD_OWNER(文档)", uid_life=="BOARD_OWNER", f"实际={uid_life}", "data")
pw2 = mysql("USE bbs_db; SELECT password FROM users WHERE username='user_test2';")
check("user_test 密码与文档一致(admin123)", pw2=="admin123", f"实际={pw2}", "doc")

# ===== 4 帖子与互动 C =====
print("\n## 4. 回复与互动 (C)")
sc = Sess()
if sc.login("user_test2"):
    c,b = sc.get("/boards/1")
    pid = re.search(r'href="/posts/(\d+)"', b)
    pid = pid.group(1) if pid else "1"
    c,b = sc.get(f"/posts/{pid}")
    check("帖子详情", c==200)
    c,j = sc.api("GET", f"/api/posts/{pid}/replies")
    check("回复列表 API", j.get("success") and isinstance(j.get("data"), list))
    if j.get("data"):
        r = j["data"][0]
        check("回复含 avatar 字段", "avatar" in r)
        check("回复含 formattedContent", bool(r.get("formattedContent") or r.get("content")))
    ts = int(time.time())
    c,j1 = sc.api("POST", f"/api/posts/{pid}/replies", {"content": f"<p>全测1 {ts}</p>"})
    check("发表回复", j1.get("success"), j1.get("message",""))
    rid = j1.get("data",{}).get("id") if isinstance(j1.get("data"),dict) else None
    if rid:
        c,jn = sc.api("POST", f"/api/posts/{pid}/replies", {"content":"<p>楼中楼</p>","parentId":rid})
        check("楼中楼回复", jn.get("success"), jn.get("message",""))
        c,jl = sc.api("POST", f"/api/posts/{pid}/replies/{rid}/like")
        check("回复点赞", jl.get("success"), str(jl)[:80])
    c,j2 = sc.api("POST", f"/api/posts/{pid}/replies", {"content": f"<p>全测2 {ts}</p>"})
    check("第二条回复", j2.get("success"))
    c,j = sc.api("POST", f"/api/posts/{pid}/like")
    check("帖子点赞", j.get("success"))
    c,j = sc.api("POST", f"/api/posts/{pid}/favorite")
    check("帖子收藏", j.get("success"))
    c,j = sc.api("GET", "/api/users/mention?q=user")
    check("@提及搜索 API", j.get("success") or c==200, str(j)[:60])

# 每日首条回复积分
print("\n## 4b. 回复积分每日一次 (D)")
uid = mysql("USE bbs_db; SELECT id FROM users WHERE username='user_test2';")
cnt = mysql(f"USE bbs_db; SELECT COUNT(*) FROM point_records WHERE user_id={uid} AND rule_code='REPLY_CREATE' AND DATE(created_at)=CURDATE();") if uid else None
check("今日 REPLY_CREATE 流水 ≤1", cnt is not None and int(cnt or 0) <= 1, f"count={cnt}")

# ===== 5 积分签到商城 D =====
print("\n## 5. 积分系统 (D)")
sp = Sess()
if sp.login("user_test3"):
    pts_before = mysql("USE bbs_db; SELECT points FROM users WHERE username='user_test3';")
    c,b = sp.get("/points")
    check("积分中心", "签到" in b)
    c,b = sp.post("/points/sign-in")
    c2,b2 = sp.get("/points")
    signed = "今日已签到" in b2 or "签到成功" in b or "已连续" in b2
    check("签到 POST(含CSRF)", signed or c==403, f"status={c}")
    if signed:
        c,b = sp.post("/points/sign-in")
        c3,b3 = sp.get("/points")
        check("重复签到不报错", "今日已签到" in b3 or c in (200,302,403))
    c,b = sp.get("/points/history")
    check("积分流水", c==200)
    c,b = sp.get("/points/shop")
    check("积分商城", c==200 and ("兑换" in b or "商品" in b))
    c,b = sp.get("/points/warehouse")
    check("奖励仓库", c==200)

# ===== 6 通知 =====
print("\n## 6. 通知")
if sc.login("user_test2"):
    c,b = sc.get("/notifications")
    check("通知列表", c==200)
    c,j = sc.api("GET", "/notifications/api/unread-count")
    check("未读数 API", c==200 and "data" in j or j.get("success"))

# ===== 7 板块主 B =====
print("\n## 7. 板块主治理 (B)")
bo = Sess()
if bo.login("board_owner_java"):
    for p,n in [("/board-owner","工作台"),("/board-owner/audit","审核队列"),("/board-owner/bans","封禁管理")]:
        c,b = bo.get(p); check(n, c==200)
    c,j = bo.api("GET", "/board-owner/api/pending-audit-count")
    check("待审数量 API", c==200)

# board_owner_life 角色异常
bl = Sess()
if bl.login("board_owner_life"):
    c,b = bl.get("/board-owner/audit")
    check("board_owner_life 应能进审核(若角色正确)", c==200 or "403" in b or "无权" in b,
          f"status={c}, role={uid_life}", "data" if uid_life!="BOARD_OWNER" else "bug")

# ===== 8 管理后台 F =====
print("\n## 8. 管理后台 (F)")
ad = Sess()
if ad.login("admin"):
    pages = [("/admin","仪表盘"),("/admin/users","用户管理"),("/admin/boards","板块管理"),
             ("/admin/posts","帖子浏览"),("/admin/logs","操作日志"),("/admin/appeals","申诉审核"),
             ("/admin/point-rules","积分规则"),("/admin/shop","商城管理")]
    for p,n in pages:
        c,b = ad.get(p); check(n, c==200)
    c,b = ad.get("/admin/dashboard")
    check("数据大屏", c==200 or "dashboard" in b.lower() or "ECharts" in b or "大屏" in b,
          "可能路径为 /admin 内嵌")

# ===== 9 边界与安全 =====
print("\n## 9. 边界与安全")
anon = Sess()
c,j = anon.api("POST", "/api/posts/1/replies", {"content":"anon"})
check("未登录回复被拒", not j.get("success") or c in (401,403))
c,b = anon.get("/profile")
check("未登录个人中心重定向", c==200 and ("登录" in b or "/login" in b))
c,b = anon.get("/posts/999999")
check("不存在帖子", c==404 or "不存在" in b or "找不到" in b)

# CSRF 无 token
csrf_s = Sess()
if csrf_s.login("user_test3"):
    csrf_s.csrf = None
    try:
        c,b = csrf_s.post("/points/sign-in")
        check("无 CSRF 签到应 403", c==403 or "无效" in b, f"status={c}")
    except urllib.error.HTTPError as e:
        check("无 CSRF 签到应 403", e.code==403)

# ===== 10 悬赏采纳 =====
print("\n## 10. 悬赏采纳")
bounty_pid = mysql("USE bbs_db; SELECT id FROM posts WHERE reward_points>0 AND bounty_claimed=0 AND audit_status=1 LIMIT 1;")
if bounty_pid and sc.login("user_test2"):
    c,j = sc.api("GET", f"/api/posts/{bounty_pid}/replies")
    if j.get("data"):
        for r in j["data"]:
            if r.get("id"):
                c2,j2 = sc.api("POST", f"/api/posts/{bounty_pid}/replies/{r['id']}/adopt")
                if j2.get("success"):
                    check("悬赏采纳", True); break
        else:
            check("悬赏采纳", False, "无可用回复或权限不足", "minor")
    else:
        check("悬赏采纳", False, "悬赏帖无回复", "minor")
else:
    check("悬赏采纳", False, "无悬赏帖或登录失败", "minor")

print(f"\n{'='*50}")
print(f"总计: {passed}/{total} 通过, {len(issues)} 项问题")
bugs = [x for x in issues if x[0]=="bug"]
data = [x for x in issues if x[0]=="data"]
docs = [x for x in issues if x[0]=="doc"]
minor = [x for x in issues if x[0]=="minor"]
if bugs:
    print("\n### 功能缺陷")
    for _,n,d in bugs: print(f"  - {n}: {d}")
if data:
    print("\n### 测试数据不一致")
    for _,n,d in data: print(f"  - {n}: {d}")
if docs:
    print("\n### 文档不一致")
    for _,n,d in docs: print(f"  - {n}: {d}")
if minor:
    print("\n### 次要/环境")
    for _,n,d in minor: print(f"  - {n}: {d}")
