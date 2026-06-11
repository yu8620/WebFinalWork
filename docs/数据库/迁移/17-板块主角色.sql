-- 板块主角色 + 测试账号（增量迁移）

USE bbs_db;

ALTER TABLE users MODIFY role ENUM('USER', 'ADMIN', 'BOARD_OWNER') DEFAULT 'USER';

INSERT INTO users (username, password, email, role, points, status)
SELECT 'board_owner_java', 'admin123', 'board_owner_java@test.com', 'BOARD_OWNER', 100, 1
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'board_owner_java');

INSERT INTO users (username, password, email, role, points, status)
SELECT 'board_owner_web', 'admin123', 'board_owner_web@test.com', 'BOARD_OWNER', 100, 1
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'board_owner_web');

INSERT INTO users (username, password, email, role, points, status)
SELECT 'board_owner_life', 'admin123', 'board_owner_life@test.com', 'BOARD_OWNER', 100, 1
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'board_owner_life');

INSERT INTO users (username, password, email, role, points, status)
SELECT 'board_owner_cpp', 'admin123', 'board_owner_cpp@test.com', 'BOARD_OWNER', 100, 1
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'board_owner_cpp');

UPDATE users SET role = 'BOARD_OWNER' WHERE username IN (
    'board_owner_java', 'board_owner_web', 'board_owner_life', 'board_owner_cpp'
);

UPDATE boards SET owner_id = (SELECT id FROM users WHERE username = 'board_owner_java' LIMIT 1)
WHERE name = 'Java技术';

UPDATE boards SET owner_id = (SELECT id FROM users WHERE username = 'board_owner_web' LIMIT 1)
WHERE name = 'Web前端';

UPDATE boards SET owner_id = (SELECT id FROM users WHERE username = 'board_owner_life' LIMIT 1)
WHERE name = '生活杂谈';

UPDATE boards SET owner_id = (SELECT id FROM users WHERE username = 'board_owner_cpp' LIMIT 1)
WHERE name = 'c++';
