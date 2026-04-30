CREATE TABLE index_weight (
	index_code VARCHAR(20) NOT NULL COMMENT '指数代码', 
	con_code VARCHAR(20) NOT NULL COMMENT '成分股代码', 
	trade_date VARCHAR(8) NOT NULL COMMENT '交易日期', 
	weight NUMERIC(18, 4) COMMENT '权重(%%)', 
	CONSTRAINT pk_index_weight PRIMARY KEY (index_code, con_code, trade_date)
);
