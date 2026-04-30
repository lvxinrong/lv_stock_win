# IndexDaily API

## 基础信息

- 服务名称：java-analysis
- 基础路径：`http://localhost:8080`
- 数据来源：Tushare `index_daily` API，增量同步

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

## 1. 按指数和日期查询

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/index-daily/{tsCode}/{tradeDate}` |
| 用途 | 查询某只指数某一天的行情数据 |

### 路径参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| tsCode | string | 是 | TS代码，如 `000001.SH` |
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
GET /api/index-daily/000001.SH/20240102
```

### 示例响应

```json
{
  "code": 0,
  "data": {
    "tsCode": "000001.SH",
    "tradeDate": "20240102",
    "open": 2965.17,
    "high": 2976.42,
    "low": 2962.36,
    "close": 2974.93,
    "preClose": 2962.28,
    "change": 12.65,
    "pctChg": 0.43,
    "vol": 285630000.00,
    "amount": 34567890.12
  }
}
```

---

## 2. 按指数查询全部行情（分页）

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/index-daily/ts-code/{tsCode}` |
| 用途 | 分页查询某只指数的全部历史行情（按日期倒序） |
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
GET /api/index-daily/ts-code/000001.SH?pageNum=1&pageSize=20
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
| 请求路径 | `/api/index-daily/trade-date/{tradeDate}` |
| 用途 | 分页查询某一天所有指数的行情数据 |
| 分页 | 支持 |

### 路径参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| tradeDate | string | 是 | 交易日期，格式 yyyyMMdd |

### 请求参数

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| pageNum | int | 否 | 1 | 页码 |
| pageSize | int | 否 | 5000 | 每页条数 |

### 示例请求

```
GET /api/index-daily/trade-date/20240102?pageNum=1&pageSize=100
```

---

## 4. 按日期范围查询（分页）

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/index-daily/range` |
| 用途 | 分页查询某只指数在指定日期范围内的行情数据 |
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
GET /api/index-daily/range?tsCode=000001.SH&startDate=20240101&endDate=20240131&pageNum=1&pageSize=10
```

---

## 5. 查询最新行情

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/index-daily/latest/{tsCode}` |
| 用途 | 查询某只指数的最新一条行情数据 |

### 路径参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| tsCode | string | 是 | TS代码 |

### 示例请求

```
GET /api/index-daily/latest/000001.SH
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
| 2026-04-29 | v0.1 | 初始版本，提供 5 个查询接口 |
