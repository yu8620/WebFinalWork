-- C++ 板块分页测试数据（board_id=5，共 15 条，每页 10 条应出现 2 页）
USE bbs_db;

SET @board_id = (SELECT id FROM boards WHERE name = 'c++' LIMIT 1);
SET @user_id = (SELECT id FROM users WHERE username = 'admin' LIMIT 1);

INSERT INTO posts (board_id, user_id, title, content, reward_points, is_top, is_essence, tags, created_at) VALUES
(@board_id, @user_id, 'C++ 入门：Hello World 与环境配置', '<p>第一篇：配置 MinGW / MSVC，写出第一个 C++ 程序。</p>', 0, 0, 0, '技术', DATE_SUB(NOW(), INTERVAL 15 DAY)),
(@board_id, @user_id, '指针与引用的区别（求助）', '<p>总是搞混 * 和 &amp;，求大佬图解说明。</p>', 5, 0, 0, '求助', DATE_SUB(NOW(), INTERVAL 14 DAY)),
(@board_id, @user_id, 'STL vector 常用操作分享', '<p>push_back、reserve、emplace_back 的性能对比笔记。</p>', 0, 0, 1, '分享', DATE_SUB(NOW(), INTERVAL 13 DAY)),
(@board_id, @user_id, '现代 C++：auto 与范围 for 讨论', '<p>C++11 之后写法变简洁了，大家更喜欢哪种风格？</p>', 0, 0, 0, '讨论', DATE_SUB(NOW(), INTERVAL 12 DAY)),
(@board_id, @user_id, '期末复习：类与对象考点汇总', '<p>封装、继承、多态、虚函数表—考前速记。</p>', 0, 0, 0, '技术', DATE_SUB(NOW(), INTERVAL 11 DAY)),
(@board_id, @user_id, '内存泄漏排查工具推荐', '<p>Valgrind、Visual Studio 诊断工具使用心得。</p>', 0, 0, 0, '分享', DATE_SUB(NOW(), INTERVAL 10 DAY)),
(@board_id, @user_id, '模板元编程看不懂怎么办', '<p>SFINAE、constexpr 看得头大，有没有入门资料？</p>', 0, 0, 0, '求助', DATE_SUB(NOW(), INTERVAL 9 DAY)),
(@board_id, @user_id, '智能指针 shared_ptr 线程安全吗', '<p>引用计数原子操作相关讨论。</p>', 0, 0, 0, '讨论', DATE_SUB(NOW(), INTERVAL 8 DAY)),
(@board_id, @user_id, 'C++20 模块（Modules）体验', '<p>import std 是否真的减少编译时间？</p>', 0, 0, 0, '技术', DATE_SUB(NOW(), INTERVAL 7 DAY)),
(@board_id, @user_id, '作业答疑：链表反转实现', '<p>迭代版和递归版代码对照，欢迎拍砖。</p>', 0, 0, 0, '求助', DATE_SUB(NOW(), INTERVAL 6 DAY)),
(@board_id, @user_id, '第11帖：排序算法复杂度对比', '<p>快排、堆排、归并在不同数据规模下的表现。</p>', 0, 0, 0, '技术', DATE_SUB(NOW(), INTERVAL 5 DAY)),
(@board_id, @user_id, '第12帖：文件 IO 与二进制读写', '<p>fstream 读写 struct 时注意对齐和跨平台。</p>', 0, 0, 0, '分享', DATE_SUB(NOW(), INTERVAL 4 DAY)),
(@board_id, @user_id, '第13帖：多线程 std::thread 入门', '<p>join、detach、mutex 基本用法示例。</p>', 0, 0, 0, '技术', DATE_SUB(NOW(), INTERVAL 3 DAY)),
(@board_id, @user_id, '第14帖：RAII 思想实践', '<p>用类管理资源，异常安全如何保证？</p>', 0, 0, 0, '讨论', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(@board_id, @user_id, '第15帖：分页测试专用—最新一篇', '<p>这是第 15 条帖子，用于验证板块列表第二页与「下一页」按钮。</p>', 0, 1, 0, '公告', DATE_SUB(NOW(), INTERVAL 1 DAY));

SELECT COUNT(*) AS total_posts FROM posts WHERE board_id = @board_id;
