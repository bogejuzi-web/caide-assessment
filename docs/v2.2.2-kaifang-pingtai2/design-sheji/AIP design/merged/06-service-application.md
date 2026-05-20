# 模块六：服务申请（Service Application - C端提交）

本模块提供 C 端服务申请的提交、查询和取消能力，支持 7 种服务类型的申请。

> **与模块三（服务发起）的区别**：
> - 模块三是合作方 B 端系统直接发起服务请求，系统自动受理并创建工单，权益立即扣减
> - 本模块是合作方集成的 C 端应用（如微信 H5）代用户提交服务申请，申请进入待处理队列，由客服审核后再转为正式工单
> - 本模块仅在提交时校验权益余额，不扣减权益；权益在客服受理转工单时扣减

> **支持的服务类型**：
> 1. 门诊预约（绿通服务二级子服务）
> 2. 国内二次诊疗意见（绿通服务二级子服务）
> 3. 住院安排（绿通服务二级子服务）
> 4. 手术安排（绿通服务二级子服务）
> 5. 陪诊服务（绿通服务二级子服务）
> 6. 费用报销（一级服务）
> 7. 体检报告解读（一级服务）

> **申请状态流转**：
> ```
> pending（待处理）→ accepted（已受理，转工单）
>                  → canceled（用户取消）
>                  → rejected（客服驳回）
> ```

> **与 Webhook 的关系**：
> 申请被客服受理转为工单后，后续工单状态变更（Service_Processing、Service_Completed、Service_Canceled）通过已有的 Webhook 机制推送，无需额外配置。

> **万能表单机制**：
> 本模块采用"固定字段 + 动态扩展字段（extra_fields）"的数据结构，不同项目、不同服务类型的动态字段配置可能不同。合作方对接前应先调用表单字段配置接口（6.5），了解需要收集哪些信息。

---

## 6.1 提交服务申请

合作方代用户提交服务申请。系统校验会员状态和权益余额后受理。

**请求**

```
POST /service-applications
```

**请求参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| project_id | String | 是 | 项目ID |
| member_id | String | 是 | 睿聆会员编号 |
| card_no | String | 是 | 权益卡号（用于双向校验） |
| service_type | Integer | 是 | 一级服务类型（2-绿通服务，4-费用报销服务，6-体检报告解读服务） |
| sub_service_type | String | 否 | 二级子服务类型（仅绿通服务需要：2-1门诊预约，2-2国内二次诊疗意见，2-3住院安排，2-4手术安排，2-5陪诊服务） |
| applicant_name | String | 是 | 申请人姓名 |
| contact_phone | String | 是 | 联系电话 |
| extra_fields | Array | 否 | 动态扩展字段（万能表单） |
| extra_fields[].field_code | String | 是 | 字段标识（从表单配置接口获取） |
| extra_fields[].field_value | String/Number/Array | 是 | 字段值 |
| partner_request_id | String | 否 | 合作方侧请求流水号（用于幂等控制） |
| remark | String | 否 | 备注信息（≤500字符） |

**请求示例（门诊预约）**

```json
{
  "project_id": "PRJ001",
  "member_id": "MEM202603150001",
  "card_no": "CARD20260315001",
  "service_type": 2,
  "sub_service_type": "2-1",
  "applicant_name": "张三",
  "contact_phone": "13800000001",
  "extra_fields": [
    {
      "field_code": "preferred_hospital",
      "field_value": "北京协和医院"
    },
    {
      "field_code": "preferred_department",
      "field_value": "消化内科"
    },
    {
      "field_code": "preferred_date",
      "field_value": "2026-03-25"
    },
    {
      "field_code": "disease_description",
      "field_value": "反复胃痛两周，伴有反酸、嗳气，饭后加重"
    }
  ],
  "partner_request_id": "APP20260315001"
}
```

**请求示例（费用报销）**

```json
{
  "project_id": "PRJ001",
  "member_id": "MEM202603150002",
  "card_no": "CARD20260315002",
  "service_type": 4,
  "applicant_name": "李四",
  "contact_phone": "13800000002",
  "extra_fields": [
    {
      "field_code": "reimbursement_type",
      "field_value": "救护车费用"
    },
    {
      "field_code": "amount",
      "field_value": 1500
    },
    {
      "field_code": "expense_date",
      "field_value": "2026-03-10"
    },
    {
      "field_code": "expense_description",
      "field_value": "紧急救护车转运费用"
    },
    {
      "field_code": "receipt_attachments",
      "field_value": [
        {
          "file_name": "发票.jpg",
          "file_url": "https://example.com/files/receipt001.jpg"
        }
      ]
    }
  ],
  "partner_request_id": "APP20260315002"
}
```

