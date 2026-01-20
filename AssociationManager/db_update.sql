-- 社团管理系统数据库更新脚本
-- 新增功能：站内消息、文件上传、数据统计、导出功能

USE association_manager;

-- 1. 创建站内消息表
CREATE TABLE IF NOT EXISTS `messages` (
  `id` varchar(50) NOT NULL COMMENT '消息ID',
  `title` varchar(200) NOT NULL COMMENT '消息标题',
  `content` text COMMENT '消息内容',
  `type` int(11) DEFAULT 0 COMMENT '消息类型: 0-系统通知 1-申请通知 2-审批结果 3-活动通知',
  `sender_id` varchar(50) DEFAULT NULL COMMENT '发送者ID',
  `receiver_id` varchar(50) NOT NULL COMMENT '接收者ID',
  `is_read` int(11) DEFAULT 0 COMMENT '是否已读: 0-未读 1-已读',
  `create_time` varchar(50) DEFAULT NULL COMMENT '创建时间',
  `ref_id` varchar(50) DEFAULT NULL COMMENT '关联业务ID',
  PRIMARY KEY (`id`),
  KEY `idx_receiver` (`receiver_id`),
  KEY `idx_is_read` (`is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站内消息表';

-- 2. 用户表添加头像字段
ALTER TABLE `users` ADD COLUMN `avatar` varchar(255) DEFAULT NULL COMMENT '用户头像' AFTER `type`;

-- 3. 社团表添加Logo和简介字段
ALTER TABLE `teams` ADD COLUMN `logo` varchar(255) DEFAULT NULL COMMENT '社团Logo' AFTER `type_id`;
ALTER TABLE `teams` ADD COLUMN `description` text COMMENT '社团简介' AFTER `logo`;

-- 4. 活动表添加图片和审批状态字段
ALTER TABLE `activities` ADD COLUMN `image` varchar(255) DEFAULT NULL COMMENT '活动图片' AFTER `team_id`;
ALTER TABLE `activities` ADD COLUMN `status` int(11) DEFAULT 1 COMMENT '审批状态: 0-待审批 1-已通过 2-已拒绝' AFTER `image`;

-- 5. 申请记录表添加拒绝原因字段
ALTER TABLE `apply_logs` ADD COLUMN `reason` varchar(500) DEFAULT NULL COMMENT '拒绝原因' AFTER `status`;

-- 6. 插入一些测试消息数据
INSERT INTO `messages` (`id`, `title`, `content`, `type`, `sender_id`, `receiver_id`, `is_read`, `create_time`, `ref_id`) VALUES
('msg001', '欢迎使用社团管理系统', '您好，欢迎使用社团管理系统！如有任何问题，请联系管理员。', 0, 'system', '1689228116467', 0, '2026-01-15 10:00:00', NULL),
('msg002', '系统更新通知', '系统已完成升级，新增了站内消息、数据统计、文件上传等功能。', 0, 'system', '1689228116467', 0, '2026-01-15 10:30:00', NULL);

-- 完成
SELECT '数据库更新完成！' AS message;
