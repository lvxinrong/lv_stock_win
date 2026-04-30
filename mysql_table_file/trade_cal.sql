CREATE TABLE trade_cal (
	exchange VARCHAR(20) NOT NULL COMMENT '交易所', 
	cal_date VARCHAR(8) NOT NULL COMMENT '日历日期', 
	is_open INTEGER COMMENT '是否交易 0休市 1交易', 
	pretrade_date VARCHAR(8) COMMENT '上一个交易日', 
	CONSTRAINT pk_trade_cal PRIMARY KEY (exchange, cal_date)
);
