-- ============================================================
-- CAIDE 在线评测模块 - 数据库表结构
-- 模块：com.fzsoft.wec.module.assessment.caide
-- 版本：v2.3.1
-- ============================================================

-- 评测主记录表
CREATE TABLE `caide_assessment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `assessment_no` VARCHAR(20) NOT NULL COMMENT '评测编号（CAIDE + YYYYMMDD + 5位序号）',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `total_score` TINYINT NOT NULL COMMENT 'CAIDE 总分（0～30）',
  `risk_level` VARCHAR(20) NOT NULL COMMENT '风险等级枚举（low/medium_low/medium_high/high）',
  `submit_time` DATETIME NOT NULL COMMENT '提交时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_assessment_no` (`assessment_no`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='CAIDE评测主记录表';

-- 评测答案明细表
CREATE TABLE `caide_assessment_answer` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `assessment_id` BIGINT NOT NULL COMMENT '关联评测记录ID',
  `question_index` TINYINT NOT NULL COMMENT '题目序号（1～7）',
  `option_index` TINYINT NOT NULL COMMENT '选中选项序号',
  `option_text` VARCHAR(100) NOT NULL COMMENT '选项文本',
  `score` TINYINT NOT NULL COMMENT '该选项对应分值',
  PRIMARY KEY (`id`),
  KEY `idx_assessment_id` (`assessment_id`),
  CONSTRAINT `fk_caide_answer_assessment` FOREIGN KEY (`assessment_id`) REFERENCES `caide_assessment` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='CAIDE评测答案明细表';