**请求示例（体检报告解读）**

```json
{
  "project_id": "PRJ001",
  "member_id": "MEM202603150003",
  "card_no": "CARD20260315003",
  "service_type": 6,
  "applicant_name": "王五",
  "contact_phone": "13800000003",
  "extra_fields": [
    {
      "field_code": "checkup_date",
      "field_value": "2026-03-01"
    },
    {
      "field_code": "checkup_institution",
      "field_value": "北京体检中心"
    },
    {
      "field_code": "report_attachments",
      "field_value": [
        {
          "file_name": "体检报告.pdf",
          "file_url": "https://example.com/files/report001.pdf"
        }
      ]
    },
    {
      "field_code": "concern_issues",
      "field_value": "血脂偏高，肝功能异常"
    }
  ],
  "partner_request_id": "APP20260315003"
}
```

**响应参数**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| application_id | String | 系统生成的申请编号 |
| member_id | String | 会员编号 |
| card_no | String | 权益卡号 |
| service_type | Integer | 一级服务类型 |
| service_type_name | String | 一级服务类型名称 |
| sub_service_type | String | 二级子服务类型（绿通服务时返回） |
| sub_service_type_name | String | 二级子服务类型名称（绿通服务时返回） |
| status | String | 申请状态（pending-待处理，rejected-权益校验失败） |
| reject_reason | String | 拒绝原因（仅 status=rejected 时返回） |
| partner_request_id | String | 合作方请求流水号（原样回传） |
| entitlement_check | Object | 权益校验结果（校验通过时返回） |
| entitlement_check.remaining_value | Number | 当前剩余权益量 |
| entitlement_check.unit | String | 单位 |
| created_at | String | 申请创建时间 |

**响应示例（提交成功）**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "application_id": "SA202603150001",
    "member_id": "MEM202603150001",
    "card_no": "CARD20260315001",
    "service_type": 2,
    "service_type_name": "绿通服务",
    "sub_service_type": "2-1",
    "sub_service_type_name": "门诊预约",
    "status": "pending",
    "reject_reason": null,
    "partner_request_id": "APP20260315001",
    "entitlement_check": {
      "remaining_value": 2,
      "unit": "次"
    },
    "created_at": "2026-03-15T11:00:00.000+0800"
  }
}
```

**响应示例（权益不足被拒绝）**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "application_id": "SA202603150002",
    "member_id": "MEM202603150001",
    "card_no": "CARD20260315001",
    "service_type": 2,
    "service_type_name": "绿通服务",
    "sub_service_type": "2-1",
    "sub_service_type_name": "门诊预约",
    "status": "rejected",
    "reject_reason": "服务权益已用完（绿通服务-门诊预约：已用3次/共3次）",
    "partner_request_id": "APP20260315002",
    "entitlement_check": null,
    "created_at": "2026-03-15T11:05:00.000+0800"
  }
}
```

**业务规则**

1. `member_id` + `card_no` 必须匹配，不匹配返回 403。
2. 系统自动校验：会员状态为 `active`、已过观察期、对应服务的权益余额 > 0。
3. 绿通服务（service_type=2）必须指定 `sub_service_type`，其他服务类型不需要。
4. 费用报销服务：系统会从 `extra_fields` 中提取 `amount` 字段，校验申请金额不超过剩余报销额度。
5. 权益校验仅检查余额，不扣减。权益在客服受理转工单时扣减。
6. `partner_request_id` 用于幂等控制：同一 `partner_request_id` 重复提交，返回首次请求的结果。
7. 同一会员可以同时存在多条待处理的申请。
8. 附件类型字段的 `file_url` 需合作方保证在 72 小时内可访问。
9. `extra_fields` 的字段配置通过接口 6.5 查询获取，不同项目、不同服务类型的字段可能不同。

---

## 6.2 查询服务申请列表

按条件查询已提交的服务申请。

**请求**

```
GET /service-applications
```

