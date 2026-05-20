/**
 * CAIDE 在线评测模块 - TypeScript 类型定义
 */

/** 问卷选项 */
export interface QuestionOption {
  /** 选项序号 */
  index: number
  /** 选项文本（展示给用户） */
  text: string
  /** 对应分值（不展示给用户） */
  score: number
}

/** 问卷题目 */
export interface Question {
  /** 题目序号 1~7 */
  index: number
  /** 题目标题 */
  title: string
  /** 选项列表 */
  options: QuestionOption[]
}

/** 用户答案 */
export interface UserAnswer {
  /** 题目序号 */
  questionIndex: number
  /** 选中选项序号 */
  optionIndex: number
}

/** 提交请求 */
export interface AssessmentSubmitRequest {
  /** 用户答案列表 */
  answers: UserAnswer[]
}

/** 风险等级类型 */
export type RiskLevel = 'low' | 'medium_low' | 'medium_high' | 'high'

/** 评测结果（提交后返回） */
export interface AssessmentResult {
  /** 评测编号 */
  assessmentNo: string
  /** CAIDE 总分 */
  totalScore: number
  /** 风险等级编码 */
  riskLevel: RiskLevel
  /** 风险等级标题 */
  riskTitle: string
  /** 风险解读 */
  riskDescription: string
  /** 健康建议 */
  suggestion: string
  /** 提交时间 */
  submitTime: string
}

/** 历史记录列表项 */
export interface AssessmentHistoryItem {
  /** 评测编号 */
  assessmentNo: string
  /** CAIDE 总分 */
  totalScore: number
  /** 风险等级编码 */
  riskLevel: string
  /** 提交时间 */
  submitTime: string
}

/** 历史记录详情 */
export interface AssessmentDetail {
  /** 评测编号 */
  assessmentNo: string
  /** CAIDE 总分 */
  totalScore: number
  /** 风险等级编码 */
  riskLevel: string
  /** 风险等级标题 */
  riskTitle: string
  /** 风险解读 */
  riskDescription: string
  /** 健康建议 */
  suggestion: string
  /** 提交时间 */
  submitTime: string
  /** 答案明细 */
  answers: AnswerDetail[]
}

/** 答案明细 */
export interface AnswerDetail {
  /** 题目序号 */
  questionIndex: number
  /** 题目标题 */
  questionTitle: string
  /** 选项文本 */
  optionText: string
  /** 该选项对应分值 */
  score: number
}
