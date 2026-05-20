## 模块三：服务发起（Service Request）

合作方代替终端用户向睿聆系统发起服务请求。系统根据会员权益配置校验请求合法性，校验通过后创建服务工单并扣减相应权益。

> **服务发起前置条件**：
> 1. 会员已完成备案且状态为 `active`
> 2. 会员已过观察期（当前日期 > `observation_end`）
> 3. 对应服务权益可用（未过期、未用完）
> 4. 绿通服务需指定具体的二级服务类型

> **万能表单（extra_fields）**：不同项目可自定义额外需要收集的动态字段。合作方应先调用 3.5 表单字段配置接口获取配置，再在发起请求时通过 `extra_fields` 提交动态数据。

### 3.1 发起服务请求

**请求**

```
POST /service-requests
```

**请求参数（公共字段）**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| member_id | String | 是 | 睿聆会员编号 |
| card_no | String | 是 | 权益卡号（用于双向校验） |
| service_type | Integer | 是 | 服务类型枚举：1-电话医生，2-绿通服务，3-救援服务，4-费用报销服务，5-车险人伤服务 |
| sub_service_type | String | 条件必填 | 二级服务枚举值（仅 service_type=2 时必填） |
| extra_fields | Array | 否 | 动态扩展字段列表（万能表单数据） |
| extra_fields[].field_key | String | 是 | 字段标识（由 3.5 表单配置接口返回） |
| extra_fields[].value | String | 是 | 字段值 |
| callback_url | String | 否 | 本次请求的 Webhook 回调地址 |
| partner_request_id | String | 否 | 合作方侧请求流水号（用于幂等控制和对账） |
| remark | String | 否 | 备注信息（≤500字符） |

**请求参数（电话医生专属字段，service_type=1）**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| contact_phone | String | 是 | 回拨电话号码 |
| chief_complaint | String | 否 | 主诉/咨询内容（≤1000字符） |
| urgency_level | Integer | 否 | 紧急程度：1-普通，2-紧急，默认 1 |

**请求参数（绿通服务专属字段，service_type=2）**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| patient_name | String | 是 | 就诊人姓名 |
| patient_phone | String | 是 | 就诊人联系电话 |
| patient_id_card_no | String | 否 | 就诊人身份证号 |
| disease_description | String | 是 | 病情描述（≤2000字符） |
| preferred_hospital | String | 否 | 期望就诊医院 |
| preferred_department | String | 否 | 期望就诊科室 |
| preferred_date | String | 否 | 期望就诊日期（格式：yyyy-MM-dd） |
| preferred_city | String | 否 | 期望就诊城市 |
| attachments | Array | 否 | 附件列表 |
| attachments[].file_name | String | 是 | 文件名 |
| attachments[].file_url | String | 是 | 文件下载地址 |
| attachments[].file_type | String | 否 | 文件类型（image/pdf/doc） |

**请求参数（救援服务专属字段，service_type=3）**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| contact_phone | String | 是 | 联系电话 |
| rescue_type | String | 是 | 救援类型 |
| location | String | 是 | 事发地点/当前位置 |
| location_longitude | String | 否 | 经度 |
| location_latitude | String | 否 | 纬度 |
| incident_description | String | 是 | 事件描述（≤2000字符） |
| urgency_level | Integer | 是 | 紧急程度：1-普通，2-紧急，3-非常紧急 |

**请求参数（费用报销服务专属字段，service_type=4）**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| contact_phone | String | 是 | 联系电话 |
| claim_amount | Number | 是 | 申请报销金额（元，保留两位小数） |
| claim_reason | String | 是 | 报销事由（≤1000字符） |
| expense_date | String | 是 | 费用发生日期（格式：yyyy-MM-dd） |
| receipts | Array | 是 | 票据/凭证列表（至少一项） |
| receipts[].file_name | String | 是 | 文件名 |
| receipts[].file_url | String | 是 | 文件下载地址 |
| receipts[].file_type | String | 否 | 文件类型（image/pdf） |
| receipts[].amount | Number | 否 | 该票据金额（元） |

