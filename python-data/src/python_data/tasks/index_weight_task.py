"""指数成分股权重采集任务.

调用 Tushare index_weight 接口，针对 index_basic 中 CSI/SSE 的指数，
增量同步成分股权重到本地 MySQL。

策略：
    - 接口单次返回上限约 6000 条。
    - 先尝试一次性拉取该指数整个缺失区间；若触达上限（返回 6000 条），
      则自动降级为按季度分片拉取。
"""

import time
from datetime import datetime, timedelta

import pandas as pd
from tqdm import tqdm

from python_data.models import Base, IndexWeight
from python_data.utils.db_utils import export_create_table_sql
from python_data.utils.mysql_client import get_mysql_client
from python_data.utils.tushare_client import get_tushare_client

# Tushare index_weight 接口观测到的单次返回上限
_LIMIT_THRESHOLD = 6000


def _get_index_codes(db) -> list[str]:
    """从 index_basic 获取 CSI 和 SSE 市场的所有指数代码."""
    df = db.read_sql(
        "SELECT ts_code FROM index_basic WHERE market IN ('CSI', 'SSE') ORDER BY ts_code"
    )
    if df.empty:
        return []
    return df["ts_code"].tolist()


def _get_last_trade_date(db, index_code: str) -> str | None:
    """查询指定指数在 index_weight 中的最大交易日期."""
    try:
        df = db.read_sql(
            "SELECT MAX(trade_date) AS max_date FROM index_weight WHERE index_code = :ic",
            {"ic": index_code},
        )
        max_date = df.iloc[0]["max_date"]
        return max_date if max_date else None
    except Exception:
        return None


def _next_date_str(date_str: str) -> str:
    """返回 date_str 的下一天（YYYYMMDD）."""
    dt = datetime.strptime(date_str, "%Y%m%d")
    return (dt + timedelta(days=1)).strftime("%Y%m%d")


def _get_quarters(start_date: str, end_date: str) -> list[tuple[str, str]]:
    """生成季度时间切片列表."""
    start = datetime.strptime(start_date, "%Y%m%d")
    end = datetime.strptime(end_date, "%Y%m%d")
    quarters: list[tuple[str, str]] = []

    # 定位到 start 所在季度的首日
    current = datetime(start.year, ((start.month - 1) // 3) * 3 + 1, 1)

    while current <= end:
        quarter_end_month = ((current.month - 1) // 3 + 1) * 3
        if quarter_end_month == 12:
            q_end = datetime(current.year, 12, 31)
        else:
            q_end = datetime(current.year, quarter_end_month + 1, 1) - timedelta(days=1)

        actual_start = max(current, start)
        actual_end = min(q_end, end)
        quarters.append((actual_start.strftime("%Y%m%d"), actual_end.strftime("%Y%m%d")))

        # 推进到下季度首日
        if quarter_end_month == 12:
            current = datetime(current.year + 1, 1, 1)
        else:
            current = datetime(current.year, quarter_end_month + 1, 1)

    return quarters


def _fetch_by_quarters(ts, index_code: str, start_date: str, end_date: str) -> pd.DataFrame:
    """按季度分片拉取指数权重，合并后返回."""
    quarters = _get_quarters(start_date, end_date)
    dfs: list[pd.DataFrame] = []
    for sd, ed in quarters:
        df = ts.query("index_weight", index_code=index_code, start_date=sd, end_date=ed)
        if not df.empty:
            dfs.append(df)
        time.sleep(0.03)
    if not dfs:
        return pd.DataFrame()
    return pd.concat(dfs, ignore_index=True)


def sync_index_weight() -> None:
    """增量同步指数成分股权重.

    逻辑：
        1. 获取 CSI/SSE 全部指数代码。
        2. 对每个指数查询数据库最新日期，确定缺失区间。
        3. 先尝试一次性拉取整个区间；若触达上限则按季度分片。
        4. 先删后插写入数据库。
    """
    print("[index_weight] 开始同步指数成分股权重...")

    # 1. 初始化数据库连接、建表并导出建表语句
    db = get_mysql_client()
    Base.metadata.create_all(db.engine)
    sql_path = export_create_table_sql(IndexWeight)
    print(f"[index_weight] 表 '{IndexWeight.__tablename__}' 已就绪。")
    print(f"[index_weight] 建表语句已同步: {sql_path}")

    # 2. 获取目标指数列表
    ts_codes = _get_index_codes(db)
    if not ts_codes:
        print("[index_weight] ⚠️ index_basic 中无 CSI/SSE 指数，跳过。")
        return
    print(f"[index_weight] 目标指数共 {len(ts_codes)} 个（CSI + SSE）。")

    # 3. 确定全局截止日期（今天）
    end_date = datetime.now().strftime("%Y%m%d")

    # 4. 逐指数同步
    ts = get_tushare_client()
    total_inserted = 0
    skipped = 0
    failed_codes: list[str] = []

    for index_code in tqdm(ts_codes, desc="[index_weight] 同步进度"):
        last_date = _get_last_trade_date(db, index_code)
        if last_date and last_date >= end_date:
            skipped += 1
            continue

        start_date = _next_date_str(last_date) if last_date else "20240101"

        try:
            df = ts.query(
                "index_weight",
                index_code=index_code,
                start_date=start_date,
                end_date=end_date,
            )
        except Exception as exc:
            print(f"\n[index_weight] ⚠️ {index_code} 请求失败: {exc}")
            failed_codes.append(index_code)
            continue

        # 若触达上限，按季度分片重试
        if len(df) >= _LIMIT_THRESHOLD:
            df = _fetch_by_quarters(ts, index_code, start_date, end_date)

        if df.empty:
            continue

        # 确保字段与模型一致
        expected_cols = ["index_code", "con_code", "trade_date", "weight"]
        df = df[[c for c in expected_cols if c in df.columns]]

        # 先删除该指数在区间内的旧数据，再插入
        db.execute(
            "DELETE FROM index_weight WHERE index_code = :ic AND trade_date >= :sd",
            {"ic": index_code, "sd": start_date},
        )
        db.to_sql(df, table_name=IndexWeight.__tablename__, if_exists="append", index=False)
        total_inserted += len(df)

        time.sleep(0.05)

    print(f"[index_weight] ✅ 本次共写入 {total_inserted} 条记录，跳过 {skipped} 个已最新指数。")
    if failed_codes:
        print(
            f"[index_weight] ⚠️ 失败指数共 {len(failed_codes)} 个: "
            f"{', '.join(failed_codes[:10])}{'...' if len(failed_codes) > 10 else ''}"
        )


if __name__ == "__main__":
    sync_index_weight()
