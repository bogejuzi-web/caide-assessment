# Implementation Plan: CAIDE Online Assessment

## Overview

本实现计划将 CAIDE 在线评测工具拆分为前端（Vue3 + TypeScript + Vant + Pinia）和后端（Java Spring Boot + MyBatis + MySQL + Redis）两条主线，按模块逐步推进。前端模块位于 `apps/patient-web-huanzhe/src/modules/assessment-caide/`，后端位于 `com.fzsoft.wec.module.assessment.caide` 包下。

## Tasks

- [ ] 1. 后端基础设施搭建
  - [ ] 1.1 创建数据库表结构和 MyBatis 实体映射
    - 创建 `caide_assessment` 主记录表和 `caide_assessment_answer` 答案明细表的 SQL DDL
    - 创建 `CaideAssessment.java` 和 `CaideAssessmentAnswer.java` 实体类
    - 创建 `CaideAssessmentMapper.java` 和 `CaideAssessmentAnswerMapper.java` 接口及对应 XML 映射文件
    - 仅支持 INSERT 和 SELECT，不提供 UPDATE/DELETE 接口
    - _Requirements: 6.1, 6.4_

  - [-] 1.2 创建枚举、DTO 和配置类
    - 创建 `RiskLevel.java` 枚举（low, medium_low, medium_high, high），包含 code 和 title 字段
    - 创建 `CaideQuestionConfig.java` 问卷分值映射配置（SCORE_MAP 二维数组）
    - 创建 `AssessmentSubmitRequest.java`、`AssessmentResultResponse.java`、`AssessmentHistoryResponse.java`、`AssessmentDetailResponse.java` DTO 类
    - _Requirements: 3.3~3.9, 4.1~4.5_

  - [~] 1.3 实现 ScoreCalculator 评分计算服务
    - 实现 `ScoreCalculator.java`，根据 SCORE_MAP 累加各题选项分值
    - 总分上限为 30，超过 30 归为 30
    - _Requirements: 3.1, 3.2, 3.3~3.9_

  - [ ]* 1.4 编写 ScoreCalculator 属性测试
    - **Property 1: 评分计算正确性**
    - 对任意合法的 7 道题目答案组合，验证 calculate() 结果等于各选项分值的算术和（不超过30）
    - **Validates: Requirements 3.1, 3.2**

  - [~] 1.5 实现 RiskClassifier 风险分级服务
    - 实现 `RiskClassifier.java`，根据分数区间返回对应 RiskLevel
    - 0~7 → LOW, 8~14 → MEDIUM_LOW, 15~21 → MEDIUM_HIGH, 22~30 → HIGH
    - score > 30 也归为 HIGH
    - _Requirements: 4.1~4.5_

  - [ ]* 1.6 编写 RiskClassifier 属性测试
    - **Property 2: 风险分级完备性与互斥性**
    - 对 0~30 每个分数值，验证 classify() 返回唯一确定的等级，不存在重叠或遗漏
    - **Validates: Requirements 4.1~4.5**

- [ ] 2. 后端核心业务实现
  - [~] 2.1 实现评测编号生成服务
    - 使用 Redis INCR 原子递增生成每日序号
    - 格式：CAIDE + yyyyMMdd + 5位序号（如 CAIDE2026051900001）
    - 设置 key 过期时间为 2 天避免堆积
    - _Requirements: 6.2, 6.3_

  - [ ]* 2.2 编写评测编号唯一性测试
    - **Property 4: 评测编号唯一性**
    - 并发生成 N 个编号，验证无重复
    - **Validates: Requirements 6.2**

  - [~] 2.3 实现 CaideAssessmentService 业务编排
    - 实现提交评测方法：参数校验 → 计算分数 → 风险分级 → 生成编号 → 事务内存储主记录和答案明细 → 组装返回结果
    - 实现查询历史列表方法：分页查询当前用户的评测记录
    - 实现查询评测详情方法：根据 assessmentNo 查询完整记录含答案明细
    - 参数校验：answers 长度必须为 7，questionIndex 1~7 不重复，optionIndex 在合法范围内
    - _Requirements: 2.4, 3.1, 4.1~4.5, 6.1, 6.3, 7.1~7.3_

  - [~] 2.4 实现 CaideAssessmentController REST 接口
    - POST `/api/h5/assessment/caide/submit` — 提交评测
    - GET `/api/h5/assessment/caide/history` — 查询历史（分页）
    - GET `/api/h5/assessment/caide/detail/{assessmentNo}` — 查询详情
    - 所有接口需要 JWT 登录态校验，用户只能查询自己的记录
    - _Requirements: 2.4, 5.1, 6.1, 7.1~7.3_

  - [ ]* 2.5 编写后端集成测试
    - 测试完整提交流程：提交 → 存储 → 返回结果
    - 测试历史查询分页和排序
    - 测试参数校验（非法 answers 长度、越界 optionIndex）
    - _Requirements: 2.4, 2.5, 6.1, 7.1~7.3_

