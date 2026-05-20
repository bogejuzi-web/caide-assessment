# 模块六：门诊预约服务申请（Service Application）

本模块提供门诊预约服务申请的提交、查询和取消能力。

> **与模块三（服务发起）的区别**：
> - 模块三是合作方 B 端系统直接发起服务请求，系统自动受理并创建工单，权益立即扣减
> - 本模块是合作方集成的 C 端应用（如微信 H5）代用户提交门诊预约申请，申请进入待处理队列，由客服审核后再转为正式工单
> - 本模块仅在提交时校验权益余额，不扣减权益；权益在客服受理转工单时扣减

> **申请状态流转**：
> ```
> pending（待处理）→ accepted（已受理，转工单）
>                  → canceled（用户取消）
>                  → rejected（客服驳回）
> ```

> **与 Webhook 的关系**：
> 申请被客服受理转为工单后，后续工单状态变更（Service_Processing、Service_Completed、Service_Canceled）通过已有的 Webhook 机制推送，无需额外配置。

---

## 6.1 提交门诊预约申请

合作方代用户提交门诊预约申请。系统校验会员状态和权益余额后受理。

**请求**

```
POST /service-applications
```

**请求参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| member_id | String | 是 | 睿聆会员编号 |
| card_no | String | 是 | 权益卡号（用于双向校验） |
| patient_name | String | 是 | 就诊人姓名 |
| contact_phone | String | 是 | 联系电话 |
| preferred_hospital | String | 是 | 期望就诊医院（文本输入） |
| preferred_department | String | 是 | 期望就诊科室（文本输入） |
| preferred_date | String | 是 | 期望就诊日期（格式：yyyy-MM-dd） |
| disease_description | String | 是 | 病情简述（≤2000字符） |
| patient_id_card_no | String | 否 | 就诊人身份证号 |
| attachments | Array | 否 | 附件列表（病历、检查报告等） |
| attachments[].file_name | String | 是 | 文件名 |
| attachments[].file_url | String | 是 | 文件下载地址 |
| attachments[].file_type | String | 否 | 文件类型（image/pdf/doc） |
| partner_request_id | String | 否 | 合作方侧请求流水号（用于幂等控制） |
| remark | String | 否 | 备注信息（≤500字符） |

**请求示例**

```json
{
  "member_id": "MEM202603150001",
  "card_no": "CARD20260315001",
  "patient_name": "张三",
  "contact_phone": "13800000001",
  "preferred_hospital": "北京协和医院",
  "preferred_department": "消化内科",
  "preferred_date": "2026-03-25",
  "disease_description": "反复胃痛两周，伴有反酸、嗳气，饭后加重",
  "partner_request_id": "APP20260315001"
}
```

