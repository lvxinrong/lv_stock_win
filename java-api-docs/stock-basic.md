# Stock Basic API

## 基础信息

- 服务名称：java-analysis
- 基础路径：`http://localhost:8080`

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

## 1. 全量列表

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/stock-basic/list` |
| 用途 | 获取全部股票基础信息 |
| 调用页面 | 股票列表页、筛选页 |

### 请求参数

无

### 响应字段

| 字段 | 类型 | 可空 | 说明 |
|------|------|------|------|
| tsCode | string | 否 | TS代码（主键） |
| symbol | string | 是 | 股票代码 |
| name | string | 是 | 股票名称 |
| area | string | 是 | 所在地域 |
| industry | string | 是 | 所属行业 |
| cnspell | string | 是 | 拼音缩写 |
| market | string | 是 | 市场类型（主板/创业板/科创板等） |
| listDate | string | 是 | 上市日期 (yyyyMMdd) |
| actName | string | 是 | 实控人名称 |
| actEntType | string | 是 | 实控人企业性质 |

### 示例响应

```json
{
  "code": 0,
  "data": [
    {
      "tsCode": "000001.SZ",
      "symbol": "000001",
      "name": "平安银行",
      "area": "深圳",
      "industry": "银行",
      "cnspell": "payh",
      "market": "主板",
      "listDate": "19910403",
      "actName": "",
      "actEntType": ""
    }
  ],
  "total": 1
}
```

---

## 2. 按代码查询

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/stock-basic/{tsCode}` |
| 用途 | 查询单只股票的基础信息 |
| 调用页面 | 股票详情页 |

### 路径参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| tsCode | string | 是 | TS代码，如 `000001.SZ` |

### 响应字段

同 [全量列表](#1-全量列表)。

### 示例请求

```
GET /api/stock-basic/000001.SZ
```

### 示例响应

```json
{
  "code": 0,
  "data": {
    "tsCode": "000001.SZ",
    "symbol": "000001",
    "name": "平安银行",
    "area": "深圳",
    "industry": "银行",
    "cnspell": "payh",
    "market": "主板",
    "listDate": "19910403",
    "actName": "",
    "actEntType": ""
  }
}
```

---

## 3. 关键词搜索

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/stock-basic/search` |
| 用途 | 根据名称或代码模糊搜索 |
| 调用页面 | 顶部搜索栏、股票选择器 |

### 请求参数

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| keyword | string | 是 | - | 搜索关键词，匹配股票名称或TS代码 |

### 响应字段

同 [全量列表](#1-全量列表)。

### 示例请求

```
GET /api/stock-basic/search?keyword=平安
```

### 示例响应

```json
{
  "code": 0,
  "data": [
    {
      "tsCode": "000001.SZ",
      "symbol": "000001",
      "name": "平安银行",
      "area": "深圳",
      "industry": "银行",
      "cnspell": "payh",
      "market": "主板",
      "listDate": "19910403",
      "actName": "",
      "actEntType": ""
    }
  ],
  "total": 1
}
```

---

## 4. 按行业筛选

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/stock-basic/industry` |
| 用途 | 查询指定行业的所有股票 |
| 调用页面 | 行业板块页、行业分析页 |

### 请求参数

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| industry | string | 是 | - | 行业名称，精确匹配 |

### 响应字段

同 [全量列表](#1-全量列表)。

### 示例请求

```
GET /api/stock-basic/industry?industry=银行
```

### 示例响应

```json
{
  "code": 0,
  "data": [
    {
      "tsCode": "000001.SZ",
      "symbol": "000001",
      "name": "平安银行",
      "area": "深圳",
      "industry": "银行",
      "cnspell": "payh",
      "market": "主板",
      "listDate": "19910403",
      "actName": "",
      "actEntType": ""
    }
  ],
  "total": 1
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
