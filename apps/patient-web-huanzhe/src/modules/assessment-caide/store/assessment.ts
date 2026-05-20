import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { AssessmentResult, UserAnswer } from '../types'
import { submitAssessment as submitApi } from '../api'

/**
 * CAIDE 评测 Pinia Store
 * 管理答案、提交状态、结果数据、错误信息
 */
export const useAssessmentStore = defineStore('caide-assessment', () => {
  // ========== State ==========

  /** 用户答案 Map：questionIndex → optionIndex */
  const answers = ref<Map<number, number>>(new Map())

  /** 是否正在提交 */
  const isSubmitting = ref(false)

  /** 评测结果 */
  const result = ref<AssessmentResult | null>(null)

  /** 错误信息 */
  const error = ref<string | null>(null)

  // ========== Getters ==========

  /** 已答题数 */
  const answeredCount = computed(() => answers.value.size)

  /** 是否全部作答 */
  const isAllAnswered = computed(() => answers.value.size === 7)

  /** 进度文本 */
  const progress = computed(() => `${answers.value.size}/7`)

  // ========== Actions ==========

  /**
   * 设置某道题的答案
   */
  function setAnswer(questionIndex: number, optionIndex: number) {
    // 触发响应式更新
    const newMap = new Map(answers.value)
    newMap.set(questionIndex, optionIndex)
    answers.value = newMap
  }

  /**
   * 提交评测
   */
  async function submitAssessment() {
    if (!isAllAnswered.value) return

    isSubmitting.value = true
    error.value = null

    try {
      const answerList: UserAnswer[] = []
      answers.value.forEach((optionIndex, questionIndex) => {
        answerList.push({ questionIndex, optionIndex })
      })

      const res = await submitApi({ answers: answerList })
      result.value = res
    } catch (e: any) {
      error.value = e?.message || '提交失败，请稍后重试'
      throw e
    } finally {
      isSubmitting.value = false
    }
  }

  /**
   * 重置所有状态
   */
  function reset() {
    answers.value = new Map()
    isSubmitting.value = false
    result.value = null
    error.value = null
  }

  return {
    // state
    answers,
    isSubmitting,
    result,
    error,
    // getters
    answeredCount,
    isAllAnswered,
    progress,
    // actions
    setAnswer,
    submitAssessment,
    reset,
  }
})
