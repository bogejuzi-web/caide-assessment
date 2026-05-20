package com.fzsoft.wec.module.assessment.caide.controller;

import javax.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fzsoft.wec.module.assessment.caide.dto.AssessmentDetailResponse;
import com.fzsoft.wec.module.assessment.caide.dto.AssessmentHistoryResponse;
import com.fzsoft.wec.module.assessment.caide.dto.AssessmentResultResponse;
import com.fzsoft.wec.module.assessment.caide.dto.AssessmentSubmitRequest;
import com.fzsoft.wec.module.assessment.caide.service.CaideAssessmentService;

import lombok.RequiredArgsConstructor;

/**
 * CAIDE 评测 REST 接口
 * <p>
 * 所有接口需要 JWT 登录态校验，用户只能查询自己的记录。
 * </p>
 *
 * @author fzsoft
 */
@RestController
@RequestMapping("/api/h5/assessment/caide")
@RequiredArgsConstructor
public class CaideAssessmentController {

    private final CaideAssessmentService assessmentService;

    /**
     * 提交评测
     * POST /api/h5/assessment/caide/submit
     */
    @PostMapping("/submit")
    public CommonResponse<AssessmentResultResponse> submit(@Valid @RequestBody AssessmentSubmitRequest request) {
        Long userId = getCurrentUserId();
        AssessmentResultResponse result = assessmentService.submit(userId, request);
        return CommonResponse.success(result);
    }

    /**
     * 查询评测历史（分页）
     * GET /api/h5/assessment/caide/history
     */
    @GetMapping("/history")
    public CommonResponse<AssessmentHistoryResponse> history(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        Long userId = getCurrentUserId();
        AssessmentHistoryResponse result = assessmentService.getHistory(userId, page, pageSize);
        return CommonResponse.success(result);
    }

    /**
     * 查询评测详情
     * GET /api/h5/assessment/caide/detail/{assessmentNo}
     */
    @GetMapping("/detail/{assessmentNo}")
    public CommonResponse<AssessmentDetailResponse> detail(@PathVariable String assessmentNo) {
        Long userId = getCurrentUserId();
        AssessmentDetailResponse result = assessmentService.getDetail(userId, assessmentNo);
        return CommonResponse.success(result);
    }

    // ========== 辅助方法 ==========

    /**
     * 获取当前登录用户ID
     * 实际项目中从 SecurityContext / JWT Token 中获取
     */
    private Long getCurrentUserId() {
        // TODO: 从 SecurityContext 获取当前用户ID
        // 示例：return StpLoginUtil.getLoginIdAsLong();
        throw new UnsupportedOperationException("需要集成项目的用户认证模块");
    }

    // ========== 通用响应包装 ==========

    /**
     * 通用响应结构（与项目统一响应格式对齐）
     */
    @lombok.Data
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class CommonResponse<T> {
        private int code;
        private String message;
        private T data;

        public static <T> CommonResponse<T> success(T data) {
            return new CommonResponse<>(200, "success", data);
        }

        public static <T> CommonResponse<T> error(int code, String message) {
            return new CommonResponse<>(code, message, null);
        }
    }
}
