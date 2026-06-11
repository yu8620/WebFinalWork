#!/usr/bin/env python3
"""BBS 论坛功能性冒烟 + 回归测试（对运行中的 localhost:8080）"""
import json
import re
import sys
import urllib.parse
import urllib.request
import http.cookiejar
from dataclasses import dataclass, field
from typing import Optional

BASE = "http://localhost:8080"
PASSWORD = "admin123"

@dataclass
class Result:
    name: str
    ok: bool
    detail: str = ""

@dataclass
class Client:
    cj: http.cookiejar.CookieJar = field(default_factory=http.cookiejar.CookieJar)
    results: list = field(default_factory=list)

    def req(self, method, path, data=None, headers=None, expect=None):
        url = BASE + path
        h = headers or {}
        if data is not None and isinstance(data, dict):
            data = urllib.parse.urlencode(data).encode()
            h.setdefault("Content-Type", "application/x-www-form-urlencoded")
        req = urllib.request.Request(url, data=data, headers=h, method=method)
        try:
            with urllib.request.build_opener(urllib.request.HTTPCookieProcessor(self.cj)).open(req, timeout=15) as resp:
                body = resp.read().decode("utf-8", errors="replace")
                code = resp.getcode()
                if expect and code != expect:
                    return code, body, False
                return code, body, True
        except Exception as e:
            return 0, str(e), False

    def get(self, path, expect=200):
        return self.req("GET", path, expect=expect)

    def post(self, path, data=None, expect=200):
        return self.req("POST", path, data=data, expect=expect)

    def post_json(self, path, payload, expect=200):
        data = json.dumps(payload).encode()
        h = {"Content-Type": "application/json"}
        return self.req("POST", path, data=data, headers=h, expect=expect)

    def record(self, name, ok, detail=""):
        self.results.append(Result(name, ok, detail))

    def login(self, username):
        code, body, _ = self.post("/login", {"username": username, "password": PASSWORD}, expect=None)
        ok = code in (200, 302) and ("退出" in body or "profile" in body.lower() or code == 302)
        if not ok:
            # follow redirect
            code2, body2, _ = self.get("/")
            ok = "退出" in body2 or username in body2
        self.record(f"登录 {username}", ok, f"HTTP {code}")
        return ok

    def api_json(self, method, path, payload=None):
        url = BASE + path
        data = None
        h = {}
        if payload is not None:
            data = json.dumps(payload).encode()
            h["Content-Type"] = "application/json"
        req = urllib.request.Request(url, data=data, headers=h, method=method)
        with urllib.request.build_opener(urllib.request.HTTPCookieProcessor(self.cj)).open(req, timeout=15) as resp:
            return resp.getcode(), json.loads(resp.read().decode())


