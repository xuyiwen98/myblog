# MyBlog

个人微博客系统，支持服务端渲染页面和 RESTful API。

## 技术栈

- **Spring Boot 3.2.5** / Java 17
- **MyBatis-Plus** — ORM 框架
- **MySQL** — 数据库
- **MinIO** — 图片存储
- **Thymeleaf** — 服务端模板引擎
- **BCrypt** — 密码加密

## 功能

- 博文增删改查（富文本 HTML 内容）
- 图片上传，自动生成缩略图
- Cookie 认证，滑动过期（7 天）
- 响应式页面
- RESTful API，支持 Android 客户端接入

## 环境要求

- JDK 17+
- Maven
- MySQL 8+
- MinIO 服务器

## 快速开始

> 启动项目前，请确保 **MySQL** 和 **MinIO** 服务已启动运行。

### 1. 初始化数据库

```sql
CREATE
DATABASE microblog DEFAULT CHARACTER SET utf8mb4;
```

执行 `src/main/resources/sql/schema.sql` 建表。

### 2. 配置环境变量

| 变量                  | 说明                 |
|---------------------|--------------------|
| `DB_USER`           | 数据库用户名             |
| `DB_PASSWORD`       | 数据库密码              |
| `MINIO_ENDPOINT`    | MinIO 服务地址         |
| `MINIO_ACCESS_KEY`  | MinIO Access Key   |
| `MINIO_SECRET_KEY`  | MinIO Secret Key   |
| `MINIO_BUCKET_NAME` | MinIO Bucket 名称    |
| `BLOG_USER`         | 博客登录用户名            |
| `BLOG_PASSWORD`     | 博客登录密码（BCrypt 哈希值） |

也可直接修改 `application.yml` 填入实际值。

### 3. 生成密码哈希

```bash
mvn -q exec:java -Dexec.mainClass="com.example.microblog.util.PasswordGen" -Dexec.args="你的密码"
```

将输出的哈希值设为 `BLOG_PASSWORD`。

### 4. 启动

```bash
mvn spring-boot:run
```

浏览器访问 `http://localhost:8080`。

## 项目结构

```
src/main/java/com/example/microblog/
├── config/          # 配置类（MinIO、认证、Web MVC）
├── controller/      # 控制器（页面 + API）
├── dto/             # 数据传输对象
├── entity/          # 实体类
├── exception/       # 业务异常 + 全局异常处理
├── form/            # 请求表单对象
├── interceptor/     # 认证拦截器
├── mapper/          # MyBatis-Plus Mapper
├── service/         # 业务逻辑层
├── util/            # 工具类
└── vo/              # 视图对象

src/main/resources/
├── static/          # CSS / favicon
├── templates/       # Thymeleaf 模板
└── sql/             # 数据库脚本
```

## API 接口

| 方法     | 路径                                     | 需登录 | 说明       |
|--------|----------------------------------------|-----|----------|
| POST   | `/api/auth/login`                      | 否   | 登录       |
| POST   | `/api/auth/logout`                     | 否   | 退出       |
| GET    | `/api/auth/status`                     | 否   | 检查登录状态   |
| GET    | `/api/posts`                           | 是   | 博文列表（分页） |
| GET    | `/api/posts/{id}`                      | 是   | 博文详情     |
| POST   | `/api/posts`                           | 是   | 创建博文     |
| PUT    | `/api/posts/{id}`                      | 是   | 更新博文     |
| DELETE | `/api/posts/{id}`                      | 是   | 删除博文     |
| DELETE | `/api/posts/{postId}/images/{imageId}` | 是   | 删除博文中的图片 |
| GET    | `/images/{imageId}`                    | 否   | 获取原图     |
| GET    | `/images/{imageId}/thumb`              | 否   | 获取缩略图    |

认证方式：Cookie（HttpOnly）或请求头 `Authorization: Bearer <token>`。
