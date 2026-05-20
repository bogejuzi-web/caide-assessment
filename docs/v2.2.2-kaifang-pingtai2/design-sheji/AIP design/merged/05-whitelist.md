# 模块五：白名单管理（Whitelist Management）

白名单机制用于对会员备案进行前置管控。合作方通过本模块接口录入白名单用户数据，系统在会员备案时自动进行白名单校验。

> **白名单与会员备案的关系**：
> 1. 白名单备案是会员备案的前置步骤（仅在项目开启白名单功能时）
> 2. 白名单记录通过 `project_id` + `card_no` 与会员备案关联
> 3. 先录入白名单，再进行会员备案

> **关于白名单字段配置**：
> 不同项目对白名单的管控粒度不同。除 `project_id` 和 `card_no` 固定必填外，其余字段（姓名、手机号、证件号等）的必填规则由项目配置决定。合作方对接前应先调用 5.5 接口获取当前项目的白名单字段要求。

---

## 5.1 单条白名单备案

合作方将单个用户录入项目白名单。

**请求**

```
POST /whitelist/register
```

**请求参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| project_id | String | 是 | 项目ID（由睿聆平台分配） |
| card_no | String | 是 | 权益卡号/激活码（白名单唯一标识） |
| user_name | String | 条件必填 | 用户姓名（是否必填由项目配置决定） |
| user_phone | String | 条件必填 | 手机号码（是否必填由项目配置决定） |
| id_card_type | Integer | 条件必填 | 证件类型：1-身份证，2-护照（是否必填由项目配置决定） |
| id_card_no | String | 条件必填 | 证件号码（是否必填由项目配置决定） |
| effective_start | String | 否 | 白名单生效日期（格式：yyyy-MM-dd，不传则立即生效） |
| effective_end | String | 否 | 白名单失效日期（格式：yyyy-MM-dd，不传则永久有效） |
| remark | String | 否 | 备注信息（≤500字符） |

**请求示例**

```json
{
  "project_id": "PJ202601001",
  "card_no": "CARD20260315001",
  "user_name": "张三",
  "user_phone": "13800000001",
  "id_card_type": 1,
  "id_card_no": "110101199001011234",
  "effective_start": "2026-03-15",
  "effective_end": "2027-03-15",
  "remark": ""
}
```

**响应参数**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| whitelist_id | String | 系统生成的白名单记录唯一编号 |
| project_id | String | 项目ID |
| card_no | String | 权益卡号（回传确认） |
| status | String | 备案状态（success-成功，duplicate-重复备案） |
| effective_start | String | 生效日期 |
| effective_end | String | 失效日期（永久有效时为 null） |
| created_at | String | 创建时间 |

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "whitelist_id": "WL202603150001",
    "project_id": "PJ202601001",
    "card_no": "CARD20260315001",
    "status": "success",
    "effective_start": "2026-03-15",
    "effective_end": "2027-03-15",
    "created_at": "2026-03-15T10:00:00.000+0800"
  }
}
```

**业务规则**

1. 同一 `project_id` + `card_no` 组合不可重复，重复提交返回 `status: "duplicate"` 及已有的 `whitelist_id`。
2. 条件必填字段的校验规则由项目配置决定，合作方应先调用 5.5 接口获取配置。
3. `effective_start` 不可晚于 `effective_end`。
4. 白名单记录录入后，会员备案时系统自动进行匹配校验。

---

## 5.2 批量白名单备案

合作方一次性提交多条白名单数据，适用于 Excel 批量导入场景。

**请求**

```
POST /whitelist/register/batch
```

**请求参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| project_id | String | 是 | 项目ID（本批次统一项目） |
| records | Array | 是 | 白名单列表（单次最多 500 条） |
| records[].card_no | String | 是 | 权益卡号/激活码 |
| records[].user_name | String | 条件必填 | 用户姓名 |
| records[].user_phone | String | 条件必填 | 手机号码 |
| records[].id_card_type | Integer | 条件必填 | 证件类型：1-身份证，2-护照 |
| records[].id_card_no | String | 条件必填 | 证件号码 |
| records[].effective_start | String | 否 | 白名单生效日期 |
| records[].effective_end | String | 否 | 白名单失效日期 |
| records[].remark | String | 否 | 备注 |

**请求示例**

```json
{
  "project_id": "PJ202601001",
  "records": [
    {
      "card_no": "CARD20260315001",
      "user_name": "张三",
      "user_phone": "13800000001",
      "effective_start": "2026-03-15",
      "effective_end": "2027-03-15"
    },
    {
      "card_no": "CARD20260315002",
      "user_name": "李四",
      "user_phone": "13800000002",
      "effective_start": "2026-03-15",
      "effective_end": "2027-03-15"
    }
  ]
}
```

**响应参数**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| total | Integer | 提交总数 |
| success_count | Integer | 成功数 |
| fail_count | Integer | 失败数 |
| results | Array | 逐条处理结果 |
| results[].card_no | String | 权益卡号 |
| results[].whitelist_id | String | 白名单记录编号（成功时返回） |
| results[].status | String | success / duplicate / failed |
| results[].error_message | String | 失败原因（失败时返回） |

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 2,
    "success_count": 1,
    "fail_count": 1,
    "results": [
      {
        "card_no": "CARD20260315001",
        "whitelist_id": "WL202603150001",
        "status": "success",
        "error_message": null
      },
      {
        "card_no": "CARD20260315002",
        "whitelist_id": null,
        "status": "failed",
        "error_message": "手机号格式不正确"
      }
    ]
  }
}
```

