<template>
  <div class="question-card">
    <div class="question-title">
      <span class="question-index">{{ question.index }}.</span>
      {{ question.title }}
    </div>
    <van-radio-group
      :model-value="selectedOption"
      @update:model-value="handleSelect"
    >
      <van-cell-group inset>
        <van-cell
          v-for="option in question.options"
          :key="option.index"
          clickable
          :class="{ 'option-selected': selectedOption === option.index }"
          @click="handleSelect(option.index)"
        >
          <template #title>
            <van-radio :name="option.index">
              {{ option.text }}
            </van-radio>
          </template>
        </van-cell>
      </van-cell-group>
    </van-radio-group>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { storeToRefs } from 'pinia'
import type { Question } from '../types'
import { useAssessmentStore } from '../store/assessment'

const props = defineProps<{
  question: Question
}>()

const store = useAssessmentStore()
const { answers } = storeToRefs(store)

const selectedOption = computed(() => {
  return answers.value.get(props.question.index) ?? undefined
})

function handleSelect(optionIndex: number) {
  store.setAnswer(props.question.index, optionIndex)
}
</script>

<style scoped>
.question-card {
  margin-bottom: 16px;
}

.question-title {
  font-size: 15px;
  font-weight: 500;
  color: #323233;
  padding: 12px 16px 8px;
}

.question-index {
  color: #1989fa;
  font-weight: 600;
}

.option-selected {
  background: #ecf5ff;
}
</style>
