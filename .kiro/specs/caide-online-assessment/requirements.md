# Requirements Document

## Introduction

CAIDE 在线评测工具是睿聆智能云系统（WEC）v2.3.1 版本的独立功能模块，落地于患者H5端（Vue3 + Vant，微信内使用）。该工具通过 CAIDE（Cardiovascular Risk Factors, Aging and Dementia）阿尔茨海默病风险筛查问卷，为用户提供远期痴呆风险的自助评估服务。

该评测工具为完全独立的功能模块，不与系统中的投保业务、工单系统或其他功能模块产生关联。评测结果仅供用户个人参考，不作为任何业务决策的自动化依据。

问卷共7道单选题，涵盖年龄、性别、受教育年限、收缩压、BMI、总胆固醇、身体活动水平，总分范围0～30分，按4个风险等级（低风险、中低风险、中高风险、高风险）进行分级，并向用户展示对应的风险解读和健康建议。

## Glossary

- **H5_Client**：患者H5端应用，基于 Vue3 + Vant 构建，运行于微信内置浏览器
- **Assessment_Form**：CAIDE 评测问卷表单组件，负责渲染题目和收集用户答案
- **Score_Calculator**：评分计算模块，负责根据用户选项计算 CAIDE 总分
- **Risk_Classifier**：风险分级模块，负责根据总分判定风险等级
- **Assessment_Service**：评测服务后端，负责接收、存储评测数据
- **CAIDE_Score**：CAIDE 问卷总分，整数值，范围为 0 至 30
- **Risk_Level**：风险等级，枚举值为 low（低风险）、medium_low（中低风险）、medium_high（中高风险）、high（高风险）
- **Question_Option**：问卷选项，包含选项文本和对应分值

## Requirements

### Requirement 1: 问卷题目渲染

**User Story:** As a 用户, I want 在H5页面上看到完整的 CAIDE 评测问卷, so that 我可以逐题作答完成风险评估。

#### Acceptance Criteria

1. THE Assessment_Form SHALL 渲染精确的 7 道 CAIDE 问卷题目，每道题目包含题目标题和全部可选选项
2. THE Assessment_Form SHALL 将每道题目以单选形式呈现，每道题同一时间仅允许选中一个选项
3. THE Assessment_Form SHALL 在每个选项中显示选项文本，隐藏对应分值不向用户展示，用户仅能看到选项描述文字
4. WHEN 用户选中某个选项, THE Assessment_Form SHALL 以视觉高亮方式标记该选项为已选中状态
5. WHEN 用户重新选择同一题目的其他选项, THE Assessment_Form SHALL 取消原选项的选中状态并高亮新选项

### Requirement 2: 问卷答题流程控制

**User Story:** As a 用户, I want 在答题过程中有清晰的流程引导, so that 我能顺利完成全部题目的作答。

#### Acceptance Criteria

1. THE Assessment_Form SHALL 在页面顶部显示当前答题进度（已答题数/总题数）
2. WHILE 存在未作答的题目, THE Assessment_Form SHALL 将提交按钮置为禁用状态，确保用户无法在未完成全部题目时提交
3. WHEN 用户完成全部 7 道题目的作答且无未作答题目存在, THE Assessment_Form SHALL 将提交按钮置为可用状态
4. WHEN 用户点击提交按钮, THE Assessment_Form SHALL 收集全部 7 道题目的选中选项并提交至 Assessment_Service
5. IF 网络请求失败, THEN THE Assessment_Form SHALL 显示错误提示信息并保留用户已填写的答案，允许用户重新提交

### Requirement 3: CAIDE 评分计算

**User Story:** As a 用户, I want 系统自动计算我的 CAIDE 总分, so that 可以基于标准化评分获得风险评估结果。

#### Acceptance Criteria