**业务规则**

1. 单次批量上限 500 条，超出返回 400 错误。
2. 批量接口采用"部分成功"模式：每条独立校验，互不影响。
3. 响应中逐条返回处理结果，合作方需根据 `status` 判断并处理失败记录。

---

## 5.3 查询白名单列表

按条件查询已备案的白名单用户。

**请求**

```
GET /whitelist
```

**查询参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| project_id | String | 是 | 项目ID |
| card_no | String | 否 | 权益卡号（精确匹配） |
| user_phone | String | 否 | 手机号码（精确匹配） |
| user_name | String | 否 | 用户姓名（模糊匹配） |
| status | String | 否 | 状态筛选：active-有效，expired-已过期 |
| page | Integer | 否 | 页码，默认 1 |
| page_size | Integer | 否 | 每页条数，默认 20，最大 100 |

**响应参数**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| total | Integer | 总记录数 |
| page | Integer | 当前页码 |
| page_size | Integer | 每页条数 |
| list | Array | 白名单列表 |
| list[].whitelist_id | String | 白名单记录编号 |
| list[].card_no | String | 权益卡号 |
| list[].user_name | String | 用户姓名 |
| list[].user_phone | String | 手机号码（脱敏：138****0001） |
| list[].effective_start | String | 生效日期 |
| list[].effective_end | String | 失效日期 |
| list[].status | String | 状态（active-有效，expired-已过期） |
| list[].is_registered | Boolean | 是否已完成会员备案 |
| list[].member_id | String | 关联的会员编号（已备案时返回，未备案为 null） |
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
        "whitelist_id": "WL202603150001",
        "card_no": "CARD20260315001",
        "user_name": "张三",
        "user_phone": "138****0001",
        "effective_start": "2026-03-15",
        "effective_end": "2027-03-15",
        "status": "active",
        "is_registered": true,
        "member_id": "MEM202603150001",
        "created_at": "2026-03-15T10:00:00.000+0800"
      },
      {
        "whitelist_id": "WL202603150002",
        "card_no": "CARD20260315002",
        "user_name": "李四",
        "user_phone": "138****0002",
        "effective_start": "2026-03-15",
        "effective_end": "2027-03-15",
        "status": "active",
        "is_registered": false,
        "member_id": null,
        "created_at": "2026-03-15T10:00:00.000+0800"
      }
    ]
  }
}
```

**业务规则**

1. `project_id` 为必填，合作方只能查询自己项目下的白名单。
2. 手机号、证件号在响应中做脱敏处理。
3. `is_registered` 字段方便合作方了解白名单用户的备案进度。

---

## 5.4 删除白名单记录

移除指定的白名单用户记录。

**请求**

```
DELETE /whitelist/{whitelist_id}
```

**路径参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| whitelist_id | String | 是 | 白名单记录编号 |

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "whitelist_id": "WL202603150001",
    "deleted": true,
    "deleted_at": "2026-03-15T14:00:00.000+0800"
  }
}
```

**业务规则**

