# 数据库初始化

-- 创建库
create database if not exists gz_db;

-- 切换库
use gz_db;

-- 用户表
-- auto-generated definition
create table user
(
    id           bigint auto_increment comment 'id'
        primary key,
    email        varchar(32)                           null comment '个人邮箱(账号)',
    userPassword varchar(512)                          null comment '密码',
    unionId      varchar(64)                           null comment '微信开放平台id',
    openId       varchar(64)                           null comment '微信小程序openId',
    userName     varchar(256)                          null comment '用户昵称',
    userAvatar   varchar(1024)                         null comment '用户头像',
    userProfile  varchar(512)                          null comment '用户简介',
    userRole     varchar(16) default 'user'            not null comment '用户角色：user/admin/ban',
    createTime   datetime    default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime   datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete     tinyint     default 0                 not null comment '是否删除',
    gender       tinyint     default 2                 null comment '0-女，1-男，2-未知'
)
    comment '用户' collate = utf8mb4_unicode_ci;

create index idx_unionId
    on user (openId);


-- 帖子表
create table if not exists post
(
    id         bigint auto_increment comment 'id' primary key,
    title      varchar(512)                       null comment '标题',
    content    text                               null comment '内容',
    tags       varchar(1024)                      null comment '标签列表（json 数组）',
    thumbNum   int      default 0                 not null comment '点赞数',
    favourNum  int      default 0                 not null comment '收藏数',
    userId     bigint                             not null comment '创建用户 id',
    createTime datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete   tinyint  default 0                 not null comment '是否删除',
    index idx_userId (userId)
) comment '帖子' collate = utf8mb4_unicode_ci;

-- 帖子点赞表（硬删除）
create table if not exists post_thumb
(
    id         bigint auto_increment comment 'id' primary key,
    postId     bigint                             not null comment '帖子 id',
    userId     bigint                             not null comment '创建用户 id',
    createTime datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    index idx_postId (postId),
    index idx_userId (userId)
) comment '帖子点赞';

-- 帖子收藏表（硬删除）
create table if not exists post_favour
(
    id         bigint auto_increment comment 'id' primary key,
    postId     bigint                             not null comment '帖子 id',
    userId     bigint                             not null comment '创建用户 id',
    createTime datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    index idx_postId (postId),
    index idx_userId (userId)
) comment '帖子收藏';


-- auto-generated definition
create table chat_message
(
    id          bigint auto_increment comment '主键ID' primary key,
    type        tinyint(1)                         null comment '是否显示时间 0：否 1:是',
    content     text                               null comment '消息内容',
    contentType tinyint(1)                         null comment '内容类型 0文字1图片2视频 3:礼物',
    sender      bigint                             null comment '发送人',
    receiver    bigint                             null comment '接收人',
    isRead      varchar(1)                         null comment '是否已读',
    isLast      tinyint(1)                         null comment '是否是最后一条消息 0:否 1:是',
    status      varchar(1)                         null comment '状态',
    remarks     varchar(128)                       null comment '备注',
    createTime  datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    isDelete    tinyint  default 0                 not null comment '是否删除'
)
    comment '业务消息表' collate = utf8mb4_general_ci;

