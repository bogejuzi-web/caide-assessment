<template>
  <div class="caide-intro-page">
    <div class="intro-header">
      <h1 class="intro-title">CAIDE 痴呆风险评测</h1>
    </div>

    <div class="intro-content">
      <div class="intro-section">
        <h3>问卷说明</h3>
        <p>
          CAIDE（Cardiovascular Risk Factors, Aging and Dementia）问卷是一项经过科学验证的阿尔茨海默病远期风险筛查工具。
        </p>
        <p><strong>适用人群：</strong>40～65岁中年人</p>
        <p><strong>用途：</strong>早期筛查远期痴呆风险</p>
        <p>
          问卷共 7 道单选题，涵盖年龄、性别、受教育年限、收缩压、BMI、总胆固醇、身体活动水平等维度，
          总分范围 0～30 分，按 4 个风险等级进行分级评估。
        </p>
      </div>

      <div class="intro-section disclaimer">
        <h3>免责声明</h3>
        <p>
          本问卷仅为风险评估工具，不能作为确诊依据，高风险人群建议定期神经内科认知随访+体检。
        </p>
      </div>
    </div>

    <div class="intro-footer">
      <van-button type="primary" block round @click="handleStart">
        开始评测
      </van-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

function handleStart() {
  router.push({ name: 'CaideForm' })
}
</script>

<style scoped>
.caide-intro-page {
  min-height: 100vh;
  padding: 24px 16px;
  background: #f7f8fa;
  display: flex;
  flex-direction: column;
}

.intro-header {
  text-align: center;
  margin-bottom: 24px;
}

.intro-title {
  font-size: 22px;
  font-weight: 600;
  color: #323233;
}

.intro-content {
  flex: 1;
}

.intro-section {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
}

.intro-section h3 {
  font-size: 16px;
  font-weight: 600;
  color: #323233;
  margin-bottom: 12px;
}

.intro-section p {
  font-size: 14px;
  color: #646566;
  line-height: 1.6;
  margin-bottom: 8px;
}

.disclaimer {
  background: #fffbe8;
  border: 1px solid #fcebad;
}

.disclaimer p {
  color: #ed6a0c;
}

.intro-footer {
  padding: 16px 0;
}
</style>
