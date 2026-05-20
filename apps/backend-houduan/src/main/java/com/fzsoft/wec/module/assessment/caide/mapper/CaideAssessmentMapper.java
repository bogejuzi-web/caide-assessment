package com.fzsoft.wec.module.assessment.caide.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fzsoft.wec.module.assessment.caide.entity.CaideAssessment;

/**
 * CAIDE 评测主记录 Mapper 接口
 * <p>仅支持 INSERT 和 SELECT，不提供 UPDATE/DELETE 接口</p>
 *
 * @author fzsoft
 */
@Mapper
public interface CaideAssessmentMapper extends BaseMapper<CaideAssessment> {

    /**
     * 插入评测主记录
     *
     * @param assessment 评测记录实体
     * @return 影响行数
     */
    int insertAssessment(CaideAssessment assessment);

    /**
     * 根据评测编号查询评测记录
     *
     * @param assessmentNo 评测编号
     * @return 评测记录
     */
    CaideAssessment selectByAssessmentNo(@Param("assessmentNo") String assessmentNo);

    /**
     * 根据用户ID分页查询评测记录（按提交时间倒序）
     *
     * @param userId 用户ID
     * @param offset 偏移量
     * @param limit  每页条数
     * @return 评测记录列表
     */
    List<CaideAssessment> selectByUserId(@Param("userId") Long userId,
                                         @Param("offset") int offset,
                                         @Param("limit") int limit);

    /**
     * 统计用户评测记录总数
     *
     * @param userId 用户ID
     * @return 记录总数
     */
    int countByUserId(@Param("userId") Long userId);
}
