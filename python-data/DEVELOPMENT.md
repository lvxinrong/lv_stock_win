# Python Data 开发文档

本文档记录项目结构、公共工具、数据模型及采集任务的开发规范，便于后续扩展新接口。

---

## 1. 项目结构

```
python-data/                          ← 项目根目录
├── src/
│   └── python_data/                  ← 代码包（src 布局）
│       ├── __init__.py
│       ├── config.py                 ← 配置管理（环境变量 / .env）
│       ├── models.py                 ← SQLAlchemy 数据模型
│       ├── tasks/                    ← 采集任务模块
│       │   ├── __init__.py
│       │   ├── index_basic_task.py   ← 指数基础信息
│       │   ├── limit_list_ths_task.py ← 涨停/跌停数据
│       │   ├── stock_basic_task.py   ← 股票基础信息
│       │   ├── stock_daily_basic_task.py ← 每日指标
│       │   ├── stock_daily_task.py   ← 日线行情
│       │   └── trade_cal_task.py     ← 交易日历
│       └── utils/                    ← 公共工具模块
│           ├── __init__.py
│           ├── db_utils.py           ← 建表语句导出
│           ├── mysql_client.py       ← MySQL 连接池封装
│           └── tushare_client.py     ← Tushare 客户端封装
├── main.py                           ← 入口脚本，串行执行所有任务
├── .env.example                      ← 环境变量模板
├── pyproject.toml                    ← uv 项目配置
└── README.md
```

---

## 2. 环境配置

复制模板并填写真实凭证：

```bash
cp .env.example .env
```

必需变量：

| 变量名 | 说明 |
|---|---|
| `TUSHARE_TOKEN` | Tushare Pro API Token |
| `MYSQL_HOST` | MySQL 主机地址 |
| `MYSQL_PORT` | MySQL 端口（默认 3306）|
| `MYSQL_USER` | MySQL 用户名 |
| `MYSQL_PASSWORD` | MySQL 密码 |
| `MYSQL_DATABASE` | 目标数据库名（默认 stock_data）|

配置读取由 `config.py` 统一管理，支持 `.env` 文件和环境变量。

---

## 3. 公共工具模块

### 3.1 Tushare 客户端 (`utils/tushare_client.py`)

单例封装 `ts.pro_api()`，提供带重试的通用查询方法。

```python
from python_data.utils.tushare_client import get_tushare_client

ts = get_tushare_client()

# 通用查询（自动重试 3 次）
df = ts.query("stock_basic", exchange="SSE", limit=10)

# 测试连通性
ok = ts.test_connection()
```

### 3.2 MySQL 客户端 (`utils/mysql_client.py`)

单例封装 SQLAlchemy Engine（含连接池），自动创建数据库（若不存在）。

```python
from python_data.utils.mysql_client import get_mysql_client

db = get_mysql_client()

# 执行 DDL / DML
db.execute("DELETE FROM stock_daily WHERE trade_date = :d", {"d": "20240101"})

# 查询并返回 DataFrame
df = db.read_sql("SELECT * FROM stock_basic WHERE industry = :ind", {"ind": "银行"})

# DataFrame 批量写入
db.to_sql(df, table_name="stock_daily", if_exists="append", index=False)

# 检查表是否存在
exists = db.table_exists("stock_daily")

# 测试连通性
ok = db.test_connection()
```

### 3.3 建表语句导出 (`utils/db_utils.py`)

根据 SQLAlchemy 模型自动生成 MySQL 方言建表语句，并同步到指定目录。

```python
from python_data.utils.db_utils import export_create_table_sql
from python_data.models import StockDaily

# 默认输出到 /Users/lv/lv_repo/lv_stock_win/mysql_table_file/{表名}.sql
path = export_create_table_sql(StockDaily)
```

---

## 4. 数据模型 (`models.py`)

所有模型继承自同一个 `Base = declarative_base()`，便于统一建表。

### 4.1 模型定义规范

```python
from sqlalchemy import Column, Integer, Numeric, PrimaryKeyConstraint, String
from sqlalchemy.orm import declarative_base

Base = declarative_base()

class NewTable(Base):
    """表中文说明."""

    __tablename__ = "new_table"

    col_a = Column(String(20), primary_key=True, comment="字段A说明")
    col_b = Column(String(8), comment="字段B说明")
    val_c = Column(Numeric(18, 4), comment="数值字段说明")

    # 如需联合主键
    # __table_args__ = (
    #     PrimaryKeyConstraint("col_a", "col_b", name="pk_new_table"),
    # )
```

### 4.2 类型选择建议

| 场景 | 推荐类型 |
|---|---|
| 代码/标识（TS代码、日期） | `String(20)` / `String(8)` |
| 股票名称、行业 | `String(50)` |
| 较长描述（涨停原因） | `String(200)` |
| 价格、金额、涨跌幅 | `Numeric(18, 4)` |
| 成交量（手） | `Numeric(18, 2)` 或 `Numeric(18, 0)` |
| 整数标记（0/1） | `Integer` |

### 4.3 现有模型清单

| 模型名 | 表名 | 主键 | 说明 |
|---|---|---|---|
| `StockBasic` | `stock_basic` | `ts_code` | 股票基础信息 |
| `TradeCal` | `trade_cal` | `(exchange, cal_date)` | 交易日历 |
| `StockDaily` | `stock_daily` | `(ts_code, trade_date)` | 日线行情 |
| `StockDailyBasic` | `stock_daily_basic` | `(ts_code, trade_date)` | 每日指标 |
| `LimitListThs` | `limit_list_ths` | `(trade_date, ts_code)` | 涨停/跌停数据 |
| `IndexBasic` | `index_basic` | `ts_code` | 指数基础信息 |