**响应参数**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| application_id | String | 系统生成的申请编号 |
| member_id | String | 会员编号 |
| card_no | String | 权益卡号 |
| status | String | 申请状态（pending-待处理，rejected-权益校验失败） |
| reject_reason | String | 拒绝原因（仅 status=rejected 时返回） |
| partner_request_id | String | 合作方请求流水号（原样回传） |
| entitlement_check | Object | 权益校验结果（校验通过时返回） |
| entitlement_check.service_type | Integer | 服务类型（固定为 2） |
| entitlement_check.sub_service_type | String | 二级服务类型（固定为 2-1） |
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
    "status": "pending",
    "reject_reason": null,
    "partner_request_id": "APP20260315001",
    "entitlement_check": {
      "service_type": 2,
      "sub_service_type": "2-1",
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
2. 系统自动校验：会员状态为 `active`、已过观察期、绿通服务-门诊预约（service_type=2, sub_service_type=2-1）权益余额 > 0。
3. 权益校验仅检查余额，不扣减。权益在客服受理转工单时扣减。
4. `partner_request_id` 用于幂等控制：同一 `partner_request_id` 重复提交，返回首次请求的结果。
5. 同一会员可以同时存在多条待处理的申请。
6. 附件 `file_url` 需合作方保证在 72 小时内可访问。
7. 本接口固定为绿通服务-门诊预约（service_type=2, sub_service_type=2-1），无需在请求中指定服务类型。

---

## 6.2 查询门诊预约申请列表

按条件查询已提交的门诊预约申请。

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
| list[].patient_name | String | 就诊人姓名 |
| list[].contact_phone | String | 联系电话（脱敏） |
| list[].preferred_hospital | String | 期望就诊医院 |
| list[].preferred_department | String | 期望就诊科室 |
| list[].preferred_date | String | 期望就诊日期 |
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
    "total": 2,
    "page": 1,
    "page_size": 20,
    "list": [
      {
        "application_id": "SA202603150001",
        "member_id": "MEM202603150001",
        "card_no": "CARD20260315001",
        "patient_name": "张三",
        "contact_phone": "138****0001",
        "preferred_hospital": "北京协和医院",
        "preferred_department": "消化内科",
        "preferred_date": "2026-03-25",
        "status": "pending",
        "order_no": null,
        "partner_request_id": "APP20260315001",
        "created_at": "2026-03-15T11:00:00.000+0800"
      },
      {
        "application_id": "SA202603150003",
        "member_id": "MEM202603150001",
        "card_no": "CARD20260315001",
        "patient_name": "张三",
        "contact_phone": "138****0001",
        "preferred_hospital": "北京朝阳医院",
        "preferred_department": "骨科",
        "preferred_date": "2026-03-28",
        "status": "accepted",
        "order_no": "WO202603150020",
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

---

## 6.3 查询门诊预约申请详情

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
| patient_name | String | 就诊人姓名 |
| contact_phone | String | 联系电话（脱敏） |
| patient_id_card_no | String | 就诊人身份证号（脱敏，未提交为 null） |
| preferred_hospital | String | 期望就诊医院 |
| preferred_department | String | 期望就诊科室 |
| preferred_date | String | 期望就诊日期 |
| disease_description | String | 病情简述 |
| attachments | Array | 附件列表 |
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

**响应示例（待处理状态）**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "application_id": "SA202603150001",
    "member_id": "MEM202603150001",
    "card_no": "CARD20260315001",
    "patient_name": "张三",
    "contact_phone": "138****0001",
    "patient_id_card_no": null,
    "preferred_hospital": "北京协和医院",
    "preferred_department": "消化内科",
    "preferred_date": "2026-03-25",
    "disease_description": "反复胃痛两周，伴有反酸、嗳气，饭后加重",
    "attachments": [],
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
        "description": "门诊预约申请已提交"
      }
    ],
    "created_at": "2026-03-15T11:00:00.000+0800",
    "updated_at": "2026-03-15T11:00:00.000+0800"
  }
}
```

**响应示例（已受理状态）**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "application_id": "SA202603150003",
    "member_id": "MEM202603150001",
    "card_no": "CARD20260315001",
    "patient_name": "张三",
    "contact_phone": "138****0001",
    "patient_id_card_no": null,
    "preferred_hospital": "北京朝阳医院",
    "preferred_department": "骨科",
    "preferred_date": "2026-03-28",
    "disease_description": "右膝关节疼痛一个月，上下楼梯加重",
    "attachments": [],
    "status": "accepted",
    "reject_reason": null,
    "order_no": "WO202603150020",
    "request_id": "SR202603150020",
    "partner_request_id": "APP20260315003",
    "remark": null,
    "timeline": [
      {
        "event": "submitted",
        "timestamp": "2026-03-15T14:00:00.000+0800",
        "operator": "用户",
        "description": "门诊预约申请已提交"
      },
      {
        "event": "accepted",
        "timestamp": "2026-03-15T14:30:00.000+0800",
        "operator": "客服-王芳",
        "description": "申请已受理，已创建工单 WO202603150020"
      }
    ],
    "created_at": "2026-03-15T14:00:00.000+0800",
    "updated_at": "2026-03-15T14:30:00.000+0800"
  }
}
```

**业务规则**

1. 合作方只能查询自己项目下的申请。
2. 敏感信息（手机号、身份证号）做脱敏处理。
3. `timeline` 按时间正序排列。
4. 已受理的申请会返回关联的 `order_no` 和 `request_id`，合作方可通过模块三的接口查询后续工单进度。

---

## 6.4 取消门诊预约申请

用户在客服受理前取消门诊预约申请。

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
