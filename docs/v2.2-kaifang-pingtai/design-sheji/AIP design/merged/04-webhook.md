## 模块四：服务记录回传 - Webhook（Service Callback）

睿聆系统通过 Webhook 主动推送服务状态变更和服务记录至合作方系统。所有服务的事件触发均由工单状态决定。

> **事件触发机制**：
> - 所有服务类型统一以工单状态驱动事件推送
> - 工单创建时触发 `Service_Processing`，完成时触发 `Service_Completed`，取消时触发 `Service_Canceled`
> - `Phone_Doctor_Click` 为独立事件，不关联工单状态

> **Webhook 机制说明**：
> 1. 推送方式：HTTP POST，Content-Type 为 `application/json`
> 2. 签名验证：推送请求携带 `X-Signature` 头，合作方应验签
> 3. 重试机制：非 200 响应或超时（10秒）视为失败，按 `30s → 5min → 30min → 2h → 6h` 间隔重试，最多 5 次
> 4. 幂等要求：合作方需根据 `message_id` 做幂等处理

> **extra_fields 不推送**：Webhook 推送中不包含 `extra_fields` 动态扩展字段，合作方如需查看，通过服务请求详情接口获取。

---

### 4.1 Webhook 推送公共结构

**推送请求头**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| X-Partner-Id | String | 合作方标识 |
| X-Timestamp | String | 推送时间戳（毫秒级） |
| X-Nonce | String | 随机字符串 |
| X-Signature | String | 签名 |
| X-Event-Type | String | 事件类型枚举 |
| Content-Type | String | `application/json` |

**推送 Body 公共字段**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| message_id | String | 消息流水号（全局唯一） |
| event_type | String | 事件类型枚举 |
| timestamp | String | 事件触发时间 |
| project_id | String | 项目ID |
| member_id | String | 会员编号 |
| card_no | String | 权益卡号 |
| user_name | String | 会员姓名 |
| user_phone | String | 会员手机号 |
| order_no | String | 工单编号 |
| event_status | String | 当前事件状态 |
| partner_request_id | String | 合作方请求流水号（原样回传） |
| service_type | Integer | 服务类型枚举 |
| service_name | String | 服务名称 |
| sub_service_type | String | 二级服务类型（仅绿通，其他为 null） |
| sub_service_name | String | 二级服务名称（仅绿通，其他为 null） |
| payload | Object | 业务特有字段 |

### 4.2 事件一：服务处理中（Service_Processing）

**触发时机**：服务请求受理成功，系统创建工单时触发。所有服务类型统一触发。

**payload 字段**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| processing_at | String | 开始处理时间 |

---

### 4.3 事件二：服务已完成（Service_Completed）

**触发时机**：
- 电话医生：通话正常结束，生成最终话单记录时
- 绿通服务：客服完成服务安排，工单关闭时
- 救援服务：救援任务完成，工单关闭时
- 费用报销：报销审核通过并完成处理时
- 车险人伤：案件处理完毕，工单关闭时

**payload 字段（公共）**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| completed_at | String | 服务完成时间 |
| result_summary | String | 服务结果摘要 |
| operator_name | String | 处理人姓名 |

**payload 字段（电话医生特有，service_type=1）**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| call_duration | Integer | 通话时长（秒） |
| call_status | String | 通话状态（connected/no_answer/busy/failed） |
| call_start_time | String | 通话开始时间 |
| call_end_time | String | 通话结束时间 |
| doctor_name | String | 接诊医生姓名 |

**payload 字段（绿通服务特有，service_type=2）**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| hospital_name | String | 就诊医院 |
| department_name | String | 就诊科室 |
| appointment_date | String | 预约就诊日期 |
| doctor_name | String | 预约医生姓名 |
| arrangement_detail | String | 安排详情说明 |

**payload 字段（救援服务特有，service_type=3）**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| rescue_type | String | 救援类型 |
| supplier_name | String | 供应商名称 |
| arrival_time | String | 到达时间 |
| resolution_detail | String | 处理结果说明 |

