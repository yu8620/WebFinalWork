-- 模块F：帖子审核状态（增量迁移脚本）
-- 说明：全新部署请直接使用 docs/数据库/完整建表-最新版.sql（已含 audit_status）
-- 仅对旧库升级时执行本脚本

USE bbs_db;

-- 0=待审核 1=已通过 2=已驳回
ALTER TABLE posts
    ADD COLUMN audit_status TINYINT NOT NULL DEFAULT 1 COMMENT '0待审核 1已通过 2已驳回'
    AFTER is_essence;

UPDATE posts SET audit_status = 1 WHERE audit_status IS NULL;
