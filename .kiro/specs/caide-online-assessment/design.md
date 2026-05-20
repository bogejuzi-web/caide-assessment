# Technical Design Document - CAIDE Online Assessment

## Overview

CAIDE 在线评测工具是睿聆智能云系统（WEC）v2.3.1 的独立功能模块，部署于患者H5端（Vue3 + Vant，微信内置浏览器）。本设计文档描述该模块的系统架构、数据模型、API 接口、前端组件和核心算法。

该模块为完全独立的功能单元，不依赖系统中的工单、投保或其他业务模块。

## Architecture

### High-Level Architecture

```
┌─────────────────────────────────────────────────────┐
│                   患者 H5 端 (Vue3 + Vant)            │
│  ┌──────────┐  ┌──────────┐  ┌──────────────────┐  │
│  │ Intro    │→ │ Form     │→ │ Result           │  │
│  │ Page     │  │ Page     │  │ Page             │  │
│  └──────────┘  └──────────┘  └──────────────────┘  │
│                      │              │                │
│  ┌──────────────────────────────────────────────┐   │
│  │         Assessment Store (Pinia)              │   │
│  └──────────────────────────────────────────────┘   │
└─────────────────────────┬───────────────────────────┘
                          │ HTTPS / RESTful API
┌─────────────────────────┴───────────────────────────┐
│              Spring Boot Backend (snowy-web-app)      │
│  ┌──────────────────────────────────────────────┐   │
│  │         AssessmentController                  │   │
│  └──────────────────┬───────────────────────────┘   │
│  ┌──────────────────┴───────────────────────────┐   │
│  │         AssessmentService                     │   │
│  │  ┌─────────────┐  ┌──────────────────────┐   │   │
│  │  │ScoreCalc    │  │RiskClassifier        │   │   │
│  │  └─────────────┘  └──────────────────────┘   │   │
│  └──────────────────┬───────────────────────────┘   │
│  ┌──────────────────┴───────────────────────────┐   │
│  │         AssessmentMapper (MyBatis)            │   │
│  └──────────────────┬───────────────────────────┘   │
└─────────────────────┴───────────────────────────────┘
                          │
┌─────────────────────────┴───────────────────────────┐
│                    MySQL + Redis                      │
└─────────────────────────────────────────────────────┘
```

### Component Responsibilities

| 组件 | 职责 | 技术 |
|------|------|------|
| H5 Intro Page | 展示问卷说明和免责声明 | Vue3 + Vant |
| H5 Form Page | 渲染问卷题目、收集答案、提交 | Vue3 + Vant |
| H5 Result Page | 展示评测结果和风险解读 | Vue3 + Vant |
| H5 History Page | 展示评测历史列表 | Vue3 + Vant |
| Assessment Store | 前端状态管理（答案、进度、结果） | Pinia |
| AssessmentController | REST API 入口 | Spring Boot |
| AssessmentService | 业务逻辑编排 | Spring Boot |
| ScoreCalculator | CAIDE 评分计算 | Java |
| RiskClassifier | 风险等级分级 | Java |
| AssessmentMapper | 数据持久化 | MyBatis + MySQL |
| Redis Cache | 评测编号序号生成（原子递增） | Redis |

## Data Models

### Database Schema

#### 表：`caide_assessment`（评测主记录）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| assessment_no | VARCHAR(20) | UNIQUE, NOT NULL | 评测编号（CAIDE + YYYYMMDD + 5位序号） |
| user_id | BIGINT | NOT NULL, INDEX | 用户ID |
| total_score | TINYINT | NOT NULL | CAIDE 总分（0～30） |
| risk_level | VARCHAR(20) | NOT NULL | 风险等级枚举 |
| submit_time | DATETIME | NOT NULL | 提交时间 |
| create_time | DATETIME | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |

#### 表：`caide_assessment_answer`（评测答案明细）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| assessment_id | BIGINT | FK → caide_assessment.id, NOT NULL | 关联评测记录 |
| question_index | TINYINT | NOT NULL | 题目序号（1～7） |
| option_index | TINYINT | NOT NULL | 选中选项序号 |
| option_text | VARCHAR(100) | NOT NULL | 选项文本 |
| score | TINYINT | NOT NULL | 该选项对应分值 |

**索引设计：**
- `caide_assessment`: `idx_user_id` (user_id), `uk_assessment_no` (assessment_no)
- `caide_assessment_answer`: `idx_assessment_id` (assessment_id)

