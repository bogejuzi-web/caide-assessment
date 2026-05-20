<template>
  <div class="caide-result-page">
    <div class="result-header">
      <div class="score-circle" :class="`risk-${result?.riskLevel}`">
        <span class="score-value">{{ result?.totalScore ?? '--' }}</span>
        <span class="score-label">CAIDE 评分</span>
      </div>
    </div>

    <div class="result-content" v-if="result">
      <div class="risk-card" :class="`risk-${result.riskLevel}`">
        <div class="risk-title">{{ result.riskTitle }}</div>
      </div>

      <div class="info-section">
        <h3>风险解读</h3>
        <p>{{ result.riskDescription }}</p>
      </div>

      <div class="info-section">
        <h3>健康建议</h3>
        <p>{{ result.suggestion }}</p>
      </div>

      <div class="info-section meta">
        <p>评测编号：{{ result.assessmentNo }}</p>
        <p>评测时间：{{ result.submitTime }}</p>
      </div>
    </div>

    <div class="result-footer">
      <van-button plain type="primary" block round @click="goHistory">
        查看历史记录
      </van-button>
      <van-button type="primary" block round @click="goHome" style="margin-top: 12px">
        返回首页
      </van-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import type { AssessmentResult } from './types'
import { useAssessmentStore } from './store/assessment'
import { getDetail } from './api'

const route = useRoute()
const router = useRouter()
const store = useAssessmentStore()

const result = ref<AssessmentResult | null>(null)

onMounted(async () => {
  // 优先使用 store 中刚提交的结果
  if (store.result && store.result.assessmentNo === route.params.assessmentNo) {
    result.value = store.result
  } else {
    // 否则从 API 获取
    try {
      const detail = await getDetail(route.params.assessmentNo as string)
      result.value = detail as unknown as AssessmentResult
    } catch {
      // 错误处理
    }
  }
})

function goHistory() {
  router.push({ name: 'CaideHistory' })
}

function goHome() {
  router.push({ name: 'CaideIntro' })
}
</script>

<style scoped>
.caide-result-page {
  min-height: 100vh;
  background: #f7f8fa;
  padding: 24px 16px;
}

.result-header {
  display: flex;
  justify-content: center;
  margin-bottom: 24px;
}

.score-circle {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #e8f4fd;
  border: 3px solid #1989fa;
}

.score-circle.risk-low { border-color: #07c160; background: #e8f8ef; }
.score-circle.risk-medium_low { border-color: #ff976a; background: #fff3e8; }
.score-circle.risk-medium_high { border-color: #ee0a24; background: #fef0f0; }
.score-circle.risk-high { border-color: #c8161d; background: #fde2e2; }

.score-value {
  font-size: 36px;
  font-weight: 700;
  color: #323233;
}

.score-label {
  font-size: 12px;
  color: #969799;
  margin-top: 4px;
}

.risk-card {
  text-align: center;
  padding: 12px;
  border-radius: 8px;
  margin-bottom: 16px;
}

.risk-card.risk-low { background: #e8f8ef; }
.risk-card.risk-medium_low { background: #fff3e8; }
.risk-card.risk-medium_high { background: #fef0f0; }
.risk-card.risk-high { background: #fde2e2; }

.risk-title {
  font-size: 18px;
  font-weight: 600;
}

.info-section {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 12px;
}

.info-section h3 {
  font-size: 15px;
  font-weight: 600;
  color: #323233;
  margin-bottom: 8px;
}

.info-section p {
  font-size: 14px;
  color: #646566;
  line-height: 1.6;
}

.info-section.meta p {
  font-size: 13px;
  color: #969799;
  margin-bottom: 4px;
}

.result-footer {
  margin-top: 24px;
}
</style>