---

## 5. 采集任务开发指南

### 5.1 新增任务的步骤

以 `xxx_task.py` 为例，标准流程如下：

**Step 1: 在 `models.py` 中定义数据模型**

```python
class XXXData(Base):
    __tablename__ = "xxx_data"
    # ... 字段定义
```

**Step 2: 创建 `tasks/xxx_task.py`**

```python
"""XXX 数据采集任务."""

import time
from datetime import datetime

import pandas as pd
from tqdm import tqdm

from python_data.models import Base, XXXData
from python_data.utils.db_utils import export_create_table_sql
from python_data.utils.mysql_client import get_mysql_client
from python_data.utils.tushare_client import get_tushare_client


def sync_xxx_data() -> None:
    """同步 XXX 数据到本地数据库."""
    print("[xxx_data] 开始同步...")

    # 1. 建表并导出 SQL
    db = get_mysql_client()
    Base.metadata.create_all(db.engine)
    sql_path = export_create_table_sql(XXXData)
    print(f"[xxx_data] 表已就绪，建表语句: {sql_path}")

    # 2. 拉取数据（按接口特点选择全量或增量）
    ts = get_tushare_client()
    df = ts.query("xxx_api_name", param1="value1")

    if df.empty:
        print("[xxx_data] 无数据，跳过。")
        return

    # 3. 写入数据库
    db.to_sql(df, table_name=XXXData.__tablename__, if_exists="replace", index=False)
    print(f"[xxx_data] ✅ 成功写入 {len(df)} 条记录。")


if __name__ == "__main__":
    sync_xxx_data()
```

**Step 3: 在 `main.py` 中注册任务**

```python
from python_data.tasks.xxx_task import sync_xxx_data

def main():
    # ... 其他任务
    sync_xxx_data()
```

**Step 4: 运行验证**

```bash
uv run python -m python_data.tasks.xxx_task
# 或
uv run main.py
```

### 5.2 全量更新 vs 增量更新

| 模式 | 适用接口 | 写入方式 | 特点 |
|---|---|---|---|
| **全量更新** | `stock_basic`、`index_basic`、`trade_cal` | `if_exists="replace"` | 数据量小、需要清理已下架记录 |
| **增量更新** | `daily`、`daily_basic`、`limit_list_ths` | 逐日 `DELETE` + `append` | 数据量大、按交易日切片、支持中断重试 |

### 5.3 增量任务模板（逐日同步）

参考 `stock_daily_task.py`，核心逻辑：

```python
def _get_last_trade_date(db) -> str | None:
    """查询表中最大交易日期."""
    df = db.read_sql("SELECT MAX(trade_date) AS max_date FROM xxx")
    return df.iloc[0]["max_date"] or None

def _get_pending_trade_dates(db, last_date):
    """从 trade_cal 获取待同步的交易日."""
    sql = (
        "SELECT cal_date FROM trade_cal "
        "WHERE exchange = 'SSE' AND is_open = 1 "
        "AND cal_date > :last_date ORDER BY cal_date"
    )
    df = db.read_sql(sql, params={"last_date": last_date})
    return df["cal_date"].tolist()

# 主循环
for trade_date in tqdm(pending_dates, desc="同步进度"):
    df = ts.query("daily", trade_date=trade_date)
    if df.empty:
        continue

    # 字段对齐
    df = df[[c for c in expected_cols if c in df.columns]]

    # 先删后插，防重复
    db.execute("DELETE FROM xxx WHERE trade_date = :d", {"d": trade_date})
    db.to_sql(df, table_name="xxx", if_exists="append", index=False)

    time.sleep(0.1)  # 限速
```

---

## 6. 现有任务清单

| 任务文件 | 接口名 | 同步模式 | 数据量参考 |
|---|---|---|---|
| `stock_basic_task.py` | `stock_basic` | 全量 replace | ~5,500 条 |
| `index_basic_task.py` | `index_basic` | 全量 replace | ~10,000 条 |
| `trade_cal_task.py` | `trade_cal` | 全量 replace | ~2,200 条 |
| `stock_daily_task.py` | `daily` | 增量（逐日） | ~3,000,000 条（全量） |
| `stock_daily_basic_task.py` | `daily_basic` | 增量（逐日） | ~3,000,000 条（全量） |
| `limit_list_ths_task.py` | `limit_list_ths` | 增量（逐日） | ~44,000 条（全量） |

---

## 7. 常见问题

**Q: 新增模型后如何生成建表语句？**

A: 只要调用 `export_create_table_sql(Model)` 即可，无需手动编写 SQL。该函数会在 `/Users/lv/lv_repo/lv_stock_win/mysql_table_file/` 下生成 `{表名}.sql`。

**Q: 任务中断后如何恢复？**

A: 增量任务（如 `stock_daily`）采用"每日先 DELETE 再 INSERT"策略，直接重新运行任务即可，已同步的日期会自动去重，未同步的日期会继续补充。

**Q: 如何只运行某一个任务？**

A: 直接以模块方式运行：

```bash
uv run python -m python_data.tasks.stock_daily_task
```

**Q: Tushare 提示限流怎么办？**

A: 在 `tushare_client.py` 中已内置失败重试，增量任务中也加了 `time.sleep(0.1)` 限速。如仍触发限流，可适当增大休眠时间。
