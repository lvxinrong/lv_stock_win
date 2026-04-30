# TradeCal API

## 基础信息

- 服务名称：java-analysis
- 基础路径：`http://localhost:8080`
- 数据来源：Tushare `trade_cal` API（SSE / SZSE），日期范围 2024-01 至 2026-12

### 统一响应结构

```json
{
  "code": 0,
  "data": ...,
  "total": 100
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| code | int | 0 成功，非 0 失败 |
| data | object / array | 响应数据 |
| total | int | 列表数据总数 |

---

## 1. 按交易所和日期查询

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/trade-cal/{exchange}/{calDate}` |
| 用途 | 查询指定交易所某一天的交易日历记录 |
| 调用页面 | 交易日详情页 |

### 路径参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| exchange | string | 是 | 交易所，SSE（上交所）/ SZSE（深交所） |
| calDate | string | 是 | 日历日期，格式 yyyyMMdd |

### 响应字段

| 字段 | 类型 | 可空 | 说明 |
|------|------|------|------|
| exchange | string | 否 | 交易所 |
| calDate | string | 否 | 日历日期 (yyyyMMdd) |
| isOpen | int | 是 | 是否交易，0 休市，1 交易 |
| pretradeDate | string | 是 | 上一个交易日 (yyyyMMdd) |

### 示例请求

```
GET /api/trade-cal/SSE/20240102
```

### 示例响应

```json
{
  "code": 0,
  "data": {
    "exchange": "SSE",
    "calDate": "20240102",
    "isOpen": 1,
    "pretradeDate": "20231229"
  }
}
```

---

## 2. 按交易所查询全部

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/trade-cal/exchange/{exchange}` |
| 用途 | 查询指定交易所的全部交易日历 |
| 调用页面 | 交易日历总览页 |

### 路径参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| exchange | string | 是 | 交易所，SSE / SZSE |

### 响应字段

同 [按交易所和日期查询](#1-按交易所和日期查询)，`data` 为数组。

### 示例请求

```
GET /api/trade-cal/exchange/SSE
```

### 示例响应

```json
{
  "code": 0,
  "data": [
    {
      "exchange": "SSE",
      "calDate": "20240101",
      "isOpen": 0,
      "pretradeDate": "20231229"
    }
  ],
  "total": 731
}
```

---

## 3. 按日期范围查询

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/trade-cal/range` |
| 用途 | 查询指定交易所和日期范围内的交易日历 |
| 调用页面 | 月份/季度日历视图 |

### 请求参数

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| exchange | string | 是 | - | 交易所，SSE / SZSE |
| startDate | string | 是 | - | 起始日期，格式 yyyyMMdd |
| endDate | string | 是 | - | 结束日期，格式 yyyyMMdd |

### 响应字段

同 [按交易所和日期查询](#1-按交易所和日期查询)，`data` 为数组。

### 示例请求

```
GET /api/trade-cal/range?exchange=SSE&startDate=20240101&endDate=20240131
```

### 示例响应

```json
{
  "code": 0,
  "data": [
    {
      "exchange": "SSE",
      "calDate": "20240101",
      "isOpen": 0,
      "pretradeDate": "20231229"
    },
    {
      "exchange": "SSE",
      "calDate": "20240102",
      "isOpen": 1,
      "pretradeDate": "20231229"
    }
  ],
  "total": 31
}
```

---

## 4. 查询交易日

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/trade-cal/open-days` |
| 用途 | 查询指定范围内仅交易日（is_open=1）的记录 |
| 调用页面 | 选股日期选择器、回测日期配置 |

### 请求参数

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| exchange | string | 是 | - | 交易所，SSE / SZSE |
| startDate | string | 是 | - | 起始日期，格式 yyyyMMdd |
| endDate | string | 是 | - | 结束日期，格式 yyyyMMdd |

### 响应字段

同 [按交易所和日期查询](#1-按交易所和日期查询)，`data` 为数组（仅含 isOpen=1 的记录）。

### 示例请求

```
GET /api/trade-cal/open-days?exchange=SSE&startDate=20240101&endDate=20240131
```

### 示例响应

```json
{
  "code": 0,
  "data": [
    {
      "exchange": "SSE",
      "calDate": "20240102",
      "isOpen": 1,
      "pretradeDate": "20231229"
    },
    {
      "exchange": "SSE",
      "calDate": "20240103",
      "isOpen": 1,
      "pretradeDate": "20240102"
    }
  ],
  "total": 22
}
```

---

## 5. 按月查询

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/trade-cal/month` |
| 用途 | 查询指定交易所某个月的全部日历记录 |
| 调用页面 | 月度交易日历视图 |

### 请求参数

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| exchange | string | 是 | - | 交易所，SSE / SZSE |
| month | string | 是 | - | 月份前缀，格式 yyyyMM |

### 响应字段

同 [按交易所和日期查询](#1-按交易所和日期查询)，`data` 为数组。

### 示例请求

```
GET /api/trade-cal/month?exchange=SSE&month=202401
```

### 示例响应

```json
{
  "code": 0,
  "data": [
    {
      "exchange": "SSE",
      "calDate": "20240101",
      "isOpen": 0,
      "pretradeDate": "20231229"
    }
  ],
  "total": 31
}
```

---

## 错误响应

### 统一错误格式

```json
{
  "code": -1,
  "message": "错误描述"
}
```

| HTTP 状态码 | 说明 |
|-------------|------|
| 400 | 请求参数错误 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

---

## 变更记录

| 日期 | 版本 | 变更内容 |
|------|------|----------|
| 2026-04-28 | v0.1 | 初始版本 |
