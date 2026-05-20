## 模块二：会员备案（Member Registration）

会员备案是业务流程的起点。保险公司等合作方通过本模块接口，将投保用户的会员信息备案至睿聆系统，系统根据项目配置自动初始化会员的服务权益。

> **关于 card_no（权益卡号）**：card_no 是合作方侧用来唯一标识一个投保用户权益的编号（如保单号、激活码等）。它的作用包括：
> 1. 业务关联：Webhook 回传服务记录时，合作方通过 card_no 将数据关联回自己的业务系统。
> 2. 防重复备案：`project_id` + `card_no` 作为唯一约束。
> 3. 双向对账：睿聆侧用 `member_id`，合作方侧用 `card_no`，两者形成映射关系。

> **关于字段必填规则**：除 `project_id`、`product_id`、`card_no` 三个系统级字段固定必填外，其余会员业务字段（姓名、电话、性别、证件号等）的必填规则由项目配置决定，在接口文档中统一标注为"条件必填"。合作方对接前应先调用 2.6 项目备案字段配置查询接口，获取当前项目的字段校验规则。

> **关于白名单校验**：若项目开启了白名单功能，系统在执行备案前会自动检查该用户是否在白名单内（通过 `project_id` + `card_no` 匹配，并根据项目配置比对姓名、手机号等字段）。校验不通过则拒绝备案。未开启白名单的项目不受影响。详见模块五。

---

### 2.1 单条会员备案

合作方将单个投保用户信息备案至睿聆系统。

**请求**

```
POST /members/register
```

**请求参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| project_id | String | 是 | 项目ID（由睿聆平台分配） |
| product_id | String | 是 | 产品ID（由睿聆平台分配） |
| card_no | String | 是 | 权益卡号/激活码（合作方侧唯一标识） |
| user_name | String | 条件必填 | 会员姓名（是否必填由项目配置决定） |
| gender | Integer | 条件必填 | 性别：1-男，2-女（是否必填由项目配置决定） |
| user_phone | String | 条件必填 | 手机号码（是否必填由项目配置决定） |
| id_card_type | Integer | 条件必填 | 证件类型：1-身份证，2-护照（是否必填由项目配置决定） |
| id_card_no | String | 条件必填 | 证件号码（是否必填由项目配置决定） |
| register_date | String | 是 | 备案时间（格式：yyyy-MM-dd） |
| observation_days | Integer | 是 | 观察期天数（0表示无观察期） |
| effective_start | String | 是 | 权益生效日期（格式：yyyy-MM-dd） |
| effective_end | String | 是 | 权益失效日期（格式：yyyy-MM-dd） |
| remark | String | 否 | 备注信息（≤500字符） |

**请求示例**

```json
{
  "project_id": "PJ202601001",
  "product_id": "PD202601001",
  "card_no": "CARD20260315001",
  "user_name": "张三",
  "gender": 1,
  "user_phone": "13800000001",
  "id_card_type": 1,
  "id_card_no": "110101199001011234",
  "register_date": "2026-03-15",
  "observation_days": 30,
  "effective_start": "2026-01-01",
  "effective_end": "2027-01-01",
  "remark": ""
}
```

**响应参数**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| member_id | String | 睿聆系统生成的会员唯一编号（rejected 时为 null） |
| card_no | String | 权益卡号（回传确认） |
| status | String | 备案状态（success-成功，duplicate-重复备案，rejected-被拒绝） |
| reject_reason | String | 拒绝原因（仅 status=rejected 时返回，如白名单校验失败） |
| register_date | String | 备案时间 |
| observation_days | Integer | 观察期天数 |
| observation_end | String | 观察期结束日期（系统自动计算） |
| entitlements | Array | 初始化的服务权益列表（rejected 时为 null） |
| entitlements[].service_type | Integer | 服务类型枚举 |
| entitlements[].service_name | String | 服务名称 |
| entitlements[].entitlement_type | String | 权益类型（count/duration/amount/period） |
| entitlements[].total_value | Number | 权益总量 |
| entitlements[].used_value | Number | 已使用量 |
| entitlements[].remaining_value | Number | 剩余量 |
| entitlements[].unit | String | 单位（次/天/元，时间段型为 null） |
| entitlements[].period_start | String | 时间段起始日期（仅时间段型） |
| entitlements[].period_end | String | 时间段结束日期（仅时间段型） |
| entitlements[].sub_services | Array | 二级服务列表（仅绿通服务） |
| entitlements[].sub_services[].sub_service_type | String | 二级服务枚举值 |
| entitlements[].sub_services[].sub_service_name | String | 二级服务名称 |
| entitlements[].sub_services[].entitlement_type | String | 权益类型 |
| entitlements[].sub_services[].total_value | Number | 权益总量 |
| entitlements[].sub_services[].used_value | Number | 已使用量 |
| entitlements[].sub_services[].remaining_value | Number | 剩余量 |
| entitlements[].sub_services[].unit | String | 单位 |
| entitlements[].sub_services[].period_start | String | 时间段起始日期（仅时间段型） |
| entitlements[].sub_services[].period_end | String | 时间段结束日期（仅时间段型） |

