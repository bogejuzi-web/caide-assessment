package com.fzsoft.wec.module.assessment.caide.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fzsoft.wec.module.assessment.caide.entity.CaideAssessmentAnswer;

/**
 * CAIDE 评测答案明细 Mapper 接口
 * <p>仅支持 INSERT 和 SELECT，不提供 UPDATE/DELETE 接口</p>
 *
 * @author fzsoft
 */
@Mapper
public interface CaideAssessmentAnswerMapper extends BaseMapper<CaideAssessmentAnswer> {

    /**
     * 批量插入答案明细
     *
     * @param answers 答案明细列表
     * @return 影响行数
     */
    int batchInsertAnswers(@Param("answers") List<CaideAssessmentAnswer> answers);

    /**
     * 根据评测记录ID查询所有答案明细
     *
     * @param assessmentId 评测记录ID
     * @return 答案明细列表
     */
    List<CaideAssessmentAnswer> selectByAssessmentId(@Param("assessmentId") Long assessmentId);
}