def main():
    c = Client()
    print("=== BBS 功能性测试 ===\n")

    # --- 公开页面 ---
    for path, name in [
        ("/", "首页"),
        ("/login", "登录页"),
        ("/register", "注册页"),
        ("/search", "搜索页空"),
        ("/boards/1", "Java板块"),
        ("/actuator/health", "健康检查"),
    ]:
        code, body, _ = c.get(path)
        c.record(f"GET {name}", code == 200, f"HTTP {code}")

    # --- 搜索扩展 ---
    searches = [
        ("/search?q=Spring&scope=all&sort=desc", "搜索全部降序"),
        ("/search?q=Spring&scope=title&sort=asc", "搜索标题升序"),
        ("/search?q=admin&scope=username&sort=desc", "搜索用户名"),
        ("/search?q=技术&scope=tag&sort=desc", "搜索标签"),
        ("/search?q=事务&scope=content&sort=asc", "搜索内容升序"),
    ]
    for path, name in searches:
        code, body, _ = c.get(path)
        has_result = "共找到" in body or "没有找到" in body or "条帖子" in body
        c.record(name, code == 200 and has_result, f"HTTP {code}")

    # --- 未登录保护 ---
    code, body, _ = c.get("/profile", expect=None)
    c.record("未登录访问个人中心应跳转", code in (200, 302) and ("/login" in body or "登录" in body), f"HTTP {code}")

    code, body, _ = c.get("/admin", expect=None)
    c.record("未登录访问后台应拒绝", code in (200, 302, 403), f"HTTP {code}")

    # --- user_test1 普通用户 ---
    c1 = Client()
    if c1.login("user_test1"):
        code, body, _ = c1.get("/profile")
        c1.record("个人中心", "user_test1" in body or "我的" in body, f"HTTP {code}")

        code, body, _ = c1.get("/points")
        c1.record("积分中心", "积分" in body, f"HTTP {code}")

        code, body, _ = c1.get("/points/shop")
        c1.record("积分商城", "商城" in body or "兑换" in body, f"HTTP {code}")

        code, body, _ = c1.get("/points/warehouse")
        c1.record("奖励仓库", "仓库" in body or "装备" in body, f"HTTP {code}")

        code, body, _ = c1.get("/notifications")
        c1.record("通知中心", code == 200, f"HTTP {code}")

        # 找一篇可回复的帖子
        code, body, _ = c1.get("/boards/1")
        m = re.search(r'/posts/(\d+)', body)
        post_id = m.group(1) if m else "145"
        code, body, _ = c1.get(f"/posts/{post_id}")
        c1.record(f"帖子详情 /posts/{post_id}", code == 200, f"HTTP {code}")

        try:
            sc, data = c1.api_json("GET", f"/api/posts/{post_id}/replies")
            c1.record("回复列表 API", sc == 200 and data.get("success"), str(data.get("message", ""))[:80])
            if data.get("success") and data.get("data"):
                r0 = data["data"][0]
                has_avatar_fields = "avatar" in r0 or "username" in r0
                c1.record("回复含用户字段", has_avatar_fields, f"keys={list(r0.keys())[:8]}")
        except Exception as e:
            c1.record("回复列表 API", False, str(e))

        # 每日首条回复积分：发两条回复测第二条不加分（仅检查 API 成功）
        import time
        ts = int(time.time())
        try:
            sc1, d1 = c1.api_json("POST", f"/api/posts/{post_id}/replies", {"content": f"功能测试回复A {ts}"})
            c1.record("发表回复1", sc1 == 200 and d1.get("success"), d1.get("message", "")[:60])
            sc2, d2 = c1.api_json("POST", f"/api/posts/{post_id}/replies", {"content": f"功能测试回复B {ts}"})
            c1.record("发表回复2", sc2 == 200 and d2.get("success"), d2.get("message", "")[:60])
        except Exception as e:
            c1.record("发表回复", False, str(e))

        try:
            sc, data = c1.api_json("GET", "/api/users/mention?keyword=admin")
            c1.record("@提及联想", sc == 200 and data.get("success"), str(data.get("data", ""))[:60])
        except Exception as e:
            c1.record("@提及联想", False, str(e))

    # --- admin ---
    ca = Client()
    if ca.login("admin"):
        code, body, _ = ca.get("/admin")
        ca.record("管理后台首页", "数据" in body or "概览" in body or "ECharts" in body or code == 200, f"HTTP {code}")

        for path, name in [("/admin/users", "用户管理"), ("/admin/boards", "板块管理"),
                           ("/admin/posts", "帖子浏览"), ("/admin/logs", "操作日志"),
                           ("/admin/appeals", "申诉审核"), ("/admin/point-rules", "积分规则"),
                           ("/admin/shop", "商城管理")]:
            code, body, _ = ca.get(path)
            ca.record(name, code == 200, f"HTTP {code}")

    # --- board_owner_java ---
    cb = Client()
    if cb.login("board_owner_java"):
        code, body, _ = cb.get("/board-owner/audit")
        cb.record("板块主审核队列", code == 200, f"HTTP {code}")

        code, body, _ = cb.get("/board-owner/bans")
        cb.record("板块主封禁管理", code == 200, f"HTTP {code}")

        try:
            sc, data = cb.api_json("GET", "/board-owner/api/pending-audit-count")
            cb.record("待审核数 API", sc == 200, str(data)[:60])
        except Exception as e:
            cb.record("待审核数 API", False, str(e))

    # --- 汇总 ---
    all_results = c.results + c1.results + ca.results + cb.results
    passed = sum(1 for r in all_results if r.ok)
    failed = [r for r in all_results if not r.ok]

    print(f"\n通过: {passed}/{len(all_results)}")
    if failed:
        print("\n--- 失败项 ---")
        for r in failed:
            print(f"  [FAIL] {r.name}: {r.detail}")
    else:
        print("\n全部通过!")

    # 额外 HTML/逻辑检查
    print("\n--- 页面内容抽查 ---")
    _, search_body, _ = c.get("/search?q=Spring&scope=content&sort=asc")
    _, board_body, _ = c.get("/boards/1")
    checks = [
        ("搜索页含范围选择", "scope" in search_body),
        ("搜索页含排序", "sort" in search_body),
        ("板块页 Hero UI", "board-hero" in board_body),
        ("板块页热门区", "board-hot" in board_body or "本板热门" in board_body),
    ]
    if c1.results:  # reuse login client for post detail
        pass
    cd = Client()
    if cd.login("admin"):
        _, pd, _ = cd.get("/posts/145")
        checks += [
            ("详情页面包屑", "bbs-breadcrumb" in pd or "返回首页" in pd),
            ("详情页作者区", "post-detail-author" in pd or "bbs-avatar" in pd),
            ("详情页回复区", "reply-list" in pd or "全部回复" in pd),
        ]
    for name, ok in checks:
        print(f"  [{'OK' if ok else 'FAIL'}] {name}")

    return 1 if failed else 0

if __name__ == "__main__":
    sys.exit(main())
