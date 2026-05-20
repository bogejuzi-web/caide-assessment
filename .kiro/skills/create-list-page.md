# Skill：创建列表页

适用于客服端（frontend-guanli）的标准列表页，如工单列表、服务请求列表、会员列表等。

## 标准结构

每个列表页包含三个部分：筛选区、表格区、分页区。

## 步骤

### 第 1 步：确认需求

在开始前，明确以下信息：
- 列表名称和路由路径（如 `/workorder/report-review`）
- 筛选条件有哪些字段（关键词/状态/项目/时间范围）
- 表格列有哪些（ID/姓名/电话/时间/状态/操作）
- 状态枚举值和对应颜色
- 点击操作跳转到哪里（详情页/抽屉弹窗）

### 第 2 步：创建页面文件

在 `apps/frontend-guanli/src/modules/[模块名]/` 下创建：
```
[模块名]/
├── index.vue          # 列表页
├── Detail.vue         # 详情页（如需要）
└── api.ts             # 接口调用
```

### 第 3 步：列表页模板

```vue
<template>
  <div class="page-container">
    <!-- 筛选区 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" inline>
        <el-form-item label="关键词">
          <el-input v-model="filterForm.keyword" placeholder="姓名/电话" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filterForm.status" placeholder="全部" clearable>
            <el-option v-for="item in STATUS_OPTIONS" :key="item.value" 
                       :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="项目">
          <el-select v-model="filterForm.projectId" placeholder="全部" clearable />
        </el-form-item>
        <el-form-item label="提交时间">
          <el-date-picker v-model="filterForm.dateRange" type="daterange"
                          start-placeholder="开始日期" end-placeholder="结束日期" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格区 -->
    <el-card class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="工单ID" width="120" />
        <el-table-column prop="memberName" label="会员姓名" width="100" />
        <el-table-column prop="memberPhone" label="会员电话" width="130" />
        <el-table-column prop="submitTime" label="提交时间" width="160" />
        <el-table-column prop="projectName" label="项目" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="STATUS_COLOR_MAP[row.status]">
              {{ STATUS_LABEL_MAP[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewDetail(row)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @change="fetchList"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'

// 状态枚举（根据实际业务替换）
const STATUS_OPTIONS = [
  { label: '全部', value: '' },
  { label: '已提交', value: 'submitted' },
  { label: '处理中', value: 'processing' },
  { label: '已完成', value: 'completed' },
  { label: '已取消', value: 'canceled' },
]
const STATUS_COLOR_MAP: Record<string, string> = {
  submitted: 'info',
  processing: 'primary',
  completed: 'success',
  canceled: '',
}
const STATUS_LABEL_MAP: Record<string, string> = {
  submitted: '已提交',
  processing: '处理中',
  completed: '已完成',
  canceled: '已取消',
}

const loading = ref(false)
const tableData = ref([])
const filterForm = reactive({ keyword: '', status: '', projectId: '', dateRange: [] })
const pagination = reactive({ page: 1, pageSize: 10, total: 0 })

async function fetchList() {
  loading.value = true
  try {
    // const res = await getListApi({ ...filterForm, ...pagination })
    // tableData.value = res.data.list
    // pagination.total = res.data.total
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.page = 1
  fetchList()
}

function handleReset() {
  Object.assign(filterForm, { keyword: '', status: '', projectId: '', dateRange: [] })
  handleSearch()
}

function handleViewDetail(row: any) {
  // 跳转详情页或打开抽屉
}

onMounted(fetchList)
</script>
```

### 第 4 步：注意事项

- 状态颜色统一：进行中=`primary`(蓝)，完成=`success`(绿)，驳回=`danger`(红)，取消=`info`(灰)
- 「已提交」状态的行加浅黄底色高亮，提示待处理
- 关键词搜索支持：会员姓名、会员电话
- 时间范围用 `daterange` 选择器，传参转为 `startTime`/`endTime`
