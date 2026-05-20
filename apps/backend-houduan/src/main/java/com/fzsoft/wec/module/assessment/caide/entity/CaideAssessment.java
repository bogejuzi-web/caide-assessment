package com.fzsoft.wec.module.assessment.caide.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/**
 * CAIDE 评测主记录实体
 *
 * @author fzsoft
 */
@Data
@TableName("caide_assessment")
public class CaideAssessment implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 评测编号（CAIDE + YYYYMMDD + 5位序号） */
    @TableField("assessment_no")
    private String assessmentNo;

    /** 用户ID */
    @TableField("user_id")
    private Long userId;

    /** CAIDE 总分（0～30） */
    @TableField("total_score")
    private Integer totalScore;

    /** 风险等级枚举（low/medium_low/medium_high/high） */
    @TableField("risk_level")
    private String riskLevel;

    /** 提交时间 */
    @TableField("submit_time")
    private LocalDateTime submitTime;

    /** 创建时间 */
    @TableField("create_time")
    private LocalDateTime createTime;
}
