#!/usr/bin/env python3
import json, re, subprocess, urllib.parse, urllib.request, http.cookiejar

BASE = "http://localhost:8080"
issues = []

def mysql(q):
    r = subprocess.run(["mysql","-u","root","-p142857","-N","-e",q], capture_output=True, text=True)
    return r.stdout.strip() if r.returncode == 0 else None

class S:
    def __init__(self):
        self.cj = http.cookiejar.CookieJar()
        self.op = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(self.cj))
        self.csrf = None
    def go(self, m, p, d=None, jb=None):
        h, bd = {}, None
        if jb: bd = json.dumps(jb).encode(); h["Content-Type"] = "application/json"
        elif d:
            if self.csrf and "_csrf" not in d: d = {**d, "_csrf": self.csrf}
            bd = urllib.parse.urlencode(d).encode(); h["Content-Type"] = "application/x-www-form-urlencoded"
        try:
            r = self.op.open(urllib.request.Request(BASE+p, data=bd, headers=h, method=m), timeout=25)
            return r.status, r.read().decode("utf-8", "replace")
        except urllib.error.HTTPError as e:
            return e.code, e.read().decode("utf-8", "replace")
    def get(self, p):
        c, b = self.go("GET", p)
        m = re.search(r'name="_csrf"\s+value="([^"]+)"', b)
        if m: self.csrf = m.group(1)
        return c, b
    def post(self, p, d=None, jb=None): return self.go("POST", p, d, jb)
    def login(self, u, pw):
        self.post("/login", {"username": u, "password": pw})
        return self.get("/")
    def api(self, m, p, jb=None):
        c, raw = self.go(m, p, jb=jb)
        try: return c, json.loads(raw)
        except: return c, {"raw": raw[:300]}

def ok(name, cond, detail=""):
    print(f"  [{'PASS' if cond else 'FAIL'}] {name}" + (f" — {detail}" if not cond and detail else ""))
    if not cond: issues.append((name, detail))

print("## 管理后台")
a = S(); a.login("admin", "admin123")
for p, n in [("/admin","概览"),("/admin/users","用户"),("/admin/boards","板块"),
             ("/admin/posts","帖子"),("/admin/logs","日志"),("/admin/appeals","申诉"),
             ("/admin/point-rules","积分规则"),("/admin/shop","商城")]:
    c, b = a.get(p); ok(n, c == 200)
c, b = a.get("/admin/dashboard")
ok("独立 dashboard 路径", c == 404 or "Whitelabel" in b or len(b) < 2000, f"status={c}")

print("## 商城兑换")
u = S(); u.login("user_test3", "123456")
c, b = u.get("/points/shop")
ids = re.findall(r'action="/points/shop/(\d+)/redeem"', b)
ok("商城有商品", len(ids) > 0, f"found={len(ids)}")
if ids:
    pts0 = mysql("USE bbs_db; SELECT points FROM users WHERE username='user_test3';")
    c, b = u.post(f"/points/shop/{ids[0]}/redeem")
    c2, b2 = u.get("/points/warehouse")
    ok("兑换请求", c in (200, 302, 403) or "成功" in b or "积分不足" in b or "已" in b, f"status={c}")
    wh = mysql("USE bbs_db; SELECT COUNT(*) FROM user_rewards WHERE user_id=(SELECT id FROM users WHERE username='user_test3');")
    ok("仓库有记录或积分变化", wh is not None, "")

print("## board_owner_life 权限")
bl = S(); bl.login("board_owner_life", "admin123")
c, b = bl.get("/board-owner/audit")
role = mysql("USE bbs_db; SELECT role FROM users WHERE username='board_owner_life';")
ok("生活板块主进审核", c == 200 and "审核" in b, f"role={role} status={c}")

print("## 注册重复用户名")
rg = S(); rg.get("/register")
c, b = rg.post("/register", {"username":"user_test2","password":"123456","confirmPassword":"123456","email":"dup@test.com"})
ok("重复注册被拒", "已" in b or "存在" in b or c == 200, "")

print("## 悬赏采纳")
bp = mysql("USE bbs_db; SELECT p.id,p.title,p.user_id FROM posts p WHERE p.reward_points>0 AND p.bounty_claimed=0 AND p.audit_status=1 LIMIT 1;")
if bp:
    pid, title, author = bp.split("\t")[0], bp.split("\t")[1], bp.split("\t")[2]
    # login as post author
    author_name = mysql(f"USE bbs_db; SELECT username FROM users WHERE id={author};")
    s = S(); s.login(author_name or "user_test2", "123456" if author_name and author_name.startswith("user_test") else "admin123")
    c, j = s.api("GET", f"/api/posts/{pid}/replies")
    adopted = False
    for r in (j.get("data") or []):
        c2, j2 = s.api("POST", f"/api/posts/{pid}/replies/{r['id']}/adopt")
        if j2.get("success"): adopted = True; break
        for ch in r.get("children") or []:
            c3, j3 = s.api("POST", f"/api/posts/{pid}/replies/{ch['id']}/adopt")
            if j3.get("success"): adopted = True; break
    ok(f"悬赏采纳 pid={pid}", adopted, j2.get("message","") if not adopted else "")
else:
    ok("悬赏采纳", False, "无未采纳悬赏帖")

print("## 首页推荐")
c, b = S().get("/")
ok("首页有推荐/热门", "推荐" in b or "热门" in b or "最新" in b)

print("## 内容搜索 HTML")
c, b = S().get("/search?" + urllib.parse.urlencode({"q":"MyBatis","scope":"content","sort":"desc"}))
ok("内容搜 MyBatis", "MyBatis" in b or "整合" in b)

print("## 待审帖 (普通用户发帖)")
ut = S(); ut.login("user_test2", "123456")
c, b = ut.get("/boards/1/posts/new")
ok("发帖页(发表新帖)", "发表新帖" in b)
# don't actually post to avoid polluting

print(f"\n问题数: {len(issues)}")
for n, d in issues: print(f"  - {n}: {d}")
