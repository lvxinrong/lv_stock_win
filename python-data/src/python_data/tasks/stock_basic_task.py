"""股票基础信息采集任务.

调用 Tushare stock_basic 接口，全量同步至本地 MySQL。
"""

from python_data.models import Base, StockBasic
from python_data.utils.db_utils import export_create_table_sql
from python_data.utils.mysql_client import get_mysql_client
from python_data.utils.tushare_client import get_tushare_client


def sync_stock_basic() -> None:
    """同步股票基础信息到本地数据库.

    流程：
        1. 创建表（若不存在）。
        2. 从 Tushare 拉取全量 stock_basic 数据。
        3. 使用 replace 模式全量写入，确保已退市股票被清理。
    """
    print("[stock_basic] 开始同步股票基础信息...")

    # 1. 初始化数据库连接、建表并导出建表语句
    db = get_mysql_client()
    Base.metadata.create_all(db.engine)
    sql_path = export_create_table_sql(StockBasic)
    print(f"[stock_basic] 表 '{StockBasic.__tablename__}' 已就绪。")
    print(f"[stock_basic] 建表语句已同步: {sql_path}")

    # 2. 拉取全量数据
    ts = get_tushare_client()
    df = ts.query("stock_basic")
    if df.empty:
        print("[stock_basic] ⚠️ Tushare 未返回数据，同步终止。")
        return

    print(f"[stock_basic] 从 Tushare 获取到 {len(df)} 条记录。")

    # 3. 写入数据库（全量替换）
    db.to_sql(df, table_name=StockBasic.__tablename__, if_exists="replace", index=False)
    print(f"[stock_basic] ✅ 成功写入 {len(df)} 条记录到数据库。")


if __name__ == "__main__":
    sync_stock_basic()
