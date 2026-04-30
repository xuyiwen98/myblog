# 接口文档

## 通用说明

- **Base URL**: `http://localhost:8080`
- **响应格式**: JSON (`ApiResponse` 统一包装)
- **认证说明**:
    - 公开接口（无需登录）：`/api/auth/login`、`/api/auth/logout`、`/api/auth/status`、`GET /images/{imageId}`、
      `GET /images/{imageId}/thumb`
    - 其他所有 `/api/**` 接口**均需登录认证**
    - Web 页面路由按表格标注区分是否需认证
- **Token 过期机制**：连续 **7 天** 未请求服务端则 token 自动失效；7 天内有请求则自动续期（滑动过期）

### ApiResponse 结构

```json
{
  "success": true,
  "message": "ok",
  "data": { ... }
}
```

| 字段        | 类型          | 说明   |
|-----------|-------------|------|
| `success` | boolean     | 是否成功 |
| `message` | string      | 提示信息 |
| `data`    | object/null | 响应数据 |

---

## 一、认证 API (`/api/auth`)

### 1.1 登录

```
POST /api/auth/login
Content-Type: application/json
```

**请求体：**

```json
{
  "username": "your_username",
  "password": "your_password"
}
```

**响应：**

```json
{
  "success": true,
  "message": "ok",
  "data": null
}
```

登录成功后通过 `Set-Cookie` 写入 `token`（HttpOnly，有效期 1 年，滑动过期 7 天）。

**错误响应（用户名或密码错误）：**

```json
{
  "success": false,
  "message": "用户名或密码错误",
  "data": null
}
```

---

### 1.2 退出登录

```
POST /api/auth/logout
```

**Cookie 传入** `token`。服务端删除对应 token 记录并清除 cookie。

**响应：**

```json
{
  "success": true,
  "message": "ok",
  "data": null
}
```

---

### 1.3 检查登录状态

```
GET /api/auth/status
```

**Cookie 传入** `token`。

**响应：**

```json
{
  "success": true,
  "message": "ok",
  "data": true
}
```

| data 值  | 说明  |
|---------|-----|
| `true`  | 已登录 |
| `false` | 未登录 |

---

## 二、博文 API (`/api/posts`)

> 以下接口均需登录认证。认证方式有两种（任选其一）：
> - **Cookie**：登录后由 `Set-Cookie` 自动写入，请求时自动携带（推荐）
> - **请求头**：`Authorization: Bearer <token>`

### 2.1 获取博文列表

```
GET /api/posts?keyword=&startTime=&endTime=&page=1&size=20
```

**查询参数：**

| 参数          | 类型             | 必填 | 默认值 | 说明            |
|-------------|----------------|----|-----|---------------|
| `keyword`   | string         | 否  | -   | 关键词模糊搜索（匹配内容） |
| `startTime` | datetime-local | 否  | -   | 起始时间          |
| `endTime`   | datetime-local | 否  | -   | 结束时间          |
| `page`      | int            | 否  | 1   | 页码            |
| `size`      | int            | 否  | 20  | 每页条数          |

**响应：**

```json
{
  "success": true,
  "data": {
    "records": [
      {
        "id": 1,
        "content": "<p>博文内容</p>",
        "createdAt": "2026-04-30T12:00:00",
        "updatedAt": "2026-04-30T12:00:00",
        "images": [
          {
            "id": 1,
            "url": "/images/1",
            "thumbnailUrl": "/images/1/thumb",
            "originalName": "photo.jpg",
            "contentType": "image/jpeg",
            "fileSize": 102400,
            "sortOrder": 0
          }
        ]
      }
    ],
    "total": 100,
    "page": 1,
    "size": 20,
    "totalPages": 5
  }
}
```

**PostVO 字段说明：**

| 字段          | 类型     | 说明                 |
|-------------|--------|--------------------|
| `id`        | number | 博文 ID              |
| `content`   | string | HTML 内容            |
| `createdAt` | string | 创建时间 (ISO 8601)    |
| `updatedAt` | string | 更新时间 (ISO 8601)    |
| `images`    | array  | 图片列表 (PostImageVO) |