**查询参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| project_id | String | 是 | 项目ID |
| member_id | String | 否 | 会员编号 |
| card_no | String | 否 | 权益卡号 |
| service_type | Integer | 否 | 一级服务类型（2-绿通服务，4-费用报销服务，6-体检报告解读服务） |
| sub_service_type | String | 否 | 二级子服务类型（仅绿通服务） |
| status | String | 否 | 申请状态（pending-待处理，accepted-已受理，canceled-已取消，rejected-已驳回） |
| created_start | String | 否 | 创建时间起（格式：yyyy-MM-dd） |
| created_end | String | 否 | 创建时间止（格式：yyyy-MM-dd） |
| page | Integer | 否 | 页码，默认 1 |
| page_size | Integer | 否 | 每页条数，默认 20，最大 100 |

**响应参数**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| total | Integer | 总记录数 |
| page | Integer | 当前页码 |
| page_size | Integer | 每页条数 |
| list | Array | 申请列表 |
| list[].application_id | String | 申请编号 |
| list[].member_id | String | 会员编号 |
| list[].card_no | String | 权益卡号 |
| list[].service_type | Integer | 一级服务类型 |
| list[].service_type_name | String | 一级服务类型名称 |
| list[].sub_service_type | String | 二级子服务类型（绿通服务时返回） |
| list[].sub_service_type_name | String | 二级子服务类型名称（绿通服务时返回） |
| list[].applicant_name | String | 申请人姓名 |
| list[].contact_phone | String | 联系电话（脱敏） |
| list[].status | String | 申请状态 |
| list[].order_no | String | 关联工单编号（已受理时返回，未受理为 null） |
| list[].partner_request_id | String | 合作方请求流水号 |
| list[].created_at | String | 创建时间 |

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 5,
    "page": 1,
    "page_size": 20,
    "list": [
      {
        "application_id": "SA202603150001",
        "member_id": "MEM202603150001",
        "card_no": "CARD20260315001",
        "service_type": 2,
        "service_type_name": "绿通服务",
        "sub_service_type": "2-1",
        "sub_service_type_name": "门诊预约",
        "applicant_name": "张三",
        "contact_phone": "138****0001",
        "status": "pending",
        "order_no": null,
        "partner_request_id": "APP20260315001",
        "created_at": "2026-03-15T11:00:00.000+0800"
      },
      {
        "application_id": "SA202603150002",
        "member_id": "MEM202603150002",
        "card_no": "CARD20260315002",
        "service_type": 4,
        "service_type_name": "费用报销服务",
        "sub_service_type": null,
        "sub_service_type_name": null,
        "applicant_name": "李四",
        "contact_phone": "138****0002",
        "status": "accepted",
        "order_no": "WO202603150020",
        "partner_request_id": "APP20260315002",
        "created_at": "2026-03-15T12:00:00.000+0800"
      },
      {
        "application_id": "SA202603150003",
        "member_id": "MEM202603150003",
        "card_no": "CARD20260315003",
        "service_type": 6,
        "service_type_name": "体检报告解读服务",
        "sub_service_type": null,
        "sub_service_type_name": null,
        "applicant_name": "王五",
        "contact_phone": "138****0003",
        "status": "pending",
        "order_no": null,
        "partner_request_id": "APP20260315003",
        "created_at": "2026-03-15T14:00:00.000+0800"
      }
    ]
  }
}
```

**业务规则**

1. 合作方只能查询自己项目下的申请。
2. 查询结果按创建时间倒序排列。
3. 手机号、身份证号在响应中做脱敏处理。
4. 可通过 `service_type` 和 `sub_service_type` 组合筛选特定服务类型的申请。

---

## 6.3 查询服务申请详情

查询单条申请的完整信息及处理状态。

**请求**

```
GET /service-applications/{application_id}
```

**路径参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| application_id | String | 是 | 申请编号 |

**响应参数**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| application_id | String | 申请编号 |
| member_id | String | 会员编号 |
| card_no | String | 权益卡号 |
| service_type | Integer | 一级服务类型 |
| service_type_name | String | 一级服务类型名称 |
| sub_service_type | String | 二级子服务类型（绿通服务时返回） |
| sub_service_type_name | String | 二级子服务类型名称（绿通服务时返回） |
| applicant_name | String | 申请人姓名 |
| contact_phone | String | 联系电话（脱敏） |
| extra_fields | Array | 动态扩展字段（万能表单） |
| extra_fields[].field_code | String | 字段标识 |
| extra_fields[].field_name | String | 字段名称 |
| extra_fields[].field_value | String/Number/Array | 字段值 |
| status | String | 申请状态（pending/accepted/canceled/rejected） |
| reject_reason | String | 驳回原因（仅 rejected 状态） |
| order_no | String | 关联工单编号（已受理时返回） |
| request_id | String | 关联的服务请求编号（已受理时返回） |
| partner_request_id | String | 合作方请求流水号 |
| remark | String | 备注 |
| timeline | Array | 处理时间线 |
| timeline[].event | String | 事件类型（submitted/accepted/canceled/rejected） |
| timeline[].timestamp | String | 事件时间 |
| timeline[].operator | String | 操作人 |
| timeline[].description | String | 事件描述 |
| created_at | String | 创建时间 |
| updated_at | String | 最后更新时间 |

**响应示例（待处理状态 - 门诊预约）**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "application_id": "SA202603150001",
    "member_id": "MEM202603150001",
    "card_no": "CARD20260315001",
    "service_type": 2,
    "service_type_name": "绿通服务",
    "sub_service_type": "2-1",
    "sub_service_type_name": "门诊预约",
    "applicant_name": "张三",
    "contact_phone": "138****0001",
    "extra_fields": [
      {
        "field_code": "preferred_hospital",
        "field_name": "期望就诊医院",
        "field_value": "北京协和医院"
      },
      {
        "field_code": "preferred_department",
        "field_name": "期望就诊科室",
        "field_value": "消化内科"
      },
      {
        "field_code": "preferred_date",
        "field_name": "期望就诊日期",
        "field_value": "2026-03-25"
      },
      {
        "field_code": "disease_description",
        "field_name": "病情简述",
        "field_value": "反复胃痛两周，伴有反酸、嗳气，饭后加重"
      }
    ],
    "status": "pending",
    "reject_reason": null,
    "order_no": null,
    "request_id": null,
    "partner_request_id": "APP20260315001",
    "remark": null,
    "timeline": [
      {
        "event": "submitted",
        "timestamp": "2026-03-15T11:00:00.000+0800",
        "operator": "用户",
        "description": "服务申请已提交"
      }
    ],
    "created_at": "2026-03-15T11:00:00.000+0800",
    "updated_at": "2026-03-15T11:00:00.000+0800"
  }
}
```

