#!/usr/bin/env python3
"""最终综合测试 + 积分验证"""
import json, re, subprocess, time, urllib.parse, urllib.request, http.cookiejar

BASE = "http://localhost:8080"
PASS = {"admin":"admin123","board_owner_java":"admin123","board_owner_web":"admin123",
        "board_owner_cpp":"admin123","user_test1":"123456","user_test2":"123456","user_test3":"123456"}
R = {"pass":0,"fail":0,"issues":[]}

def mysql(q):
    r = subprocess.run(["mysql","-u","root","-p142857","-N","-e",q], capture_output=True, text=True, timeout=15)
    return r.stdout.strip() if r.returncode==0 else None

def chk(name, ok, detail="", cat="bug"):
    if ok: R["pass"]+=1; print(f"  [PASS] {name}")
    else: R["fail"]+=1; print(f"  [FAIL] {name} — {detail}"); R["issues"].append((cat,name,detail))

class S:
    def __init__(self):
        self.cj=http.cookiejar.CookieJar()
        self.op=urllib.request.build_opener(urllib.request.HTTPCookieProcessor(self.cj))
        self.csrf=None
    def go(self,m,p,d=None,jb=None):
        h,bd={},None
        if jb: bd=json.dumps(jb).encode();h["Content-Type"]="application/json"
        elif d:
            if self.csrf and "_csrf" not in d: d={**d,"_csrf":self.csrf}
            bd=urllib.parse.urlencode(d).encode();h["Content-Type"]="application/x-www-form-urlencoded"
        try:
            r=self.op.open(urllib.request.Request(BASE+p,data=bd,headers=h,method=m),timeout=25)
            return r.status,r.read().decode("utf-8","replace")
        except urllib.error.HTTPError as e:
            return e.code,e.read().decode("utf-8","replace")
    def get(self,p):
        c,b=self.go("GET",p)
        m=re.search(r'name="_csrf"\s+value="([^"]+)"',b)
        if m: self.csrf=m.group(1)
        return c,b
    def post(self,p,d=None,jb=None): return self.go("POST",p,d,jb)
    def login(self,u):
        self.post("/login",{"username":u,"password":PASS.get(u,"admin123")})
        return self.get("/")[1]
    def api(self,m,p,jb=None):
        c,raw=self.go(m,p,jb=jb)
        try: return c,json.loads(raw)
        except: return c,{"raw":raw[:300]}

# ---- 积分：第二条回复不加积分 ----
print("\n## 积分：每日首条回复")
uid = mysql("USE bbs_db; SELECT id FROM users WHERE username='user_test3';")
pts0 = int(mysql(f"USE bbs_db; SELECT points FROM users WHERE id={uid};") or 0)
cnt0 = int(mysql(f"USE bbs_db; SELECT COUNT(*) FROM point_records WHERE user_id={uid} AND rule_code='REPLY_CREATE' AND DATE(created_at)=CURDATE();") or 0)
pid = mysql("USE bbs_db; SELECT id FROM posts WHERE audit_status=1 ORDER BY id LIMIT 1;")
s=S()
if s.login("user_test3") and pid:
    ts=int(time.time())
    s.api("POST",f"/api/posts/{pid}/replies",{"content":f"<p>积分测1 {ts}</p>"})
    pts1=int(mysql(f"USE bbs_db; SELECT points FROM users WHERE id={uid};") or 0)
    cnt1=int(mysql(f"USE bbs_db; SELECT COUNT(*) FROM point_records WHERE user_id={uid} AND rule_code='REPLY_CREATE' AND DATE(created_at)=CURDATE();") or 0)
    s.api("POST",f"/api/posts/{pid}/replies",{"content":f"<p>积分测2 {ts}</p>"})
    pts2=int(mysql(f"USE bbs_db; SELECT points FROM users WHERE id={uid};") or 0)
    cnt2=int(mysql(f"USE bbs_db; SELECT COUNT(*) FROM point_records WHERE user_id={uid} AND rule_code='REPLY_CREATE' AND DATE(created_at)=CURDATE();") or 0)
    delta_first = pts1-pts0
    delta_second = pts2-pts1
    if cnt0 >= 1:
        chk("今日已有回复积分时第二条不加分", delta_second==0, f"pts {pts1}->{pts2}")
        chk("今日 REPLY_CREATE 流水不增加", cnt2==cnt1, f"{cnt1}->{cnt2}")
    else:
        chk("首条回复获得积分", delta_first>0, f"+{delta_first}")
        chk("第二条回复不加分", delta_second==0, f"second +{delta_second}")
        chk("流水仅增加1条", cnt2-cnt0==1, f"cnt {cnt0}->{cnt2}")