- [~] 3. Checkpoint - 后端核心功能验证
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 4. 前端基础设施搭建
  - [-] 4.1 创建模块目录结构和类型定义
    - 在 `apps/patient-web-huanzhe/src/modules/assessment-caide/` 下创建完整目录结构
    - 创建 `types.ts`：定义 QuestionOption、Question、UserAnswer、AssessmentSubmitRequest、AssessmentResult、AssessmentHistoryItem、AssessmentDetail 接口
    - _Requirements: 1.1, 3.3~3.9_

  - [ ] 4.2 创建问卷题目静态数据
    - 创建 `data/questions.ts`：定义 7 道 CAIDE 问卷题目的完整数据（标题、选项文本、分值）
    - 分值字段仅用于提交，不在 UI 中展示
    - _Requirements: 1.1, 1.3, 3.3~3.9_

  - [~] 4.3 创建 API 请求封装
    - 创建 `api.ts`：封装 submitAssessment、getHistory、getDetail 三个 API 调用方法
    - 使用项目已有的 HTTP 请求工具（axios 实例）
    - _Requirements: 2.4, 7.1~7.3_

  - [~] 4.4 创建 Pinia Store 状态管理
    - 创建 `store/assessment.ts`：管理答案 Map、提交状态、结果数据、错误信息
    - 实现 getters：answeredCount、isAllAnswered、progress
    - 实现 actions：setAnswer、submitAssessment、reset
    - _Requirements: 1.4, 1.5, 2.1~2.5_

- [ ] 5. 前端页面实现
  - [~] 5.1 实现 IntroPage 问卷说明页
    - 展示 CAIDE 问卷说明（适用人群：40~65岁中年人，用途：早筛远期痴呆风险）
    - 展示免责声明文案
    - "开始评测"按钮点击后跳转至 FormPage
    - _Requirements: 8.1, 8.2, 8.3_

  - [~] 5.2 实现 QuestionCard 和 ProgressBar 组件
    - `components/QuestionCard.vue`：使用 Vant van-radio-group 实现单选，选中态高亮
    - `components/ProgressBar.vue`：顶部固定显示"已答 X/7 题"进度
    - _Requirements: 1.1, 1.2, 1.4, 1.5, 2.1_

  - [~] 5.3 实现 FormPage 问卷答题页
    - 渲染 7 道题目（使用 QuestionCard 组件）
    - 顶部显示 ProgressBar 进度
    - 提交按钮：未全部作答时禁用，全部作答后可用
    - 点击提交：调用 API 提交答案，成功后跳转 ResultPage
    - 网络失败时显示 van-toast 错误提示，保留已填答案
    - _Requirements: 1.1~1.5, 2.1~2.5_

  - [~] 5.4 实现 ResultPage 评测结果页
    - 根据路由参数 assessmentNo 展示评测结果
    - 显示 CAIDE_Score 总分数值
    - 根据 riskLevel 动态渲染风险等级名称、风险解读、健康建议
    - 仅展示当前等级信息，不显示其他等级
    - _Requirements: 5.1~5.6_

  - [~] 5.5 实现 HistoryPage 评测历史列表页
    - 展示用户所有已完成的评测记录列表
    - 每条记录显示：评测编号、评测日期、CAIDE_Score、Risk_Level
    - 支持分页加载
    - 点击记录跳转至 DetailPage
    - _Requirements: 7.1, 7.2, 7.3_

  - [~] 5.6 实现 DetailPage 历史详情页
    - 根据 assessmentNo 查询并展示完整评测详情
    - 显示每道题目的作答内容和风险解读
    - _Requirements: 7.3_

- [ ] 6. 前端路由注册与整合
  - [~] 6.1 注册路由配置
    - 在患者H5端路由配置中注册 CAIDE 评测相关的 5 个路由
    - 路径：/assessment/caide、/assessment/caide/form、/assessment/caide/result/:assessmentNo、/assessment/caide/history、/assessment/caide/detail/:assessmentNo
    - 使用懒加载（动态 import）
    - _Requirements: 8.3, 5.1, 7.1_

  - [ ]* 6.2 编写前端单元测试
    - 测试 Pinia store 的 setAnswer、isAllAnswered、progress 逻辑
    - 测试 QuestionCard 组件的选中/取消选中交互
    - 测试提交按钮的禁用/启用状态切换
    - _Requirements: 1.2, 1.4, 1.5, 2.2, 2.3_

- [~] 7. Final Checkpoint - 全模块集成验证
  - Ensure all tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation
- Property tests validate universal correctness properties defined in the design document
- Unit tests validate specific examples and edge cases
- 前端模块路径：`apps/patient-web-huanzhe/src/modules/assessment-caide/`
- 后端包路径：`com.fzsoft.wec.module.assessment.caide`
- 所有 API 接口需要 JWT 登录态，用户只能访问自己的数据
- 评测记录一旦存储不可修改或删除（Property 3: 答案不可篡改性通过架构设计保证，不提供 UPDATE/DELETE 接口）

## Task Dependency Graph

```json
{
  "waves": [
    { "id": 0, "tasks": ["1.1", "1.2", "4.1", "4.2"] },
    { "id": 1, "tasks": ["1.3", "1.5", "4.3", "4.4"] },
    { "id": 2, "tasks": ["1.4", "1.6", "2.1", "5.1", "5.2"] },
    { "id": 3, "tasks": ["2.2", "2.3", "5.3"] },
    { "id": 4, "tasks": ["2.4", "5.4", "5.5"] },
    { "id": 5, "tasks": ["2.5", "5.6", "6.1"] },
    { "id": 6, "tasks": ["6.2"] }
  ]
}
```
