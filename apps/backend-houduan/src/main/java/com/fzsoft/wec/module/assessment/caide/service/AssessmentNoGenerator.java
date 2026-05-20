package com.fzsoft.wec.module.assessment.caide.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * CAIDE 评测编号生成服务
 * <p>
 * 使用 Redis INCR 原子递增生成每日序号。
 * 格式：CAIDE + yyyyMMdd + 5位序号（如 CAIDE2026051900001）
 * </p>
 *
 * @author fzsoft
 */
@Component
public class AssessmentNoGenerator {

    private static final String KEY_PREFIX = "caide:seq:";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final StringRedisTemplate redisTemplate;

    public AssessmentNoGenerator(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 生成唯一的评测编号
     *
     * @return 评测编号，格式 CAIDE + yyyyMMdd + 5位序号
     */
    public String generate() {
        String dateStr = LocalDate.now().format(DATE_FORMATTER);
        String key = KEY_PREFIX + dateStr;

        Long seq = redisTemplate.opsForValue().increment(key);

        // 首次创建时设置过期时间为2天，避免 key 堆积
        if (seq != null && seq == 1L) {
            redisTemplate.expire(key, 2, TimeUnit.DAYS);
        }

        return String.format("CAIDE%s%05d", dateStr, seq);
    }
}
