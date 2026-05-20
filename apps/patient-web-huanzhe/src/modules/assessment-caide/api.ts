import type {
  AssessmentSubmitRequest,
  AssessmentResult,
  AssessmentHistoryItem,
  AssessmentDetail,
} from './types'
import { questions } from './data/questions'

/**
 * Mock 模式 API
 * 在没有后端服务时，使用本地计算模拟 API 响应
 * 正式环境替换为真实 HTTP 请求
 */

// 风险等级映射
function classifyRisk(score: number) {
  if (score <= 7) return { code: 'low', title: '低风险' }
  if (score <= 14) return { code: 'medium_low', title: '中低风险' }
  if (score <= 21) return { code: 'medium_high', title: '中高风险' }
  return { code: 'high', title: '高风险' }
}

const RISK_DESCRIPTIONS: Record<string, string> = {
  low: '目前心血管基础状况、生活方式、人口学因素整体良好，远期罹患阿尔茨海默病风险较低',
  medium_low: '存在部分可控危险因素，远期有轻度认知衰退、痴呆发病隐患',
  medium_high: '多项慢病、不良生活习惯叠加，中年远期阿尔茨海默病发病风险显著升高，需高度重视',
  high: '高危因素密集，属于阿尔茨海默病远期高发人群，脑血管及认知损伤风险偏大',
}

const RISK_SUGGESTIONS: Record<string, string> = {
  low: '保持现有健康作息，每年常规监测血压、血脂、体重，坚持适度运动与脑力活动即可',
  medium_low: '优先干预可控因素：严控血压血脂、合理减重、增加运动频率；日常多动脑、多社交，每1～2年做一次简易认知筛查',
  medium_high: '规范管理三高、代谢问题，戒掉久坐、熬夜等不良习惯；坚持规律有氧运动+脑力训练，每年到神经内科做认知功能专项评估',
  high: '尽快就医系统管控慢病，建立长期健康随访；家属同步关注记忆力、性格、行为变化，做到早发现、早干预、早防护，降低发病后严重程度',
}

// 本地存储 key
const STORAGE_KEY = 'caide_history'

function getStoredHistory(): AssessmentDetail[] {
  try {
    const data = localStorage.getItem(STORAGE_KEY)
    return data ? JSON.parse(data) : []
  } catch {
    return []
  }
}

function saveToHistory(detail: AssessmentDetail) {
  const history = getStoredHistory()
  history.unshift(detail)
  localStorage.setItem(STORAGE_KEY, JSON.stringify(history))
}

/**
 * 提交评测（Mock）
 */
export async function submitAssessment(data: AssessmentSubmitRequest): Promise<AssessmentResult> {
  // 模拟网络延迟
  await new Promise((resolve) => setTimeout(resolve, 800))

  // 计算分数
  let totalScore = 0
  for (const answer of data.answers) {
    const question = questions.find((q) => q.index === answer.questionIndex)
    if (question) {
      const option = question.options.find((o) => o.index === answer.optionIndex)
      if (option) {
        totalScore += option.score
      }
    }
  }
  totalScore = Math.min(totalScore, 30)

  // 风险分级
  const risk = classifyRisk(totalScore)

  // 生成编号
  const now = new Date()
  const dateStr = now.toISOString().slice(0, 10).replace(/-/g, '')
  const seq = String(Math.floor(Math.random() * 99999) + 1).padStart(5, '0')
  const assessmentNo = `CAIDE${dateStr}${seq}`

  const submitTime = now.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  }).replace(/\//g, '-')

  const result: AssessmentResult = {
    assessmentNo,
    totalScore,
    riskLevel: risk.code as any,
    riskTitle: risk.title,
    riskDescription: RISK_DESCRIPTIONS[risk.code],
    suggestion: RISK_SUGGESTIONS[risk.code],
    submitTime,
  }

  // 保存到本地历史
  const detail: AssessmentDetail = {
    ...result,
    answers: data.answers.map((a) => {
      const question = questions.find((q) => q.index === a.questionIndex)!
      const option = question.options.find((o) => o.index === a.optionIndex)!
      return {
        questionIndex: a.questionIndex,
        questionTitle: question.title,
        optionText: option.text,
        score: option.score,
      }
    }),
  }
  saveToHistory(detail)

  return result
}

/**
 * 查询评测历史列表（Mock）
 */
export async function getHistory(params: { page?: number; pageSize?: number } = {}): Promise<{
  total: number
  list: AssessmentHistoryItem[]
}> {
  await new Promise((resolve) => setTimeout(resolve, 300))

  const page = params.page ?? 1
  const pageSize = params.pageSize ?? 20
  const history = getStoredHistory()

  const start = (page - 1) * pageSize
  const list = history.slice(start, start + pageSize).map((item) => ({
    assessmentNo: item.assessmentNo,
    totalScore: item.totalScore,
    riskLevel: item.riskLevel,
    submitTime: item.submitTime,
  }))

  return { total: history.length, list }
}

/**
 * 查询评测详情（Mock）
 */
export async function getDetail(assessmentNo: string): Promise<AssessmentDetail> {
  await new Promise((resolve) => setTimeout(resolve, 300))

  const history = getStoredHistory()
  const detail = history.find((item) => item.assessmentNo === assessmentNo)

  if (!detail) {
    throw new Error('评测记录不存在')
  }

  return detail
}
