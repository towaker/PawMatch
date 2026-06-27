# PawMatch — 宠物领养与寄养平台

PawMatch 是一个连接**领养者**与**救助站**的全栈宠物服务平台。平台覆盖从宠物发布、领养申请与审核、寄养服务交易、社区互动、即时通讯、智能匹配到知识百科的完整业务闭环，提供 Web 端（Vue 3）和 Android 原生客户端（Jetpack Compose）两种终端形态。

---

## 技术栈

| 层级 | 技术 |
|------|------|
| **后端** | Spring Boot 3.2.5 · Java 21 · Maven · MyBatis-Plus 3.5.9 · MySQL · Spring Security · JWT (jjwt 0.12.6) · WebSocket (STOMP) · BCrypt |
| **前端 (Web)** | Vue 3.4 · Vite 5.4 · Element Plus 2.7 · Vue Router 4.3 · Axios · STOMP.js · SockJS |
| **Android** | Kotlin · Jetpack Compose · Retrofit 2.11 · OkHttp 4.12 · Coil 2.7 · DataStore · Navigation Compose · Kotlin Serialization |

---

## 项目结构

```
PawMatch/
├── backend/                         # Spring Boot 后端服务
│   ├── src/main/java/com/pawmatch/
│   │   ├── config/                  # Security / WebSocket / MyBatis-Plus / CORS 配置
│   │   ├── controller/              # REST API 控制器（25 个模块）
│   │   ├── dto/request/             # 请求 DTO
│   │   ├── dto/response/            # 响应 DTO
│   │   ├── entity/                  # MyBatis-Plus 实体（24 张表映射）
│   │   ├── exception/               # 全局异常处理 + 错误码枚举
│   │   ├── mapper/                  # MyBatis-Plus Mapper 接口（22 个）
│   │   ├── security/                # JWT 认证过滤器 / Token 工具 / UserDetailsService
│   │   ├── service/                 # 服务接口（16 个）
│   │   └── service/impl/            # 服务实现（16 个）
│   ├── src/main/resources/
│   │   ├── application.yml          # 应用配置（已被 .gitignore 排除，需手动创建）
│   │   ├── application-example.yml  # 配置模板（可安全提交至 Git）
│   │   └── schema.sql               # 数据库初始化 DDL
│   └── pom.xml
├── frontend/                        # Vue 3 前端（Web 端）
│   ├── src/
│   │   ├── api/index.js             # Axios 封装 + 17 个 API 模块
│   │   ├── router/index.js          # Vue Router 路由（28 条）
│   │   ├── views/                   # 页面组件（22 个）
│   │   └── utils/websocket.js       # STOMP WebSocket 客户端
│   ├── package.json
│   └── vite.config.js
├── android-app/                     # Android 原生客户端
│   ├── app/src/main/java/com/pawmatch/app/
│   │   ├── data/api/                # Retrofit API 服务 + ServerConfigManager
│   │   └── ui/screens/              # Jetpack Compose 页面
│   ├── build.gradle.kts
│   └── settings.gradle.kts
└── .gitignore
```

---

## 功能特性

系统围绕**普通用户 (User)** 与**救助站 (Shelter)** 双角色设计，共 16 个功能模块：

### 核心业务

| 模块 | 说明 |
|------|------|
| **用户认证** | 用户 / 救助站双角色注册登录；JWT 认证 + BCrypt 密码加密 + Spring Security 权限控制 + 前端路由守卫 |
| **宠物管理** | 救助站发布/编辑/删除待领养宠物；多维度属性标签（品种、体型、活动量、掉毛程度、社交性、对新手友好等）；关键词 + 多条件组合搜索筛选 |
| **领养申请** | 用户提交申请表（理由/经验/住房条件）；救助站审核通过/拒绝并附原因；领养完成标记；后续回访记录 |
| **寄养服务** | 救助站发布寄养服务（标题/描述/价格/容量/可预约日期）；用户搜索下单；订单状态流转（待确认 → 已确认 → 已完成/已取消）；评价评分 |
| **智能匹配** | 用户填写宠物偏好问卷（居住空间/有无儿童/养宠经验/预算等）；基于档案与宠物属性的多维度匹配推荐 |

### 社交与互动

| 模块 | 说明 |
|------|------|
| **社区** | 帖子发布/浏览/点赞/评论；帖子分类（领养故事/寄养分享/救助日记/养宠知识）；内容审核与下架 |
| **即时通讯** | 一对一私信聊天；基于领养申请关联的会话；会话列表 + 未读计数；WebSocket 实时推送 |
| **通知系统** | 系统通知推送（状态变更/评论回复/好友请求等）；未读计数；批量标记已读 |
| **好友系统** | 添加好友/接受/拒绝/删除；好友列表搜索；待处理请求管理 |
| **宠物收藏** | 收藏/取消收藏；收藏列表查询 |