**响应示例（已受理状态 - 费用报销）**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "application_id": "SA202603150002",
    "member_id": "MEM202603150002",
    "card_no": "CARD20260315002",
    "service_type": 4,
    "service_type_name": "费用报销服务",
    "sub_service_type": null,
    "sub_service_type_name": null,
    "applicant_name": "李四",
    "contact_phone": "138****0002",
    "extra_fields": [
      {
        "field_code": "reimbursement_type",
        "field_name": "报销类型",
        "field_value": "救护车费用"
      },
      {
        "field_code": "amount",
        "field_name": "费用金额",
        "field_value": 1500
      },
      {
        "field_code": "expense_date",
        "field_name": "费用发生日期",
        "field_value": "2026-03-10"
      },
      {
        "field_code": "expense_description",
        "field_name": "费用说明",
        "field_value": "紧急救护车转运费用"
      },
      {
        "field_code": "receipt_attachments",
        "field_name": "票据附件",
        "field_value": [
          {
            "file_name": "发票.jpg",
            "file_url": "https://example.com/files/receipt001.jpg"
          }
        ]
      }
    ],
    "status": "accepted",
    "reject_reason": null,
    "order_no": "WO202603150020",
    "request_id": "SR202603150020",
    "partner_request_id": "APP20260315002",
    "remark": null,
    "timeline": [
      {
        "event": "submitted",
        "timestamp": "2026-03-15T12:00:00.000+0800",
        "operator": "用户",
        "description": "服务申请已提交"
      },
      {
        "event": "accepted",
        "timestamp": "2026-03-15T12:30:00.000+0800",
        "operator": "客服-王芳",
        "description": "申请已受理，已创建工单 WO202603150020"
      }
    ],
    "created_at": "2026-03-15T12:00:00.000+0800",
    "updated_at": "2026-03-15T12:30:00.000+0800"
  }
}
```

**业务规则**

1. 合作方只能查询自己项目下的申请。
2. 敏感信息（手机号、身份证号）做脱敏处理。
3. `extra_fields` 返回完整的动态字段数据，包括字段名称便于展示。
4. `timeline` 按时间正序排列。
5. 已受理的申请会返回关联的 `order_no` 和 `request_id`，合作方可通过模块三的接口查询后续工单进度。

---

## 6.4 取消服务申请

用户在客服受理前取消服务申请。

**请求**

```
POST /service-applications/{application_id}/cancel
```

**路径参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| application_id | String | 是 | 申请编号 |

**请求参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| cancel_reason | String | 是 | 取消原因（≤500字符） |

**请求示例**

```json
{
  "cancel_reason": "就诊日期有变，需要重新预约"
}
```

**响应参数**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| application_id | String | 申请编号 |
| status | String | 取消结果（canceled-已取消，cancel_failed-取消失败） |
| fail_reason | String | 取消失败原因（仅 cancel_failed 时返回） |
| canceled_at | String | 取消时间 |

**响应示例（取消成功）**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "application_id": "SA202603150001",
    "status": "canceled",
    "fail_reason": null,
    "canceled_at": "2026-03-15T12:00:00.000+0800"
  }
}
```