**响应示例（备案成功）**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "member_id": "MEM202603150001",
    "card_no": "CARD20260315001",
    "status": "success",
    "reject_reason": null,
    "register_date": "2026-03-15",
    "observation_days": 30,
    "observation_end": "2026-04-14",
    "entitlements": [
      {
        "service_type": 1,
        "service_name": "电话医生",
        "entitlement_type": "count",
        "total_value": 12,
        "used_value": 0,
        "remaining_value": 12,
        "unit": "次",
        "period_start": null,
        "period_end": null,
        "sub_services": null
      },
      {
        "service_type": 2,
        "service_name": "绿通服务",
        "entitlement_type": "period",
        "total_value": null,
        "used_value": null,
        "remaining_value": null,
        "unit": null,
        "period_start": "2026-01-01",
        "period_end": "2027-01-01",
        "sub_services": [
          {
            "sub_service_type": "2-1",
            "sub_service_name": "门诊预约",
            "entitlement_type": "count",
            "total_value": 3,
            "used_value": 0,
            "remaining_value": 3,
            "unit": "次",
            "period_start": null,
            "period_end": null
          },
          {
            "sub_service_type": "2-3",
            "sub_service_name": "住院安排",
            "entitlement_type": "count",
            "total_value": 2,
            "used_value": 0,
            "remaining_value": 2,
            "unit": "次",
            "period_start": null,
            "period_end": null
          }
        ]
      },
      {
        "service_type": 3,
        "service_name": "救援服务",
        "entitlement_type": "duration",
        "total_value": 365,
        "used_value": 0,
        "remaining_value": 365,
        "unit": "天",
        "period_start": null,
        "period_end": null,
        "sub_services": null
      },
      {
        "service_type": 4,
        "service_name": "费用报销服务",
        "entitlement_type": "amount",
        "total_value": 50000.00,
        "used_value": 0,
        "remaining_value": 50000.00,
        "unit": "元",
        "period_start": null,
        "period_end": null,
        "sub_services": null
      },
      {
        "service_type": 5,
        "service_name": "车险人伤服务",
        "entitlement_type": "count",
        "total_value": 3,
        "used_value": 0,
        "remaining_value": 3,
        "unit": "次",
        "period_start": null,
        "period_end": null,
        "sub_services": null
      }
    ]
  }
}
```

**响应示例（白名单校验失败）**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "member_id": null,
    "card_no": "CARD20260315001",
    "status": "rejected",
    "reject_reason": "白名单校验失败：该权益卡号未在项目白名单中",
    "register_date": null,
    "observation_days": null,
    "observation_end": null,
    "entitlements": null
  }
}
```

**业务规则**

1. 同一 `project_id` + `card_no` 组合不可重复备案，重复提交返回 `status: "duplicate"` 及已有的 `member_id`。
2. 若项目开启白名单功能，系统自动进行白名单校验，校验失败返回 `status: "rejected"`。
3. `effective_start` 不可晚于 `effective_end`。
4. 备案成功后，系统根据 `product_id` 关联的服务配置自动初始化权益。
5. 条件必填字段的校验规则由项目配置决定，合作方应先调用 2.6 接口获取配置。
6. 观察期内（`register_date` 至 `observation_end`），会员无法发起服务请求。
7. `observation_days` 为 0 时表示无观察期，备案后立即可用。

---

### 2.2 批量会员备案

合作方一次性提交多条会员备案数据，适用于会员批量导入场景。

**请求**

```
POST /members/register/batch
```

**请求参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| project_id | String | 是 | 项目ID（本批次统一项目） |
| product_id | String | 是 | 产品ID（本批次统一产品） |
| members | Array | 是 | 会员列表（单次最多 500 条） |
| members[].card_no | String | 是 | 权益卡号/激活码 |
| members[].user_name | String | 条件必填 | 会员姓名 |
| members[].gender | Integer | 条件必填 | 性别：1-男，2-女 |
| members[].user_phone | String | 条件必填 | 手机号码 |
| members[].id_card_type | Integer | 条件必填 | 证件类型：1-身份证，2-护照 |
| members[].id_card_no | String | 条件必填 | 证件号码 |
| members[].register_date | String | 是 | 备案时间（格式：yyyy-MM-dd） |
| members[].observation_days | Integer | 是 | 观察期天数 |
| members[].effective_start | String | 是 | 权益生效日期 |
| members[].effective_end | String | 是 | 权益失效日期 |
| members[].remark | String | 否 | 备注 |

