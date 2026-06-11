# -*- coding: utf-8 -*-
"""Generate forum seed SQL for bbs_db."""

boards = {
    1: ("Java技术", [
        ("board_owner_java", "Spring Boot 3 整合 MyBatis 踩坑记录", "分享,技术", 0, 0, 0,
         "<p>最近在做课程项目，Spring Boot 3 配 MyBatis 时遇到 mapper 扫描不到、驼峰映射失效等问题，把最终可行的配置整理如下。</p><p>1. 启动类加 @MapperScan<br>2. application.yaml 里 map-underscore-to-camel-case: true<br>3. 注意 starter 版本与 Boot 3 匹配</p>"),
        ("user_test2", "HashMap 为什么线程不安全？求通俗解释", "求助,技术", 15, 0, 0,
         "<p>看书上说 HashMap 多线程会死循环或者数据丢失，不太理解底层原因。有没有大佬能用大白话讲一下？</p>"),
        ("admin", "JVM 垃圾回收 G1 调优学习笔记", "技术,分享", 0, 0, 0,
         "<p>跟着官方文档过了一遍 G1，记录了 Young GC、Mixed GC 的触发条件，以及 -XX:MaxGCPauseMillis 的实际感受。</p>"),
        ("user_test3", "synchronized 和 ReentrantLock 到底怎么选", "讨论,技术", 0, 0, 0,
         "<p>两者都能做同步，项目里一般怎么选？听说 Lock 可中断、可公平，但 synchronized 写法更简单。</p>"),
        ("board_owner_java", "Stream API 处理集合的十个常用写法", "分享,技术", 0, 0, 1,
         "<p>汇总了 map、filter、collect、groupingBy、flatMap 等日常高频用法，附简短代码片段。</p>"),
        ("user_test1", "Spring @Transactional 事务失效的几种场景", "技术,讨论", 0, 0, 0,
         "<p>同类内部调用、方法非 public、异常被吞、数据库引擎不支持事务等，欢迎补充。</p>"),
        ("user_test2", "MySQL 联合索引最左前缀原则求助", "求助,技术", 20, 0, 0,
         "<p>建了 (a,b,c) 联合索引，where 只有 b 和 c 会走索引吗？orderby 和组合条件有点晕。</p>"),
        ("board_owner_web", "期末项目选 Spring Boot 还是传统 SSM", "讨论", 0, 0, 0,
         "<p>老师让做 Java Web 大作业，纠结直接用 Spring Boot 还是按课本 SSM 来，大家怎么选的？</p>"),
        ("admin", "Redis 缓存穿透、击穿、雪崩一篇讲清", "分享,技术", 0, 0, 0,
         "<p>整理了三种典型缓存问题的成因和常见方案：布隆过滤器、互斥锁、随机 TTL、多级缓存等。</p>"),
        ("board_owner_cpp", "ArrayList 扩容机制和初始容量怎么设", "技术", 0, 0, 0,
         "<p>默认容量 10，1.5 倍扩容。如果已知大概元素个数，是不是一开始就指定容量更省内存？</p>"),
        ("user_test3", "线程池 corePoolSize 和 maxPoolSize 如何估算", "求助,技术", 10, 0, 0,
         "<p>IO 密集和 CPU 密集任务参数差很多，有没有比较实用的估算经验？</p>"),
        ("board_owner_java", "【公告】Java技术板块发帖与标签说明", "公告", 0, 1, 0,
         "<p>本板块讨论 Java 生态与后端技术。发帖请选对标签：技术、分享、讨论、求助、公告。</p>"),
        ("user_test1", "Maven 依赖冲突 exclude 用法分享", "分享,技术", 0, 0, 0,
         "<p>用 mvn dependency:tree 定位冲突，dependencyManagement 统一版本，记录几个常见坑。</p>"),
        ("user_test2", "接口幂等性在设计层怎么保证", "讨论,技术", 0, 0, 0,
         "<p>Token、数据库唯一键、状态机，大家项目里更常用哪种？</p>"),
        ("admin", "Java 反射在实际项目里有哪些合理用途", "技术,讨论", 0, 0, 0,
         "<p>框架底层用得很多，业务代码里是不是应该少用？想听听实践经验。</p>"),
    ]),
    2: ("Web前端", [
        ("board_owner_web", "Vue 3 Composition API 一个月上手心得", "分享,技术", 0, 0, 1,
         "<p>从 Options API 转 Composition API，ref/reactive、computed、watch 的用法和组件拆分思路。</p>"),
        ("user_test2", "CSS Flex 布局居中七种写法汇总", "分享,技术", 0, 0, 0,
         "<p>justify-content + align-items、margin auto、grid place-items 等，整理成备忘清单。</p>"),
        ("user_test1", "React useEffect 依赖数组总是搞不懂", "求助,技术", 15, 0, 0,
         "<p>空数组、不传、传 [a,b] 分别是什么效果？为什么有时候会无限请求？</p>"),
        ("admin", "原生 JavaScript 事件委托实战笔记", "技术,分享", 0, 0, 0,
         "<p>动态列表用事件委托绑在父元素上，讲了 target 和 currentTarget 的区别。</p>"),
        ("user_test3", "Tailwind CSS 值得在项目里引入吗", "讨论", 0, 0, 0,
         "<p>类名很长但开发快，和 Bootstrap、手写 CSS 比大家更推荐哪种？</p>"),
        ("board_owner_web", "Vite 和 Webpack 该怎么选", "讨论,技术", 0, 0, 0,
         "<p>新课程项目默认 Vite，老项目还是 Webpack。迁移成本、生态、HMR 体验大家聊聊。</p>"),
        ("board_owner_java", "浏览器跨域 CORS 终于搞懂了", "分享,技术", 0, 0, 0,
         "<p>简单请求、预检请求、Access-Control-Allow-Origin 头，以及为什么 Postman 不跨域但浏览器会拦。</p>"),
        ("user_test2", "TypeScript 泛型 extends 约束看不懂", "求助,技术", 10, 0, 0,
         "<p>&lt;T extends keyof U&gt; 这种写法脑子转不过来，有没有入门级讲解？</p>"),
        ("user_test3", "移动端 rem 适配方案分享", "分享", 0, 0, 0,
         "<p>flexible 方案 + postcss-pxtorem，记录设计稿 375 时的根字体计算方式。</p>"),
        ("board_owner_cpp", "用 CSS 变量实现暗黑模式切换", "技术,分享", 0, 0, 0,
         "<p>:root 定义颜色变量，data-theme=dark 覆盖，配合 localStorage 记住用户偏好。</p>"),
        ("admin", "ECharts 图表窗口 resize 不自适应怎么办", "求助,技术", 0, 0, 0,
         "<p>侧边栏折叠后图表宽度不对，resize 事件加了也不灵，求正确写法。</p>"),
        ("board_owner_web", "我的前端学习路线：HTML到框架", "分享,讨论", 0, 0, 0,
         "<p>HTML/CSS/JS → ES6 → Vue/React 选一深入 → 工程化/TypeScript。</p>"),
        ("user_test1", "Bootstrap 5 栅格系统复习笔记", "技术,分享", 0, 0, 0,
         "<p>container、row、col 断点，以及 offset 和 order 的用法，大作业布局够用。</p>"),
        ("board_owner_life", "网页配色工具推荐几个", "分享", 0, 0, 0,
         "<p>coolors、Adobe Color，做论坛 UI 时调粉蓝配色用得上。</p>"),
        ("user_test2", "前端性能：图片懒加载怎么实现", "技术,讨论", 0, 0, 0,
         "<p>loading=lazy、Intersection Observer 两种思路，大家更常用哪种？</p>"),
    ]),
    3: ("生活杂谈", [
        ("user_test1", "学校食堂哪个窗口最好吃？求推荐", "讨论", 0, 0, 0,
         "<p>吃了三年还没吃遍，面食、麻辣香锅、轻食大家最常去哪家？</p>"),
        ("user_test2", "这周末城里有什么值得逛的展", "讨论,分享", 0, 0, 0,
         "<p>想出门走走，博物馆、市集、免费展都可以，同城的朋友来安利一下。</p>"),
        ("board_owner_life", "熬夜之后第二天怎么补救", "分享", 0, 0, 0,
         "<p>不是鼓励熬夜…实验周没办法。多喝水、补觉、少咖啡，听听大家办法。</p>"),
        ("user_test3", "求推荐两百以内蓝牙耳机", "求助", 10, 0, 0,
         "<p>通勤听网课，降噪不强求，佩戴舒服、延迟别太高就行。</p>"),
        ("admin", "最近看的一部电影想安利给大家", "分享", 0, 0, 0,
         "<p>不剧透，只说节奏和演技在线，适合期末放松看一部。</p>"),
        ("user_test2", "室友打呼噜睡不着怎么办", "讨论", 0, 0, 0,
         "<p>耳塞试了还是吵，又不好意思提，有没有不伤和气的解决办法…</p>"),
        ("board_owner_life", "校园里的猫，晒晒你们拍到的", "分享", 0, 0, 0,
         "<p>图书馆门口那只橘猫又胖了。欢迎晒图，云吸猫。</p>"),
        ("user_test1", "二手自行车交易注意事项", "分享,讨论", 0, 0, 0,
         "<p>毕业季很多转让，怎么验车况、怎么防骗，简单列了几条。</p>"),
        ("board_owner_java", "毕业直接工作还是考研", "讨论", 0, 0, 0,
         "<p>身边同学选择不一样，想听听过来人的理由，理性交流。</p>"),
        ("user_test3", "夏天教室没空调怎么熬", "讨论", 0, 0, 0,
         "<p>小风扇、冰贴、坐门口…还有啥降温妙招？</p>"),
        ("admin", "外卖凑满减红包小技巧分享", "分享", 0, 0, 0,
         "<p>联合下单、会员日、错峰点单，省下的都是奶茶钱。</p>"),
        ("user_test2", "灌水：今天你那儿下雨了吗", "讨论", 0, 0, 0,
         "<p>我这边上午大太阳下午暴雨，伞白带了。聊聊天气。</p>"),
        ("board_owner_web", "图书馆占座现象大家怎么看", "讨论", 0, 0, 0,
         "<p>放本书占一天合理吗？期末更紧张了，说说你们学校情况。</p>"),
        ("user_test3", "分享一家好吃的烧烤店", "分享", 0, 0, 0,
         "<p>学校东门外那家，羊肉串和烤茄子绝了，人均四十左右。</p>"),
        ("board_owner_life", "早起打卡挑战有人一起吗", "讨论,分享", 0, 0, 0,
         "<p>想养成七点前起床习惯，组队互相监督，评论报个到。</p>"),
    ]),
    5: ("c++", [
        ("board_owner_cpp", "指针和引用本质区别，新手求助", "求助,技术", 15, 0, 0,
         "<p>* 和 & 都能改原变量，什么时候必须用引用？函数参数传指针还是传引用更好？</p>"),
        ("user_test2", "STL 里 vector 和 list 怎么选", "技术,讨论", 0, 0, 0,
         "<p>频繁中间插入是不是 list 更好？但 vector 缓存友好。实际项目大家怎么权衡？</p>"),
        ("admin", "现代 C++ 学习路线分享", "分享,技术", 0, 0, 0,
         "<p>C++11/14/17 值得学的：智能指针、移动语义、lambda、auto。</p>"),
        ("board_owner_java", "Valgrind 查内存泄漏初体验", "分享,技术", 0, 0, 0,
         "<p>Linux 下 g++ -g 编译，valgrind --leak-check=full，第一次定位到 new 了没 delete。</p>"),
        ("board_owner_cpp", "虚函数表和多态实现原理讨论", "技术,讨论", 0, 0, 1,
         "<p>父类指针调子类方法，vtable 指针、虚函数绑定。欢迎纠正理解偏差。</p>"),
        ("user_test3", "CMake 构建多文件项目入门", "分享,技术", 0, 0, 0,
         "<p>add_executable、target_include_directories 最小示例，告别单文件 g++ 命令行。</p>"),
        ("user_test2", "sort 自定义比较器几种写法", "分享", 0, 0, 0,
         "<p>lambda、函数对象、greater&lt;int&gt;()，结构体按字段排序示例。</p>"),
        ("user_test1", "模板特化和偏特化区别求助", "求助,技术", 10, 0, 0,
         "<p>看书越看越晕，有没有简单例子说明 full specialization 和 partial specialization？</p>"),
        ("admin", "RAII 管理文件句柄小示例", "技术,分享", 0, 0, 0,
         "<p>构造函数打开文件，析构自动 fclose，异常安全比裸指针靠谱。</p>"),
        ("board_owner_cpp", "constexpr 和 const 到底差在哪", "讨论,技术", 0, 0, 0,
         "<p>编译期常量、consteval C++20 新东西，欢迎拍砖。</p>"),
        ("user_test3", "链表反转：迭代版和递归版对照", "分享,技术", 0, 0, 0,
         "<p>leetcode 经典题，贴了两种写法并注释指针变化过程，复习用。</p>"),
        ("board_owner_cpp", "【置顶】C++ 板块学习资源汇总", "公告,技术", 0, 1, 0,
         "<p>推荐 cppreference、Effective Modern C++、《C++ Primer》章节顺序。提问请带编译器版本和报错。</p>"),
        ("user_test1", "头文件 ifndef 和 pragma once 用哪个", "讨论,技术", 0, 0, 0,
         "<p>据说 pragma once 更简洁但可移植性有争议，项目里大家怎么选？</p>"),
        ("board_owner_web", "从 Java 转学 C++ 感觉内存好难", "讨论", 0, 0, 0,
         "<p>习惯了 GC，现在什么都要自己管，有没有过渡学习建议？</p>"),
        ("admin", "位运算在算法题里的常见技巧", "技术,分享", 0, 0, 0,
         "<p>与、或、异或、移位，判断奇偶、交换变量、统计 1 的个数，刷题备忘。</p>"),
    ]),
}