**请求参数（车险人伤服务专属字段，service_type=5）**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| contact_phone | String | 是 | 联系电话 |
| accident_date | String | 是 | 事故日期（格式：yyyy-MM-dd） |
| accident_location | String | 是 | 事故地点（≤500字符） |
| injured_name | String | 是 | 伤者姓名 |
| injured_phone | String | 是 | 伤者联系电话 |
| injury_description | String | 是 | 伤情描述（≤2000字符） |
| injured_id_card_no | String | 否 | 伤者身份证号 |
| license_plate | String | 否 | 车牌号 |
| policy_no | String | 否 | 保单号 |
| liability_type | String | 否 | 事故责任认定：full-全责，major-主责，equal-同责，minor-次责，none-无责 |
| attachments | Array | 否 | 附件列表（事故认定书、医疗材料等） |
| attachments[].file_name | String | 是 | 文件名 |
| attachments[].file_url | String | 是 | 文件下载地址 |
| attachments[].file_type | String | 否 | 文件类型（image/pdf/doc） |

**请求示例（绿通服务 + 动态字段）**

```json
{
  "member_id": "MEM202603150001",
  "card_no": "CARD20260315001",
  "service_type": 2,
  "sub_service_type": "2-1",
  "patient_name": "张三",
  "patient_phone": "13800000001",
  "disease_description": "反复胃痛两周，伴有反酸",
  "preferred_hospital": "北京协和医院",
  "preferred_department": "消化内科",
  "preferred_date": "2026-03-20",
  "partner_request_id": "REQ20260315002",
  "extra_fields": [
    {"field_key": "medical_insurance_type", "value": "城镇职工医保"},
    {"field_key": "allergy_history", "value": "青霉素过敏"}
  ]
}
```

**请求示例（车险人伤服务）**

```json
{
  "member_id": "MEM202603150001",
  "card_no": "CARD20260315001",
  "service_type": 5,
  "contact_phone": "13800000001",
  "accident_date": "2026-03-14",
  "accident_location": "北京市朝阳区建国路与东三环交叉口",
  "injured_name": "李四",
  "injured_phone": "13900000002",
  "injury_description": "交通事故导致右腿骨折",
  "license_plate": "京A12345",
  "policy_no": "PICC2026030001",
  "liability_type": "major",
  "partner_request_id": "REQ20260315011"
}
```

**响应参数**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| request_id | String | 睿聆系统生成的服务请求编号 |
| order_no | String | 工单编号（rejected 时为 null） |
| member_id | String | 会员编号 |
| card_no | String | 权益卡号 |
| service_type | Integer | 服务类型 |
| sub_service_type | String | 二级服务类型（仅绿通服务） |
| status | String | 请求状态（accepted-已受理，rejected-已拒绝） |
| reject_reason | String | 拒绝原因（仅 rejected 时返回） |
| partner_request_id | String | 合作方请求流水号（原样回传） |
| entitlement_snapshot | Object | 权益快照（受理成功时返回） |
| entitlement_snapshot.entitlement_type | String | 权益类型 |
| entitlement_snapshot.total_value | Number | 权益总量 |
| entitlement_snapshot.used_value | Number | 已使用量（含本次扣减） |
| entitlement_snapshot.remaining_value | Number | 剩余量（含本次扣减） |
| entitlement_snapshot.unit | String | 单位 |
| created_at | String | 请求创建时间 |

**业务规则**

