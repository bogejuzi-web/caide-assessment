<template>
  <div class="caide-history-page">
    <van-nav-bar title="评测历史" left-arrow @click-left="$router.back()" />

    <van-list
      v-model:loading="loading"
      :finished="finished"
      finished-text="没有更多了"
      @load="loadMore"
    >
      <div
        v-for="item in list"
        :key="item.assessmentNo"
        class="history-item"
        @click="goDetail(item.assessmentNo)"
      >
        <div class="item-header">
          <span class="item-no">{{ item.assessmentNo }}</span>
          <van-tag :type="getTagType(item.riskLevel)">
            {{ getRiskTitle(item.riskLevel) }}
          </van-tag>
        </div>
        <div class="item-body">
          <span class="item-score">CAIDE 评分：{{ item.totalScore }} 分</span>
          <span class="item-time">{{ item.submitTime }}</span>
        </div>
      </div>
    </van-list>

    <van-empty v-if="!loading && list.length === 0" description="暂无评测记录" />
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import type { AssessmentHistoryItem } from './types'
import { getHistory } from './api'

const router = useRouter()

const list = ref<AssessmentHistoryItem[]>([])
const loading = ref(false)
const finished = ref(false)
const page = ref(1)
const pageSize = 20

async function loadMore() {
  try {
    const res = await getHistory({ page: page.value, pageSize }) as any
    const items = res.list || []
    list.value.push(...items)

    if (list.value.length >= (res.total || 0)) {
      finished.value = true
    } else {
      page.value++
    }
  } catch {
    finished.value = true
  } finally {
    loading.value = false
  }
}

function goDetail(assessmentNo: string) {
  router.push({ name: 'CaideDetail', params: { assessmentNo } })
}

function getTagType(riskLevel: string): 'success' | 'warning' | 'danger' | 'primary' {
  const map: Record<string, 'success' | 'warning' | 'danger' | 'primary'> = {
    low: 'success',
    medium_low: 'warning',
    medium_high: 'danger',
    high: 'danger',
  }
  return map[riskLevel] || 'primary'
}

function getRiskTitle(riskLevel: string) {
  const map: Record<string, string> = {
    low: '低风险',
    medium_low: '中低风险',
    medium_high: '中高风险',
    high: '高风险',
  }
  return map[riskLevel] || riskLevel
}
</script>

<style scoped>
.caide-history-page {
  min-height: 100vh;
  background: #f7f8fa;
}

.history-item {
  background: #fff;
  margin: 12px 16px;
  border-radius: 12px;
  padding: 16px;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.item-no {
  font-size: 13px;
  color: #969799;
}

.item-body {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.item-score {
  font-size: 15px;
  font-weight: 500;
  color: #323233;
}

.item-time {
  font-size: 12px;
  color: #969799;
}
</style>