users = [
    "admin", "user_test1", "user_test2", "user_test3",
    "board_owner_java", "board_owner_web", "board_owner_life", "board_owner_cpp",
]


def esc(s: str) -> str:
    return s.replace("'", "''")


def reply_text(title: str, board_id: int, j: int) -> str:
    if "求助" in title or "求推荐" in title or "怎么办" in title:
        texts = [
            "<p>我之前也卡在这，可以按楼主说的环境先排查一遍。</p>",
            "<p>蹲一个大佬，同问，最好带个最小可复现例子。</p>",
            "<p>建议把报错日志贴完整，信息越多越容易定位。</p>",
        ]
    elif "公告" in title or "【置顶】" in title:
        texts = [
            "<p>收到，后续发帖会注意标签和规范。</p>",
            "<p>感谢版主整理，新人入门很有用。</p>",
        ]
    elif board_id == 3:
        texts = [
            "<p>哈哈同感，说得也太真实了。</p>",
            "<p>马克一下，周末去试试楼主说的。</p>",
            "<p>我们寝室也是这情况，握个手。</p>",
        ]
    else:
        texts = [
            "<p>写得清楚，正好复习用，感谢分享。</p>",
            "<p>补充一个点：文档里第三章也讲了类似内容。</p>",
            "<p>收藏了，项目里最近正好用到。</p>",
            "<p>有个小细节可以改成 XX 写法会更稳。</p>",
        ]
    return texts[(j + board_id) % len(texts)]