**PostImageVO 字段说明：**

| 字段             | 类型     | 说明                      |
|----------------|--------|-------------------------|
| `id`           | number | 图片 ID                   |
| `url`          | string | 原图访问路径                  |
| `thumbnailUrl` | string | 缩略图访问路径（图片 ≤1MB 时与原图相同） |
| `originalName` | string | 原始文件名                   |
| `contentType`  | string | MIME 类型                 |
| `fileSize`     | number | 文件大小（字节）                |
| `sortOrder`    | number | 排序序号                    |

---

### 2.2 获取博文详情

```
GET /api/posts/{id}
```

**路径参数：**

| 参数   | 类型     | 说明    |
|------|--------|-------|
| `id` | number | 博文 ID |

**响应：**

```json
{
  "success": true,
  "data": {
    "id": 1,
    "content": "<p>博文内容</p>",
    "createdAt": "2026-04-30T12:00:00",
    "updatedAt": "2026-04-30T12:00:00",
    "images": [...]
  }
}
```

**错误响应（404）：**

```json
{
  "success": false,
  "message": "记录不存在",
  "data": null
}
```

---

### 2.3 创建博文

```
POST /api/posts
Content-Type: multipart/form-data
```

**请求体：**

| 字段        | 类型     | 必填 | 说明           |
|-----------|--------|----|--------------|
| `content` | string | 是  | 博文 HTML 内容   |
| `images`  | file[] | 否  | 图片文件列表（支持多张） |

**响应：** 返回新创建的 `PostVO`（同详情接口）。

**文件大小限制：** 单文件最大 20MB，整个请求最大 500MB。超出时返回 413：

```json
{
  "success": false,
  "message": "文件大小超出限制",
  "data": null
}
```

---

### 2.4 更新博文

```
PUT /api/posts/{id}
Content-Type: multipart/form-data
```

**路径参数：**

| 参数   | 类型     | 说明    |
|------|--------|-------|
| `id` | number | 博文 ID |

**请求体：**

| 字段        | 类型     | 必填 | 说明                    |
|-----------|--------|----|-----------------------|
| `content` | string | 是  | 博文 HTML 内容            |
| `images`  | file[] | 否  | 追加的图片文件列表（支持多张，原图片保留） |

**响应：** 返回更新后的 `PostVO`。

---

### 2.5 删除博文

```
DELETE /api/posts/{id}
```

**路径参数：**

| 参数   | 类型     | 说明    |
|------|--------|-------|
| `id` | number | 博文 ID |

会级联删除关联图片（MinIO 中的文件 + 数据库记录）。

**响应：**

```json
{
  "success": true,
  "message": "ok",
  "data": null
}
```

---

### 2.6 删除博文中的图片

```
DELETE /api/posts/{postId}/images/{imageId}
```

**路径参数：**

| 参数        | 类型     | 说明    |
|-----------|--------|-------|
| `postId`  | number | 博文 ID |
| `imageId` | number | 图片 ID |

**响应：**

```json
{
  "success": true,
  "message": "ok",
  "data": null
}
```

**错误响应（400）：**

```json
{
  "success": false,
  "message": "图片不存在或不属于该记录",
  "data": null
}
```

---

## 三、图片服务

### 3.1 获取图片

```
GET /images/{imageId}
```

**路径参数：**

| 参数        | 类型     | 说明    |
|-----------|--------|-------|
| `imageId` | number | 图片 ID |

从 MinIO 读取图片并直接返回二进制流，`Content-Type` 与上传时一致。

**错误：** 404（图片不存在）或 500（加载失败）。

---

### 3.2 获取缩略图

```
GET /images/{imageId}/thumb
```

**路径参数：**

| 参数        | 类型     | 说明    |
|-----------|--------|-------|
| `imageId` | number | 图片 ID |

缩略图由服务端在上传时自动生成，满足以下条件：