**响应参数**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| total | Integer | 提交总数 |
| success_count | Integer | 成功数 |
| fail_count | Integer | 失败数 |
| results | Array | 逐条处理结果 |
| results[].card_no | String | 权益卡号 |
| results[].member_id | String | 会员编号（成功时返回） |
| results[].status | String | success / duplicate / rejected / failed |
| results[].error_message | String | 失败/拒绝原因 |

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 3,
    "success_count": 1,
    "fail_count": 2,
    "results": [
      {
        "card_no": "CARD20260315001",
        "member_id": "MEM202603150001",
        "status": "success",
        "error_message": null
      },
      {
        "card_no": "CARD20260315002",
        "member_id": null,
        "status": "rejected",
        "error_message": "白名单校验失败：该权益卡号未在项目白名单中"
      },
      {
        "card_no": "CARD20260315003",
        "member_id": null,
        "status": "failed",
        "error_message": "手机号格式不正确"
      }
    ]
  }
}
```

**业务规则**

1. 单次批量上限 500 条，超出返回 400 错误。
2. 批量接口采用"部分成功"模式：每条独立校验（含白名单校验），互不影响。
3. 响应中逐条返回处理结果，合作方需根据 `status` 判断并处理失败记录。

---

### 2.3 查询会员备案信息

根据条件查询已备案的会员信息。

**请求**

```
GET /members
```

**查询参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| project_id | String | 是 | 项目ID |
| card_no | String | 否 | 权益卡号（精确匹配） |
| user_phone | String | 否 | 手机号码（精确匹配） |
| user_name | String | 否 | 会员姓名（模糊匹配） |
| member_id | String | 否 | 睿聆会员编号（精确匹配） |
| page | Integer | 否 | 页码，默认 1 |
| page_size | Integer | 否 | 每页条数，默认 20，最大 100 |

**响应参数**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| total | Integer | 总记录数 |
| page | Integer | 当前页码 |
| page_size | Integer | 每页条数 |
| list | Array | 会员列表 |
| list[].member_id | String | 会员编号 |
| list[].card_no | String | 权益卡号 |
| list[].user_name | String | 姓名 |
| list[].gender | Integer | 性别 |
| list[].user_phone | String | 手机号码（脱敏：138****0001） |
| list[].effective_start | String | 权益生效日期 |
| list[].effective_end | String | 权益失效日期 |
| list[].register_date | String | 备案时间 |
| list[].observation_days | Integer | 观察期天数 |
| list[].observation_end | String | 观察期结束日期 |
| list[].status | String | 会员状态（active-有效，observing-观察期中，expired-已过期，disabled-已停用） |
| list[].created_at | String | 系统录入时间 |

**业务规则**

1. `project_id` 为必填，合作方只能查询自己项目下的会员。
2. 手机号、证件号在响应中做脱敏处理。
3. `card_no`、`user_phone`、`member_id` 三个条件至少传一个，否则返回 400。

---

### 2.4 更新会员备案信息

更新已备案会员的基本信息或权益有效期。

**请求**

```
PUT /members/{member_id}
```

**路径参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| member_id | String | 是 | 睿聆会员编号 |

**请求参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| user_name | String | 否 | 姓名（传则更新） |
| user_phone | String | 否 | 手机号码（传则更新） |
| gender | Integer | 否 | 性别（传则更新） |
| id_card_type | Integer | 否 | 证件类型（传则更新） |
| id_card_no | String | 否 | 证件号码（传则更新） |
| register_date | String | 否 | 备案时间（传则更新） |
| observation_days | Integer | 否 | 观察期天数（传则更新，系统自动重算 observation_end） |
| effective_start | String | 否 | 权益生效日期（传则更新） |
| effective_end | String | 否 | 权益失效日期（传则更新） |
| status | String | 否 | 会员状态（active-启用，disabled-停用） |
| remark | String | 否 | 备注 |

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "member_id": "MEM202603150001",
    "updated_fields": ["effective_end", "remark"],
    "updated_at": "2026-03-15T14:00:00.000+0800"
  }
}
```

**业务规则**

1. 仅传入需要更新的字段，未传入的字段保持不变。
2. 合作方只能更新自己项目下的会员。
3. 权益日期变更不影响已产生的服务记录。
4. 将会员状态设为 `disabled` 后，该会员无法发起新的服务请求。
5. 更新 `observation_days` 时，系统自动重新计算 `observation_end`。

---

### 2.5 查询会员权益详情

查询指定会员的完整权益信息，包括各服务的使用情况。

**请求**

```
GET /members/{member_id}/entitlements
```

**响应参数**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| member_id | String | 会员编号 |
| card_no | String | 权益卡号 |
| observation_status | String | 观察期状态（observing-观察期中，passed-已过观察期） |
| observation_end | String | 观察期结束日期 |
| entitlements | Array | 服务权益列表（结构与 2.1 响应中的 entitlements 一致） |
| entitlements[].status | String | 权益状态（available-可用，exhausted-已用完，expired-已过期） |

