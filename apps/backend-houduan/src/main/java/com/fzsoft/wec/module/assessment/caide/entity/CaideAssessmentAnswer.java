package com.fzsoft.wec.module.assessment.caide.entity;

import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/**
 * CAIDE 评测答案明细实体
 *
 * @author fzsoft
 */
@Data
@TableName("caide_assessment_answer")
public class CaideAssessmentAnswer implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 关联评测记录ID */
    @TableField("assessment_id")
    private Long assessmentId;

    /** 题目序号（1～7） */
    @TableField("question_index")
    private Integer questionIndex;

    /** 选中选项序号 */
    @TableField("option_index")
    private Integer optionIndex;

    /** 选项文本 */
    @TableField("option_text")
    private String optionText;

    /** 该选项对应分值 */
    @TableField("score")
    private Integer score;
}
