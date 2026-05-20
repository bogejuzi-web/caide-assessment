<template>
  <div class="caide-form-page">
    <ProgressBar />

    <div class="form-content">
      <QuestionCard
        v-for="question in questions"
        :key="question.index"
        :question="question"
      />
    </div>

    <div class="form-footer">
      <van-button
        type="primary"
        block
        round
        :disabled="!isAllAnswered"
        :loading="isSubmitting"
        loading-text="提交中..."
        @click="handleSubmit"
      >
        提交评测
      </van-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { storeToRefs } from 'pinia'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { questions } from './data/questions'
import { useAssessmentStore } from './store/assessment'
import ProgressBar from './components/ProgressBar.vue'
import QuestionCard from './components/QuestionCard.vue'

const router = useRouter()
const store = useAssessmentStore()
const { isAllAnswered, isSubmitting } = storeToRefs(store)

async function handleSubmit() {
  try {
    await store.submitAssessment()
    if (store.result) {
      router.push({
        name: 'CaideResult',
        params: { assessmentNo: store.result.assessmentNo },
      })
    }
  } catch {
    showToast({
      message: store.error || '提交失败，请稍后重试',
      type: 'fail',
    })
  }
}
</script>

<style scoped>
.caide-form-page {
  min-height: 100vh;
  background: #f7f8fa;
  padding-bottom: 80px;
}

.form-content {
  padding: 16px;
}

.form-footer {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 12px 16px;
  background: #fff;
  box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.06);
}
</style>
