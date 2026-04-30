from python_data.tasks.index_basic_task import sync_index_basic
from python_data.tasks.index_daily_task import sync_index_daily
from python_data.tasks.index_weight_task import sync_index_weight
from python_data.tasks.limit_list_ths_task import sync_limit_list_ths
from python_data.tasks.stock_basic_task import sync_stock_basic
from python_data.tasks.stock_daily_basic_task import sync_stock_daily_basic
from python_data.tasks.stock_daily_task import sync_stock_daily
from python_data.tasks.trade_cal_task import sync_trade_cal


def main():
    print("=" * 50)
    print("Python Data 采集任务")
    print("=" * 50)

    # 任务1：同步股票基础信息
    sync_stock_basic()

    # 任务2：同步指数基础信息
    sync_index_basic()

    # 任务3：同步指数日线行情（CSI + SSE）
    sync_index_daily()

    # 任务4：同步指数成分股权重（CSI + SSE）
    sync_index_weight()

    # 任务5：同步交易日历（2024-01 至 2026-12）
    sync_trade_cal()

    # 任务3：增量同步股票日线行情
    sync_stock_daily()

    # 任务4：增量同步股票每日指标
    sync_stock_daily_basic()

    # 任务5：增量同步同花顺涨停/跌停数据
    sync_limit_list_ths()

    print("=" * 50)
    print("所有任务执行完毕。")
    print("=" * 50)


if __name__ == "__main__":
    main()
