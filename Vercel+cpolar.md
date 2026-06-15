
| 组件 | 部署位置 | 费用 |
|------|---------|------|
| 前端 Vue3 | Vercel | 免费 |
| 后端 Spring Boot | 本地电脑 + cpolar 穿透 | 免费 |
| MySQL | 本地电脑 | 免费 |

---

## 第 1 步：修改前端代码（3 处）

### 1.1 修改 `frontend/src/views/Profile.vue`

第 115 行，去掉硬编码的 localhost:

```js
// 修改前
return 'http://localhost:8088' + avatar

// 修改后
return avatar
```

### 1.2 修改 `frontend/vite.config.js`

去掉 CSP 头中的 localhost:

```js
// 修改前
'Content-Security-Policy': "default-src 'self' 'unsafe-inline' 'unsafe-eval' data: blob:; script-src 'self' 'unsafe-inline' 'unsafe-eval'; style-src 'self' 'unsafe-inline'; img-src 'self' data: blob: http://localhost:8088"

// 修改后
'Content-Security-Policy': "default-src 'self' 'unsafe-inline' 'unsafe-eval' data: blob:; script-src 'self' 'unsafe-inline' 'unsafe-eval'; style-src 'self' 'unsafe-inline'; img-src 'self' data: blob:"
```

### 1.3 新建 `frontend/vercel.json`

```json
{
  "rewrites": [
    {
      "source": "/api/:path*",
      "destination": "这里填你的cpolar后端地址/api/:path*"
    },
    {
      "source": "/uploads/:path*",
      "destination": "这里填你的cpolar后端地址/uploads/:path*"
    }
  ]
}
```

> 后端地址在第 2 步拿到 cpolar 地址后填入，例如：
> `https://a1b2c3d4.cpolar.top/api/:path*`

---

## 第 2 步：启动后端 + cpolar 穿透

### 2.1 确保 MySQL 运行，数据库已导入

```powershell
mysql -u root -p
SHOW DATABASES;
# 应该能看到 lab_reservation
```

如果没有，导入初始化脚本：

```powershell
mysql -u root -p < backend/src/main/resources/schema.sql
```

### 2.2 启动后端

```powershell
cd d:\Project\实验室预约系统 - 副本\backend
mvn spring-boot:run
```

等待出现 `Started LabReservationApplication` 即成功。

### 2.3 安装 cpolar

1. 访问 https://www.cpolar.com 注册账号
2. 下载 Windows 版：https://www.cpolar.com/docs
3. 解压安装后配置 authtoken：

```powershell
cpolar authtoken 你的authtoken
```

### 2.4 穿透后端 8088 端口

```powershell
cpolar http 8088
```

输出示例：
Forwarding: https://a1b2c3d4.cpolar.top -> http://localhost:8088

**记下 `https://a1b2c3d4.cpolar.top` 这个地址！**

### 2.5 验证后端可访问

浏览器打开 `https://a1b2c3d4.cpolar.top/api/lab/list`，应返回 JSON 数据。

### 2.6 将地址填入 vercel.json

```json
{
  "rewrites": [
    {
      "source": "/api/:path*",
      "destination": "https://a1b2c3d4.cpolar.top/api/:path*"
    },
    {
      "source": "/uploads/:path*",
      "destination": "https://a1b2c3d4.cpolar.top/uploads/:path*"
    }
  ]
}
```

---

## 第 3 步：推送 GitHub

### 3.1 创建 GitHub 仓库

1. 打开 https://github.com
2. 点击 **New repository**
3. 名称填 `lab-reservation`
4. 不要勾选 README、.gitignore
5. 点击 **Create repository**

### 3.2 推送代码

```powershell
cd d:\Project\实验室预约系统 - 副本

git init
git add .
git commit -m "ready for vercel deploy"

git remote add origin https://github.com/你的用户名/lab-reservation.git
git branch -M main
git push -u origin main
```

---

## 第 4 步：Vercel 部署

### 4.1 注册 Vercel

1. 打开 https://vercel.com
2. 用 **GitHub 账号**登录

### 4.2 导入项目

1. 点击 **Add New → Project**
2. 找到 `lab-reservation` 仓库，点击 **Import**

### 4.3 配置项目

| 配置项 | 填写内容 |
|--------|---------|
| Project Name | lab-reservation |
| Framework Preset | Vue.js |
| Root Directory | **frontend**（必须改！） |
| Build Command | npm run build |
| Output Directory | dist |
| Install Command | npm install |

> ⚠️ Root Directory 一定要改成 frontend！

### 4.4 点击 Deploy

等待 1-2 分钟，出现庆祝画面即成功。

Vercel 分配地址示例：`https://lab-reservation-abc123.vercel.app`

---

## 第 5 步：测试

1. 打开 Vercel 地址，应看到登录页
2. 注册账号 → 登录
3. 浏览实验室列表
4. 预约实验室
5. 上传头像
6. 查看公告

---

## ⚠️ 注意事项

### cpolar 免费版地址每次重启会变

每次重启 cpolar 后地址会变，需要：

```powershell
# 1. 修改 vercel.json 中的后端地址
# 2. 推送到 GitHub
git add frontend/vercel.json
git commit -m "update backend url"
git push

# 3. Vercel 自动重新部署（约30秒）
```

### 保持后端运行

- 电脑关机/休眠后端会断开
- 演示时保持电脑不休眠
- 关机不影响 Vercel 前端页面，但 API 会报错

### cpolar 免费版限制

| 项目 | 免费版 |
|------|--------|
| 带宽 | 1Mbps |
| 地址 | 每次随机 |
| 同时隧道数 | 1 个 |

---

## 📋 操作清单

- [ ] 修改 Profile.vue — 去掉 localhost 硬编码
- [ ] 修改 vite.config.js — 去掉 CSP 中的 localhost
- [ ] 新建 vercel.json
- [ ] 启动后端 mvn spring-boot:run
- [ ] 启动 cpolar cpolar http 8088
- [ ] 记下 cpolar 地址，填入 vercel.json
- [ ] 推送代码到 GitHub
- [ ] Vercel 导入项目部署
- [ ] 测试线上功能

---

## 常见问题

**Q: 浏览器提示"不安全连接"**
A: cpolar 的 https 证书是自签的，点击「高级」→「继续访问」

**Q: 页面能打开但 API 请求失败**
A: 检查后端是否在运行，检查 vercel.json 中地址是否正确

**Q: 头像上传失败**
A: 确认 /uploads/ 的 rewrite 规则正确指向后端

**Q: 刷新页面 404**
A: Vercel 自动处理 SPA 路由，不应出现此问题；如出现检查 vercel.json

**Q: 想换固定域名**
A: cpolar 付费版可固定域名（每月约 9 元）；或在 Vercel 设置中绑定自定义域名