<template>
  <div class="caide-detail-page">
    <van-nav-bar title="评测详情" left-arrow @click-left="$router.back()" />

    <template v-if="detail">
      <!-- 评分概览 -->
      <div class="detail-summary">
        <div class="summary-score">
          <span class="score-num">{{ detail.totalScore }}</span>
          <span class="score-unit">分</span>
        </div>
        <van-tag :type="getTagType(detail.riskLevel)" size="large">
          {{ detail.riskTitle }}
        </van-tag>
      </div>

      <!-- 风险解读 -->
      <div class="detail-section">
        <h3>风险解读</h3>
        <p>{{ detail.riskDescription }}</p>
      </div>

      <!-- 健康建议 -->
      <div class="detail-section">
        <h3>健康建议</h3>
        <p>{{ detail.suggestion }}</p>
      </div>

      <!-- 答题详情 -->
      <div class="detail-section">
        <h3>答题详情</h3>
        <div
          v-for="answer in detail.answers"
          :key="answer.questionIndex"
          class="answer-item"
        >
          <div class="answer-question">
            {{ answer.questionIndex }}. {{ answer.questionTitle }}
          </div>
          <div class="answer-option">
            <van-icon name="success" color="#1989fa" />
            <span>{{ answer.optionText }}</span>
            <span class="answer-score">+{{ answer.score }}分</span>
          </div>
        </div>
      </div>

      <!-- 元信息 -->
      <div class="detail-section meta">
        <p>评测编号：{{ detail.assessmentNo }}</p>
        <p>评测时间：{{ detail.submitTime }}</p>
      </div>
    </template>

    <van-loading v-else class="loading" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import type { AssessmentDetail } from './types'
import { getDetail } from './api'

const route = useRoute()
const detail = ref<AssessmentDetail | null>(null)

onMounted(async () => {
  try {
    const res = await getDetail(route.params.assessmentNo as string)
    detail.value = res as unknown as AssessmentDetail
  } catch {
    // 错误处理
  }
})

function getTagType(riskLevel: string): 'success' | 'warning' | 'danger' | 'primary' {
  const map: Record<string, 'success' | 'warning' | 'danger' | 'primary'> = {
    low: 'success',
    medium_low: 'warning',
    medium_high: 'danger',
    high: 'danger',
  }
  return map[riskLevel] || 'primary'
}
</script>

<style scoped>
.caide-detail-page {
  min-height: 100vh;
  background: #f7f8fa;
}

.detail-summary {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24px 16px;
  background: #fff;
}

.summary-score {
  margin-bottom: 12px;
}

.score-num {
  font-size: 42px;
  font-weight: 700;
  color: #323233;
}

.score-unit {
  font-size: 16px;
  color: #969799;
  margin-left: 4px;
}

.detail-section {
  background: #fff;
  margin: 12px 16px;
  border-radius: 12px;
  padding: 16px;
}

.detail-section h3 {
  font-size: 15px;
  font-weight: 600;
  color: #323233;
  margin-bottom: 12px;
}

.detail-section p {
  font-size: 14px;
  color: #646566;
  line-height: 1.6;
}

.detail-section.meta p {
  font-size: 13px;
  color: #969799;
  margin-bottom: 4px;
}

.answer-item {
  padding: 12px 0;
  border-bottom: 1px solid #ebedf0;
}

.answer-item:last-child {
  border-bottom: none;
}

.answer-question {
  font-size: 14px;
  color: #323233;
  font-weight: 500;
  margin-bottom: 8px;
}

.answer-option {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #646566;
}

.answer-score {
  margin-left: auto;
  color: #1989fa;
  font-size: 13px;
}

.loading {
  display: flex;
  justify-content: center;
  padding: 48px;
}
</style>
