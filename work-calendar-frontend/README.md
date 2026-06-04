# Work Calendar - 中国法定节假日数据管理系统

一个用于自动抓取和管理中国法定节假日数据的 Web 应用，包含后端 API 服务和前端管理界面。

## 项目介绍

本系统基于国务院发布的节假日通知，自动抓取并管理中国法定节假日和调休数据，提供：

- **月历查询** - 按年月查询工作日历，区分工作日、休息日和节假日
- **假期解析** - 输入国务院假期通知 URL，自动解析假期安排
- **节假日管理** - 对节假日数据进行增删改查、批量导入导出

## 技术栈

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

---

## 环境要求

### 后端环境
- **JDK**: 1.8 或更高版本
- **Maven**: 3.6+ 
- **MySQL**: 8.0+
- **Nacos**（可选）: 如不使用 Nacos，需修改配置文件

### 前端环境
- **Node.js**: 16.x 或更高版本
- **npm**: 8.x 或更高版本

---

## 快速开始

### 1. 后端启动

#### 1.1 数据库初始化

```bash
# 登录 MySQL
mysql -u root -p

# 执行初始化脚本
source work-calendar-app/src/main/resources/db/migration/V1__init_schema.sql
```

或手动创建数据库和表（见 `V1__init_schema.sql`）

#### 1.2 修改配置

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

#### 1.3 编译和启动

```bash
# 在项目根目录执行
cd work-calendar

# 编译打包
mvn clean package -DskipTests

# 启动后端服务
java -jar work-calendar-app/target/work-calendar-app-1.0.0-SNAPSHOT.jar

# 或使用 Maven 直接运行
cd work-calendar-app
mvn spring-boot:run
```

启动成功后，后端服务运行在 `http://localhost:9901`

### 2. 前端启动

#### 2.1 安装依赖

```bash
cd work-calendar-frontend
npm install
```

#### 2.2 配置后端地址

编辑 `.env.development`：

```bash
VITE_API_BASE_URL=http://localhost:9901
```

#### 2.3 启动开发服务器

```bash
npm run dev
```

访问 `http://localhost:5173` 即可使用前端界面

#### 2.4 构建生产版本

```bash
# 构建
npm run build

# 预览构建结果
npm run preview
```

构建产物位于 `dist/` 目录，可部署到 Nginx 等静态服务器。

---

## 前端项目结构

## 项目结构

```
src/
├── api/                 # API 接口定义
│   ├── calendar.ts      # 月历查询接口
│   ├── holiday.ts       # 假期解析接口
│   └── holiday-day.ts   # 节假日明细接口
├── assets/              # 静态资源
│   ├── styles/          # 全局样式
│   └── images/          # 图片资源
├── components/          # 可复用组件
│   ├── common/          # 通用组件
│   ├── calendar/        # 月历相关组件
│   ├── holiday/         # 假期解析相关组件
│   └── holiday-day/     # 节假日管理相关组件
├── composables/         # 组合式函数
│   ├── useCalendar.ts   # 月历逻辑
│   ├── useHolidayDay.ts # 节假日管理逻辑
│   └── useLoading.ts    # 加载状态管理
├── router/              # 路由配置
├── stores/              # Pinia 状态存储
├── types/               # TypeScript 类型定义
│   ├── calendar.ts      # 月历相关类型
│   ├── holiday.ts       # 假期解析相关类型
│   └── holiday-day.ts   # 节假日明细相关类型
├── utils/               # 工具函数
│   ├── http.ts          # Axios 实例配置
│   ├── date.ts          # 日期处理工具
│   ├── excel.ts         # Excel 处理工具
│   └── validator.ts     # 表单验证工具
├── views/               # 页面组件
│   ├── CalendarView.vue         # 月历查询页面
│   ├── HolidayParseView.vue     # 假期解析页面
│   └── HolidayDayView.vue       # 节假日管理页面
├── App.vue              # 根组件
└── main.ts              # 应用入口
```

## 环境变量

前端项目使用环境变量配置不同环境的后端地址：

- `.env.development` - 开发环境配置
- `.env.production` - 生产环境配置

### 配置项

```bash
# 后端 API 基础 URL
VITE_API_BASE_URL=http://localhost:9901
```

---

## 主要功能

### 1. 月历查询
- 支持按年月查询工作日历
- 区分工作日、休息日和节假日
- 显示节假日名称和补班标识

### 2. 假期解析
- 输入国务院假期通知 URL
- 自动解析假期数据
- 支持指定年份

### 3. 节假日管理
- 查询、新增、编辑、删除节假日明细
- 按年份或日期范围筛选
- 批量删除功能
- Excel 模板下载
- 数据批量导入导出

---

## 后端 API 接口

详见项目根目录下的 `API文档.md`

### 主要接口

**月历查询**
- `GET /api/calendar/{year}/{month}` - 查询月历

**假期解析**
- `POST /api/holiday/parse` - 解析假期

**节假日管理**
- `GET /api/holiday-day/list` - 查询节假日列表
- `GET /api/holiday-day/year/{year}` - 按年份查询
- `GET /api/holiday-day/range` - 按日期范围查询
- `POST /api/holiday-day` - 新增节假日
- `PUT /api/holiday-day` - 更新节假日
- `DELETE /api/holiday-day/{id}` - 删除节假日
- `DELETE /api/holiday-day/batch` - 批量删除节假日
- `DELETE /api/holiday-day/year/{year}` - 按年份删除节假日
- `GET /api/holiday-day/template` - 下载导入模板
- `POST /api/holiday-day/import` - 导入节假日
- `GET /api/holiday-day/export` - 导出节假日

---

## 开发指南

### 路径别名

项目配置了 `@` 别名指向 `src` 目录：

```typescript
import { calendarApi } from '@/api/calendar'
import type { CalendarDay } from '@/types/calendar'
```

### HTTP 请求拦截

所有 API 调用通过 `src/utils/http.ts` 统一配置和拦截处理，包括：
- 自动添加 Base URL
- 统一错误处理和提示
- 请求/响应日志

### 代码规范

- 使用 TypeScript 保证类型安全
- 使用 Composition API 编写组件
- 将业务逻辑抽取到 `composables/` 目录
- 保持组件职责单一，便于复用和测试

---

## 常见问题

### 后端连接失败

检查：
1. 后端服务是否正常启动（`http://localhost:9901`）
2. `.env.development` 中的 `VITE_API_BASE_URL` 是否正确
3. 是否存在跨域问题（开发环境 Vite 已配置代理）

### 数据库连接失败

检查：
1. MySQL 服务是否启动
2. 数据库 `work-calendar` 是否已创建
3. `application.yml` 中的数据库连接信息是否正确
4. MySQL 用户是否有足够权限

### 构建失败

尝试：
1. 删除 `node_modules` 和 `package-lock.json`，重新安装依赖
2. 检查 Node.js 版本是否满足要求（16.x+）
3. 清除构建缓存：`npm run build -- --force`

---
