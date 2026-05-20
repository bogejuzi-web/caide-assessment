## 模块一：鉴权与安全（Auth）

> **说明**：本模块的具体实施方案（包括是否需要独立的令牌接口）由技术团队评估决定。以下为产品侧的需求描述，供技术团队参考。

> **凭证发放**：每个合作方由睿聆平台分配唯一的身份凭证（`client_id` + `client_secret`），通过线下方式发放。

> **签名机制**：所有业务接口请求需携带签名，签名算法见全局约定。

---

### 1.1 获取访问令牌

合作方通过 `client_id` 和 `client_secret` 换取 `access_token`，用于后续所有接口调用。

**请求**

```
POST /auth/token
```

**请求参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| client_id | String | 是 | 合作方ID（由睿聆平台分配） |
| client_secret | String | 是 | 合作方密钥（由睿聆平台分配） |
| grant_type | String | 是 | 固定值：`client_credentials` |

**请求示例**

```json
{
  "client_id": "partner_insurance_001",
  "client_secret": "xxxxxxxxxxxxxxxxxxxxxxxx",
  "grant_type": "client_credentials"
}
```

**响应参数**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| access_token | String | 访问令牌 |
| token_type | String | 令牌类型，固定值 `Bearer` |
| expires_in | Integer | 有效期（秒），默认 7200 |
| refresh_token | String | 刷新令牌，用于续期 |

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "access_token": "eyJhbGciOiJIUzI1NiIs...",
    "token_type": "Bearer",
    "expires_in": 7200,
    "refresh_token": "rt_xxxxxxxxxxxx"
  }
}
```

**业务规则**

1. `client_id` 和 `client_secret` 由睿聆平台线下发放，每个合作方唯一。
2. `access_token` 有效期为 7200 秒（2小时），过期后需刷新或重新获取。
3. 获取令牌接口本身无需携带 `Authorization` 请求头，但需携带签名相关请求头（`X-Partner-Id`、`X-Timestamp`、`X-Nonce`、`X-Signature`）。

---

### 1.2 刷新访问令牌

在 `access_token` 即将过期时，使用 `refresh_token` 获取新的 `access_token`，无需重新提交密钥。

**请求**

```
POST /auth/refresh
```

**请求参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| refresh_token | String | 是 | 刷新令牌 |
| grant_type | String | 是 | 固定值：`refresh_token` |

**请求示例**

```json
{
  "refresh_token": "rt_xxxxxxxxxxxx",
  "grant_type": "refresh_token"
}
```

**响应参数**

与 1.1 获取访问令牌的响应格式一致，会返回新的 `access_token` 和 `refresh_token`。

**业务规则**

1. `refresh_token` 本身也有有效期，过期后需重新调用 1.1 接口获取。
2. 每次刷新后，旧的 `access_token` 立即失效。

---
