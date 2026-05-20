package com.fzsoft.wec.module.assessment.caide.dto;

import java.io.Serializable;
import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import lombok.Data;

/**
 * 评测提交请求 DTO
 *
 * @author fzsoft
 */
@Data
public class AssessmentSubmitRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户答案列表（必须为7道题） */
    @NotNull(message = "答案列表不能为空")
    @Size(min = 7, max = 7, message = "答案列表必须包含7道题目")
    @Valid
    private List<UserAnswerItem> answers;

    /**
     * 单道题目答案
     */
    @Data
    public static class UserAnswerItem implements Serializable {

        private static final long serialVersionUID = 1L;

        /** 题目序号（1～7） */
        @NotNull(message = "题目序号不能为空")
        private Integer questionIndex;

        /** 选中选项序号 */
        @NotNull(message = "选项序号不能为空")
        private Integer optionIndex;
    }
}
