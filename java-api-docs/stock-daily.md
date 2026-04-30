# StockDaily API

## 基础信息

- 服务名称：java-analysis
- 基础路径：`http://localhost:8080`
- 数据来源：Tushare `daily` API，增量同步

### 统一响应结构

```json
{
  "code": 0,
  "data": ...,
  "total": 500,
  "pageNum": 1,
  "pageSize": 20,
  "pages": 25
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| code | int | 0 成功，非 0 失败 |
| data | object / array | 响应数据 |
| total | long | 总记录数 |
| pageNum | int | 当前页码（列表接口） |
| pageSize | int | 每页条数（列表接口） |
| pages | int | 总页数（列表接口） |

> 分页字段 `pageNum`、`pageSize`、`pages` 仅在启用分页的列表接口中返回，单条查询接口仅返回 `code`、`data`。

---

## 1. 按股票和日期查询

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/stock-daily/{tsCode}/{tradeDate}` |
| 用途 | 查询某只股票某一天的行情数据 |
| 调用页面 | 股票日K详情页 |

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
| open | decimal | 是 | 开盘价 |
| high | decimal | 是 | 最高价 |
| low | decimal | 是 | 最低价 |
| close | decimal | 是 | 收盘价 |
| preClose | decimal | 是 | 昨收价 |
| change | decimal | 是 | 涨跌额 |
| pctChg | decimal | 是 | 涨跌幅(%) |
| vol | decimal | 是 | 成交量(手) |
| amount | decimal | 是 | 成交额(千元) |

### 示例请求

```
GET /api/stock-daily/000001.SZ/20240102
```

### 示例响应

```json
{
  "code": 0,
  "data": {
    "tsCode": "000001.SZ",
    "tradeDate": "20240102",
    "open": 9.50,
    "high": 9.62,
    "low": 9.45,
    "close": 9.58,
    "preClose": 9.52,
    "change": 0.06,
    "pctChg": 0.63,
    "vol": 852300.00,
    "amount": 8123456.78
  }
}
```

---

## 2. 按股票查询全部行情（分页）

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/stock-daily/ts-code/{tsCode}` |
| 用途 | 分页查询某只股票的全部历史行情（按日期倒序） |
| 调用页面 | 股票日K线图、历史行情表 |
| 分页 | 支持 |

### 路径参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| tsCode | string | 是 | TS代码 |

### 请求参数

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| pageNum | int | 否 | 1 | 页码 |
| pageSize | int | 否 | 20 | 每页条数 |

### 示例请求

```
GET /api/stock-daily/ts-code/000001.SZ?pageNum=1&pageSize=20
```

### 示例响应

```json
{
  "code": 0,
  "data": [...],
  "total": 500,
  "pageNum": 1,
  "pageSize": 20,
  "pages": 25
}
```

---

## 3. 按交易日期查询（分页）

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/stock-daily/trade-date/{tradeDate}` |
| 用途 | 分页查询某一天所有股票的行情数据 |
| 调用页面 | 全市场行情概览页 |
| 分页 | 支持 |

### 路径参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| tradeDate | string | 是 | 交易日期，格式 yyyyMMdd |

### 请求参数

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| pageNum | int | 否 | 1 | 页码 |
| pageSize | int | 否 | 5000 | 每页条数（数据量大，默认较大） |

### 示例请求

```
GET /api/stock-daily/trade-date/20240102?pageNum=1&pageSize=100
```

---

## 4. 按日期范围查询（分页）

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/stock-daily/range` |
| 用途 | 分页查询某只股票在指定日期范围内的行情数据 |
| 调用页面 | 自定义周期K线图、回测数据查询 |
| 分页 | 支持 |

### 请求参数

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| tsCode | string | 是 | - | TS代码 |
| startDate | string | 是 | - | 起始日期，格式 yyyyMMdd |
| endDate | string | 是 | - | 结束日期，格式 yyyyMMdd |
| pageNum | int | 否 | 1 | 页码 |
| pageSize | int | 否 | 20 | 每页条数 |

### 示例请求

```
GET /api/stock-daily/range?tsCode=000001.SZ&startDate=20240101&endDate=20240131&pageNum=1&pageSize=10
```

---

## 5. 查询最新行情

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/stock-daily/latest/{tsCode}` |
| 用途 | 查询某只股票的最新一条行情数据 |
| 调用页面 | 股票概览卡片、自选股实时预览 |

### 路径参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| tsCode | string | 是 | TS代码 |

### 示例请求

```
GET /api/stock-daily/latest/000001.SZ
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
| 2026-04-28 | v0.2 | 2/3/4 号接口接入 PageHelper 分页 |
| 2026-04-28 | v0.1 | 初始版本 |
