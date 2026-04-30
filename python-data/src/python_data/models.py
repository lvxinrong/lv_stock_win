"""SQLAlchemy 数据模型定义."""

from sqlalchemy import Column, Integer, Numeric, PrimaryKeyConstraint, String
from sqlalchemy.orm import declarative_base

Base = declarative_base()


class StockBasic(Base):
    """股票基础信息表."""

    __tablename__ = "stock_basic"

    ts_code = Column(String(20), primary_key=True, comment="TS代码")
    symbol = Column(String(20), comment="股票代码")
    name = Column(String(50), comment="股票名称")
    area = Column(String(50), comment="所在地域")
    industry = Column(String(50), comment="所属行业")
    cnspell = Column(String(50), comment="拼音缩写")
    market = Column(String(20), comment="市场类型")
    list_date = Column(String(8), comment="上市日期")
    act_name = Column(String(100), comment="实控人名称")
    act_ent_type = Column(String(50), comment="实控人企业性质")


class TradeCal(Base):
    """交易日历表."""

    __tablename__ = "trade_cal"

    exchange = Column(String(20), comment="交易所")
    cal_date = Column(String(8), comment="日历日期")
    is_open = Column(Integer, comment="是否交易 0休市 1交易")
    pretrade_date = Column(String(8), comment="上一个交易日")

    __table_args__ = (
        PrimaryKeyConstraint("exchange", "cal_date", name="pk_trade_cal"),
    )


class StockDaily(Base):
    """股票日线行情表."""

    __tablename__ = "stock_daily"

    ts_code = Column(String(20), comment="TS代码")
    trade_date = Column(String(8), comment="交易日期")
    open = Column(Numeric(18, 4), comment="开盘价")
    high = Column(Numeric(18, 4), comment="最高价")
    low = Column(Numeric(18, 4), comment="最低价")
    close = Column(Numeric(18, 4), comment="收盘价")
    pre_close = Column(Numeric(18, 4), comment="昨收价")
    change = Column(Numeric(18, 4), comment="涨跌额")
    pct_chg = Column(Numeric(18, 4), comment="涨跌幅(%)")
    vol = Column(Numeric(18, 2), comment="成交量(手)")
    amount = Column(Numeric(18, 4), comment="成交额(千元)")

    __table_args__ = (
        PrimaryKeyConstraint("ts_code", "trade_date", name="pk_stock_daily"),
    )


class StockDailyBasic(Base):
    """股票每日指标表."""

    __tablename__ = "stock_daily_basic"

    ts_code = Column(String(20), comment="TS代码")
    trade_date = Column(String(8), comment="交易日期")
    close = Column(Numeric(18, 4), comment="当日收盘价")
    turnover_rate = Column(Numeric(18, 4), comment="换手率(%)")
    turnover_rate_f = Column(Numeric(18, 4), comment="换手率(自由流通股)")
    volume_ratio = Column(Numeric(18, 4), comment="量比")
    pe = Column(Numeric(18, 4), comment="市盈率(总市值/净利润)")
    pe_ttm = Column(Numeric(18, 4), comment="市盈率(TTM)")
    pb = Column(Numeric(18, 4), comment="市净率(总市值/净资产)")
    ps = Column(Numeric(18, 4), comment="市销率")
    ps_ttm = Column(Numeric(18, 4), comment="市销率(TTM)")
    dv_ratio = Column(Numeric(18, 4), comment="股息率(%)")
    dv_ttm = Column(Numeric(18, 4), comment="股息率(TTM)")
    total_share = Column(Numeric(18, 4), comment="总股本(万股)")
    float_share = Column(Numeric(18, 4), comment="流通股本(万股)")
    free_share = Column(Numeric(18, 4), comment="自由流通股本(万股)")
    total_mv = Column(Numeric(18, 4), comment="总市值(万元)")
    circ_mv = Column(Numeric(18, 4), comment="流通市值(万元)")

    __table_args__ = (
        PrimaryKeyConstraint("ts_code", "trade_date", name="pk_stock_daily_basic"),
    )


class LimitListThs(Base):
    """同花顺涨停/跌停数据表."""

    __tablename__ = "limit_list_ths"

    trade_date = Column(String(8), comment="交易日期")
    ts_code = Column(String(20), comment="TS代码")
    name = Column(String(50), comment="股票名称")
    price = Column(Numeric(18, 4), comment="涨停/跌停价")
    pct_chg = Column(Numeric(18, 4), comment="涨跌幅(%)")
    open_num = Column(Numeric(18, 4), comment="开板次数")
    lu_desc = Column(String(200), comment="涨停原因")
    limit_type = Column(String(20), comment="涨停池/跌停池")
    tag = Column(String(50), comment="涨停标签")
    status = Column(String(20), comment="涨停状态")
    limit_order = Column(Numeric(18, 4), comment="封单量")
    limit_amount = Column(Numeric(18, 4), comment="封单金额")
    turnover_rate = Column(Numeric(18, 4), comment="换手率(%)")
    free_float = Column(Numeric(18, 4), comment="流通市值")
    lu_limit_order = Column(Numeric(18, 4), comment=" Lu封单量")
    limit_up_suc_rate = Column(Numeric(18, 4), comment="涨停成功率")
    turnover = Column(Numeric(18, 4), comment="成交额")
    market_type = Column(String(20), comment="市场类型")

    __table_args__ = (
        PrimaryKeyConstraint("trade_date", "ts_code", name="pk_limit_list_ths"),
    )


class IndexDaily(Base):
    """指数日线行情表."""

    __tablename__ = "index_daily"

    ts_code = Column(String(20), comment="TS代码")
    trade_date = Column(String(8), comment="交易日期")
    open = Column(Numeric(18, 4), comment="开盘价")
    high = Column(Numeric(18, 4), comment="最高价")
    low = Column(Numeric(18, 4), comment="最低价")
    close = Column(Numeric(18, 4), comment="收盘价")
    pre_close = Column(Numeric(18, 4), comment="昨收价")
    change = Column(Numeric(18, 4), comment="涨跌额")
    pct_chg = Column(Numeric(18, 4), comment="涨跌幅(%)")
    vol = Column(Numeric(18, 2), comment="成交量(手)")
    amount = Column(Numeric(18, 4), comment="成交额(千元)")

    __table_args__ = (
        PrimaryKeyConstraint("ts_code", "trade_date", name="pk_index_daily"),
    )


class IndexWeight(Base):
    """指数成分股权重表."""

    __tablename__ = "index_weight"

    index_code = Column(String(20), comment="指数代码")
    con_code = Column(String(20), comment="成分股代码")
    trade_date = Column(String(8), comment="交易日期")
    weight = Column(Numeric(18, 4), comment="权重(%)")

    __table_args__ = (
        PrimaryKeyConstraint("index_code", "con_code", "trade_date", name="pk_index_weight"),
    )


class IndexBasic(Base):
    """指数基础信息表."""

    __tablename__ = "index_basic"

    ts_code = Column(String(20), primary_key=True, comment="TS代码")
    name = Column(String(50), comment="指数名称")
    market = Column(String(20), comment="市场类型")
    publisher = Column(String(50), comment="发布方")
    category = Column(String(20), comment="指数类别")
    base_date = Column(String(8), comment="基期")
    base_point = Column(Numeric(18, 4), comment="基点点数")
    list_date = Column(String(8), comment="发布日期")