1. `member_id` + `card_no` 必须匹配，不匹配返回 403。
2. 系统自动校验：会员状态、观察期、权益可用性。
3. `partner_request_id` 用于幂等控制：同一流水号重复提交返回首次结果。
4. 受理成功后自动扣减权益（次数型扣1次，金额型扣申请金额，时长型和时间段型不扣减）。
5. 绿通服务必须传 `sub_service_type`，且该二级服务必须在项目配置范围内。
6. 费用报销的 `claim_amount` 不可超过剩余报销额度。
7. 附件 `file_url` 需合作方保证在 72 小时内可访问。
8. extra_fields 中配置为必填的字段未传时，返回 400 并指出缺少的字段；传了不存在的 field_key 则忽略。
9. 车险人伤服务为单级服务，无需传 `sub_service_type`，权益为次数型。

---

### 3.2 查询服务请求列表

**请求**

```
GET /service-requests
```

**查询参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| project_id | String | 是 | 项目ID |
| member_id | String | 否 | 会员编号 |
| card_no | String | 否 | 权益卡号 |
| service_type | Integer | 否 | 服务类型枚举 |
| status | String | 否 | 请求状态（accepted/rejected） |
| order_status | String | 否 | 工单状态（pending/processing/completed/canceled） |
| created_start | String | 否 | 创建时间起（格式：yyyy-MM-dd） |
| created_end | String | 否 | 创建时间止（格式：yyyy-MM-dd） |
| page | Integer | 否 | 页码，默认 1 |
| page_size | Integer | 否 | 每页条数，默认 20，最大 100 |

**响应参数**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| total | Integer | 总记录数 |
| list | Array | 服务请求列表 |
| list[].request_id | String | 服务请求编号 |
| list[].order_no | String | 工单编号 |
| list[].member_id | String | 会员编号 |
| list[].card_no | String | 权益卡号 |
| list[].service_type | Integer | 服务类型 |
| list[].service_name | String | 服务名称 |
| list[].sub_service_type | String | 二级服务类型 |
| list[].sub_service_name | String | 二级服务名称 |
| list[].status | String | 请求状态 |
| list[].order_status | String | 工单状态 |
| list[].partner_request_id | String | 合作方请求流水号 |
| list[].created_at | String | 创建时间 |

**业务规则**

1. 合作方只能查询自己项目下的服务请求。
2. 查询结果按创建时间倒序排列。

---

### 3.3 查询服务请求详情

**请求**

```
GET /service-requests/{request_id}
```

**响应参数**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| request_id | String | 服务请求编号 |
| order_no | String | 工单编号 |
| member_id | String | 会员编号 |
| card_no | String | 权益卡号 |
| service_type | Integer | 服务类型 |
| service_name | String | 服务名称 |
| sub_service_type | String | 二级服务类型 |
| sub_service_name | String | 二级服务名称 |
| status | String | 请求状态 |
| reject_reason | String | 拒绝原因 |
| order_status | String | 工单状态 |
| partner_request_id | String | 合作方请求流水号 |
| request_detail | Object | 请求详情（原始请求参数，含 extra_fields 回显） |
| request_detail.extra_fields | Array | 动态扩展字段数据（未提交则为 null） |
| request_detail.extra_fields[].field_key | String | 字段标识 |
| request_detail.extra_fields[].field_name | String | 字段显示名称 |
| request_detail.extra_fields[].value | String | 字段值 |
| entitlement_snapshot | Object | 权益快照 |
| timeline | Array | 处理时间线 |
| timeline[].event | String | 事件类型 |
| timeline[].timestamp | String | 事件时间 |
| timeline[].operator | String | 操作人 |
| timeline[].description | String | 事件描述 |
| created_at | String | 创建时间 |
| updated_at | String | 最后更新时间 |

**业务规则**

1. 合作方只能查询自己项目下的服务请求。
2. `request_detail` 中的敏感信息做脱敏处理。
3. `timeline` 按时间正序排列。
4. `extra_fields` 回显时额外返回 `field_name`（字段中文名）。

---

### 3.4 取消服务请求

**请求**

```
POST /service-requests/{request_id}/cancel
```

**请求参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| cancel_reason | String | 是 | 取消原因（≤500字符） |

