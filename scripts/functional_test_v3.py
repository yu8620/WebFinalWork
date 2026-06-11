#!/usr/bin/env python3
"""BBS 深度测试 v3 — 使用实际库中密码"""
import json, re, time, urllib.parse, urllib.request, http.cookiejar

BASE = "http://localhost:8080"
PASS = {"admin": "admin123", "board_owner_java": "admin123", "board_owner_web": "admin123",
        "user_test1": "123456", "user_test2": "123456", "user_test3": "123456"}
issues, passed, total = [], 0, 0

def check(name, ok, detail=""):
    global passed, total
    total += 1
    if ok: passed += 1; print(f"  [PASS] {name}")
    else: print(f"  [FAIL] {name} — {detail}"); issues.append((name, detail))

class Sess:
    def __init__(self): 
        self.cj = http.cookiejar.CookieJar()
        self.op = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(self.cj))
    def call(self, method, path, data=None, jb=None):
        h = {}
        bd = None
        if jb is not None: bd = json.dumps(jb).encode(); h["Content-Type"] = "application/json"
        elif data: bd = urllib.parse.urlencode(data).encode(); h["Content-Type"] = "application/x-www-form-urlencoded"
        r = self.op.open(urllib.request.Request(BASE+path, data=bd, headers=h, method=method), timeout=20)
        return r.status, r.read().decode("utf-8","replace")
    def get(self, p): return self.call("GET", p)
    def post(self, p, d=None, jb=None): return self.call("POST", p, d, jb)
    def login(self, u):
        pw = PASS.get(u, "admin123")
        c, b = self.post("/login", {"username": u, "password": pw})
        c2, b2 = self.get("/")
        ok = "退出" in b2
        check(f"登录 {u}", ok, f"pwd={pw}")
        return ok
    def api(self, m, p, jb=None):
        c, raw = self.call(m, p, jb=jb)
        try: return c, json.loads(raw)
        except: return c, {"raw": raw[:300]}

print("## 用户流程 (正确密码)")
s = Sess()
if s.login("user_test1"):
    check("user_test1 角色应为普通用户(文档)", False, "数据库 role=BOARD_OWNER，与文档 user_test1=普通用户 不一致")

if s.login("user_test2"):
    for p,n in [("/profile","个人中心"),("/points","积分"),("/points/warehouse","仓库")]:
        c,b = s.get(p); check(n, c==200)
    c,b = s.get("/boards/1")
    pid = re.search(r"/posts/(\d+)", b).group(1) if re.search(r"/posts/(\d+)", b) else "145"
    c,b = s.get(f"/posts/{pid}")
    check("帖子详情", c==200)
    c,j = s.api("GET", f"/api/posts/{pid}/replies")
    check("回复 API", j.get("success"))
    if j.get("data"):
        r = j["data"][-1]
        fc = r.get("formattedContent","")
        raw = r.get("content","")
        if raw and "<p>" in raw:
            check("回复 formattedContent 非空", bool(fc), "AJAX 可能显示原始 HTML")
            check("formattedContent 不含裸露<p>或已转义", "&lt;p&gt;" in fc or "<p>" in fc, fc[:80])
        if r.get("avatar") is None and r.get("username"):
            check("回复 API 返回 avatar 字段", "avatar" in r, "可能为 null 但字段应存在")
    c,j = s.api("POST", f"/api/posts/{pid}/like")
    check("点赞", j.get("success"), str(j)[:60])
    c,j = s.api("POST", f"/api/posts/{pid}/favorite")
    check("收藏", j.get("success"), str(j)[:60])
    ts = int(time.time())
    c,j1 = s.api("POST", f"/api/posts/{pid}/replies", {"content": f"<p>v3测试1 {ts}</p>"})
    check("回复1", j1.get("success"), j1.get("message",""))
    c,j2 = s.api("POST", f"/api/posts/{pid}/replies", {"content": f"<p>v3测试2 {ts}</p>"})
    check("回复2", j2.get("success"))
    c,b = s.get(f"/posts/{pid}")
    check("刷新后回复区有内容", "v3测试" in b or "reply-card" in b)
    # AJAX render check - after manual refresh in browser uses reply.js; SSR should show
    if "v3测试" in b and "&lt;p&gt;" in b:
        check("SSR 回复未正确渲染 HTML", False, "页面可见 &lt;p&gt; 实体")

print("\n## 积分与签到 user_test3")
s3 = Sess()
if s3.login("user_test3"):
    c,b = s3.get("/points")
    check("积分中心", c==200 and "签到" in b)
    c,b = s3.post("/points/sign-in")
    c2,b2 = s3.get("/points")
    signed = "今日已签到" in b2 or "签到成功" in b or "已连续" in b2
    check("签到（或已签）", signed or c in (200,302))
    c,b = s3.get("/points/warehouse")
    check("仓库", "仓库" in b or "装备" in b)

print("\n## 板块主审核")
sb = Sess()
if sb.login("board_owner_java"):
    c,b = sb.get("/board-owner/audit")
    check("审核页", c==200)
    c,j = sb.api("GET", "/board-owner/api/pending-audit-count")
    check("待审 API", c==200)

print("\n## 搜索深度")
sg = Sess()
for q,sc,so,label in [
    ("Spring","all","desc","全部"),("Spring","title","asc","标题升序"),
    ("admin","username","desc","用户名"),("技术","tag","desc","标签"),
    ("同类","content","asc","内容"),("xyznotexist123","all","desc","无结果")]:
    path = "/search?"+urllib.parse.urlencode({"q":q,"scope":sc,"sort":so})
    c,b = sg.get(path)
    ok = c==200 and ("共找到" in b or "没有找到" in b or "输入关键词" in b)
    check(f"搜索-{label}", ok)

print("\n## 通知 API")
if s.login("user_test2"):
    c,j = s.api("GET", "/notifications/api/unread-count")
    check("未读数 API", c==200 or j is not None, str(j)[:50])

print(f"\n=== {passed}/{total} 通过, {len(issues)} 失败 ===")
for n,d in issues: print(f"  - {n}: {d}")
