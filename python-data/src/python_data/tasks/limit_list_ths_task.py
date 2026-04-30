"""同花顺涨停/跌停数据采集任务.

调用 Tushare limit_list_ths 接口，按交易日增量同步涨停/跌停数据到本地 MySQL。
"""

import time
from datetime import datetime

import pandas as pd
from tqdm import tqdm

from python_data.models import Base, LimitListThs
from python_data.utils.db_utils import export_create_table_sql
from python_data.utils.mysql_client import get_mysql_client
from python_data.utils.tushare_client import get_tushare_client


def _get_last_trade_date(db) -> str | None:
    """查询 limit_list_ths 表中已有的最大交易日期."""
    try:
        df = db.read_sql("SELECT MAX(trade_date) AS max_date FROM limit_list_ths")
        max_date = df.iloc[0]["max_date"]
        return max_date if max_date else None
    except Exception:
        return None


def _get_pending_trade_dates(db, last_date: str | None) -> list[str]:
    """从 trade_cal 获取待同步的交易日列表."""
    if last_date:
        sql = (
            "SELECT cal_date FROM trade_cal "
            "WHERE exchange = 'SSE' AND is_open = 1 AND cal_date > :last_date "
            "ORDER BY cal_date"
        )
        params = {"last_date": last_date}
    else:
        sql = (
            "SELECT cal_date FROM trade_cal "
            "WHERE exchange = 'SSE' AND is_open = 1 AND cal_date >= '20240101' "
            "ORDER BY cal_date"
        )
        params = {}

    try:
        df = db.read_sql(sql, params=params)
    except Exception:
        return []

    if df.empty:
        return []
    return df["cal_date"].tolist()


def sync_limit_list_ths() -> None:
    """增量同步同花顺涨停/跌停数据.

    逻辑：
        1. 查找 limit_list_ths 最新日期。
        2. 从 trade_cal 获取缺失的交易日。
        3. 逐日调用 limit_list_ths 接口并写入数据库（每天先删后插）。
    """
    print("[limit_list_ths] 开始同步同花顺涨停/跌停数据...")

    # 1. 初始化数据库连接、建表并导出建表语句
    db = get_mysql_client()
    Base.metadata.create_all(db.engine)
    sql_path = export_create_table_sql(LimitListThs)
    print(f"[limit_list_ths] 表 '{LimitListThs.__tablename__}' 已就绪。")
    print(f"[limit_list_ths] 建表语句已同步: {sql_path}")

    # 2. 确定待同步的交易日
    last_date = _get_last_trade_date(db)
    if last_date:
        print(f"[limit_list_ths] 数据库最新日期: {last_date}")
    else:
        print("[limit_list_ths] 数据库暂无数据，将从 2024-01-01 开始同步。")

    pending_dates = _get_pending_trade_dates(db, last_date)
    if not pending_dates:
        print("[limit_list_ths] ✅ 暂无待同步的交易日，跳过。")
        return

    today_str = datetime.now().strftime("%Y%m%d")
    pending_dates = [d for d in pending_dates if d <= today_str]
    if not pending_dates:
        print("[limit_list_ths] ✅ 无历史待同步交易日，跳过。")
        return

    print(f"[limit_list_ths] 待同步交易日共 {len(pending_dates)} 天，从 {pending_dates[0]} 到 {pending_dates[-1]}。")

    # 3. 逐日拉取并写入
    ts = get_tushare_client()
    total_inserted = 0
    failed_dates: list[str] = []

    for trade_date in tqdm(pending_dates, desc="[limit_list_ths] 同步进度"):
        dfs_day: list[pd.DataFrame] = []

        for limit_type in ["涨停池", "跌停池"]:
            try:
                df = ts.query("limit_list_ths", trade_date=trade_date, limit_type=limit_type)
            except Exception as exc:
                print(f"\n[limit_list_ths] ⚠️ {trade_date} {limit_type} 请求失败: {exc}")
                continue

            if not df.empty:
                dfs_day.append(df)

        if not dfs_day:
            continue

        df = pd.concat(dfs_day, ignore_index=True)

        # 确保字段与模型一致
        expected_cols = [
            "trade_date", "ts_code", "name", "price", "pct_chg", "open_num",
            "lu_desc", "limit_type", "tag", "status", "limit_order",
            "limit_amount", "turnover_rate", "free_float", "lu_limit_order",
            "limit_up_suc_rate", "turnover", "market_type",
        ]
        df = df[[c for c in expected_cols if c in df.columns]]

        # 先删除该日期已有数据，再插入
        db.execute(
            "DELETE FROM limit_list_ths WHERE trade_date = :trade_date",
            {"trade_date": trade_date},
        )
        db.to_sql(df, table_name=LimitListThs.__tablename__, if_exists="append", index=False)
        total_inserted += len(df)

        time.sleep(0.1)

    print(f"[limit_list_ths] ✅ 本次共写入 {total_inserted} 条记录。")
    if failed_dates:
        print(
            f"[limit_list_ths] ⚠️ 失败日期共 {len(failed_dates)} 天: "
            f"{', '.join(failed_dates[:10])}{'...' if len(failed_dates) > 10 else ''}"
        )


if __name__ == "__main__":
    sync_limit_list_ths()
