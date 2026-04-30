# IndexBasic API

## 基础信息

- 服务名称：java-analysis
- 基础路径：`http://localhost:8080`
- 数据来源：Tushare `index_basic` API（SSE / SZSE / MSCI / CSI / CICC / SW）

### 统一响应结构

```json
{
  "code": 0,
  "data": ...,
  "total": 200,
  "pageNum": 1,
  "pageSize": 50,
  "pages": 4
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

## 1. 全量列表（分页）

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/index-basic/list` |
| 用途 | 获取全部指数基础信息 |
| 调用页面 | 指数列表页 |
| 分页 | 支持 |

### 请求参数

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| pageNum | int | 否 | 1 | 页码 |
| pageSize | int | 否 | 50 | 每页条数 |

### 响应字段

| 字段 | 类型 | 可空 | 说明 |
|------|------|------|------|
| tsCode | string | 否 | TS代码（主键） |
| name | string | 是 | 指数名称 |
| market | string | 是 | 市场类型 |
| publisher | string | 是 | 发布方 |
| category | string | 是 | 指数类别 |
| baseDate | string | 是 | 基期 (yyyyMMdd) |
| basePoint | decimal | 是 | 基点点数 |
| listDate | string | 是 | 发布日期 (yyyyMMdd) |

### 示例响应

```json
{
  "code": 0,
  "data": [
    {
      "tsCode": "000001.SH",
      "name": "上证综指",
      "market": "SSE",
      "publisher": "中证指数有限公司",
      "category": "综合指数",
      "baseDate": "19901219",
      "basePoint": 100.0000,
      "listDate": "19910715"
    }
  ],
  "total": 1,
  "pageNum": 1,
  "pageSize": 50,
  "pages": 1
}
```

---

## 2. 按代码查询

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/index-basic/{tsCode}` |
| 用途 | 查询单个指数的基础信息 |
| 调用页面 | 指数详情页 |

### 路径参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| tsCode | string | 是 | TS代码，如 `000001.SH` |

### 响应字段

同 [全量列表](#1-全量列表分页)。

### 示例请求

```
GET /api/index-basic/000001.SH
```

---

## 3. 关键词搜索（分页）

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/index-basic/search` |
| 用途 | 根据名称或代码模糊搜索指数 |
| 调用页面 | 顶部搜索栏 |
| 分页 | 支持 |

### 请求参数

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| keyword | string | 是 | - | 搜索关键词 |
| pageNum | int | 否 | 1 | 页码 |
| pageSize | int | 否 | 20 | 每页条数 |

### 示例请求

```
GET /api/index-basic/search?keyword=上证
```

---

## 4. 按市场筛选（分页）

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/index-basic/market` |
| 用途 | 按市场类型筛选指数 |
| 调用页面 | 市场分类浏览页 |
| 分页 | 支持 |

### 请求参数

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| market | string | 是 | - | 市场类型：SSE / SZSE / MSCI / CSI / CICC / SW |
| pageNum | int | 否 | 1 | 页码 |
| pageSize | int | 否 | 50 | 每页条数 |

### 示例请求

```
GET /api/index-basic/market?market=SSE
```

---

## 5. 按类别筛选（分页）

### 接口信息

| 项目 | 说明 |
|------|------|
| 请求方法 | GET |
| 请求路径 | `/api/index-basic/category` |
| 用途 | 按指数类别筛选 |
| 调用页面 | 指数分类页 |
| 分页 | 支持 |

### 请求参数

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| category | string | 是 | - | 指数类别，如 综合指数、规模指数、行业指数 等 |
| pageNum | int | 否 | 1 | 页码 |
| pageSize | int | 否 | 50 | 每页条数 |

### 示例请求

```
GET /api/index-basic/category?category=规模指数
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