**响应参数**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| request_id | String | 服务请求编号 |
| order_no | String | 工单编号 |
| status | String | 取消结果（canceled/cancel_failed） |
| fail_reason | String | 取消失败原因 |
| entitlement_refund | Object | 权益退还信息 |
| entitlement_refund.refunded_value | Number | 退还的权益量 |
| entitlement_refund.remaining_value | Number | 退还后的剩余权益量 |
| entitlement_refund.unit | String | 单位 |

**业务规则**

1. 仅 `order_status` 为 `pending` 或 `processing` 的请求可取消。
2. 已完成或已取消的请求不可重复取消。
3. 取消成功后自动退还已扣减的权益。
4. 电话医生服务若通话已接通，则不可取消。
5. 取消操作会触发 Webhook 推送 `Service_Canceled` 事件。

---

### 3.5 查询项目表单字段配置

合作方通过此接口查询指定项目、指定服务类型下配置了哪些动态扩展字段，以便在发起服务请求时正确提交 `extra_fields` 数据。

**请求**

```
GET /projects/{project_id}/form-config
```

**查询参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| service_type | Integer | 是 | 服务类型枚举（1~5） |
| sub_service_type | String | 否 | 二级服务类型（仅 service_type=2 时可传） |

**响应参数**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| project_id | String | 项目ID |
| project_name | String | 项目名称 |
| service_type | Integer | 服务类型 |
| service_name | String | 服务名称 |
| sub_service_type | String | 二级服务类型 |
| sub_service_name | String | 二级服务名称 |
| fields | Array | 动态字段列表（未配置则为空数组） |
| fields[].field_key | String | 字段唯一标识 |
| fields[].field_name | String | 字段显示名称（中文） |
| fields[].field_type | String | 字段类型 |
| fields[].required | Boolean | 是否必填 |
| fields[].options | Array\<String\> | 可选值列表（仅 select/multiselect） |
| fields[].max_length | Integer | 最大长度（仅 text/textarea） |
| fields[].description | String | 字段说明/填写提示 |
| updated_at | String | 配置最后更新时间 |

**field_type 字段类型枚举**

| 枚举值 | 说明 | value 格式要求 |
|--------|------|----------------|
| text | 单行文本 | 普通字符串 |
| textarea | 多行文本 | 普通字符串 |
| select | 单选 | options 中的某一个值 |
| multiselect | 多选 | 多个值用英文逗号分隔 |
| date | 日期 | 格式：yyyy-MM-dd |
| image | 图片上传 | 图片 URL，多张用逗号分隔 |
| phone | 电话号码 | 手机号或固话字符串 |
| city | 省市选择 | 格式：`"省份/城市"` |

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "project_id": "PJ202601001",
    "project_name": "XX保险健康管理项目",
    "service_type": 2,
    "service_name": "绿通服务",
    "sub_service_type": "2-1",
    "sub_service_name": "门诊预约",
    "fields": [
      {
        "field_key": "medical_insurance_type",
        "field_name": "医保类型",
        "field_type": "select",
        "required": true,
        "options": ["城镇职工医保", "城乡居民医保", "新农合", "商业保险", "自费"],
        "max_length": null,
        "description": "请选择患者的医保类型"
      },
      {
        "field_key": "allergy_history",
        "field_name": "过敏史",
        "field_type": "textarea",
        "required": false,
        "options": null,
        "max_length": 500,
        "description": "请填写已知的药物或食物过敏信息，无则留空"
      }
    ],
    "updated_at": "2026-03-10T09:00:00.000+0800"
  }
}
```

**业务规则**

1. 合作方只能查询自己有权限的项目配置。
2. `service_type` 为必填，不同服务类型可能配置不同的动态字段。
3. 返回空 `fields` 数组表示未配置动态字段，合作方无需传 `extra_fields`。
4. 项目管理员修改配置后 `updated_at` 会更新，合作方可据此判断是否需要刷新缓存。
5. 建议合作方首次对接时拉取配置并缓存，之后每日定时刷新。

---
