CREATE DATABASE IF NOT EXISTS microblog
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE microblog;

CREATE TABLE IF NOT EXISTS post
(
    id         BIGINT     NOT NULL AUTO_INCREMENT COMMENT '主键',
    content    TEXT       NOT NULL COMMENT '文字内容',
    deleted    TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记: 0未删除, 1已删除',
    created_at DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    updated_at DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_created_at (created_at),
    INDEX idx_deleted_created (deleted, created_at)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='记录表';

CREATE TABLE IF NOT EXISTS post_image
(
    id                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    post_id           BIGINT       NOT NULL COMMENT '记录ID',
    bucket_name       VARCHAR(100) NOT NULL COMMENT 'MinIO bucket名称',
    object_name       VARCHAR(500) NOT NULL COMMENT 'MinIO对象名',
    thumb_object_name VARCHAR(500) COMMENT 'MinIO缩略图对象名',
    original_name     VARCHAR(255) COMMENT '原始文件名',
    content_type      VARCHAR(100) COMMENT '文件MIME类型',
    file_size         BIGINT COMMENT '文件大小(字节)',
    sort_order        INT          NOT NULL DEFAULT 0 COMMENT '排序号',
    created_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_post_id (post_id),
    INDEX idx_object_name (object_name)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='图片元数据表';

CREATE TABLE IF NOT EXISTS auth_token
(
    id           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    token        VARCHAR(64) NOT NULL COMMENT '认证令牌',
    created_at   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    last_used_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '最后使用时间',
    PRIMARY KEY (id),
    UNIQUE INDEX idx_token (token)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='认证令牌表';