1. WHEN Assessment_Service 接收到用户提交的全部 7 道题目答案, THE Score_Calculator SHALL 将每道题目选中选项的分值进行累加得到 CAIDE_Score
2. THE Score_Calculator SHALL 确保计算结果为 0 至 30 之间的整数值；IF 计算结果超过 30, THEN THE Score_Calculator SHALL 将其归类为高风险等级处理
3. WHEN 题目1（年龄）的选项为"＜47岁"时分值为0、"47～53岁"时分值为3、"54～60岁"时分值为6、"＞60岁"时分值为9, THE Score_Calculator SHALL 按照对应分值纳入总分计算
4. WHEN 题目2（性别）的选项为"男性"时分值为0、"女性"时分值为2, THE Score_Calculator SHALL 按照对应分值纳入总分计算
5. WHEN 题目3（受教育年限）的选项为"＞10年"时分值为0、"7～10年"时分值为2、"＜7年"时分值为4, THE Score_Calculator SHALL 按照对应分值纳入总分计算
6. WHEN 题目4（收缩压）的选项为"＜140"时分值为0、"140～159"时分值为2、"≥160"时分值为4, THE Score_Calculator SHALL 按照对应分值纳入总分计算
7. WHEN 题目5（BMI）的选项为"＜25"时分值为0、"25～30"时分值为2、"＞30"时分值为4, THE Score_Calculator SHALL 按照对应分值纳入总分计算
8. WHEN 题目6（总胆固醇）的选项为"＜6.5"时分值为0、"≥6.5"时分值为3, THE Score_Calculator SHALL 按照对应分值纳入总分计算
9. WHEN 题目7（身体活动水平）的选项为"规律每周运动≥3次"时分值为0、"偶尔活动、不规律"时分值为2、"几乎不运动、久坐为主"时分值为4, THE Score_Calculator SHALL 按照对应分值纳入总分计算

### Requirement 4: 风险等级分级

**User Story:** As a 用户, I want 系统根据 CAIDE 总分自动判定风险等级, so that 我能了解自己的阿尔茨海默病远期风险程度。

#### Acceptance Criteria

1. WHEN CAIDE_Score 为 0 至 7 分, THE Risk_Classifier SHALL 判定 Risk_Level 为 low（低风险）
2. WHEN CAIDE_Score 为 8 至 14 分, THE Risk_Classifier SHALL 判定 Risk_Level 为 medium_low（中低风险）
3. WHEN CAIDE_Score 为 15 至 21 分, THE Risk_Classifier SHALL 判定 Risk_Level 为 medium_high（中高风险）
4. WHEN CAIDE_Score 为 22 至 30 分, THE Risk_Classifier SHALL 判定 Risk_Level 为 high（高风险）
5. THE Risk_Classifier SHALL 对每个可能的 CAIDE_Score 值（0～30）有且仅有一个对应的 Risk_Level 判定结果；IF CAIDE_Score 超过 30, THEN THE Risk_Classifier SHALL 判定为 high（高风险）

### Requirement 5: 评测结果展示

**User Story:** As a 用户, I want 在提交问卷后立即看到我的风险评估结果, so that 我能了解自己的健康风险状况和后续建议。

#### Acceptance Criteria

