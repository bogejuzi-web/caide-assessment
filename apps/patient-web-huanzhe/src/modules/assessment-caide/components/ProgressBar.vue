<template>
  <div class="caide-progress-bar">
    <span class="progress-text">已答 {{ answeredCount }}/7 题</span>
    <van-progress
      :percentage="(answeredCount / 7) * 100"
      :show-pivot="false"
      color="#1989fa"
      track-color="#ebedf0"
    />
  </div>
</template>

<script setup lang="ts">
import { storeToRefs } from 'pinia'
import { useAssessmentStore } from '../store/assessment'

const store = useAssessmentStore()
const { answeredCount } = storeToRefs(store)
</script>

<style scoped>
.caide-progress-bar {
  position: sticky;
  top: 0;
  z-index: 10;
  background: #fff;
  padding: 12px 16px;
  border-bottom: 1px solid #ebedf0;
}

.progress-text {
  display: block;
  font-size: 13px;
  color: #646566;
  margin-bottom: 8px;
}
</style>
