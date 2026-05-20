package com.fzsoft.wec.module.assessment.caide.dto;

import java.io.Serializable;

import lombok.Data;

/**
 * 评测结果响应 DTO（提交后返回）
 *
 * @author fzsoft
 */
@Data
public class AssessmentResultResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 评测编号 */
    private String assessmentNo;

    /** CAIDE 总分 */
    private Integer totalScore;

    /** 风险等级编码 */
    private String riskLevel;

    /** 风险等级标题 */
    private String riskTitle;

    /** 风险解读 */
    private String riskDescription;

    /** 健康建议 */
    private String suggestion;

    /** 提交时间 */
    private String submitTime;
}