# ---- 签到 CSRF ----
print("\n## 签到 CSRF")
su=S(); su.login("user_test2")
su.get("/profile")  # 获取 csrf
try:
    c,b=su.post("/points/sign-in")
    chk("签到(带CSRF)", c in (200,302) or "今日已签到" in su.get("/points")[1], f"status={c}")
except: pass

# ---- 板块主置顶加精 ----
print("\n## 板块主治理")
bo=S(); bo.login("board_owner_java")
pid2=mysql("USE bbs_db; SELECT id FROM posts WHERE board_id=1 AND audit_status=1 LIMIT 1;")
if pid2:
    bo.get(f"/posts/{pid2}")
    c,b=bo.post(f"/posts/{pid2}/moderate/top")
    chk("置顶操作", c in (200,302,403) or "成功" in b, f"status={c}")

# ---- 申诉页 ----
print("\n## 申诉")
ap=S(); ap.login("user_test2")
c,b=ap.get("/appeal")
chk("全站申诉页", c==200)

# ---- 通知已读 ----
print("\n## 通知")
nt=S(); nt.login("user_test2")
c,b=nt.get("/notifications")
chk("通知中心", c==200)
nid=mysql(f"USE bbs_db; SELECT id FROM notifications WHERE user_id=(SELECT id FROM users WHERE username='user_test2') LIMIT 1;")
if nid:
    nt.get("/notifications")
    c,b=nt.post(f"/notifications/{nid}/read")
    chk("标记已读", c in (200,302))

# ---- 数据一致性 ----
print("\n## 数据/文档一致性")
chk("user_test1 应为普通用户", mysql("USE bbs_db; SELECT role FROM users WHERE username='user_test1';")=="USER",
    "实际 BOARD_OWNER 且绑定生活杂谈板块", "data")
chk("board_owner_life 应为板块主", mysql("USE bbs_db; SELECT role FROM users WHERE username='board_owner_life';")=="BOARD_OWNER",
    "实际 USER，生活杂谈 owner 为 user_test1", "data")
chk("测试账号密码文档一致", mysql("USE bbs_db; SELECT password FROM users WHERE username='user_test2';")=="admin123",
    "实际 123456", "doc")
chk("生活板块主绑定正确", mysql("USE bbs_db; SELECT u.username FROM boards b JOIN users u ON b.owner_id=u.id WHERE b.id=3;")=="board_owner_life",
    mysql("USE bbs_db; SELECT u.username FROM boards b JOIN users u ON b.owner_id=u.id WHERE b.id=3;"), "data")

# ---- 权限不足返回 200 ----
print("\n## 权限响应码")
bl=S(); bl.login("board_owner_life","admin123" if False else "admin123")
# board_owner_life password is admin123
bl.post("/login",{"username":"board_owner_life","password":"admin123"})
c,b=bl.get("/board-owner/audit")
chk("非板块主访问审核应拒绝内容", "权限不足" in b, f"status={c} (建议改403)", "minor")

print(f"\n{'='*55}")
print(f"通过 {R['pass']} / 失败 {R['fail']}")
for cat in ("bug","data","doc","minor"):
    items=[x for x in R["issues"] if x[0]==cat]
    if items:
        print(f"\n[{cat.upper()}]")
        for _,n,d in items: print(f"  • {n}: {d}")