### 平台治理

| 模块 | 说明 |
|------|------|
| **知识百科** | 救助站创建/编辑宠物饲养知识条目；分类管理；内容审核；版本历史与修订追踪；用户"有帮助"标记 |
| **信用体系** | 用户/救助站信用分管理；信用变更日志；信用分影响领养审批权重 |
| **成长激励** | 每日签到获取积分；成就徽章系统；积分日志 |
| **举报管理** | 用户举报违规内容；救助站审核；举报状态追踪 |
| **救助站主页** | 公开资料展示（信息/地址/信用分）；救助站排行榜 |

---

## 数据库

共 24 张核心表，应用启动时通过 `schema.sql` 自动初始化：

`shelter` · `user` · `pet` · `adoption_application` · `foster_service` · `foster_order` · `post` · `comment` · `notification` · `post_like` · `message` · `pet_favorite` · `adoption_followup` · `report` · `friend` · `credit_log` · `wiki_category` · `wiki_entry` · `wiki_revision` · `wiki_helpful_record` · `wiki_contribution` · `badge` · `user_badge` · `user_points_log`

---

## 快速开始

### 环境要求

| 组件 | 版本要求 |
|------|---------|
| JDK | 21+ |
| MySQL | 8.0+ |
| Maven | 3.8+ |
| Node.js | 18+ |
| Android Studio | 最新稳定版（Android 端） |

### 1. 克隆项目

```bash
git clone https://github.com/你的用户名/PawMatch.git
cd PawMatch
```

### 2. 数据库初始化

```sql
CREATE DATABASE IF NOT EXISTS pawmatch DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

应用启动时会自动执行 `backend/src/main/resources/schema.sql`，无需手动导入 DDL。

### 3. 后端启动

```bash
cd backend

# 复制配置模板并填入真实值
cp src/main/resources/application-example.yml src/main/resources/application.yml

# 编辑 application.yml，设置数据库密码和 JWT 密钥（或通过环境变量传入）

# 编译并启动
mvn spring-boot:run
```

后端默认运行在 `http://localhost:8080`。

### 4. 前端启动

```bash
cd frontend
npm install
npm run dev
```

前端默认运行在 `http://localhost:3000`，API 请求通过 Vite 代理转发至后端 `localhost:8080`。

### 5. Android 端构建

1. 用 Android Studio 打开 `android-app/` 目录
2. 等待 Gradle Sync 完成
3. 修改 `ServerConfigManager.kt` 中的 `DEFAULT_URL` 为实际后端地址
4. 连接设备或启动模拟器，点击 Run

---

## 配置说明

敏感配置通过**环境变量**注入，参考配置文件模板 `backend/src/main/resources/application-example.yml`：

| 环境变量 | 说明 | 默认值 |
|---------|------|--------|
| `SERVER_PORT` | 后端服务端口 | `8080` |
| `DB_URL` | MySQL 连接串 | `jdbc:mysql://localhost:3306/pawmatch?...` |
| `DB_USERNAME` | 数据库用户名 | `root` |
| `DB_PASSWORD` | 数据库密码 | **必填，无默认值** |
| `UPLOAD_PATH` | 文件上传目录 | `./uploads` |
| `JWT_SECRET` | JWT 签名密钥 | **必填，至少 256 位** |
| `JWT_EXPIRATION` | Token 有效期（毫秒） | `86400000`（24 小时） |

> **注意**：`application.yml` 已在 `.gitignore` 中排除。开发者应从 `application-example.yml` 复制并填写自身配置，避免提交含密码的真实配置文件。

---

## API 概览

REST API 基础路径为 `/api`，模块划分如下：

| 模块 | 端点前缀 | 说明 |
|------|---------|------|
| Auth | `/api/auth` | 登录、注册 |
| Pet | `/api/pet` | 宠物 CRUD、搜索、推荐 |
| Adoption | `/api/adoption` | 领养申请、审核 |
| Foster | `/api/foster` | 寄养服务、订单 |
| Community | `/api/community` | 帖子、评论、点赞 |
| Message | `/api/message` | 私信（WebSocket `/ws`） |
| Notification | `/api/notifications` | 通知 |
| Friend | `/api/friend` | 好友管理 |
| Matching | `/api/matching` | 智能匹配、问卷 |
| Wiki | `/api/wiki` | 知识百科条目 |
| Credit | `/api/credit` | 信用分日志 |
| Growth | `/api/growth` | 签到、积分、徽章 |
| Report | `/api/report` | 举报管理 |
| Shelter | `/api/shelter` | 救助站排行榜 |
| File | `/api/file` | 文件上传 |

所有需认证的接口在请求头中携带 `Authorization: Bearer <token>`。前端 Axios 拦截器已内置该逻辑。

---

## 许可证

本项目仅供学习与个人使用，未指定开源许可证。
