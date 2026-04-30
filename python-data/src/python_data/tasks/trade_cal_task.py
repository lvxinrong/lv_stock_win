"""交易日历采集任务.

调用 Tushare trade_cal 接口，同步 2024-01 至 2026-12 的交易日历到本地 MySQL。
"""

import pandas as pd

from python_data.models import Base, TradeCal
from python_data.utils.db_utils import export_create_table_sql
from python_data.utils.mysql_client import get_mysql_client
from python_data.utils.tushare_client import get_tushare_client


def sync_trade_cal(
    start_date: str = "20240101",
    end_date: str = "20261231",
) -> None:
    """同步交易日历到本地数据库.

    Args:
        start_date: 开始日期，格式 YYYYMMDD。
        end_date: 结束日期，格式 YYYYMMDD。
    """
    print("[trade_cal] 开始同步交易日历...")

    # 1. 初始化数据库连接、建表并导出建表语句
    db = get_mysql_client()
    Base.metadata.create_all(db.engine)
    sql_path = export_create_table_sql(TradeCal)
    print(f"[trade_cal] 表 '{TradeCal.__tablename__}' 已就绪。")
    print(f"[trade_cal] 建表语句已同步: {sql_path}")

    # 2. 分别拉取上交所和深交所数据
    ts = get_tushare_client()
    exchanges = ["SSE", "SZSE"]
    dfs: list[pd.DataFrame] = []

    for exchange in exchanges:
        df = ts.query(
            "trade_cal",
            exchange=exchange,
            start_date=start_date,
            end_date=end_date,
        )
        if df.empty:
            print(f"[trade_cal] ⚠️ {exchange} 未返回数据。")
            continue
        dfs.append(df)
        print(f"[trade_cal] {exchange} 获取到 {len(df)} 条记录。")

    if not dfs:
        print("[trade_cal] ⚠️ 所有交易所均未返回数据，同步终止。")
        return

    merged = pd.concat(dfs, ignore_index=True)
    print(f"[trade_cal] 合并后共 {len(merged)} 条记录。")

    # 3. 写入数据库（全量替换）
    db.to_sql(merged, table_name=TradeCal.__tablename__, if_exists="replace", index=False)
    print(f"[trade_cal] ✅ 成功写入 {len(merged)} 条记录到数据库。")


if __name__ == "__main__":
    sync_trade_cal()
