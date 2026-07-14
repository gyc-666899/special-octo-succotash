# 辅导员基本信息管理系统

这是根据 `辅导员基本信息管理系统.docx` 实现的前后端项目：

- 后端：Spring Boot 2.7、MyBatis-Plus、MySQL、JWT、统一返回结构、文件上传。
- 前端：Vue2、Vant 2、vue-router 3、axios、移动端 H5。
- 功能：登录鉴权、采集批次、个人信息填报、照片上传、工作/学习经历、提交审核/撤销、审批记录、自主变更记录、通讯录、个人中心、AI 档案助手。

> 说明：需求文档写的是 `Vue2 + Vant3`，但 Vant 3 面向 Vue3；为了保证 Vue2 项目真实可运行，本项目使用兼容 Vue2 的 `vant@2.13.x`。

## 目录

```text
counselor-system
├── backend   Spring Boot 后端
└── frontend  Vue2 H5 前端
```

## 数据库

1. 启动 MySQL 8。
2. 执行 `backend/src/main/resources/schema.sql`。
3. 默认会创建数据库 `counselor_manage`，并插入演示账号。

演示账号：

```text
工号：1001
密码：123456
```

当前默认 MySQL 账号配置为：

```text
username: root
password: mysql123
database: counselor_manage
```

如果你的 MySQL 密码不同，请修改：

```text
backend/src/main/resources/application.yml
```

## 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端地址：

```text
http://127.0.0.1:8080/api
```

如果本机暂时没有启动 MySQL，可以使用内置演示数据库直接运行：

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

## 启动前端

PowerShell 如果拦截 `npm`，请使用 `npm.cmd`。

```bash
cd frontend
npm.cmd install
npm.cmd run serve
```

前端地址：

```text
http://127.0.0.1:8081
```

也可以使用脚本一键启动开发环境：

```powershell
.\scripts\start-dev.ps1
```

携带 DeepSeek API Key 启动：

```powershell
.\scripts\start-dev.ps1 -DeepSeekApiKey "你的DeepSeek API Key"
```

如果没有 MySQL，使用内置演示库：

```powershell
.\scripts\start-dev.ps1 -LocalDb
```

停止开发服务：

```powershell
.\scripts\stop-dev.ps1
```

开启临时公网访问地址（手机和电脑不需要同一网络）：

```powershell
.\scripts\start-public-tunnel.ps1
```

脚本会输出一个 `https://*.trycloudflare.com` 地址。该地址适合演示和临时测试，生产环境请部署到公网服务器或绑定正式域名。

更稳定的演示方式是先构建生产版，再开启公网隧道：

```powershell
.\scripts\start-public-prod.ps1
```

这个方式不使用 Vue 开发服务器，资源更小，也没有热更新连接，更适合手机外网访问。

## 打包

后端：

```bash
cd backend
mvn clean package -DskipTests
```

前端：

```bash
cd frontend
npm.cmd run build
```

## 已实现接口

- `GET /api/health`
- `GET /api/dashboard/overview`
- `GET /api/announcement/latest`
- `POST /api/login`
- `GET /api/batch/list`
- `GET /api/batch/{id}`
- `POST /api/upload`
- `GET /api/user/me`
- `PUT /api/user/me`
- `GET /api/exp/list`
- `POST /api/exp/work`
- `PUT /api/exp/work/{id}`
- `DELETE /api/exp/work/{id}`
- `POST /api/exp/study`
- `PUT /api/exp/study/{id}`
- `DELETE /api/exp/study/{id}`
- `GET /api/record/batch`
- `GET /api/record/batch/{batchId}`
- `POST /api/record/submit/{batchId}`
- `POST /api/record/cancel/{batchId}`
- `GET /api/change/list`
- `POST /api/change`
- `GET /api/contact/list`
- `GET /api/contact/{id}`
- `GET /api/dict/{type}`
- `GET /api/ai/profile-report`
- `POST /api/ai/polish`
- `POST /api/ai/assistant`

## AI 功能

当前 AI 模块已接入 DeepSeek，前端调用本项目后端 `/api/ai/*`，后端再调用 DeepSeek API，API Key 不会暴露到浏览器。

已实现能力：

- 档案完整度评分：根据基础信息、照片、工作经历、学习经历、审批记录生成 0-100 分。
- 风险识别：自动指出缺失字段、空经历、驳回记录等影响审核的问题。
- 填报建议：给出下一步完善建议。
- 文本润色：将变更说明、驳回说明等文本转换为更正式的书面表达。
- 业务问答：根据用户问题返回操作建议，例如驳回处理、照片上传、提交审核。

AI 配置入口：

```yaml
ai:
  provider: deepseek
  api-key: ${DEEPSEEK_API_KEY:}
  base-url: https://api.deepseek.com
  model: deepseek-v4-flash
```

没有配置 `DEEPSEEK_API_KEY` 时，AI 接口会提示 Key 未配置；配置后会真实调用 DeepSeek。

## 企业级扩展点

项目已经按较清晰的企业应用结构组织：

- 统一响应：所有接口返回 `code/msg/data`。
- 统一异常：参数校验、业务错误、系统异常集中处理。
- JWT 鉴权：除登录和静态上传资源外，接口统一校验 `token`。
- 分层结构：`controller / service / mapper / entity / dto / config / util`。
- 分页规范：列表接口统一返回 `total + list`。
- 可替换上传：当前本地上传可运行，预留 OSS 配置入口。
- 可替换 AI：当前本地规则引擎可运行，预留大模型服务接入点。
- H5 响应式：手机端底部 Tab，PC 端左侧导航，浏览器可原生缩放，页面内也提供缩放按钮。
- 公网部署：提供 Docker Compose、Nginx 反向代理和独立 MySQL 编排，部署到云服务器后所有人可通过公网 IP/域名访问。
- 企业工作台：首页聚合公告、开放批次、审核状态、驳回数量、档案评分和 AI 建议。

## 所有人访问/公网部署

本机 `localhost` 只能自己访问，局域网 IP 只能同一个网络的人访问。要让所有人都能打开，需要部署到公网服务器。

项目已提供企业部署文件：

```text
docker-compose.yml
backend/Dockerfile
frontend/Dockerfile
frontend/nginx.conf
部署说明.md
```

在服务器项目根目录执行：

```bash
docker compose up -d --build
```

部署后访问：

```text
http://服务器公网IP/
```

如果绑定域名并配置 HTTPS，则访问：

```text
https://你的域名/
```

## Navicat 初始化

1. 在 Navicat 连接本机 MySQL。
2. 打开并执行 `backend/src/main/resources/schema.sql`。
3. 执行完成后确认存在数据库 `counselor_manage`。
4. 启动后端时使用默认配置即可连接 MySQL。

## 上传说明

项目保留了 OSS 配置项。当前为了本地可直接运行，上传接口默认将图片保存到后端 `uploads` 目录，并返回 `/api/upload/local/{fileName}`。

如果要接入阿里云 OSS，可以在 `application.yml` 中配置 `oss.*`，再替换 `UploadController` 中的 `saveLocal` 为 OSS 上传逻辑。
