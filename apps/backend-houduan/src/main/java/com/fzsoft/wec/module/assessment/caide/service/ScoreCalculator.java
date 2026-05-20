package com.fzsoft.wec.module.assessment.caide.service;

import java.util.List;

import org.springframework.stereotype.Component;

import com.fzsoft.wec.module.assessment.caide.config.CaideQuestionConfig;
import com.fzsoft.wec.module.assessment.caide.dto.AssessmentSubmitRequest.UserAnswerItem;

/**
 * CAIDE 评分计算服务
 * <p>
 * 根据 SCORE_MAP 累加各题选项分值，总分上限为 30。
 * </p>
 *
 * @author fzsoft
 */
@Component
public class ScoreCalculator {

    /**
     * 计算 CAIDE 总分
     *
     * @param answers 用户答案列表（7道题）
     * @return CAIDE 总分（0～30）
     */
    public int calculate(List<UserAnswerItem> answers) {
        int totalScore = 0;
        for (UserAnswerItem answer : answers) {
            int qIdx = answer.getQuestionIndex() - 1; // 转为 0-based
            int oIdx = answer.getOptionIndex();
            totalScore += CaideQuestionConfig.SCORE_MAP[qIdx][oIdx];
        }
        return Math.min(totalScore, CaideQuestionConfig.MAX_SCORE);
    }
}
