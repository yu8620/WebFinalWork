import re, urllib.parse, urllib.request, http.cookiejar
BASE = "http://localhost:8080"
cj = http.cookiejar.CookieJar()
op = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(cj))
op.open(urllib.request.Request(BASE+"/login", data=urllib.parse.urlencode({"username":"user_test2","password":"123456"}).encode(), method="POST"), timeout=20)
for p in ["/profile", "/points"]:
    b = op.open(BASE+p, timeout=20).read().decode()
    m = re.search(r'name="_csrf"\s+value="([^"]+)"', b)
    print(p, "csrf", m.group(1)[:12] if m else "NONE", "sign-in" in b)
csrf = re.search(r'name="_csrf"\s+value="([^"]+)"', op.open(BASE+"/points", timeout=20).read().decode()).group(1)
try:
    r = op.open(urllib.request.Request(BASE+"/points/sign-in", data=urllib.parse.urlencode({"_csrf": csrf}).encode(), method="POST"), timeout=20)
    print("OK", r.status, r.geturl())
    b2 = op.open(BASE+"/points").read().decode()
    print("signed", "今日已签到" in b2, "成功" in b2)
except urllib.error.HTTPError as e:
    print("FAIL", e.code, e.read().decode()[:200])