**数据保护：**
- 不提供 UPDATE/DELETE 接口，仅支持 INSERT 和 SELECT
- 应用层不暴露修改或删除评测记录的 API

### Frontend Data Models (TypeScript)

```typescript
// 问卷题目定义
interface QuestionOption {
  index: number;       // 选项序号
  text: string;        // 选项文本（展示给用户）
  score: number;       // 对应分值（不展示给用户）
}

interface Question {
  index: number;       // 题目序号 1~7
  title: string;       // 题目标题
  options: QuestionOption[];
}

// 用户答案
interface UserAnswer {
  questionIndex: number;
  optionIndex: number;
}

// 提交请求
interface AssessmentSubmitRequest {
  answers: UserAnswer[];
}

// 评测结果
interface AssessmentResult {
  assessmentNo: string;
  totalScore: number;
  riskLevel: 'low' | 'medium_low' | 'medium_high' | 'high';
  riskTitle: string;
  riskDescription: string;
  suggestion: string;
  submitTime: string;
}

// 历史记录列表项
interface AssessmentHistoryItem {
  assessmentNo: string;
  totalScore: number;
  riskLevel: string;
  submitTime: string;
}

// 历史记录详情
interface AssessmentDetail {
  assessmentNo: string;
  totalScore: number;
  riskLevel: string;
  riskTitle: string;
  riskDescription: string;
  suggestion: string;
  submitTime: string;
  answers: {
    questionIndex: number;
    questionTitle: string;
    optionText: string;
    score: number;
  }[];
}
```

## API Design

### 1. 提交评测 — POST `/api/h5/assessment/caide/submit`

**Request Body:**
```json
{
  "answers": [
    { "questionIndex": 1, "optionIndex": 2 },
    { "questionIndex": 2, "optionIndex": 1 },
    { "questionIndex": 3, "optionIndex": 0 },
    { "questionIndex": 4, "optionIndex": 1 },
    { "questionIndex": 5, "optionIndex": 0 },
    { "questionIndex": 6, "optionIndex": 1 },
    { "questionIndex": 7, "optionIndex": 2 }
  ]
}
```

**Response (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "assessmentNo": "CAIDE2026051900001",
    "totalScore": 18,
    "riskLevel": "medium_high",
    "riskTitle": "中高风险",
    "riskDescription": "多项慢病、不良生活习惯叠加，中年远期阿尔茨海默病发病风险显著升高，需高度重视",
    "suggestion": "规范管理三高、代谢问题，戒掉久坐、熬夜等不良习惯；坚持规律有氧运动+脑力训练，每年到神经内科做认知功能专项评估",
    "submitTime": "2026-05-19 14:30:00"
  }
}
```

**校验规则：**
- answers 数组长度必须为 7
- questionIndex 必须为 1～7 且不重复
- optionIndex 必须在对应题目的合法选项范围内

### 2. 查询评测历史 — GET `/api/h5/assessment/caide/history`

**Query Parameters:**
- `page`: 页码（默认 1）
- `pageSize`: 每页条数（默认 20）

**Response (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 5,
    "list": [
      {
        "assessmentNo": "CAIDE2026051900001",
        "totalScore": 18,
        "riskLevel": "medium_high",
        "submitTime": "2026-05-19 14:30:00"
      }
    ]
  }
}
```

### 3. 查询评测详情 — GET `/api/h5/assessment/caide/detail/{assessmentNo}`

**Response (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "assessmentNo": "CAIDE2026051900001",
    "totalScore": 18,
    "riskLevel": "medium_high",
    "riskTitle": "中高风险",
    "riskDescription": "多项慢病、不良生活习惯叠加...",
    "suggestion": "规范管理三高、代谢问题...",
    "submitTime": "2026-05-19 14:30:00",
    "answers": [
      {
        "questionIndex": 1,
        "questionTitle": "您的年龄范围",
        "optionText": "54～60岁",
        "score": 6
      }
    ]
  }
}
```

## Core Algorithms

### Score Calculation

```java
public class ScoreCalculator {
    
