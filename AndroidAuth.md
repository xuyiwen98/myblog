# Android 端认证接入说明

## 认证方式

采用 Cookie 认证。登录成功后服务端通过 `Set-Cookie` 写入 `token`（HttpOnly）。后续请求 OkHttp 的 `CookieJar` 会自动携带，无需手动管理。

也可改用 `Authorization: Bearer <token>` 请求头方式（见下文）。

---

## 接口说明

### 1. 登录

```
POST /api/auth/login
Content-Type: application/json

{"username": "your_username", "password": "your_password"}
```

**成功：** `Set-Cookie: token=xxx; Path=/; HttpOnly`

```json
{
  "success": true,
  "message": "ok",
  "data": null
}
```

**失败：**

```json
{
  "success": false,
  "message": "用户名或密码错误",
  "data": null
}
```

### 2. 检查登录状态

```
GET /api/auth/status
```

| 响应                                 | 说明      |
|------------------------------------|---------|
| `{"success": true, "data": true}`  | 已登录     |
| `{"success": true, "data": false}` | 未登录或已过期 |

### 3. 退出登录

```
POST /api/auth/logout
```

### 4. 携带 Token 请求（二选一）

**Cookie 自动管理（推荐）：**

```kotlin
val client = OkHttpClient.Builder()
    .cookieJar(JavaNetCookieJar(CookieManager(null, CookiePolicy.ACCEPT_ALL)))
    .build()
```

**手动 Bearer Token：** 从 `Set-Cookie` 中取出 `token=xxx`，每个请求加请求头：

```
Authorization: Bearer <token>
```

### 5. 401 处理

未登录或 token 过期时，其他 API 返回 HTTP 401：

```json
{
  "success": false,
  "message": "未登录或登录已过期",
  "data": null
}
```

客户端收到 401 应跳转到登录页。

---

## Token 过期机制

- 连续 **7 天** 未请求服务端 → token 自动失效
- 7 天内只要有请求，过期时间自动重置（滑动续期）
- 无需客户端处理续期逻辑

---

## 推荐流程

```
App 启动 → GET /api/auth/status
  → true  → 进入主界面
  → false → 显示登录页

登录页 → POST /api/auth/login
  → success → 进入主界面（Cookie 已自动保存）
  → 失败    → 提示错误

主界面请求 → 收到 401 → 跳转登录页

退出 → POST /api/auth/logout → 跳转登录页
```
