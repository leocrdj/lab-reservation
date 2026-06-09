# 实验室预约管理系统

高校实验室预约管理平台，为师生提供便捷的实验室预约服务，为管理员提供高效的资源管理工具。

> **作者**：课程设计项目组 &nbsp;|&nbsp; **版本**：v6.4 &nbsp;|&nbsp; **许可证**：MIT

## 功能模块

### 用户功能

| 功能 | 说明 |
|------|------|
| 用户注册 | 学生用户可自行注册，默认分配学生角色 |
| 用户登录 | 用户名密码登录，JWT令牌认证 |
| 实验室浏览 | 查看实验室列表，支持搜索和筛选 |
| 实验室详情 | 查看实验室详细信息（设备、容量、位置等） |
| 预约申请 | 选择实验室、日期、时间段提交预约 |
| 预约记录 | 查看个人预约历史，支持状态筛选 |
| 取消预约 | 用户可取消未完成的预约 |
| 个人中心 | 修改个人信息，上传头像 |

### 管理员功能

| 功能 | 说明 |
|------|------|
| 实验室管理 | 实验室信息的增删改查 |
| 预约审核 | 审核用户的预约申请（通过/拒绝） |
| 预约管理 | 查看所有预约记录 |
| 公告管理 | 发布系统公告 |
| 数据统计 | 实验室使用频率、预约通过率等统计 |

## 技术栈

- **前端**: Vue 3 + Vite + Element Plus + Axios + Pinia + Vue Router
- **后端**: Spring Boot + MyBatis + MySQL
- **图表**: ECharts

## 快速开始

### 环境要求

- Node.js >= 18.0.0
- JDK >= 1.8
- MySQL >= 8.0

### 后端启动

```bash
# 进入后端目录
cd backend

# 配置数据库连接（修改 application.yml）
# 数据库库名: lab_reservation
# 用户名: root
# 密码: 你的密码

# 启动后端服务（端口8080）
mvn spring-boot:run
```

### 前端启动

```bash
# 进入前端目录
cd frontend

# 安装依赖
npm install

# 启动前端开发服务器（端口5173）
npm run dev
```

### 访问地址

前端：`http://localhost:5173`

后端API：`http://localhost:8080/api`

## 项目结构

```
实验室预约系统/
├── backend/                    # Spring Boot后端
│   ├── src/main/java/com/lab/reservation/
│   │   ├── controller/         # REST API控制器
│   │   ├── service/            # 业务逻辑层
│   │   ├── mapper/             # 数据访问层
│   │   ├── entity/             # 实体类
│   │   ├── config/             # 配置类
│   │   └── ReservationApplication.java
│   ├── src/main/resources/
│   │   ├── mapper/             # MyBatis XML配置
│   │   ├── application.yml     # 应用配置
│   │   └── schema.sql          # 数据库建表脚本
│   └── pom.xml                 # Maven配置
├── frontend/                   # Vue 3前端
│   ├── src/
│   │   ├── views/              # 页面组件
│   │   ├── components/         # 公共组件
│   │   ├── layout/             # 布局组件
│   │   ├── api/                # API接口封装
│   │   ├── stores/             # Pinia状态管理
│   │   ├── router/             # 路由配置
│   │   └── main.js             # 入口文件
│   ├── public/                 # 静态资源
│   ├── index.html
│   ├── package.json
│   ├── vite.config.js
│   └── tailwind.config.js
└── 实验文档正版/               # 项目文档
    ├── 1-项目建议书.md
    ├── 2-可行性分析报告.md
    ├── 3-需求规格说明书.md
    ├── 4-项目计划书.md
    ├── 5-Agent文档.md
    ├── 6-项目开发日志.md
    ├── 7-版本更新日志.md
    ├── 8-项目质量计划书.md
    ├── 9-项目质量检查报告.md
    ├── 10-代码评审报告.md
    ├── 11-安全审查报告.md
    ├── 12-Readme文档.md
    ├── 13-测试用例与测试报告.md
    └── 14-项目验收报告.md
```

## 数据库设计

### 用户表（user）

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键，自增 |
| username | VARCHAR(50) | 用户名 |
| password | VARCHAR(100) | 密码（BCrypt加密） |
| real_name | VARCHAR(50) | 真实姓名 |
| avatar | VARCHAR(255) | 头像URL |
| role | VARCHAR(20) | 角色（student/admin） |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

### 实验室表（lab）

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键，自增 |
| name | VARCHAR(100) | 实验室名称 |
| location | VARCHAR(200) | 位置 |
| capacity | INT | 容量 |
| equipment | TEXT | 设备清单 |
| status | VARCHAR(20) | 状态（available/unavailable） |
| description | TEXT | 描述 |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

### 预约表（reservation）

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键，自增 |
| user_id | BIGINT | 用户ID |
| lab_id | BIGINT | 实验室ID |
| date | DATE | 预约日期 |
| start_time | TIME | 开始时间 |
| end_time | TIME | 结束时间 |
| purpose | VARCHAR(500) | 预约用途 |
| status | VARCHAR(20) | 状态（pending/approved/rejected/canceled/completed） |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

## 版本历史

v1.0（2026-05-18）— 项目初始化
v2.0（2026-05-19）— 用户认证模块
v3.0（2026-05-22）— 实验室管理模块
v4.0（2026-05-25）— 预约申请功能
v5.0（2026-05-28）— 预约管理功能
v6.0（2026-06-02）— 个人中心与数据统计
v6.1（2026-06-05）— 系统公告模块
v6.2（2026-06-06）— 个人中心优化
v6.3（2026-06-07）— 数据分析图表
v6.4（2026-06-08）— 界面美化与导航优化

---

© 2026 实验室预约管理系统