    // 问卷分值映射表（题目序号 → 选项序号 → 分值）
    private static final int[][] SCORE_MAP = {
        {0, 3, 6, 9},   // Q1: 年龄
        {0, 2},          // Q2: 性别
        {0, 2, 4},       // Q3: 受教育年限
        {0, 2, 4},       // Q4: 收缩压
        {0, 2, 4},       // Q5: BMI
        {0, 3},          // Q6: 总胆固醇
        {0, 2, 4}        // Q7: 身体活动水平
    };
    
    public int calculate(List<UserAnswer> answers) {
        int totalScore = 0;
        for (UserAnswer answer : answers) {
            int qIdx = answer.getQuestionIndex() - 1; // 转为0-based
            int oIdx = answer.getOptionIndex();
            totalScore += SCORE_MAP[qIdx][oIdx];
        }
        return Math.min(totalScore, 30); // 上限30
    }
}
```

### Risk Classification

```java
public class RiskClassifier {
    
    public RiskLevel classify(int score) {
        if (score <= 7) return RiskLevel.LOW;
        if (score <= 14) return RiskLevel.MEDIUM_LOW;
        if (score <= 21) return RiskLevel.MEDIUM_HIGH;
        return RiskLevel.HIGH; // 22~30 或 >30
    }
}

public enum RiskLevel {
    LOW("low", "低风险"),
    MEDIUM_LOW("medium_low", "中低风险"),
    MEDIUM_HIGH("medium_high", "中高风险"),
    HIGH("high", "高风险");
    
    private final String code;
    private final String title;
}
```

### Assessment Number Generation

使用 Redis INCR 保证原子性和唯一性：

```java
public String generateAssessmentNo() {
    String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
    String key = "caide:seq:" + dateStr;
    Long seq = redisTemplate.opsForValue().increment(key);
    // 设置过期时间为2天，避免key堆积
    if (seq == 1) {
        redisTemplate.expire(key, 2, TimeUnit.DAYS);
    }
    return String.format("CAIDE%s%05d", dateStr, seq);
}
```

## Frontend Design

### Page Flow

```
[入口] → [Intro Page] → [Form Page] → [Result Page]
                                              ↓
                         [History Page] ← [History List]
                              ↓
                         [Detail Page]
```

### Route Configuration

```typescript
const routes = [
  {
    path: '/assessment/caide',
    name: 'CaideIntro',
    component: () => import('@/modules/assessment-caide/IntroPage.vue')
  },
  {
    path: '/assessment/caide/form',
    name: 'CaideForm',
    component: () => import('@/modules/assessment-caide/FormPage.vue')
  },
  {
    path: '/assessment/caide/result/:assessmentNo',
    name: 'CaideResult',
    component: () => import('@/modules/assessment-caide/ResultPage.vue')
  },
  {
    path: '/assessment/caide/history',
    name: 'CaideHistory',
    component: () => import('@/modules/assessment-caide/HistoryPage.vue')
  },
  {
    path: '/assessment/caide/detail/:assessmentNo',
    name: 'CaideDetail',
    component: () => import('@/modules/assessment-caide/DetailPage.vue')
  }
];
```

### Component Structure

```
apps/patient-web-huanzhe/src/modules/assessment-caide/
├── IntroPage.vue          # 问卷说明 + 免责声明
├── FormPage.vue           # 问卷答题页面
├── ResultPage.vue         # 评测结果展示
├── HistoryPage.vue        # 评测历史列表
├── DetailPage.vue         # 历史详情页
├── components/
│   ├── QuestionCard.vue   # 单道题目卡片组件
│   └── ProgressBar.vue    # 答题进度条组件
├── composables/
│   └── useAssessment.ts   # 评测业务逻辑 composable
├── store/
│   └── assessment.ts      # Pinia store
├── api.ts                 # API 请求封装
├── types.ts               # TypeScript 类型定义
└── data/
    └── questions.ts       # 问卷题目静态数据
