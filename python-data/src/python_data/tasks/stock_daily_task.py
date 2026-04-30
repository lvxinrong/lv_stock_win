"""股票日线行情采集任务.

调用 Tushare daily 接口，按交易日增量同步所有股票的日线行情到本地 MySQL。
"""

import time
from datetime import datetime

import pandas as pd
from tqdm import tqdm

from python_data.models import Base, StockDaily
from python_data.utils.db_utils import export_create_table_sql
from python_data.utils.mysql_client import get_mysql_client
from python_data.utils.tushare_client import get_tushare_client


def _get_last_trade_date(db) -> str | None:
    """查询 stock_daily 表中已有的最大交易日期."""
    try:
        df = db.read_sql("SELECT MAX(trade_date) AS max_date FROM stock_daily")
        max_date = df.iloc[0]["max_date"]
        return max_date if max_date else None
    except Exception:
        return None


def _get_pending_trade_dates(db, last_date: str | None) -> list[str]:
    """从 trade_cal 获取待同步的交易日列表.

    取 SSE 交易所的交易日（SSE/SZSE 日期一致，取其一即可）。
    """
    if last_date:
        sql = (
            "SELECT cal_date FROM trade_cal "
            "WHERE exchange = 'SSE' AND is_open = 1 AND cal_date > :last_date "
            "ORDER BY cal_date"
        )
        params = {"last_date": last_date}
    else:
        # 首次同步，默认从 2024-01-01 开始
        sql = (
            "SELECT cal_date FROM trade_cal "
            "WHERE exchange = 'SSE' AND is_open = 1 AND cal_date >= '20240101' "
            "ORDER BY cal_date"
        )
        params = {}

    try:
        df = db.read_sql(sql, params=params)
    except Exception:
        # trade_cal 表可能不存在
        return []

    if df.empty:
        return []
    return df["cal_date"].tolist()


def sync_stock_daily() -> None:
    """增量同步股票日线行情.

    逻辑：
        1. 查找 stock_daily 最新日期。
        2. 从 trade_cal 获取缺失的交易日。
        3. 逐日调用 daily 接口并写入数据库（append 模式）。
    """
    print("[stock_daily] 开始同步股票日线行情...")

    # 1. 初始化数据库连接、建表并导出建表语句
    db = get_mysql_client()
    Base.metadata.create_all(db.engine)
    sql_path = export_create_table_sql(StockDaily)
    print(f"[stock_daily] 表 '{StockDaily.__tablename__}' 已就绪。")
    print(f"[stock_daily] 建表语句已同步: {sql_path}")

    # 2. 确定待同步的交易日
    last_date = _get_last_trade_date(db)
    if last_date:
        print(f"[stock_daily] 数据库最新日期: {last_date}")
    else:
        print("[stock_daily] 数据库暂无数据，将从 2024-01-01 开始同步。")

    pending_dates = _get_pending_trade_dates(db, last_date)
    if not pending_dates:
        print("[stock_daily] ✅ 暂无待同步的交易日，跳过。")
        return

    today_str = datetime.now().strftime("%Y%m%d")
    # 过滤掉未来日期（trade_cal 可能包含未来已发布的日历）
    pending_dates = [d for d in pending_dates if d <= today_str]
    if not pending_dates:
        print("[stock_daily] ✅ 无历史待同步交易日，跳过。")
        return

    print(f"[stock_daily] 待同步交易日共 {len(pending_dates)} 天，从 {pending_dates[0]} 到 {pending_dates[-1]}。")

    # 3. 逐日拉取并写入
    ts = get_tushare_client()
    total_inserted = 0
    failed_dates: list[str] = []

    for trade_date in tqdm(pending_dates, desc="[stock_daily] 同步进度"):
        try:
            df = ts.query("daily", trade_date=trade_date)
        except Exception as exc:
            print(f"\n[stock_daily] ⚠️ {trade_date} 请求失败: {exc}")
            failed_dates.append(trade_date)
            continue

        if df.empty:
            # 非交易日或确实无数据
            continue

        # 确保字段与模型一致，避免多余字段
        expected_cols = [
            "ts_code", "trade_date", "open", "high", "low", "close",
            "pre_close", "change", "pct_chg", "vol", "amount",
        ]
        df = df[[c for c in expected_cols if c in df.columns]]

        # 先删除该日期已有数据，再插入，避免中断后重复
        db.execute("DELETE FROM stock_daily WHERE trade_date = :trade_date", {"trade_date": trade_date})
        db.to_sql(df, table_name=StockDaily.__tablename__, if_exists="append", index=False)
        total_inserted += len(df)

        # 轻微限速，避免触发 Tushare 频率限制
        time.sleep(0.1)

    print(f"[stock_daily] ✅ 本次共写入 {total_inserted} 条记录。")
    if failed_dates:
        print(f"[stock_daily] ⚠️ 失败日期共 {len(failed_dates)} 天: {', '.join(failed_dates[:10])}{'...' if len(failed_dates) > 10 else ''}")


if __name__ == "__main__":
    sync_stock_daily()
