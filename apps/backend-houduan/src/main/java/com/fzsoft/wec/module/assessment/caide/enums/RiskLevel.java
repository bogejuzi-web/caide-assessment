package com.fzsoft.wec.module.assessment.caide.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * CAIDE 风险等级枚举
 *
 * @author fzsoft
 */
@Getter
@AllArgsConstructor
public enum RiskLevel {

    LOW("low", "低风险"),
    MEDIUM_LOW("medium_low", "中低风险"),
    MEDIUM_HIGH("medium_high", "中高风险"),
    HIGH("high", "高风险");

    /** 枚举编码 */
    private final String code;

    /** 等级标题 */
    private final String title;

    /**
     * 根据 code 获取枚举值
     *
     * @param code 枚举编码
     * @return RiskLevel 枚举
     */
    public static RiskLevel fromCode(String code) {
        for (RiskLevel level : values()) {
            if (level.getCode().equals(code)) {
                return level;
            }
        }
        throw new IllegalArgumentException("未知的风险等级编码: " + code);
    }
}
