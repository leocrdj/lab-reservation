# 🔬 实验室预约系统

基于 Vue3 + Spring Boot 的实验室预约管理平台，支持学生预约和管理员管理功能。

## ✨ 功能特性

### 👨‍🎓 学生功能
- 用户注册与登录
- 浏览实验室列表
- 查看实验室详情（位置、设备、容量等）
- 在线提交预约申请
- 查看个人预约记录
- 取消未使用的预约

### 👨‍💼 管理员功能
- 实验室管理（增删改查）
- 预约订单审核（通过/拒绝）
- 查看所有预约记录

## 🛠️ 技术栈

### 前端
- **框架**: Vue 3.4+
- **构建工具**: Vite 5.2+
- **UI组件**: Element Plus 2.7+
- **状态管理**: Pinia
- **路由**: Vue Router 4.3+
- **HTTP请求**: Axios

### 后端
- **框架**: Spring Boot 2.7+
- **数据库**: MySQL 8.0+
- **ORM**: MyBatis
- **认证**: JWT
- **密码加密**: SHA-256

## 📁 项目结构

```
实验室预约系统/
├── backend/                          # 后端代码
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/lab/reservation/
│       │   ├── LabReservationApplication.java  # 启动类
│       │   ├── common/            # 通用组件
│       │   ├── config/            # 配置类
│       │   ├── controller/        # REST控制器
│       │   ├── dto/               # 数据传输对象
│       │   ├── entity/            # 实体类
│       │   ├── interceptor/       # 拦截器
│       │   ├── mapper/            # MyBatis接口
│       │   ├── service/           # 业务逻辑
│       │   └── util/              # 工具类
│       └── resources/
│           ├── application.yml    # 配置文件
│           ├── schema.sql         # 建表脚本
│           └── mapper/            # MyBatis XML
└── frontend/                        # 前端代码
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── api/                   # API模块
        ├── router/                # 路由配置
        ├── stores/                # 状态管理
        ├── utils/                 # 工具函数
        ├── layout/                # 布局组件
        └── views/                 # 页面组件
```

## 🚀 快速开始

### 1. 环境要求

- JDK 1.8+
- MySQL 8.0+
- Node.js 18+

### 2. 数据库配置

1. 创建数据库并执行建表脚本：

```sql
-- 创建数据库
CREATE DATABASE IF NOT EXISTS lab_reservation DEFAULT CHARACTER SET utf8mb4;

-- 执行建表脚本（backend/src/main/resources/schema.sql）
-- 脚本会自动创建用户表、实验室表、预约表，并初始化管理员账号和示例数据
```

2. 修改后端配置文件 `backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/lab_reservation?useSSL=false&serverTimezone=Asia/Shanghai
    username: root        # 你的数据库用户名
    password: 123456     # 你的数据库密码
```

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端服务将在 `http://localhost:8088` 启动。

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端页面将在 `http://localhost:5173` 启动。

## 🔑 默认账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |

学生用户需要先注册。

## 📡 API接口

### 用户接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/user/login` | 用户登录 |
| POST | `/api/user/register` | 用户注册 |
| GET | `/api/user/info` | 获取用户信息 |

### 实验室接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/lab/list` | 获取实验室列表 |
| GET | `/api/lab/detail/{id}` | 获取实验室详情 |
| POST | `/api/lab/add` | 添加实验室 |
| PUT | `/api/lab/update` | 更新实验室 |
| DELETE | `/api/lab/delete/{id}` | 删除实验室 |

### 预约接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/reservation/create` | 提交预约 |
| GET | `/api/reservation/my` | 获取我的预约 |
| PUT | `/api/reservation/cancel/{id}` | 取消预约 |
| GET | `/api/reservation/all` | 获取所有预约（管理员） |
| PUT | `/api/reservation/audit/{id}` | 审核预约（管理员） |

## 📄 页面说明

| 页面 | 路径 | 说明 |
|------|------|------|
| 首页 | `/` | 系统介绍和热门实验室 |
| 登录 | `/login` | 用户登录 |
| 注册 | `/register` | 用户注册 |
| 实验室列表 | `/labs` | 浏览所有实验室 |
| 实验室详情 | `/lab/{id}` | 查看详情并预约 |
| 个人中心 | `/profile` | 查看个人预约记录 |
| 管理后台 | `/admin` | 实验室管理和预约审核 |

## 📝 项目运行流程

1. **启动数据库**：确保 MySQL 服务正常运行
2. **初始化数据**：执行 `schema.sql` 创建表和初始化数据
3. **启动后端**：运行 Spring Boot 应用
4. **启动前端**：运行 Vue 开发服务器
5. **访问系统**：打开浏览器访问 `http://localhost:5173`
6. **登录系统**：使用默认管理员账号或注册新账号

## 📄 License

MIT License

---

**课程设计项目** - 实验室预约系统