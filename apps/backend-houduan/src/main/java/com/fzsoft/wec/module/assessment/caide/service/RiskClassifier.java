package com.fzsoft.wec.module.assessment.caide.service;

import org.springframework.stereotype.Component;

import com.fzsoft.wec.module.assessment.caide.enums.RiskLevel;

/**
 * CAIDE 风险分级服务
 * <p>
 * 根据分数区间返回对应 RiskLevel：
 * <ul>
 *   <li>0～7 → LOW（低风险）</li>
 *   <li>8～14 → MEDIUM_LOW（中低风险）</li>
 *   <li>15～21 → MEDIUM_HIGH（中高风险）</li>
 *   <li>22～30 → HIGH（高风险）</li>
 *   <li>&gt;30 → HIGH（高风险）</li>
 * </ul>
 * </p>
 *
 * @author fzsoft
 */
@Component
public class RiskClassifier {

    /**
     * 根据 CAIDE 总分判定风险等级
     *
     * @param score CAIDE 总分
     * @return 风险等级枚举
     */
    public RiskLevel classify(int score) {
        if (score <= 7) {
            return RiskLevel.LOW;
        }
        if (score <= 14) {
            return RiskLevel.MEDIUM_LOW;
        }
        if (score <= 21) {
            return RiskLevel.MEDIUM_HIGH;
        }
        return RiskLevel.HIGH; // 22~30 或 >30
    }
}