---

### 2.6 查询项目备案字段配置

合作方在对接前调用此接口，获取指定项目的会员备案字段校验规则。

**请求**

```
GET /projects/{project_id}/registration-config
```

**响应参数**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| project_id | String | 项目ID |
| project_name | String | 项目名称 |
| required_fields | Array\<String\> | 必填字段列表 |
| optional_fields | Array\<String\> | 选填字段列表 |
| field_rules | Object | 各字段的详细校验规则 |
| field_rules.{field_name}.required | Boolean | 是否必填 |
| field_rules.{field_name}.max_length | Integer | 最大长度 |
| field_rules.{field_name}.pattern | String | 正则校验规则 |
| field_rules.{field_name}.description | String | 字段说明 |

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "project_id": "PJ202601001",
    "project_name": "XX保险健康管理项目",
    "required_fields": ["user_name", "user_phone"],
    "optional_fields": ["gender", "id_card_type", "id_card_no", "remark"],
    "field_rules": {
      "user_name": {
        "required": true,
        "max_length": 50,
        "description": "会员姓名"
      },
      "user_phone": {
        "required": true,
        "pattern": "^1[3-9]\\d{9}$",
        "description": "中国大陆11位手机号"
      },
      "id_card_no": {
        "required": false,
        "pattern": "^\\d{17}[\\dXx]$",
        "description": "身份证号（18位）"
      }
    }
  }
}
```

**业务规则**

1. 合作方只能查询自己有权限的项目配置。
2. 项目管理员在后台调整必填规则后，合作方无需改代码，重新拉取配置即可。
3. 建议合作方在首次对接时缓存配置，定期刷新。

---

### 2.7 查询权益使用记录

查询指定会员某项服务权益的每次扣减和退还明细，用于对账和审计。

**请求**

```
GET /members/{member_id}/entitlements/usage-logs
```

**查询参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| service_type | Integer | 否 | 服务类型枚举 |
| sub_service_type | String | 否 | 二级服务类型 |
| action_type | String | 否 | 变动类型：deduct-扣减，refund-退还 |
| start_time | String | 否 | 查询起始时间 |
| end_time | String | 否 | 查询结束时间 |
| page | Integer | 否 | 页码，默认 1 |
| page_size | Integer | 否 | 每页条数，默认 20，最大 100 |

**响应参数**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| total | Integer | 总记录数 |
| member_id | String | 会员编号 |
| card_no | String | 权益卡号 |
| list | Array | 使用记录列表 |
| list[].log_id | String | 记录编号 |
| list[].service_type | Integer | 服务类型 |
| list[].service_name | String | 服务名称 |
| list[].sub_service_type | String | 二级服务类型 |
| list[].sub_service_name | String | 二级服务名称 |
| list[].entitlement_type | String | 权益类型 |
| list[].action_type | String | 变动类型：deduct/refund |
| list[].change_value | Number | 变动量（正数） |
| list[].unit | String | 单位 |
| list[].balance_after | Number | 变动后余额 |
| list[].order_no | String | 关联工单编号 |
| list[].request_id | String | 关联服务请求编号 |
| list[].reason | String | 变动原因说明 |
| list[].created_at | String | 变动时间 |

**业务规则**

1. 合作方只能查询自己项目下的会员权益记录。
2. 记录按变动时间倒序排列。
3. 费用报销服务的扣减以实际批准金额为准。
4. 权益使用记录永久保存。

---

### 2.8 批量查询会员权益

一次性查询多个会员的权益概况，适用于批量对账和数据同步场景。

**请求**

```
POST /entitlements/batch-query
```

**请求参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| project_id | String | 是 | 项目ID |
| member_ids | Array\<String\> | 否 | 会员编号列表（与 card_nos 二选一，最多 100 条） |
| card_nos | Array\<String\> | 否 | 权益卡号列表（与 member_ids 二选一，最多 100 条） |
| service_type | Integer | 否 | 服务类型筛选 |

**响应参数**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| total | Integer | 查询到的会员数 |
| not_found | Array\<String\> | 未找到的编号列表 |
| list | Array | 会员权益列表 |
| list[].member_id | String | 会员编号 |
| list[].card_no | String | 权益卡号 |
| list[].user_name | String | 会员姓名 |
| list[].member_status | String | 会员状态 |
| list[].entitlements | Array | 权益列表（结构与 2.5 一致） |

**业务规则**

1. `member_ids` 和 `card_nos` 二选一，不可同时传。
2. 单次最多查询 100 个会员。
3. 未找到的编号在 `not_found` 数组中返回，不影响其他会员的查询。
4. 合作方只能查询自己项目下的会员。

---
