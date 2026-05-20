package com.fzsoft.wec.module.assessment.caide.dto;

import java.io.Serializable;
import java.util.List;

import lombok.Data;

/**
 * 评测历史列表响应 DTO
 *
 * @author fzsoft
 */
@Data
public class AssessmentHistoryResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 总记录数 */
    private Integer total;

    /** 历史记录列表 */
    private List<HistoryItem> list;

    /**
     * 单条历史记录
     */
    @Data
    public static class HistoryItem implements Serializable {

        private static final long serialVersionUID = 1L;

        /** 评测编号 */
        private String assessmentNo;

        /** CAIDE 总分 */
        private Integer totalScore;

        /** 风险等级编码 */
        private String riskLevel;

        /** 提交时间 */
        private String submitTime;
    }
}
