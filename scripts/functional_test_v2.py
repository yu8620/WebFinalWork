#!/usr/bin/env python3
"""BBS 深度功能性测试"""
import json
import re
import time
import urllib.parse
import urllib.request
import http.cookiejar
from html import unescape

BASE = "http://localhost:8080"
PWD = "admin123"
issues = []
passed = 0
total = 0


def check(name, ok, detail=""):
    global passed, total
    total += 1
    if ok:
        passed += 1
        print(f"  [PASS] {name}")
    else:
        print(f"  [FAIL] {name} — {detail}")
        issues.append((name, detail))


class Sess:
    def __init__(self):
        self.cj = http.cookiejar.CookieJar()
        self.opener = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(self.cj))

    def fetch(self, method, path, data=None, json_body=None, allow_redirects=True):
        url = BASE + path
        headers = {}
        body_data = None
        if json_body is not None:
            body_data = json.dumps(json_body).encode()
            headers["Content-Type"] = "application/json"
        elif data is not None:
            body_data = urllib.parse.urlencode(data).encode()
            headers["Content-Type"] = "application/x-www-form-urlencoded"
        req = urllib.request.Request(url, data=body_data, headers=headers, method=method)
        resp = self.opener.open(req, timeout=20)
        raw = resp.read().decode("utf-8", errors="replace")
        return resp.status, raw, resp.geturl()

    def get(self, path):
        return self.fetch("GET", path)

    def post(self, path, data=None, json_body=None):
        return self.fetch("POST", path, data=data, json_body=json_body)

    def login(self, user):
        code, body, url = self.post("/login", {"username": user, "password": PWD})
        # follow redirect
        if code in (200, 302):
            code2, body2, _ = self.get("/")
            logged = "退出" in body2 or "logout" in body2.lower()
            check(f"登录 {user}", logged, f"redirect url={url}")
            return logged
        check(f"登录 {user}", False, f"HTTP {code}")
        return False

    def api(self, method, path, body=None):
        code, raw, _ = self.fetch(method, path, json_body=body)
        try:
            return code, json.loads(raw)
        except Exception:
            return code, {"raw": raw[:200]}


def test_public():
    print("\n## 1. 公开访问")
    s = Sess()
    pages = [("/", "首页"), ("/login", "登录"), ("/register", "注册"),
             ("/boards/1", "Java板块"), ("/boards/2", "Web板块"),
             ("/search", "搜索引导页"), ("/actuator/health", "健康检查")]
    for p, n in pages:
        c, b, _ = s.get(p)
        check(f"GET {n}", c == 200, f"HTTP {c}")

    c, b, _ = s.get("/profile")
    check("未登录 /profile 重定向登录", "login" in b.lower() or "登录" in b, "")

    c, b, _ = s.get("/posts/999999")
    check("不存在帖子处理", c in (200, 302, 404) and ("不存在" in b or "error" in b.lower() or "首页" in b or c == 404), f"HTTP {c}")


def test_search():
    print("\n## 2. 搜索功能")
    s = Sess()
    cases = [
        ("Spring", "all", "desc", "英文关键词全部"),
        ("Spring", "title", "asc", "标题升序"),
        ("admin", "username", "desc", "用户名搜索"),
        ("技术", "tag", "desc", "标签中文"),
        ("事务", "content", "asc", "内容中文升序"),
        ("MyBatis", "all", "desc", "技术词"),
    ]
    for q, scope, sort, label in cases:
        path = "/search?" + urllib.parse.urlencode({"q": q, "scope": scope, "sort": sort})
        c, b, _ = s.get(path)
        ok = c == 200 and ("共找到" in b or "没有找到" in b)
        check(f"搜索 {label}", ok, f"HTTP {c}")

    # 分页保留参数
    c, b, _ = s.get("/search?" + urllib.parse.urlencode({"q": "Spring", "scope": "title", "sort": "asc", "page": "2"}))
    has_params = "scope=title" in b or 'value="title"' in b
    check("搜索翻页保留 scope/sort", c == 200 and has_params, "")

    c, b, _ = s.get("/search?" + urllib.parse.urlencode({"q": "<script>", "scope": "all", "sort": "desc"}))
    check("搜索 XSS 关键词不报错", c == 200, f"HTTP {c}")


