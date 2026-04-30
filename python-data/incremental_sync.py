"""增量更新入口.

用于日常定时执行，将数据更新至最新：
    - 基础信息类：全量更新（数据量小，确保一致性）
    - 交易日数据类：增量更新（按数据库最新日期补全到当前）

使用方式:
    uv run python incremental_sync.py
"""

from python_data.tasks.index_basic_task import sync_index_basic
from python_data.tasks.index_daily_task import sync_index_daily
from python_data.tasks.index_weight_task import sync_index_weight
from python_data.tasks.limit_list_ths_task import sync_limit_list_ths
from python_data.tasks.stock_basic_task import sync_stock_basic
from python_data.tasks.stock_daily_basic_task import sync_stock_daily_basic
from python_data.tasks.stock_daily_task import sync_stock_daily
from python_data.tasks.trade_cal_task import sync_trade_cal


def main():
    print("=" * 60)
    print("增量更新任务")
    print("=" * 60)

    # ---------- 基础信息：全量更新 ----------
    print("\n>>> 基础信息全量更新\n")
    sync_stock_basic()
    sync_index_basic()
    sync_trade_cal()

    # ---------- 指数数据：增量更新 ----------
    print("\n>>> 指数数据增量更新\n")
    sync_index_daily()
    sync_index_weight()

    # ---------- 交易数据：增量更新 ----------
    print("\n>>> 交易数据增量更新\n")
    sync_stock_daily()
    sync_stock_daily_basic()
    sync_limit_list_ths()

    print("\n" + "=" * 60)
    print("增量更新执行完毕。")
    print("=" * 60)


if __name__ == "__main__":
    main()