1. 合作方只能删除自己项目下的白名单记录。
2. 删除白名单记录不影响已完成的会员备案（已备案的会员不会被撤销）。
3. 删除后，若该 `card_no` 需要重新备案会员，需先重新录入白名单。
4. 不存在的 `whitelist_id` 返回 404。

---

## 5.5 查询项目白名单字段配置

合作方在对接前调用此接口，获取指定项目的白名单字段校验规则，了解哪些字段必填、哪些字段参与会员备案时的匹配校验。

**请求**

```
GET /projects/{project_id}/whitelist-config
```

**路径参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| project_id | String | 是 | 项目ID |

**响应参数**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| project_id | String | 项目ID |
| project_name | String | 项目名称 |
| whitelist_enabled | Boolean | 项目是否开启白名单功能 |
| match_fields | Array\<String\> | 会员备案时参与匹配校验的字段列表（如 ["card_no", "user_name", "user_phone"]） |
| required_fields | Array\<String\> | 白名单备案时的必填字段列表 |
| optional_fields | Array\<String\> | 白名单备案时的选填字段列表 |
| field_rules | Object | 各字段的详细校验规则 |
| field_rules.{field_name}.required | Boolean | 是否必填 |
| field_rules.{field_name}.is_match_field | Boolean | 是否参与会员备案时的匹配校验 |
| field_rules.{field_name}.max_length | Integer | 最大长度（文本类字段） |
| field_rules.{field_name}.pattern | String | 正则校验规则 |
| field_rules.{field_name}.description | String | 字段说明 |

**响应示例（严格模式项目 — 卡号+姓名+手机号匹配）**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "project_id": "PJ202601001",
    "project_name": "XX保险健康管理项目",
    "whitelist_enabled": true,
    "match_fields": ["card_no", "user_name", "user_phone"],
    "required_fields": ["card_no", "user_name", "user_phone"],
    "optional_fields": ["id_card_type", "id_card_no", "effective_start", "effective_end", "remark"],
    "field_rules": {
      "card_no": {
        "required": true,
        "is_match_field": true,
        "max_length": 64,
        "description": "权益卡号/激活码"
      },
      "user_name": {
        "required": true,
        "is_match_field": true,
        "max_length": 50,
        "description": "用户姓名"
      },
      "user_phone": {
        "required": true,
        "is_match_field": true,
        "pattern": "^1[3-9]\\d{9}$",
        "description": "中国大陆11位手机号"
      },
      "id_card_type": {
        "required": false,
        "is_match_field": false,
        "description": "证件类型：1-身份证，2-护照"
      },
      "id_card_no": {
        "required": false,
        "is_match_field": false,
        "pattern": "^\\d{17}[\\dXx]$",
        "description": "身份证号（18位）"
      }
    }
  }
}
```

**响应示例（宽松模式项目 — 仅卡号匹配）**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "project_id": "PJ202601002",
    "project_name": "YY健康管理项目",
    "whitelist_enabled": true,
    "match_fields": ["card_no"],
    "required_fields": ["card_no"],
    "optional_fields": ["user_name", "user_phone", "id_card_type", "id_card_no", "effective_start", "effective_end", "remark"],
    "field_rules": {
      "card_no": {
        "required": true,
        "is_match_field": true,
        "max_length": 64,
        "description": "权益卡号/激活码"
      },
      "user_name": {
        "required": false,
        "is_match_field": false,
        "max_length": 50,
        "description": "用户姓名"
      },
      "user_phone": {
        "required": false,
        "is_match_field": false,
        "pattern": "^1[3-9]\\d{9}$",
        "description": "中国大陆11位手机号"
      }
    }
  }
}
```

**响应示例（未开启白名单的项目）**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "project_id": "PJ202601003",
    "project_name": "ZZ合作项目",
    "whitelist_enabled": false,
    "match_fields": [],
    "required_fields": [],
    "optional_fields": [],
    "field_rules": {}
  }
}
```

**业务规则**

1. 合作方只能查询自己有权限的项目配置。
2. `whitelist_enabled` 为 `false` 时，说明该项目未开启白名单功能，会员备案无需白名单校验。
3. `match_fields` 列出的字段是会员备案时系统用来比对白名单记录的字段，合作方在录入白名单时应确保这些字段准确。
4. 建议合作方在首次对接时缓存配置，定期（如每日）刷新。
5. 项目管理员在后台调整白名单配置后，合作方无需改代码，重新拉取配置即可。