- 原图大小 **超过 1MB** 时生成缩略图
- 缩略图最大边长 **300px**（等比缩放）
- 格式固定为 `image/jpeg`

若原图 ≤1MB 或生成失败，该接口会 **302 重定向** 到原图地址 `/images/{imageId}`。

**错误：** 500（缩略图加载失败）。

---

## 四、页面路由（服务端渲染 Thymeleaf）

| 方法     | 路径                                        | 说明            | 模板                          | 需认证   |
|--------|-------------------------------------------|---------------|-----------------------------|-------|
| `GET`  | `/`                                       | 首页（博文列表 + 搜索） | `index.html`                | 是     |
| `GET`  | `/login`                                  | 登录页           | `login.html`                | 否     |
| `GET`  | `/posts/new`                              | 新建博文页         | `new.html`                  | 是     |
| `GET`  | `/posts/{id}`                             | 博文详情页         | `detail.html`               | 否（公开） |
| `GET`  | `/posts/{id}/edit`                        | 编辑博文页         | `edit.html`                 | 是     |
| `POST` | `/posts`                                  | 提交创建博文        | 重定向到 `/`                    | 是     |
| `POST` | `/posts/{id}`                             | 提交更新博文        | 重定向到 `/posts/{id}`          | 是     |
| `POST` | `/posts/{id}/delete`                      | 删除博文          | 重定向到 `/`                    | 是     |
| `POST` | `/posts/{postId}/images/{imageId}/delete` | 删除博文中的图片      | 重定向到 `/posts/{postId}/edit` | 是     |

### 首页搜索参数

| 参数          | 类型             | 必填 | 说明       |
|-------------|----------------|----|----------|
| `keyword`   | string         | 否  | 关键词      |
| `startTime` | datetime-local | 否  | 起始时间     |
| `endTime`   | datetime-local | 否  | 结束时间     |
| `page`      | int            | 否  | 页码（默认 1） |

---

## 五、数据模型

### Post（博文）

| 字段           | 类型       | 说明              |
|--------------|----------|-----------------|
| `id`         | bigint   | 主键（自增）          |
| `content`    | text     | HTML 内容         |
| `deleted`    | int      | 逻辑删除（0-正常，1-删除） |
| `created_at` | datetime | 创建时间            |
| `updated_at` | datetime | 更新时间            |

### PostImage（图片）

| 字段                  | 类型       | 说明                           |
|---------------------|----------|------------------------------|
| `id`                | bigint   | 主键（自增）                       |
| `post_id`           | bigint   | 所属博文 ID                      |
| `bucket_name`       | varchar  | MinIO Bucket 名称              |
| `object_name`       | varchar  | MinIO Object 名称（原图）          |
| `thumb_object_name` | varchar  | MinIO Object 名称（缩略图），可为 null |
| `original_name`     | varchar  | 原始文件名                        |
| `content_type`      | varchar  | MIME 类型                      |
| `file_size`         | bigint   | 文件大小（字节）                     |
| `sort_order`        | int      | 排序序号                         |
| `created_at`        | datetime | 创建时间                         |

---

## 六、通用错误码

| HTTP 状态码 | 说明                                         | 响应体                                                        |
|----------|--------------------------------------------|------------------------------------------------------------|
| 400      | 请求参数错误（如图片不属于该记录）                          | `ApiResponse`（`success: false`）                            |
| 401      | 未登录或 token 已过期                             | `{"success": false, "message": "未登录或登录已过期", "data": null}` |
| 404      | 资源不存在                                      | `ApiResponse`（`success: false`）                            |
| 413      | 文件大小超出限制（单文件 20MB，总请求 500MB）               | `{"success": false, "message": "文件大小超出限制", "data": null}`  |
| 500      | 服务器内部错误                                    | `ApiResponse`（`success: false`）                            |
| 302      | 缩略图不存在时重定向到原图（仅 `/images/{imageId}/thumb`） | 无响应体                                                       |

所有非 302 的错误响应均遵循 `ApiResponse` 统一格式。本博客系统对上传文件有大小限制（详见创建/更新接口说明）。