**响应示例（取消失败 — 已被客服受理）**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "application_id": "SA202603150003",
    "status": "cancel_failed",
    "fail_reason": "申请已被客服受理，无法取消。如需取消服务，请通过服务请求取消接口（3.4）操作",
    "canceled_at": null
  }
}
```

**业务规则**

1. 仅 `status` 为 `pending`（待处理）的申请可取消。
2. 已受理（accepted）、已驳回（rejected）、已取消（canceled）的申请不可重复取消。
3. 申请取消不涉及权益退还（因为提交申请时未扣减权益）。
4. 已受理的申请如需取消，应通过模块三的取消服务请求接口（3.4）操作关联的工单。
5. 合作方只能取消自己项目下的申请。

---

## 6.5 查询项目表单字段配置

查询指定项目+服务类型的动态扩展字段列表。本接口与模块三共用，返回万能表单的字段配置。

**请求**

```
GET /projects/{project_id}/form-fields
```

**路径参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| project_id | String | 是 | 项目ID |

**查询参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| service_type | Integer | 是 | 一级服务类型（2-绿通服务，4-费用报销服务，6-体检报告解读服务） |
| sub_service_type | String | 否 | 二级子服务类型（仅绿通服务需要） |

**响应参数**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| project_id | String | 项目ID |
| service_type | Integer | 一级服务类型 |
| service_type_name | String | 一级服务类型名称 |
| sub_service_type | String | 二级子服务类型（绿通服务时返回） |
| sub_service_type_name | String | 二级子服务类型名称（绿通服务时返回） |
| fields | Array | 字段列表 |
| fields[].field_code | String | 字段标识（提交时使用） |
| fields[].field_name | String | 字段名称（展示用） |
| fields[].field_type | String | 字段类型（text-文本，number-数字，date-日期，select-单选，multiselect-多选，file-文件上传） |
| fields[].required | Boolean | 是否必填 |
| fields[].max_length | Integer | 最大长度（文本类型） |
| fields[].min_value | Number | 最小值（数字类型） |
| fields[].max_value | Number | 最大值（数字类型） |
| fields[].options | Array | 选项列表（单选/多选类型） |
| fields[].options[].value | String | 选项值 |
| fields[].options[].label | String | 选项显示文本 |
| fields[].file_types | Array | 允许的文件类型（文件上传类型） |
| fields[].max_file_size | Integer | 最大文件大小（KB，文件上传类型） |
| fields[].max_file_count | Integer | 最大文件数量（文件上传类型） |
| fields[].placeholder | String | 占位提示文本 |
| fields[].help_text | String | 帮助说明 |

**响应示例（门诊预约）**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "project_id": "PRJ001",
    "service_type": 2,
    "service_type_name": "绿通服务",
    "sub_service_type": "2-1",
    "sub_service_type_name": "门诊预约",
    "fields": [
      {
        "field_code": "preferred_hospital",
        "field_name": "期望就诊医院",
        "field_type": "text",
        "required": true,
        "max_length": 100,
        "placeholder": "请输入医院名称",
        "help_text": "请填写完整的医院名称"
      },
      {
        "field_code": "preferred_department",
        "field_name": "期望就诊科室",
        "field_type": "text",
        "required": true,
        "max_length": 50,
        "placeholder": "如：消化内科",
        "help_text": null
      },
      {
        "field_code": "preferred_date",
        "field_name": "期望就诊日期",
        "field_type": "date",
        "required": true,
        "placeholder": "请选择日期",
        "help_text": "建议提前3-7天预约"
      },
      {
        "field_code": "disease_description",
        "field_name": "病情简述",
        "field_type": "text",
        "required": true,
        "max_length": 2000,
        "placeholder": "请简要描述病情",
        "help_text": "包括主要症状、持续时间等"
      },
      {
        "field_code": "medical_records",
        "field_name": "病历附件",
        "field_type": "file",
        "required": false,
        "file_types": ["jpg", "png", "pdf"],
        "max_file_size": 5120,
        "max_file_count": 5,
        "help_text": "支持上传病历、检查报告等"
      }
    ]
  }
}
```