1. WHEN 评分计算和风险分级完成, THE H5_Client SHALL 跳转至结果页面，仅展示当前 Risk_Level 对应的风险等级名称和解读内容，不显示其他等级的信息
2. WHEN Risk_Level 为 low, THE H5_Client SHALL 显示风险解读"目前心血管基础状况、生活方式、人口学因素整体良好，远期罹患阿尔茨海默病风险较低"及建议"保持现有健康作息，每年常规监测血压、血脂、体重，坚持适度运动与脑力活动即可"
3. WHEN Risk_Level 为 medium_low, THE H5_Client SHALL 显示风险解读"存在部分可控危险因素，远期有轻度认知衰退、痴呆发病隐患"及建议"优先干预可控因素：严控血压血脂、合理减重、增加运动频率；日常多动脑、多社交，每1～2年做一次简易认知筛查"
4. WHEN Risk_Level 为 medium_high, THE H5_Client SHALL 显示风险解读"多项慢病、不良生活习惯叠加，中年远期阿尔茨海默病发病风险显著升高，需高度重视"及建议"规范管理三高、代谢问题，戒掉久坐、熬夜等不良习惯；坚持规律有氧运动+脑力训练，每年到神经内科做认知功能专项评估"
5. WHEN Risk_Level 为 high, THE H5_Client SHALL 显示风险解读"高危因素密集，属于阿尔茨海默病远期高发人群，脑血管及认知损伤风险偏大"及建议"尽快就医系统管控慢病，建立长期健康随访；家属同步关注记忆力、性格、行为变化，做到早发现、早干预、早防护，降低发病后严重程度"
6. THE H5_Client SHALL 在结果页面显示 CAIDE_Score 总分数值，无论风险等级信息是否完整展示

### Requirement 6: 评测数据持久化

**User Story:** As a 用户, I want 评测数据完整保存, so that 我可以随时回顾自己的评测历史。

#### Acceptance Criteria

1. WHEN 用户提交评测问卷, THE Assessment_Service SHALL 持久化存储以下数据：用户ID、问卷每道题目的选中选项、每道题目对应分值、CAIDE_Score、Risk_Level、提交时间
2. THE Assessment_Service SHALL 为每条评测记录生成唯一的评测编号（格式：CAIDE + 年月日 + 5位序号，如 CAIDE202605190001）
3. WHEN 评测记录存储完成, THE Assessment_Service SHALL 返回评测编号供用户查询使用；IF 编号返回失败但存储已成功, THEN THE Assessment_Service SHALL 重试返回操作直至成功
4. THE Assessment_Service SHALL 保留评测记录的完整历史数据，已提交的评测记录不可被删除或修改答案内容

### Requirement 7: 评测历史查询

**User Story:** As a 用户, I want 查看我的历史评测记录, so that 我能追踪自己的健康风险变化趋势。

#### Acceptance Criteria

1. THE H5_Client SHALL 提供评测历史列表入口，展示用户所有已完成的评测记录
2. THE H5_Client SHALL 在历史列表中显示每条记录的评测编号、评测日期、CAIDE_Score、Risk_Level
3. WHEN 用户点击某条历史记录, THE H5_Client SHALL 展示该次评测的详细结果页面，包含每道题目的作答内容和风险解读

### Requirement 8: 问卷免责声明

**User Story:** As a 用户, I want 在开始答题前了解问卷的性质和用途, so that 我对评测结果有正确的预期。

#### Acceptance Criteria

1. THE Assessment_Form SHALL 在问卷首页显示 CAIDE 问卷说明，包含适用人群（40～65岁中年人）和用途（早筛远期痴呆风险）
2. THE Assessment_Form SHALL 在问卷首页显示免责声明"本问卷仅为风险评估工具，不能作为确诊依据，高风险人群建议定期神经内科认知随访+体检"
3. WHEN 用户点击"开始评测"按钮, THE Assessment_Form SHALL 视为用户已阅读并知悉免责声明，进入答题页面

## Correctness Properties

### Property 1: 评分计算正确性
对于任意一组合法的7道题目答案组合，Score_Calculator 计算得到的 CAIDE_Score 必须等于各题目选中选项分值的算术和。

### Property 2: 风险分级完备性与互斥性
对于任意 CAIDE_Score 值（0～30），Risk_Classifier 必须返回且仅返回一个 Risk_Level 值；不同分数区间的映射不存在重叠或遗漏。

### Property 3: 答案不可篡改性
一旦评测记录持久化成功，该记录中的题目答案和分值数据不可被任何操作修改或删除。

### Property 4: 评测编号唯一性
系统生成的每个评测编号在全局范围内唯一，不存在两条不同的评测记录共享同一编号。
