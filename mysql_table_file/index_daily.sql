CREATE TABLE index_daily (
	ts_code VARCHAR(20) NOT NULL COMMENT 'TS代码', 
	trade_date VARCHAR(8) NOT NULL COMMENT '交易日期', 
	open NUMERIC(18, 4) COMMENT '开盘价', 
	high NUMERIC(18, 4) COMMENT '最高价', 
	low NUMERIC(18, 4) COMMENT '最低价', 
	close NUMERIC(18, 4) COMMENT '收盘价', 
	pre_close NUMERIC(18, 4) COMMENT '昨收价', 
	`change` NUMERIC(18, 4) COMMENT '涨跌额', 
	pct_chg NUMERIC(18, 4) COMMENT '涨跌幅(%%)', 
	vol NUMERIC(18, 2) COMMENT '成交量(手)', 
	amount NUMERIC(18, 4) COMMENT '成交额(千元)', 
	CONSTRAINT pk_index_daily PRIMARY KEY (ts_code, trade_date)
);