def main() -> None:
    lines = [
        "-- 论坛种子数据：清理 37 条旧测试帖，各板块插入 15 条新帖及回复",
        "-- 执行：mysql -u root -p bbs_db < docs/数据库/测试数据/论坛种子数据.sql",
        "USE bbs_db;",
        "",
        "-- ========== 1. 清理全部帖子及关联数据 ==========",
        "DELETE rl FROM reply_likes rl INNER JOIN replies r ON rl.reply_id = r.id;",
        "DELETE FROM replies;",
        "DELETE FROM likes;",
        "DELETE FROM favorites;",
        "DELETE FROM notifications WHERE post_id IS NOT NULL;",
        "DELETE FROM browse_histories;",
        "DELETE FROM posts;",
        "",
        "-- ========== 2. 插入帖子（每板块 15 条） ==========",
    ]

    post_titles = []
    day = 90
    for board_id, (bname, posts) in boards.items():
        lines.append(f"-- {bname} (board_id={board_id})")
        for i, (author, title, tags, reward, is_top, is_essence, content) in enumerate(posts):
            vc = 80 + (board_id * 17 + i * 13) % 420
            lc = (i * 3 + board_id) % 18
            fc = (i + board_id) % 7
            day -= 1
            lines.append(
                "INSERT INTO posts (board_id, user_id, title, content, reward_points, bounty_claimed, "
                "is_top, is_essence, audit_status, view_count, like_count, favorite_count, tags, created_at) VALUES ("
                f"{board_id}, (SELECT id FROM users WHERE username='{author}' LIMIT 1), "
                f"'{esc(title)}', '{esc(content)}', {reward}, 0, {is_top}, {is_essence}, 1, "
                f"{vc}, {lc}, {fc}, '{tags}', DATE_SUB(NOW(), INTERVAL {day} DAY));"
            )
            post_titles.append((title, author, board_id))
        lines.append("")

    lines.append("-- ========== 3. 插入回复（每帖 2~3 条，部分含楼中楼） ==========")
    for idx, (title, author, board_id) in enumerate(post_titles):
        reply_count = 3 if idx % 3 == 0 else 2
        for j in range(reply_count):
            ruser = users[(idx * 3 + j + board_id) % len(users)]
            if ruser == author:
                ruser = users[(idx * 3 + j + board_id + 1) % len(users)]
            rcontent = esc(reply_text(title, board_id, j))
            hours = (idx * 5 + j * 11 + 2) % 240
            likes = (j + idx) % 5
            lines.append(
                "INSERT INTO replies (post_id, user_id, parent_id, content, like_count, created_at) VALUES ("
                f"(SELECT id FROM posts WHERE title='{esc(title)}' AND board_id={board_id} LIMIT 1), "
                f"(SELECT id FROM users WHERE username='{ruser}' LIMIT 1), NULL, "
                f"'{rcontent}', {likes}, DATE_SUB(NOW(), INTERVAL {hours} HOUR));"
            )
        if idx % 5 == 0:
            ruser = users[(idx + 2) % len(users)]
            nested = esc("<p>回复楼上：说得对，我再补一句，实践一下就更清楚了。</p>")
            hours2 = (idx * 7 + 5) % 200
            lines.append(
                "INSERT INTO replies (post_id, user_id, parent_id, content, created_at) VALUES ("
                f"(SELECT id FROM posts WHERE title='{esc(title)}' AND board_id={board_id} LIMIT 1), "
                f"(SELECT id FROM users WHERE username='{ruser}' LIMIT 1), "
                f"(SELECT r.id FROM replies r JOIN posts p ON r.post_id=p.id "
                f"WHERE p.title='{esc(title)}' AND p.board_id={board_id} ORDER BY r.id LIMIT 1), "
                f"'{nested}', DATE_SUB(NOW(), INTERVAL {hours2} HOUR));"
            )

    lines.extend([
        "",
        "SELECT b.name AS board, COUNT(*) AS posts FROM posts p JOIN boards b ON p.board_id=b.id GROUP BY b.name;",
        "SELECT COUNT(*) AS total_posts FROM posts;",
        "SELECT COUNT(*) AS total_replies FROM replies;",
        "SELECT u.username, COUNT(*) AS posts FROM posts p JOIN users u ON p.user_id=u.id GROUP BY u.username ORDER BY posts DESC;",
    ])

    out = r"d:\JAVA\JAVAprojects\WebFinalWork\docs\数据库\测试数据\论坛种子数据.sql"
    with open(out, "w", encoding="utf-8") as f:
        f.write("\n".join(lines) + "\n")
    print(f"Wrote {out} ({len(lines)} lines, {len(post_titles)} posts)")


if __name__ == "__main__":
    main()
