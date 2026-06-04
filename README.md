# Work Calendar - 中国法定节假日数据管理系统

[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.18-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Vue](https://img.shields.io/badge/Vue-3.x-brightgreen.svg)](https://vuejs.org/)

一个用于自动抓取和管理中国法定节假日数据的 Web 应用，包含后端 API 服务和前端管理界面。

## 📖 项目介绍

本系统基于国务院发布的节假日通知，自动抓取并管理中国法定节假日和调休数据，提供：

- **月历查询** - 按年月查询工作日历，区分工作日、休息日和节假日
- **假期解析** - 输入国务院假期通知 URL，自动解析假期安排
- **节假日管理** - 对节假日数据进行增删改查、批量导入导出

## 🛠 技术栈

### 后端
- Spring Boot 2.7.18
- Spring Cloud 2021.0.5
- MyBatis-Plus 3.5.3
- MySQL 8.0
- Jsoup（HTML 解析）
- EasyExcel（Excel 处理）
- Nacos（配置中心，可选）

### 前端
- Vue 3 + TypeScript
- Vite 8.x
- Element Plus（UI 组件库）
- Axios（HTTP 客户端）
- Vue Router + Pinia
- SheetJS（Excel 处理）

## 📋 环境要求

### 后端环境
- **JDK**: 1.8 或更高版本
- **Maven**: 3.6+ 
- **MySQL**: 8.0+
- **Nacos**（可选）: 如不使用 Nacos，需修改配置文件

### 前端环境
- **Node.js**: 16.x 或更高版本
- **npm**: 8.x 或更高版本

## 🚀 快速开始

### 1. 克隆项目

```bash
git clone <repository-url>
cd work-calendar
```

### 2. 后端启动

#### 2.1 数据库初始化

```bash
# 登录 MySQL
mysql -u root -p

# 执行初始化脚本
source work-calendar-app/src/main/resources/db/migration/V1__init_schema.sql
```

或手动创建数据库 `work-calendar` 并执行脚本中的建表语句。

#### 2.2 修改配置

编辑 `work-calendar-app/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/work-calendar?useUnicode=true&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
    driver-class-name: com.mysql.cj.jdbc.Driver

server:
  port: 9901

holiday:
  cron: "0 0 3 * * ?"           # 每天凌晨3点自动抓取
  fetch-on-startup: true        # 启动时是否抓取
```

**如果不使用 Nacos**，删除或注释掉 `bootstrap.yml` 中的 Nacos 配置。

#### 2.3 编译和启动

```bash
# 在项目根目录执行
mvn clean package -DskipTests

# 启动后端服务
java -jar work-calendar-app/target/work-calendar-app-1.0.0-SNAPSHOT.jar

# 或使用 Maven 直接运行
cd work-calendar-app
mvn spring-boot:run
```

启动成功后，后端服务运行在 `http://localhost:9901`

### 3. 前端启动

#### 3.1 安装依赖

```bash
cd work-calendar-frontend
npm install
```

#### 3.2 配置后端地址

编辑 `.env.development`：

```bash
VITE_API_BASE_URL=http://localhost:9901
```

#### 3.3 启动开发服务器

```bash
npm run dev
```

访问 `http://localhost:5173` 即可使用前端界面。

#### 3.4 构建生产版本

```bash
# 构建
npm run build

# 预览构建结果
npm run preview
```

构建产物位于 `dist/` 目录，可部署到 Nginx 等静态服务器。

## 📁 项目结构

```
work-calendar/
├── work-calendar-app/           # 应用启动模块
│   ├── src/main/java/           # Java 源码
│   ├── src/main/resources/      # 配置文件
│   │   ├── application.yml      # 应用配置
│   │   ├── bootstrap.yml        # Nacos 配置
│   │   └── db/migration/        # 数据库初始化脚本
│   └── pom.xml
├── work-calendar-core/          # 核心业务模块
├── work-calendar-infrastructure/# 基础设施模块
├── work-calendar-common/        # 公共模块
├── work-calendar-frontend/      # Vue3 前端项目
│   ├── src/
│   │   ├── api/                 # API 接口定义
│   │   ├── components/          # 可复用组件
│   │   ├── composables/         # 组合式函数
│   │   ├── views/               # 页面组件
│   │   ├── router/              # 路由配置
│   │   ├── types/               # TypeScript 类型定义
│   │   ├── utils/               # 工具函数
│   │   └── main.ts              # 应用入口
│   ├── .env.development         # 开发环境配置
│   ├── .env.production          # 生产环境配置
│   └── package.json
├── logs/                        # 日志目录
├── API文档.md                   # API 接口文档
├── pom.xml                      # Maven 父项目配置
└── README.md                    # 项目说明文档
```

## 🔗 API 文档

详见项目根目录下的 [API文档.md](./API文档.md)

### 主要接口

**月历查询**
- `GET /api/calendar/{year}/{month}` - 查询指定年月的工作日历

**假期解析**
- `POST /api/holiday/parse` - 解析国务院假期通知 URL

**节假日管理**
- `GET /api/holiday-day/list` - 查询所有节假日
- `GET /api/holiday-day/year/{year}` - 按年份查询
- `GET /api/holiday-day/range` - 按日期范围查询
- `POST /api/holiday-day` - 新增节假日
- `PUT /api/holiday-day` - 更新节假日
- `DELETE /api/holiday-day/{id}` - 删除节假日
- `DELETE /api/holiday-day/batch` - 批量删除
- `DELETE /api/holiday-day/year/{year}` - 按年份删除
- `GET /api/holiday-day/template` - 下载导入模板
- `POST /api/holiday-day/import` - 导入 Excel
- `GET /api/holiday-day/export` - 导出 Excel

## 💡 核心功能

### 1. 自动抓取
- 支持定时任务自动抓取国务院节假日通知
- 可配置抓取时间（默认每天凌晨3点）
- 支持启动时立即抓取

### 2. 月历查询
- 按年月查询完整日历
- 自动标识工作日、休息日、法定节假日
- 显示节假日名称和补班标识

### 3. 假期解析
- 输入国务院公文 URL
- 自动解析假期安排
- 支持历史数据查询

### 4. 节假日管理
- 完整的 CRUD 操作
- 支持按年份、日期范围筛选
- 批量导入导出（Excel）
- 按年份批量删除

## 🗄️ 数据库表结构

系统包含 4 张核心表：

- **holiday_year** - 年度节假日抓取状态
- **paper_url** - 国务院公文 URL 记录
- **holiday_day** - 节假日明细数据
- **fetch_log** - 数据抓取日志

详细表结构见 `work-calendar-app/src/main/resources/db/migration/V1__init_schema.sql`

## 🔧 配置说明

### 后端配置

**application.yml**
```yaml
server:
  port: 9901                      # 服务端口

spring:
  datasource:
    url: jdbc:mysql://...         # 数据库连接
    username: root                # 数据库用户名
    password: xxx                 # 数据库密码

holiday:
  cron: "0 0 3 * * ?"             # 定时任务 Cron 表达式
  fetch-on-startup: true          # 启动时是否立即抓取
```

### 前端配置

**.env.development**
```bash
VITE_API_BASE_URL=http://localhost:9901
```

**.env.production**
```bash
VITE_API_BASE_URL=https://your-production-domain.com
```

## ❓ 常见问题

### 后端连接失败
1. 检查 MySQL 服务是否启动
2. 检查数据库名称和连接信息是否正确
3. 检查数据库用户权限

### 前端无法访问后端
1. 确认后端服务已启动（`http://localhost:9901`）
2. 检查 `.env.development` 中的 `VITE_API_BASE_URL` 配置
3. 检查是否存在跨域问题

### Nacos 连接失败
如果不使用 Nacos，删除或注释 `bootstrap.yml` 中的 Nacos 配置：

```yaml
# spring:
#   cloud:
#     nacos:
#       ...
```

并在 `application.yml` 中添加：

```yaml
spring:
  cloud:
    nacos:
      config:
        import-check:
          enabled: false
```

### 构建失败
- 后端：检查 JDK 版本是否为 1.8+，Maven 版本是否为 3.6+
- 前端：检查 Node.js 版本是否为 16.x+，尝试删除 `node_modules` 重新安装

## 📝 开发指南

### 后端开发
- 遵循分层架构：Controller → Service → Repository
- 使用 MyBatis-Plus 进行数据库操作
- 统一异常处理和返回格式

### 前端开发
- 使用 Composition API 编写组件
- 业务逻辑抽取到 `composables/` 目录
- 使用 TypeScript 保证类型安全
- 统一通过 `utils/http.ts` 处理 API 请求

## 📄 License

[MIT License](LICENSE)

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

## 📧 联系方式

如有问题或建议，请提交 Issue。
