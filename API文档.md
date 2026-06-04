# Work Calendar API 接口文档

## 基本信息

- **Base URL**: `http://localhost:9901`
- **Content-Type**: `application/json` (除特殊说明外)
- **字符编码**: UTF-8

---

## 1. 月历查询接口

### 1.1 查询指定年月的日历

获取指定年月的完整日历信息，包含每天的工作日状态和节假日信息。

**接口地址**: `GET /api/calendar/{year}/{month}`

**路径参数**:
| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| year | int | 是 | 年份 | 2025 |
| month | int | 是 | 月份(1-12) | 1 |

**请求示例**:
```http
GET /api/calendar/2025/1
```

**响应示例**:
```json
[
  {
    "date": "2025-01-01",
    "dayOfMonth": 1,
    "dayOfWeek": "周三",
    "workday": false,
    "holidayName": "元旦"
  },
  {
    "date": "2025-01-02",
    "dayOfMonth": 2,
    "dayOfWeek": "周四",
    "workday": true,
    "holidayName": null
  },
  {
    "date": "2025-01-29",
    "dayOfMonth": 29,
    "dayOfWeek": "周三",
    "workday": false,
    "holidayName": "春节"
  }
]
```

**响应字段说明**:
| 字段 | 类型 | 说明 |
|------|------|------|
| date | string | 日期，格式 yyyy-MM-dd |
| dayOfMonth | int | 几号 |
| dayOfWeek | string | 星期几，如"周一" |
| workday | boolean | 是否工作日（已排除周末、节假日，并计入补班） |
| holidayName | string | 节假日名称，多个以逗号分隔；非节假日为 null |

---

## 2. 假期解析接口

### 2.1 解析假期通知并保存

根据国务院假期通知URL解析假期信息并保存到数据库。

**接口地址**: `POST /api/holiday/parse`

**请求参数**:
```json
{
  "url": "http://www.gov.cn/zhengce/content/202x-xx/content_xxxxxxx.htm",
  "year": 2025
}
```

**参数说明**:
| 字段 | 类型 | 必填 | 校验规则 | 说明 |
|------|------|------|----------|------|
| url | string | 是 | 不能为空 | 假期通知网址 |
| year | integer | 是 | 2000-2100 | 年份 |

**响应示例**:
```json
{
  "status": "SUCCESS",
  "message": "解析成功",
  "dayCount": 15,
  "days": [
    {
      "holidayName": "春节",
      "holidayDate": "2025-01-29",
      "isOffDay": true
    },
    {
      "holidayName": "春节",
      "holidayDate": "2025-01-26",
      "isOffDay": false
    }
  ]
}
```

**响应字段说明**:
| 字段 | 类型 | 说明 |
|------|------|------|
| status | string | 解析状态：SUCCESS/FAILED |
| message | string | 消息 |
| dayCount | integer | 解析到的假期数量 |
| days | array | 假期明细列表 |
| days[].holidayName | string | 节日名称 |
| days[].holidayDate | string | 日期(yyyy-MM-dd) |
| days[].isOffDay | boolean | 是否休息日（false表示补班） |

---

## 3. 节假日明细管理接口

### 3.1 根据ID查询

**接口地址**: `GET /api/holiday-day/{id}`

**路径参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | long | 是 | 节假日明细ID |

**请求示例**:
```http
GET /api/holiday-day/1
```

**响应示例**:
```json
{
  "id": 1,
  "year": 2025,
  "holidayName": "春节",
  "holidayDate": "2025-01-29",
  "isOffDay": true,
  "sourceUrl": "http://www.gov.cn/zhengce/example",
  "gmtCreate": "2025-01-01T10:00:00",
  "gmtModified": "2025-01-01T10:00:00"
}
```

---

### 3.2 根据年份查询

**接口地址**: `GET /api/holiday-day/year/{year}`

**路径参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| year | integer | 是 | 年份 |

**请求示例**:
```http
GET /api/holiday-day/year/2025
```

**响应示例**:
```json
[
  {
    "id": 1,
    "year": 2025,
    "holidayName": "春节",
    "holidayDate": "2025-01-29",
    "isOffDay": true,
    "sourceUrl": "http://www.gov.cn/zhengce/example",
    "gmtCreate": "2025-01-01T10:00:00",
    "gmtModified": "2025-01-01T10:00:00"
  }
]
```

---

### 3.3 根据日期范围查询

**接口地址**: `GET /api/holiday-day/range`

**查询参数**:
| 参数 | 类型 | 必填 | 格式 | 说明 |
|------|------|------|------|------|
| startDate | string | 是 | yyyy-MM-dd | 开始日期 |
| endDate | string | 是 | yyyy-MM-dd | 结束日期 |

**请求示例**:
```http
GET /api/holiday-day/range?startDate=2025-01-01&endDate=2025-12-31
```

**响应**: 返回数组，格式同3.1

---

### 3.4 查询所有

**接口地址**: `GET /api/holiday-day/list`

**请求示例**:
```http
GET /api/holiday-day/list
```

**响应**: 返回数组，格式同3.1

---

### 3.5 新增节假日

**接口地址**: `POST /api/holiday-day`

**请求参数**:
```json
{
  "year": 2025,
  "holidayName": "春节",
  "holidayDate": "2025-01-29",
  "isOffDay": true,
  "sourceUrl": "http://www.gov.cn/zhengce/example"
}
```