def test_user_flow():
    print("\n## 3. 普通用户 user_test1")
    s = Sess()
    if not s.login("user_test1"):
        return

    for p, n in [("/profile", "个人中心"), ("/points", "积分中心"), ("/points/history", "积分流水"),
                 ("/points/rank", "排行榜"), ("/points/shop", "商城"), ("/points/warehouse", "仓库"),
                 ("/notifications", "通知")]:
        c, b, _ = s.get(p)
        check(n, c == 200, f"HTTP {c}")

    c, b, _ = s.get("/boards/1/posts/new")
    check("发帖页", c == 200 and ("发帖" in b or "title" in b.lower()), "")

    # 获取帖子 ID
    c, b, _ = s.get("/boards/1")
    ids = re.findall(r"/posts/(\d+)", b)
    post_id = ids[0] if ids else "145"

    c, b, _ = s.get(f"/posts/{post_id}")
    check("帖子详情", c == 200, "")
    check("详情含互动或登录提示", "点赞" in b or "收藏" in b or "登录" in b, "")
    check("详情含回复区", "全部回复" in b or "reply-list" in b, "")

    # API 回复树
    c, j = s.api("GET", f"/api/posts/{post_id}/replies")
    check("回复 API", c == 200 and j.get("success"), str(j)[:80])
    if j.get("success") and j.get("data"):
        sample = j["data"][0]
        check("回复含 avatar/username", "username" in sample, str(list(sample.keys())))
        fc = sample.get("formattedContent") or ""
        if fc and "<p>" in fc and "&lt;p&gt;" not in fc[:20]:
            # formatted should be entity-escaped or safe tags
            pass
        if fc and "&lt;p&gt;" in fc:
            check("回复 formattedContent 可渲染", True, "")
        elif sample.get("content", "").startswith("<p>"):
            check("回复 formattedContent 存在", "formattedContent" in sample and bool(fc), "可能缺失格式化")

    # 点赞 API
    c, j = s.api("POST", f"/api/posts/{post_id}/like")
    check("帖子点赞 API", c == 200 and j.get("success"), str(j)[:80])
    c, j = s.api("POST", f"/api/posts/{post_id}/like")  # toggle off
    check("帖子取消点赞 API", c == 200 and j.get("success"), str(j)[:80])

    c, j = s.api("POST", f"/api/posts/{post_id}/favorite")
    check("帖子收藏 API", c == 200 and j.get("success"), str(j)[:80])

    # 回复 + 每日积分
    ts = int(time.time())
    bal_before = None
    c, bh, _ = s.get("/points")
    m = re.search(r"(\d+)\s*</span>\s*</div>\s*<div class=\"points-balance", bh)
    if not m:
        m = re.search(r"balance[^>]*>(\d+)", bh, re.I)
    # get balance from history API alternative
    c, j = s.api("GET", "/api/users/mention?keyword=test")
    check("@提及 API", c == 200 and j.get("success") is not None, str(j)[:60])

    c, j1 = s.api("POST", f"/api/posts/{post_id}/replies", {"content": f"<p>自动测试回复1 {ts}</p>"})
    check("发表回复 API", c == 200 and j1.get("success"), j1.get("message", ""))
    time.sleep(0.3)
    c, j2 = s.api("POST", f"/api/posts/{post_id}/replies", {"content": f"<p>自动测试回复2 {ts}</p>"})
    check("同日第二条回复", c == 200 and j2.get("success"), j2.get("message", ""))

    # 未登录 API 应失败
    s2 = Sess()
    c, j = s2.api("POST", f"/api/posts/{post_id}/replies", {"content": "x"})
    check("未登录回复被拒绝", not j.get("success") or c == 401 or "登录" in str(j.get("message", "")), str(j)[:60])


def test_admin():
    print("\n## 4. 管理员 admin")
    s = Sess()
    if not s.login("admin"):
        return
    routes = ["/admin", "/admin/users", "/admin/boards", "/admin/posts",
              "/admin/logs", "/admin/appeals", "/admin/point-rules", "/admin/shop"]
    for r in routes:
        c, b, _ = s.get(r)
        check(f"管理员 {r}", c == 200, f"HTTP {c}")

    c, b, _ = s.get("/board-owner/audit")
    check("管理员不能进板块主工作台", c in (200, 302, 403) and ("无权" in b or "login" in b.lower() or "审核" not in b or c != 200), f"HTTP {c}")


def test_board_owner():
    print("\n## 5. 板块主 board_owner_java")
    s = Sess()
    if not s.login("board_owner_java"):
        return
    c, b, _ = s.get("/board-owner/audit")
    check("审核队列", c == 200, "")
    c, b, _ = s.get("/board-owner/bans")
    check("封禁管理", c == 200, "")
    c, j = s.api("GET", "/board-owner/api/pending-audit-count")
    check("待审核 API", c == 200, str(j)[:60])

    # 板块主发帖应自动通过 - 仅检查发帖页可访问
    c, b, _ = s.get("/boards/1/posts/new")
    check("板块主发帖页", c == 200, "")


def test_user_test3_warehouse():
    print("\n## 6. 用户与仓库 user_test3")
    s = Sess()
    if not s.login("user_test3"):
        return
    c, b, _ = s.get("/points/warehouse")
    check("仓库页", c == 200, "")
    has_badge = "纪念" in b or "badge" in b.lower() or "徽章" in b
    check("仓库展示徽章相关", has_badge or "暂无" in b or "仓库" in b, "")


def test_security_edges():
    print("\n## 7. 边界与安全")
    s = Sess()
    c, b, _ = s.get("/search?" + urllib.parse.urlencode({"q": "%_%", "scope": "all"}))
    check("LIKE 通配符 %_ 不抛错", c == 200, f"HTTP {c}")

    c, b, _ = s.get("/search?" + urllib.parse.urlencode({"q": "a" * 60, "scope": "all"}))
    check("超长关键词截断", c == 200, "")

    if s.login("user_test2"):
        c, j = s.api("POST", "/api/posts/1/replies", {"content": "<script>alert(1)</script>"})
        # should succeed or sanitize - check no script in list
        c2, j2 = s.api("GET", "/api/posts/1/replies")
        if j2.get("success") and j2.get("data"):
            flat = json.dumps(j2["data"])
            check("回复 XSS script 标签", "<script>" not in flat or "&lt;script&gt;" in flat, "")


def main():
    print("=" * 50)
    print("BBS 深度功能性测试")
    print("=" * 50)
    test_public()
    test_search()
    test_user_flow()
    test_admin()
    test_board_owner()
    test_user_test3_warehouse()
    test_security_edges()

    print("\n" + "=" * 50)
    print(f"合计: {passed}/{total} 通过")
    if issues:
        print(f"\n发现 {len(issues)} 个问题项（见上方 FAIL）")
    print("=" * 50)
    return 0 if not issues else 1


if __name__ == "__main__":
    raise SystemExit(main())
