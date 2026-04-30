"""指数日线行情采集任务.

调用 Tushare index_daily 接口，针对 index_basic 中 CSI/SSE 的指数，
按指数逐个增量同步日线行情到本地 MySQL。

策略：
    - 单次接口最大返回 7000 条，2 年多的数据约 560 条，远低于限制。
    - 因此每个指数每次只需 1 次请求（覆盖从数据库最新日期到当前的全部缺失数据）。
"""

import time
from datetime import datetime, timedelta

import pandas as pd
from tqdm import tqdm

from python_data.models import Base, IndexDaily
from python_data.utils.db_utils import export_create_table_sql
from python_data.utils.mysql_client import get_mysql_client
from python_data.utils.tushare_client import get_tushare_client


def _get_index_codes(db) -> list[str]:
    """从 index_basic 获取 CSI 和 SSE 市场的所有指数代码."""
    df = db.read_sql(
        "SELECT ts_code FROM index_basic WHERE market IN ('CSI', 'SSE') ORDER BY ts_code"
    )
    if df.empty:
        return []
    return df["ts_code"].tolist()


def _get_last_trade_date(db, ts_code: str) -> str | None:
    """查询指定指数在 index_daily 中的最大交易日期."""
    try:
        df = db.read_sql(
            "SELECT MAX(trade_date) AS max_date FROM index_daily WHERE ts_code = :ts_code",
            {"ts_code": ts_code},
        )
        max_date = df.iloc[0]["max_date"]
        return max_date if max_date else None
    except Exception:
        return None


def _next_date_str(date_str: str) -> str:
    """返回 date_str 的下一天（YYYYMMDD）."""
    dt = datetime.strptime(date_str, "%Y%m%d")
    next_dt = dt + timedelta(days=1)
    return next_dt.strftime("%Y%m%d")


def sync_index_daily() -> None:
    """增量同步指数日线行情.

    逻辑：
        1. 获取 CSI/SSE 全部指数代码。
        2. 对每个指数查询数据库最新日期，确定缺失区间。
        3. 一次性调用 index_daily 获取缺失区间的全部数据。
        4. 先删除该指数在区间内的旧数据，再插入新数据。
    """
    print("[index_daily] 开始同步指数日线行情...")

    # 1. 初始化数据库连接、建表并导出建表语句
    db = get_mysql_client()
    Base.metadata.create_all(db.engine)
    sql_path = export_create_table_sql(IndexDaily)
    print(f"[index_daily] 表 '{IndexDaily.__tablename__}' 已就绪。")
    print(f"[index_daily] 建表语句已同步: {sql_path}")

    # 2. 获取目标指数列表
    ts_codes = _get_index_codes(db)
    if not ts_codes:
        print("[index_daily] ⚠️ index_basic 中无 CSI/SSE 指数，跳过。")
        return
    print(f"[index_daily] 目标指数共 {len(ts_codes)} 个（CSI + SSE）。")

    # 3. 确定全局截止日期（今天）
    end_date = datetime.now().strftime("%Y%m%d")

    # 4. 逐指数同步
    ts = get_tushare_client()
    total_inserted = 0
    skipped = 0
    failed_codes: list[str] = []

    for ts_code in tqdm(ts_codes, desc="[index_daily] 同步进度"):
        last_date = _get_last_trade_date(db, ts_code)
        if last_date and last_date >= end_date:
            skipped += 1
            continue

        start_date = _next_date_str(last_date) if last_date else "20240101"

        try:
            df = ts.query(
                "index_daily",
                ts_code=ts_code,
                start_date=start_date,
                end_date=end_date,
            )
        except Exception as exc:
            print(f"\n[index_daily] ⚠️ {ts_code} 请求失败: {exc}")
            failed_codes.append(ts_code)
            continue

        if df.empty:
            continue

        # 确保字段与模型一致
        expected_cols = [
            "ts_code", "trade_date", "open", "high", "low", "close",
            "pre_close", "change", "pct_chg", "vol", "amount",
        ]
        df = df[[c for c in expected_cols if c in df.columns]]

        # 先删除该指数在区间内的旧数据，再插入（防重复）
        db.execute(
            "DELETE FROM index_daily WHERE ts_code = :ts_code AND trade_date >= :start_date",
            {"ts_code": ts_code, "start_date": start_date},
        )
        db.to_sql(df, table_name=IndexDaily.__tablename__, if_exists="append", index=False)
        total_inserted += len(df)

        time.sleep(0.05)

    print(f"[index_daily] ✅ 本次共写入 {total_inserted} 条记录，跳过 {skipped} 个已最新指数。")
    if failed_codes:
        print(
            f"[index_daily] ⚠️ 失败指数共 {len(failed_codes)} 个: "
            f"{', '.join(failed_codes[:10])}{'...' if len(failed_codes) > 10 else ''}"
        )


if __name__ == "__main__":
    sync_index_daily()
