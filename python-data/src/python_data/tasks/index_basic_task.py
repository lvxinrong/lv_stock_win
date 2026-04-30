"""指数基础信息采集任务.

调用 Tushare index_basic 接口，全量同步上交所和深交所的指数基础信息到本地 MySQL。
"""

import pandas as pd

from python_data.models import Base, IndexBasic
from python_data.utils.db_utils import export_create_table_sql
from python_data.utils.mysql_client import get_mysql_client
from python_data.utils.tushare_client import get_tushare_client


def sync_index_basic() -> None:
    """同步指数基础信息到本地数据库.

    流程：
        1. 创建表（若不存在）。
        2. 分别拉取 SSE 和 SZSE 的 index_basic 数据。
        3. 合并后全量 replace 写入。
    """
    print("[index_basic] 开始同步指数基础信息...")

    # 1. 初始化数据库连接并建表
    db = get_mysql_client()
    Base.metadata.create_all(db.engine)
    sql_path = export_create_table_sql(IndexBasic)
    print(f"[index_basic] 表 '{IndexBasic.__tablename__}' 已就绪。")
    print(f"[index_basic] 建表语句已同步: {sql_path}")

    # 2. 分别拉取上交所和深交所数据
    ts = get_tushare_client()
    markets = ["SSE", "SZSE", "MSCI", "CSI", "CICC", "SW"]
    dfs: list[pd.DataFrame] = []

    for market in markets:
        df = ts.query("index_basic", market=market)
        if df.empty:
            print(f"[index_basic] ⚠️ {market} 未返回数据。")
            continue
        dfs.append(df)
        print(f"[index_basic] {market} 获取到 {len(df)} 条记录。")

    if not dfs:
        print("[index_basic] ⚠️ 所有市场均未返回数据，同步终止。")
        return

    merged = pd.concat(dfs, ignore_index=True)
    print(f"[index_basic] 合并后共 {len(merged)} 条记录。")

    # 3. 写入数据库（全量替换）
    db.to_sql(merged, table_name=IndexBasic.__tablename__, if_exists="replace", index=False)
    print(f"[index_basic] ✅ 成功写入 {len(merged)} 条记录到数据库。")


if __name__ == "__main__":
    sync_index_basic()
