# LimitListThs API

## 基础信息

- 服务名称：java-analysis
- 基础路径：`http://localhost:8080`
- 数据来源：Tushare `limit_list_ths` API

### 统一响应结构

```json
{
  "code": 0,
  "data": ...,
  "total": 50,
  "pageNum": 1,
  "pageSize": 50,
  "pages": 2
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| code | int | 0 成功，非 0 失败 |
| data | object / array | 响应数据 |
| total | long | 总记录数（列表接口） |
| pageNum | int | 当前页码（列表接口） |
| pageSize | int | 每页条数（列表接口） |
| pages | int | 总页数（列表接口） |

---

## 1. 按交易日期和股票查询

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/limit-list/{tradeDate}/{tsCode}` |
| 用途 | 查询某只股票在某一天的涨跌停记录 |
| 调用页面 | 涨停详情页 |

### 路径参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| tradeDate | string | 是 | 交易日期，格式 yyyyMMdd |
| tsCode | string | 是 | TS代码，如 `000001.SZ` |

### 响应字段

| 字段 | 类型 | 可空 | 说明 |
|------|------|------|------|
| tradeDate | string | 否 | 交易日期 (yyyyMMdd) |
| tsCode | string | 否 | TS代码 |
| name | string | 是 | 股票名称 |
| price | decimal | 是 | 涨停/跌停价 |
| pctChg | decimal | 是 | 涨跌幅(%) |
| openNum | decimal | 是 | 开板次数 |
| luDesc | string | 是 | 涨停原因 |
| limitType | string | 是 | 涨停池/跌停池 |
| tag | string | 是 | 涨停标签 |
| status | string | 是 | 涨停状态 |
| limitOrder | decimal | 是 | 封单量 |
| limitAmount | decimal | 是 | 封单金额 |
| turnoverRate | decimal | 是 | 换手率(%) |
| freeFloat | decimal | 是 | 流通市值 |
| luLimitOrder | decimal | 是 | Lu封单量 |
| limitUpSucRate | decimal | 是 | 涨停成功率 |
| turnover | decimal | 是 | 成交额 |
| marketType | string | 是 | 市场类型 |

### 示例请求

```
GET /api/limit-list/20240102/000001.SZ
```

### 示例响应

```json
{
  "code": 0,
  "data": {
    "tradeDate": "20240102",
    "tsCode": "000001.SZ",
    "name": "平安银行",
    "price": 10.54,
    "pctChg": 10.02,
    "openNum": 0,
    "luDesc": "银行板块拉升",
    "limitType": "涨停池",
    "tag": "首板涨停",
    "status": "封板",
    "limitOrder": 500000.00,
    "limitAmount": 5270000.00,
    "turnoverRate": 2.35,
    "freeFloat": 18650000.00,
    "luLimitOrder": 480000.00,
    "limitUpSucRate": 0.85,
    "turnover": 8123456.78,
    "marketType": "主板"
  }
}
```

---

## 2. 按交易日期查询全部涨跌停（分页）

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/limit-list/trade-date/{tradeDate}` |
| 用途 | 查询某一天的全部涨跌停记录（按涨跌幅倒序） |
| 调用页面 | 每日涨停板列表页 |
| 分页 | 支持 |

### 路径参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| tradeDate | string | 是 | 交易日期，格式 yyyyMMdd |

### 请求参数

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| pageNum | int | 否 | 1 | 页码 |
| pageSize | int | 否 | 50 | 每页条数 |

### 示例请求

```
GET /api/limit-list/trade-date/20240102?pageNum=1&pageSize=50
```

### 示例响应

```json
{
  "code": 0,
  "data": [...],
  "total": 85,
  "pageNum": 1,
  "pageSize": 50,
  "pages": 2
}
```

---

## 3. 按股票查询历史涨跌停（分页）

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/limit-list/ts-code/{tsCode}` |
| 用途 | 查询某只股票的历史涨跌停记录（按日期倒序） |
| 调用页面 | 个股涨停历史页 |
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
GET /api/limit-list/ts-code/000001.SZ?pageNum=1&pageSize=20
```

---

## 4. 按类型筛选（涨停池/跌停池）（分页）

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/limit-list/limit-type` |
| 用途 | 查询某一天指定类型的涨跌停记录 |
| 调用页面 | 涨停/跌停分类筛选页 |
| 分页 | 支持 |

### 请求参数

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| tradeDate | string | 是 | - | 交易日期，格式 yyyyMMdd |
| limitType | string | 是 | - | 类型：`涨停池` / `跌停池` |
| pageNum | int | 否 | 1 | 页码 |
| pageSize | int | 否 | 50 | 每页条数 |

### 示例请求

```
GET /api/limit-list/limit-type?tradeDate=20240102&limitType=涨停池&pageNum=1&pageSize=50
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
