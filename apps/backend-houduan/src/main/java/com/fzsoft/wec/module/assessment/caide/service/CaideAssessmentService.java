package com.fzsoft.wec.module.assessment.caide.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fzsoft.wec.module.assessment.caide.config.CaideQuestionConfig;
import com.fzsoft.wec.module.assessment.caide.dto.AssessmentDetailResponse;
import com.fzsoft.wec.module.assessment.caide.dto.AssessmentHistoryResponse;
import com.fzsoft.wec.module.assessment.caide.dto.AssessmentResultResponse;
import com.fzsoft.wec.module.assessment.caide.dto.AssessmentSubmitRequest;
import com.fzsoft.wec.module.assessment.caide.dto.AssessmentSubmitRequest.UserAnswerItem;
import com.fzsoft.wec.module.assessment.caide.entity.CaideAssessment;
import com.fzsoft.wec.module.assessment.caide.entity.CaideAssessmentAnswer;
import com.fzsoft.wec.module.assessment.caide.enums.RiskLevel;
import com.fzsoft.wec.module.assessment.caide.mapper.CaideAssessmentAnswerMapper;
import com.fzsoft.wec.module.assessment.caide.mapper.CaideAssessmentMapper;

import lombok.RequiredArgsConstructor;

/**
 * CAIDE 评测业务编排服务
 *
 * @author fzsoft
 */
@Service
@RequiredArgsConstructor
public class CaideAssessmentService {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** 题目标题映射（用于详情展示） */
    private static final String[] QUESTION_TITLES = {
        "您的年龄范围",
        "您的性别",
        "您的受教育年限",
        "您的收缩压（mmHg）",
        "您的体重指数（BMI）",
        "您的总胆固醇（mmol/L）",
        "您的身体活动水平"
    };

    /** 风险解读文案 */
    private static final String[] RISK_DESCRIPTIONS = {
        "目前心血管基础状况、生活方式、人口学因素整体良好，远期罹患阿尔茨海默病风险较低",
        "存在部分可控危险因素，远期有轻度认知衰退、痴呆发病隐患",
        "多项慢病、不良生活习惯叠加，中年远期阿尔茨海默病发病风险显著升高，需高度重视",
        "高危因素密集，属于阿尔茨海默病远期高发人群，脑血管及认知损伤风险偏大"
    };

    /** 健康建议文案 */
    private static final String[] RISK_SUGGESTIONS = {
        "保持现有健康作息，每年常规监测血压、血脂、体重，坚持适度运动与脑力活动即可",
        "优先干预可控因素：严控血压血脂、合理减重、增加运动频率；日常多动脑、多社交，每1～2年做一次简易认知筛查",
        "规范管理三高、代谢问题，戒掉久坐、熬夜等不良习惯；坚持规律有氧运动+脑力训练，每年到神经内科做认知功能专项评估",
        "尽快就医系统管控慢病，建立长期健康随访；家属同步关注记忆力、性格、行为变化，做到早发现、早干预、早防护，降低发病后严重程度"
    };

    private final CaideAssessmentMapper assessmentMapper;
    private final CaideAssessmentAnswerMapper answerMapper;
    private final ScoreCalculator scoreCalculator;
    private final RiskClassifier riskClassifier;
    private final AssessmentNoGenerator noGenerator;

    /**
     * 提交评测
     */
    @Transactional(rollbackFor = Exception.class)
    public AssessmentResultResponse submit(Long userId, AssessmentSubmitRequest request) {
        // 1. 参数校验
        validateAnswers(request.getAnswers());

        // 2. 计算分数
        int totalScore = scoreCalculator.calculate(request.getAnswers());

        // 3. 风险分级
        RiskLevel riskLevel = riskClassifier.classify(totalScore);

        // 4. 生成编号
        String assessmentNo = noGenerator.generate();

        // 5. 事务内存储主记录
        LocalDateTime now = LocalDateTime.now();
        CaideAssessment assessment = new CaideAssessment();
        assessment.setAssessmentNo(assessmentNo);
        assessment.setUserId(userId);
        assessment.setTotalScore(totalScore);
        assessment.setRiskLevel(riskLevel.getCode());
        assessment.setSubmitTime(now);
        assessment.setCreateTime(now);
        assessmentMapper.insertAssessment(assessment);

        // 6. 存储答案明细
        List<CaideAssessmentAnswer> answerEntities = buildAnswerEntities(assessment.getId(), request.getAnswers());
        answerMapper.batchInsertAnswers(answerEntities);

        // 7. 组装返回结果
        return buildResultResponse(assessmentNo, totalScore, riskLevel, now);
    }

    /**
     * 查询历史列表
     */
    public AssessmentHistoryResponse getHistory(Long userId, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<CaideAssessment> records = assessmentMapper.selectByUserId(userId, offset, pageSize);
        int total = assessmentMapper.countByUserId(userId);

        AssessmentHistoryResponse response = new AssessmentHistoryResponse();
        response.setTotal(total);

        List<AssessmentHistoryResponse.HistoryItem> list = new ArrayList<>();
        for (CaideAssessment record : records) {
            AssessmentHistoryResponse.HistoryItem item = new AssessmentHistoryResponse.HistoryItem();
            item.setAssessmentNo(record.getAssessmentNo());
            item.setTotalScore(record.getTotalScore());
            item.setRiskLevel(record.getRiskLevel());
            item.setSubmitTime(record.getSubmitTime().format(TIME_FORMATTER));
            list.add(item);
        }
        response.setList(list);
        return response;
    }

