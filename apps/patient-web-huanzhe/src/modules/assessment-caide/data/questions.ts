import type { Question } from '../types'

/**
 * CAIDE 问卷题目静态数据
 * 共 7 道单选题，涵盖年龄、性别、受教育年限、收缩压、BMI、总胆固醇、身体活动水平
 * 分值字段仅用于提交计算，不在 UI 中展示
 */
export const questions: Question[] = [
  {
    index: 1,
    title: '您的年龄范围',
    options: [
      { index: 0, text: '＜47岁', score: 0 },
      { index: 1, text: '47～53岁', score: 3 },
      { index: 2, text: '54～60岁', score: 6 },
      { index: 3, text: '＞60岁', score: 9 },
    ],
  },
  {
    index: 2,
    title: '您的性别',
    options: [
      { index: 0, text: '男性', score: 0 },
      { index: 1, text: '女性', score: 2 },
    ],
  },
  {
    index: 3,
    title: '您的受教育年限',
    options: [
      { index: 0, text: '＞10年', score: 0 },
      { index: 1, text: '7～10年', score: 2 },
      { index: 2, text: '＜7年', score: 4 },
    ],
  },
  {
    index: 4,
    title: '您的收缩压（mmHg）',
    options: [
      { index: 0, text: '＜140', score: 0 },
      { index: 1, text: '140～159', score: 2 },
      { index: 2, text: '≥160', score: 4 },
    ],
  },
  {
    index: 5,
    title: '您的体重指数（BMI）',
    options: [
      { index: 0, text: '＜25', score: 0 },
      { index: 1, text: '25～30', score: 2 },
      { index: 2, text: '＞30', score: 4 },
    ],
  },
  {
    index: 6,
    title: '您的总胆固醇（mmol/L）',
    options: [
      { index: 0, text: '＜6.5', score: 0 },
      { index: 1, text: '≥6.5', score: 3 },
    ],
  },
  {
    index: 7,
    title: '您的身体活动水平',
    options: [
      { index: 0, text: '规律每周运动≥3次', score: 0 },
      { index: 1, text: '偶尔活动、不规律', score: 2 },
      { index: 2, text: '几乎不运动、久坐为主', score: 4 },
    ],
  },
]