**响应示例（费用报销）**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "project_id": "PRJ001",
    "service_type": 4,
    "service_type_name": "费用报销服务",
    "sub_service_type": null,
    "sub_service_type_name": null,
    "fields": [
      {
        "field_code": "reimbursement_type",
        "field_name": "报销类型",
        "field_type": "select",
        "required": true,
        "options": [
          {
            "value": "ambulance",
            "label": "救护车费用"
          },
          {
            "value": "medical",
            "label": "医疗费用"
          },
          {
            "value": "other",
            "label": "其他费用"
          }
        ],
        "help_text": null
      },
      {
        "field_code": "amount",
        "field_name": "费用金额",
        "field_type": "number",
        "required": true,
        "min_value": 0.01,
        "max_value": 999999.99,
        "placeholder": "请输入金额",
        "help_text": "单位：元"
      },
      {
        "field_code": "expense_date",
        "field_name": "费用发生日期",
        "field_type": "date",
        "required": true,
        "placeholder": "请选择日期",
        "help_text": null
      },
      {
        "field_code": "expense_description",
        "field_name": "费用说明",
        "field_type": "text",
        "required": true,
        "max_length": 500,
        "placeholder": "请说明费用用途",
        "help_text": null
      },
      {
        "field_code": "receipt_attachments",
        "field_name": "票据附件",
        "field_type": "file",
        "required": true,
        "file_types": ["jpg", "png", "pdf"],
        "max_file_size": 5120,
        "max_file_count": 10,
        "help_text": "请上传发票、收据等凭证"
      }
    ]
  }
}
```

**响应示例（体检报告解读）**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "project_id": "PRJ001",
    "service_type": 6,
    "service_type_name": "体检报告解读服务",
    "sub_service_type": null,
    "sub_service_type_name": null,
    "fields": [
      {
        "field_code": "checkup_date",
        "field_name": "体检日期",
        "field_type": "date",
        "required": true,
        "placeholder": "请选择日期",
        "help_text": null
      },
      {
        "field_code": "checkup_institution",
        "field_name": "体检机构",
        "field_type": "text",
        "required": true,
        "max_length": 100,
        "placeholder": "请输入体检机构名称",
        "help_text": null
      },
      {
        "field_code": "report_attachments",
        "field_name": "体检报告附件",
        "field_type": "file",
        "required": true,
        "file_types": ["jpg", "png", "pdf"],
        "max_file_size": 10240,
        "max_file_count": 20,
        "help_text": "请上传完整的体检报告"
      },
      {
        "field_code": "concern_issues",
        "field_name": "关注问题",
        "field_type": "text",
        "required": false,
        "max_length": 500,
        "placeholder": "如有特别关注的指标或问题，请说明",
        "help_text": null
      }
    ]
  }
}
```

**业务规则**

1. 合作方只能查询自己项目下的表单配置。
2. 如果项目未配置任何动态字段，`fields` 返回空数组。
3. 项目管理员修改表单配置后，合作方需重新拉取配置。
4. 本接口与模块三的表单字段配置接口（3.5）共用，返回结构一致。
5. 不同项目、不同服务类型的字段配置可能完全不同，合作方需动态适配。
