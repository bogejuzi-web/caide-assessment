package com.fzsoft.wec.module.assessment.caide.config;

/**
 * CAIDE 问卷分值映射配置
 * <p>
 * SCORE_MAP[questionIndex-1][optionIndex] = 对应分值
 * </p>
 *
 * @author fzsoft
 */
public class CaideQuestionConfig {

    private CaideQuestionConfig() {
        // 工具类禁止实例化
    }

    /**
     * 问卷分值映射表（题目序号 → 选项序号 → 分值）
     * <ul>
     *   <li>Q1 年龄: ＜47岁=0, 47～53岁=3, 54～60岁=6, ＞60岁=9</li>
     *   <li>Q2 性别: 男性=0, 女性=2</li>
     *   <li>Q3 受教育年限: ＞10年=0, 7～10年=2, ＜7年=4</li>
     *   <li>Q4 收缩压: ＜140=0, 140～159=2, ≥160=4</li>
     *   <li>Q5 BMI: ＜25=0, 25～30=2, ＞30=4</li>
     *   <li>Q6 总胆固醇: ＜6.5=0, ≥6.5=3</li>
     *   <li>Q7 身体活动水平: 规律每周运动≥3次=0, 偶尔活动不规律=2, 几乎不运动久坐为主=4</li>
     * </ul>
     */
    public static final int[][] SCORE_MAP = {
        {0, 3, 6, 9},   // Q1: 年龄
        {0, 2},          // Q2: 性别
        {0, 2, 4},       // Q3: 受教育年限
        {0, 2, 4},       // Q4: 收缩压
        {0, 2, 4},       // Q5: BMI
        {0, 3},          // Q6: 总胆固醇
        {0, 2, 4}        // Q7: 身体活动水平
    };

    /** 题目总数 */
    public static final int TOTAL_QUESTIONS = 7;

    /** 总分上限 */
    public static final int MAX_SCORE = 30;

    /**
     * 获取指定题目的合法选项数量
     *
     * @param questionIndex 题目序号（1-based）
     * @return 选项数量
     */
    public static int getOptionCount(int questionIndex) {
        return SCORE_MAP[questionIndex - 1].length;
    }
}