    /**
     * 查询评测详情
     */
    public AssessmentDetailResponse getDetail(Long userId, String assessmentNo) {
        CaideAssessment assessment = assessmentMapper.selectByAssessmentNo(assessmentNo);
        if (assessment == null || !assessment.getUserId().equals(userId)) {
            throw new RuntimeException("评测记录不存在");
        }

        RiskLevel riskLevel = RiskLevel.fromCode(assessment.getRiskLevel());
        int levelIdx = riskLevel.ordinal();

        AssessmentDetailResponse response = new AssessmentDetailResponse();
        response.setAssessmentNo(assessment.getAssessmentNo());
        response.setTotalScore(assessment.getTotalScore());
        response.setRiskLevel(riskLevel.getCode());
        response.setRiskTitle(riskLevel.getTitle());
        response.setRiskDescription(RISK_DESCRIPTIONS[levelIdx]);
        response.setSuggestion(RISK_SUGGESTIONS[levelIdx]);
        response.setSubmitTime(assessment.getSubmitTime().format(TIME_FORMATTER));

        // 查询答案明细
        List<CaideAssessmentAnswer> answers = answerMapper.selectByAssessmentId(assessment.getId());
        List<AssessmentDetailResponse.AnswerDetail> answerDetails = new ArrayList<>();
        for (CaideAssessmentAnswer answer : answers) {
            AssessmentDetailResponse.AnswerDetail detail = new AssessmentDetailResponse.AnswerDetail();
            detail.setQuestionIndex(answer.getQuestionIndex());
            detail.setQuestionTitle(QUESTION_TITLES[answer.getQuestionIndex() - 1]);
            detail.setOptionText(answer.getOptionText());
            detail.setScore(answer.getScore());
            answerDetails.add(detail);
        }
        response.setAnswers(answerDetails);
        return response;
    }

    // ========== 私有方法 ==========

    private void validateAnswers(List<UserAnswerItem> answers) {
        if (answers == null || answers.size() != CaideQuestionConfig.TOTAL_QUESTIONS) {
            throw new IllegalArgumentException("答案列表必须包含7道题目");
        }

        Set<Integer> questionIndices = new HashSet<>();
        for (UserAnswerItem answer : answers) {
            int qIdx = answer.getQuestionIndex();
            int oIdx = answer.getOptionIndex();

            if (qIdx < 1 || qIdx > CaideQuestionConfig.TOTAL_QUESTIONS) {
                throw new IllegalArgumentException("题目序号必须在1～7之间");
            }
            if (!questionIndices.add(qIdx)) {
                throw new IllegalArgumentException("题目序号不能重复: " + qIdx);
            }
            if (oIdx < 0 || oIdx >= CaideQuestionConfig.getOptionCount(qIdx)) {
                throw new IllegalArgumentException("题目" + qIdx + "的选项序号越界");
            }
        }
    }

    private List<CaideAssessmentAnswer> buildAnswerEntities(Long assessmentId, List<UserAnswerItem> answers) {
        // 选项文本映射（与前端 questions.ts 保持一致）
        String[][] optionTexts = {
            {"＜47岁", "47～53岁", "54～60岁", "＞60岁"},
            {"男性", "女性"},
            {"＞10年", "7～10年", "＜7年"},
            {"＜140", "140～159", "≥160"},
            {"＜25", "25～30", "＞30"},
            {"＜6.5", "≥6.5"},
            {"规律每周运动≥3次", "偶尔活动、不规律", "几乎不运动、久坐为主"}
        };

        List<CaideAssessmentAnswer> entities = new ArrayList<>();
        for (UserAnswerItem answer : answers) {
            int qIdx = answer.getQuestionIndex();
            int oIdx = answer.getOptionIndex();

            CaideAssessmentAnswer entity = new CaideAssessmentAnswer();
            entity.setAssessmentId(assessmentId);
            entity.setQuestionIndex(qIdx);
            entity.setOptionIndex(oIdx);
            entity.setOptionText(optionTexts[qIdx - 1][oIdx]);
            entity.setScore(CaideQuestionConfig.SCORE_MAP[qIdx - 1][oIdx]);
            entities.add(entity);
        }
        return entities;
    }

    private AssessmentResultResponse buildResultResponse(String assessmentNo, int totalScore,
                                                         RiskLevel riskLevel, LocalDateTime submitTime) {
        int levelIdx = riskLevel.ordinal();

        AssessmentResultResponse response = new AssessmentResultResponse();
        response.setAssessmentNo(assessmentNo);
        response.setTotalScore(totalScore);
        response.setRiskLevel(riskLevel.getCode());
        response.setRiskTitle(riskLevel.getTitle());
        response.setRiskDescription(RISK_DESCRIPTIONS[levelIdx]);
        response.setSuggestion(RISK_SUGGESTIONS[levelIdx]);
        response.setSubmitTime(submitTime.format(TIME_FORMATTER));
        return response;
    }
}
