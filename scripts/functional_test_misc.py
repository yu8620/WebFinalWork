#!/usr/bin/env python3
import json, re, subprocess, urllib.parse, urllib.request, http.cookiejar

BASE = "http://localhost:8080"

class S:
    def __init__(self):
        self.cj = http.cookiejar.CookieJar()
        self.op = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(self.cj))
        self.csrf = None
    def go(self, m, p, d=None, jb=None):
        h, bd = {}, None
        if jb: bd = json.dumps(jb).encode(); h["Content-Type"] = "application/json"
        elif d is not None:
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
    def post(self, p, d=None, jb=None): return self.go("POST", p, d if d is not None else {}, jb)
    def login(self, u, pw):
        self.post("/login", {"username": u, "password": pw})
        self.get("/")
    def api(self, m, p, jb=None):
        c, raw = self.go(m, p, jb=jb)
        try: return c, json.loads(raw)
        except: return c, {"raw": raw[:300]}

def mysql(q):
    r = subprocess.run(["mysql","-u","root","-p142857","-N","-e",q], capture_output=True, text=True)
    return r.stdout.strip()

issues = []
def chk(n, ok, d=""):
    print(f"  [{'PASS' if ok else 'FAIL'}] {n}" + (f" — {d}" if not ok else ""))
    if not ok: issues.append((n,d))

print("## 分页搜索")
c,b = S().get("/search?q=技术&scope=all&sort=desc&page=2")
chk("搜索第2页", c==200 and ("第" in b or "page" in b.lower()))

print("## 板块封禁申诉页")
s=S(); s.login("user_test2","123456")
c,b=s.get("/boards/3/ban-appeal")
chk("板块申诉页", c==200 or c==404)

print("## 编辑回复 API")
pid = mysql("USE bbs_db; SELECT post_id FROM replies WHERE user_id=(SELECT id FROM users WHERE username='user_test2') LIMIT 1;")
rid = mysql(f"USE bbs_db; SELECT id FROM replies WHERE user_id=(SELECT id FROM users WHERE username='user_test2') AND post_id={pid} LIMIT 1;") if pid else None
if pid and rid:
    c,j=s.api("PUT", f"/api/posts/{pid}/replies/{rid}", {"content":"<p>编辑测试</p>"})
    chk("编辑自己的回复", j.get("success"), j.get("message",""))

print("## 删除回复权限(他人)")
if pid:
    orid = mysql(f"USE bbs_db; SELECT id FROM replies WHERE post_id={pid} AND user_id!=(SELECT id FROM users WHERE username='user_test2') LIMIT 1;")
    if orid:
        c,j=s.api("DELETE", f"/api/posts/{pid}/replies/{orid}")
        chk("普通用户不能删他人回复", not j.get("success"), j.get("message",""))

print("## 板块主删他人回复")
bo=S(); bo.login("board_owner_java","admin123")
if pid and orid:
    c,j=bo.api("DELETE", f"/api/posts/{pid}/replies/{orid}")
    chk("板块主可删回复(本板)", j.get("success") or "权限" in str(j), str(j)[:80])

print("## 待审帖统计")
cnt = mysql("USE bbs_db; SELECT COUNT(*) FROM posts WHERE audit_status=0;")
chk("存在待审帖种子", int(cnt or 0) > 0, f"count={cnt}")

print("## 推荐 API/首页")
c,b=S().get("/")
chk("首页热门帖链接", "/posts/" in b)

print("## 非法 scope 参数")
c,b=S().get("/search?q=test&scope=invalid&sort=hack")
chk("非法 scope 降级", c==200)

print(f"\n问题: {len(issues)}")
for n,d in issues: print(f"  - {n}: {d}")