**payload 字段（费用报销特有，service_type=4）**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| claim_amount | Number | 申请报销金额（元） |
| approved_amount | Number | 实际批准金额（元） |
| reject_items | String | 驳回项说明 |

**payload 字段（车险人伤服务特有，service_type=5）**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| injured_name | String | 伤者姓名 |
| injury_assessment | String | 伤情评估结论 |
| medical_coordination | String | 医疗协调结果 |
| suggested_claim_amount | Number | 理赔建议金额（元） |
| resolution_detail | String | 处理结果说明 |

---

### 4.4 事件三：服务已取消/终止（Service_Canceled）

**触发时机**：用户主动取消、客服驳回、呼叫失败、超时关闭等。

**payload 字段**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| canceled_at | String | 取消/终止时间 |
| cancel_type | String | 取消类型：user_cancel/staff_reject/call_failed/timeout |
| cancel_reason | String | 取消原因说明 |
| entitlement_refunded | Boolean | 权益是否已退还 |
| refunded_value | Number | 退还的权益量 |
| refunded_unit | String | 退还单位 |

---

### 4.5 事件四：电话医生点击（Phone_Doctor_Click）

**触发时机**：用户在 H5 端点击"电话医生"发起按钮时。此事件独立于工单流程，不消耗权益。

**payload 字段**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| click_time | String | 点击时间 |
| click_count | Integer | 该用户累计点击次数（含本次） |
| source_page | String | 点击来源页面 |
| device_info | String | 设备信息 |

---

### 4.6 Webhook 配置接口

**请求**

```
PUT /projects/{project_id}/webhook-config
```

**请求参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| callback_url | String | 是 | 回调地址（HTTPS） |
| events | Array\<String\> | 是 | 订阅的事件类型列表 |
| secret_key | String | 否 | 合作方自定义的签名密钥 |
| status | String | 否 | 配置状态：enabled/disabled，默认 enabled |

**events 可选值**

| 值 | 说明 |
|----|------|
| Service_Processing | 服务处理中 |
| Service_Completed | 服务已完成 |
| Service_Canceled | 服务已取消 |
| Phone_Doctor_Click | 电话医生点击 |
| * | 订阅全部事件 |

**业务规则**

1. `callback_url` 必须为 HTTPS 协议。
2. 合作方可按需订阅事件，未订阅的事件不推送。
3. 配置变更后立即生效，不影响已在重试队列中的消息。

---

### 4.7 查询 Webhook 推送记录

**请求**

```
GET /webhook/logs
```

**查询参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| project_id | String | 是 | 项目ID |
| event_type | String | 否 | 事件类型 |
| order_no | String | 否 | 工单编号 |
| message_id | String | 否 | 消息流水号 |
| delivery_status | String | 否 | 投递状态（success/failed/retrying） |
| start_time | String | 否 | 查询起始时间 |
| end_time | String | 否 | 查询结束时间 |
| page | Integer | 否 | 页码，默认 1 |
| page_size | Integer | 否 | 每页条数，默认 20，最大 100 |

**响应参数**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| total | Integer | 总记录数 |
| list | Array | 推送记录列表 |
| list[].message_id | String | 消息流水号 |
| list[].event_type | String | 事件类型 |
| list[].order_no | String | 工单编号 |
| list[].delivery_status | String | 投递状态 |
| list[].http_status | Integer | 合作方返回的 HTTP 状态码 |
| list[].retry_count | Integer | 已重试次数 |
| list[].next_retry_at | String | 下次重试时间 |
| list[].created_at | String | 首次推送时间 |
| list[].last_attempt_at | String | 最近一次推送时间 |

**业务规则**

1. 推送记录保留 90 天，超过 90 天自动归档。
2. 对于重试 5 次仍失败的消息，合作方可通过服务请求详情接口获取完整数据。

---
