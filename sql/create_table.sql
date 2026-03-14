create database if not exists 'ai_market'; -- 需要先新建数据库

use 'ai_market';

-- 注册的时候默认把账号作为user_name
create table if not exists user
(
    id           bigint        auto_increment          not null comment 'id' primary key,
    user_account  varchar(256)                         not null comment '账号',
    user_password varchar(512)                         not null comment '密码',
    phone        varchar(20)                            null comment '手机号',
    email        varchar(256)                           null comment '邮箱',
    open_id      varchar(256)                           null comment '微信openid',
    user_name     varchar(256)                           null comment '用户昵称',
    user_avatar   varchar(1024)                          null comment '用户头像',
    user_profile  varchar(512)                           null comment '用户简介',
    user_role     varchar(256) default 'user'            not null comment '用户角色：user/admin',
    edit_time     datetime     default CURRENT_TIMESTAMP not null comment '编辑时间',
    create_time   datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time   datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    is_delete     tinyint      default 0                 not null comment '是否删除',
    vip_expire_time datetime     null comment '会员过期时间',
    vip_code       varchar(128) null comment '会员兑换码',
    vip_number     bigint       null comment '会员编号',
    share_code     varchar(20)  DEFAULT NULL COMMENT '分享码',
    invite_user    bigint       DEFAULT NULL COMMENT '邀请用户 id',
    UNIQUE KEY uk_user_account (user_account),
    INDEX idx_vip_number(vip_number),
    INDEX idx_phone(phone),
    INDEX idx_open_id(open_id)
) comment '用户' collate = utf8mb4_unicode_ci;

-- 这个暂时不暴露外部，不允许普通用户自己创建
-- 创建文件就是用appId拼接文件生成类型，默认文件生成类型是txt
create table if not exists app
(
    id          bigint not null  auto_increment  comment '主键id，作为文件夹生成路径' primary key,
    app_name     varchar(256)     null comment '应用名称',
    cover       varchar(512)      null comment '应用封面',
    system_prompt  text           not  null comment '应用系统提示词，创建应用的时候需要，可以考虑添加缓存',
    type         varchar(64)      null comment '应用标签，比如[规则怪谈，恐怖, 言情]',
    description text              null comment '应用描述',
    file_gen_type varchar(64)     null comment '文件生成类型(通过枚举生成，比如txt，word，pdf，md)',
    priority    int  default 0   not null comment '优先级，可以先冗余一下，后面只展示冗余的，只有大于1的才展示',
    user_id      bigint           not null comment '创建用户id',
    edit_time    datetime         default CURRENT_TIMESTAMP not null comment '编辑时间',
    create_time  datetime         default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time  datetime         default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    uses_cnt   int              default 0 not null comment '使用次数',
    is_delete    tinyint          default 0 not null comment '是否删除(0:未删除,1:已删除)',
    INDEX idx_app_name(app_name),             -- 提升基于应用名称查询的速度
    INDEX idx_user_id(user_id),            -- 提升基于用户id查询的速度
    INDEX idx_priority_uses_cnt_create_time(priority, uses_cnt, create_time)  -- 提升基于优先级，使用次数，创建时间排序的速度
) comment '应用表' collate=utf8mb4_unicode_ci;

-- 索引设计师因为首先根据应用ID查询然后查询相应的用户ID，然后根据时间排序，后面可以用explain验证一下
create table if not exists chat_history (
    id       bigint  auto_increment  not null comment '主键id' primary key,
    user_id  bigint                 not null comment '用户id',
    app_id   bigint                 not null comment '应用id',
    message  text                   not null comment '对话内容',
    message_role     varchar(32)            not null comment '消息类型 (用户/AI)',
    create_time   datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    is_delete    tinyint  default 0      not null comment '是否删除 0代表没有删除',
    INDEX   idx_appId_userId(app_id, user_id, create_time)
);

-- 在相应的应用下面创建书籍
create table if not exists book (
    id  bigint auto_increment comment '主键id' primary key,
    user_id bigint not null comment '用户id',
    app_id  bigint not null comment '应用id',
    title varchar(256) not null comment '书籍标题',
    uri   varchar(256) not null comment '记录在minIo中的相对位置',
    cover varchar(512) null comment '书籍封面',
    description text null comment '书籍描述',
    downloads bigint default 0 not null comment '下载次数',
    is_public  tinyint default 0 not null comment '是否公开(0:私密,1:公开)',
    create_time datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    UNIQUE KEY uri_unique(uri), -- 保证uri唯一
    INDEX idx_user_id_app_id_create_time(user_id, app_id, create_time) -- 提升基于用户id和应用id查询的速度,之所以这么设计因为可能会列出来用户下面所有Books，然后基于createTime排序
)