```

### State Management (Pinia Store)

```typescript
export const useAssessmentStore = defineStore('caide-assessment', {
  state: () => ({
    answers: new Map<number, number>(), // questionIndex → optionIndex
    isSubmitting: false,
    result: null as AssessmentResult | null,
    error: null as string | null,
  }),
  
  getters: {
    answeredCount: (state) => state.answers.size,
    isAllAnswered: (state) => state.answers.size === 7,
    progress: (state) => `${state.answers.size}/7`,
  },
  
  actions: {
    setAnswer(questionIndex: number, optionIndex: number) {
      this.answers.set(questionIndex, optionIndex);
    },
    async submitAssessment() { /* ... */ },
    reset() { /* ... */ },
  }
});
```

### Key UI Interactions

1. **QuestionCard 组件**：使用 Vant `van-radio-group` 实现单选，选中态通过 CSS class 高亮
2. **ProgressBar 组件**：顶部固定，显示 `已答 X/7 题`
3. **提交按钮**：使用 Vant `van-button`，`:disabled="!isAllAnswered"` 控制可用状态
4. **错误处理**：使用 Vant `van-toast` 显示网络错误，答案保留在 store 中不丢失
5. **结果页**：根据 risk_level 动态渲染对应颜色主题和文案

## Backend Design

### Package Structure

```
com.fzsoft.wec.module.assessment.caide/
├── controller/
│   └── CaideAssessmentController.java
├── service/
│   ├── CaideAssessmentService.java
│   ├── ScoreCalculator.java
│   └── RiskClassifier.java
├── mapper/
│   ├── CaideAssessmentMapper.java
│   └── CaideAssessmentAnswerMapper.java
├── entity/
│   ├── CaideAssessment.java
│   └── CaideAssessmentAnswer.java
├── dto/
│   ├── AssessmentSubmitRequest.java
│   ├── AssessmentResultResponse.java
│   ├── AssessmentHistoryResponse.java
│   └── AssessmentDetailResponse.java
├── enums/
│   └── RiskLevel.java
└── config/
    └── CaideQuestionConfig.java
```

### Service Flow (Submit)

```
1. Controller 接收请求，校验参数
2. 从 SecurityContext 获取当前用户ID
3. ScoreCalculator.calculate(answers) → totalScore
4. RiskClassifier.classify(totalScore) → riskLevel
5. 生成 assessmentNo（Redis INCR）
6. 事务内：
   a. INSERT caide_assessment 主记录
   b. BATCH INSERT caide_assessment_answer 答案明细
7. 组装 Response 返回（含风险解读文案）
```

### Security Considerations

- 所有 API 需要用户登录态（JWT Token 校验）
- 用户只能查询自己的评测记录（SQL WHERE user_id = currentUserId）
- 不提供任何修改/删除评测记录的接口
- 输入参数严格校验（answers 长度、选项范围）

## Risk Level Content Mapping

| Risk Level | 标题 | 风险解读 | 建议 |
|------------|------|----------|------|
| low | 低风险 | 目前心血管基础状况、生活方式、人口学因素整体良好，远期罹患阿尔茨海默病风险较低 | 保持现有健康作息，每年常规监测血压、血脂、体重，坚持适度运动与脑力活动即可 |
| medium_low | 中低风险 | 存在部分可控危险因素，远期有轻度认知衰退、痴呆发病隐患 | 优先干预可控因素：严控血压血脂、合理减重、增加运动频率；日常多动脑、多社交，每1～2年做一次简易认知筛查 |
| medium_high | 中高风险 | 多项慢病、不良生活习惯叠加，中年远期阿尔茨海默病发病风险显著升高，需高度重视 | 规范管理三高、代谢问题，戒掉久坐、熬夜等不良习惯；坚持规律有氧运动+脑力训练，每年到神经内科做认知功能专项评估 |
| high | 高风险 | 高危因素密集，属于阿尔茨海默病远期高发人群，脑血管及认知损伤风险偏大 | 尽快就医系统管控慢病，建立长期健康随访；家属同步关注记忆力、性格、行为变化，做到早发现、早干预、早防护，降低发病后严重程度 |

## Testing Strategy

### Property-Based Tests

1. **评分计算正确性**：对任意合法答案组合，验证 `calculate()` 结果等于各选项分值之和
2. **风险分级完备性与互斥性**：对 0～30 每个分数值，验证 `classify()` 返回唯一确定的等级
3. **评测编号唯一性**：并发生成 N 个编号，验证无重复

### Unit Tests

- ScoreCalculator：覆盖所有边界值（最低分0、最高分30、各题目极值组合）
- RiskClassifier：覆盖每个分数区间边界（7/8、14/15、21/22）
- AssessmentNo 生成：验证格式正确性、日期切换时序号重置

### Integration Tests

- 提交 API：完整流程（提交 → 存储 → 返回结果）
- 历史查询：验证分页、排序、数据完整性
- 并发提交：验证编号唯一性在并发场景下的正确性
