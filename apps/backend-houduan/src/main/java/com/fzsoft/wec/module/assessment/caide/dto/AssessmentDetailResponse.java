package com.fzsoft.wec.module.assessment.caide.dto;

import java.io.Serializable;
import java.util.List;

import lombok.Data;

/**
 * 评测详情响应 DTO
 *
 * @author fzsoft
 */
@Data
public class AssessmentDetailResponse implements Serializable {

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

    /** 答案明细列表 */
    private List<AnswerDetail> answers;

    /**
     * 单道题目答案详情
     */
    @Data
    public static class AnswerDetail implements Serializable {

        private static final long serialVersionUID = 1L;

        /** 题目序号 */
        private Integer questionIndex;

        /** 题目标题 */
        private String questionTitle;

        /** 选项文本 */
        private String optionText;

        /** 该选项对应分值 */
        private Integer score;
    }
}