**参数说明**:
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| year | integer | 是 | 年份 |
| holidayName | string | 是 | 节日名称 |
| holidayDate | string | 是 | 日期(yyyy-MM-dd) |
| isOffDay | boolean | 是 | 是否休息日（false表示补班） |
| sourceUrl | string | 否 | 来源URL |

**响应示例**:
```json
1
```
> 返回新增记录的ID

---

### 3.6 更新节假日

**接口地址**: `PUT /api/holiday-day`

**请求参数**:
```json
{
  "id": 1,
  "year": 2025,
  "holidayName": "春节",
  "holidayDate": "2025-01-29",
  "isOffDay": true,
  "sourceUrl": "http://www.gov.cn/zhengce/example"
}
```

**参数说明**: 必须包含id字段，其他字段同3.5

**响应示例**:
```json
true
```
> 返回是否更新成功

---

### 3.7 删除节假日

**接口地址**: `DELETE /api/holiday-day/{id}`

**路径参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | long | 是 | 节假日明细ID |

**请求示例**:
```http
DELETE /api/holiday-day/1
```

**响应示例**:
```json
true
```

---

### 3.8 批量删除节假日

**接口地址**: `DELETE /api/holiday-day/batch`

**请求参数**:
```json
[1, 2, 3, 4, 5]
```

**响应示例**:
```json
true
```

---

### 3.9 删除指定年份的所有节假日

**接口地址**: `DELETE /api/holiday-day/year/{year}`

**路径参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| year | integer | 是 | 年份 |

**请求示例**:
```http
DELETE /api/holiday-day/year/2025
```

**响应示例**:
```json
1
```
> 返回删除的记录数

---

### 3.10 下载导入模板

下载带示例数据的Excel导入模板。

**接口地址**: `GET /api/holiday-day/template`

**请求示例**:
```http
GET /api/holiday-day/template
```

**响应**: 直接下载Excel文件（节假日明细导入模板.xlsx）

**模板格式**:
| 年份 | 节日名称 | 日期 | 是否休息日 | 来源URL |
|------|---------|------|-----------|---------|
| 2025 | 春节 | 2025-01-29 | 是 | http://www.gov.cn/zhengce/example |

**字段说明**:
- **年份**: 整数，如2025
- **节日名称**: 文本，如"春节"
- **日期**: 日期格式 yyyy-MM-dd
- **是否休息日**: 支持"是/否"或"1/0"或"true/false"
- **来源URL**: 选填

---

### 3.11 批量导入节假日

从Excel文件批量导入节假日数据。

**接口地址**: `POST /api/holiday-day/import`

**Content-Type**: `multipart/form-data`

**请求参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| file | file | 是 | Excel文件(.xlsx) |

**请求示例**:
```http
POST /api/holiday-day/import
Content-Type: multipart/form-data

------WebKitFormBoundary
Content-Disposition: form-data; name="file"; filename="holidays.xlsx"
Content-Type: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet

[文件二进制数据]
------WebKitFormBoundary--
```

**JavaScript 示例**:
```javascript
const formData = new FormData();
formData.append('file', fileInput.files[0]);

fetch('/api/holiday-day/import', {
  method: 'POST',
  body: formData
})
.then(response => response.json())
.then(data => console.log(data));
```

**响应示例**:
```json
{
  "successCount": 15,
  "failCount": 2,
  "errors": [
    "第3行：年份不能为空",
    "第5行：是否休息日格式错误，应为：是/否 或 1/0"
  ]
}
```

**响应字段说明**:
| 字段 | 类型 | 说明 |
|------|------|------|
| successCount | integer | 成功导入的记录数 |
| failCount | integer | 失败的记录数 |
| errors | array | 错误信息列表，包含行号和错误原因 |

---

## 数据模型

### HolidayDay（节假日明细）
```json
{
  "id": 1,
  "year": 2025,
  "holidayName": "春节",
  "holidayDate": "2025-01-29",
  "isOffDay": true,
  "sourceUrl": "http://www.gov.cn/zhengce/example",
  "gmtCreate": "2025-01-01T10:00:00",
  "gmtModified": "2025-01-01T10:00:00"
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| id | long | 主键ID |
| year | integer | 年份（冗余字段，便于按年查询） |
| holidayName | string | 节日名称 |
| holidayDate | string | 日期(yyyy-MM-dd) |
| isOffDay | boolean | 是否休息日（true=休息日，false=补班） |
| sourceUrl | string | 来源公文URL |
| gmtCreate | string | 创建时间 |
| gmtModified | string | 修改时间 |

---

## 错误码说明

| HTTP状态码 | 说明 |
|-----------|------|
| 200 | 请求成功 |
| 400 | 请求参数错误 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

---

## 注意事项

1. **日期格式**: 所有日期字段统一使用 `yyyy-MM-dd` 格式
2. **时间格式**: 时间戳字段使用 ISO 8601 格式
3. **布尔值**: isOffDay 字段：
   - `true` 表示休息日
   - `false` 表示补班（调休）
4. **Excel导入**:
   - 支持 `.xlsx` 格式
   - 每行独立校验，失败不影响其他行
   - 采用事务处理，全部成功才提交
   - 返回详细的错误信息（包含行号和错误原因）
5. **工作日判断逻辑**:
   - 有 `holiday_day` 记录：根据 `isOffDay` 字段判断
   - 无记录：周一到周五为工作日，周六周日为休息日

---

## 联系方式

如有问题，请联系开发团队。
