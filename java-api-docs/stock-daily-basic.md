# StockDailyBasic API

## 基础信息

- 服务名称：java-analysis
- 基础路径：`http://localhost:8080`
- 数据来源：Tushare `daily_basic` API，增量同步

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

## 1. 按股票和日期查询

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/stock-daily-basic/{tsCode}/{tradeDate}` |
| 用途 | 查询某只股票某一天的每日指标 |
| 调用页面 | 股票指标详情页 |

### 路径参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| tsCode | string | 是 | TS代码，如 `000001.SZ` |
| tradeDate | string | 是 | 交易日期，格式 yyyyMMdd |

### 响应字段

| 字段 | 类型 | 可空 | 说明 |
|------|------|------|------|
| tsCode | string | 否 | TS代码 |
| tradeDate | string | 否 | 交易日期 (yyyyMMdd) |
| close | decimal | 是 | 当日收盘价 |
| turnoverRate | decimal | 是 | 换手率(%) |
| turnoverRateF | decimal | 是 | 换手率(自由流通股) |
| volumeRatio | decimal | 是 | 量比 |
| pe | decimal | 是 | 市盈率(总市值/净利润) |
| peTtm | decimal | 是 | 市盈率(TTM) |
| pb | decimal | 是 | 市净率(总市值/净资产) |
| ps | decimal | 是 | 市销率 |
| psTtm | decimal | 是 | 市销率(TTM) |
| dvRatio | decimal | 是 | 股息率(%) |
| dvTtm | decimal | 是 | 股息率(TTM) |
| totalShare | decimal | 是 | 总股本(万股) |
| floatShare | decimal | 是 | 流通股本(万股) |
| freeShare | decimal | 是 | 自由流通股本(万股) |
| totalMv | decimal | 是 | 总市值(万元) |
| circMv | decimal | 是 | 流通市值(万元) |

### 示例请求

```
GET /api/stock-daily-basic/000001.SZ/20240102
```

### 示例响应

```json
{
  "code": 0,
  "data": {
    "tsCode": "000001.SZ",
    "tradeDate": "20240102",
    "close": 9.58,
    "turnoverRate": 0.45,
    "turnoverRateF": 0.78,
    "volumeRatio": 0.92,
    "pe": 4.85,
    "peTtm": 4.92,
    "pb": 0.62,
    "ps": 0.95,
    "psTtm": 0.97,
    "dvRatio": 2.35,
    "dvTtm": 2.40,
    "totalShare": 1947200.00,
    "floatShare": 1947200.00,
    "freeShare": 1125000.00,
    "totalMv": 18650000.00,
    "circMv": 18650000.00
  }
}
```

---

## 2. 按股票查询全部指标

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/stock-daily-basic/ts-code/{tsCode}` |
| 用途 | 查询某只股票的全部历史每日指标（按日期倒序） |
| 调用页面 | 指标趋势图、历史估值分析 |

### 路径参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| tsCode | string | 是 | TS代码 |

### 响应字段

同 [按股票和日期查询](#1-按股票和日期查询)，`data` 为数组（按 trade_date 倒序）。

### 示例请求

```
GET /api/stock-daily-basic/ts-code/000001.SZ
```

---

## 3. 按交易日期查询

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/stock-daily-basic/trade-date/{tradeDate}` |
| 用途 | 查询某一天所有股票的每日指标 |
| 调用页面 | 全市场估值排名页 |

### 路径参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| tradeDate | string | 是 | 交易日期，格式 yyyyMMdd |

### 响应字段

同 [按股票和日期查询](#1-按股票和日期查询)，`data` 为数组（按 ts_code 排序）。

### 示例请求

```
GET /api/stock-daily-basic/trade-date/20240102
```

---

## 4. 按日期范围查询

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/stock-daily-basic/range` |
| 用途 | 查询某只股票在指定日期范围内的每日指标 |
| 调用页面 | 自定义周期估值走势图 |

### 请求参数

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| tsCode | string | 是 | - | TS代码 |
| startDate | string | 是 | - | 起始日期，格式 yyyyMMdd |
| endDate | string | 是 | - | 结束日期，格式 yyyyMMdd |

### 响应字段

同 [按股票和日期查询](#1-按股票和日期查询)，`data` 为数组（按 trade_date 升序）。

### 示例请求

```
GET /api/stock-daily-basic/range?tsCode=000001.SZ&startDate=20240101&endDate=20240131
```

---

## 5. 查询最新指标

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/stock-daily-basic/latest/{tsCode}` |
| 用途 | 查询某只股票的最新一条每日指标 |
| 调用页面 | 股票估值概览卡片 |

### 路径参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| tsCode | string | 是 | TS代码 |

### 响应字段

同 [按股票和日期查询](#1-按股票和日期查询)。

### 示例请求

```
GET /api/stock-daily-basic/latest/000001.SZ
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
