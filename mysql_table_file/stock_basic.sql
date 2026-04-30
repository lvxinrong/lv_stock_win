CREATE TABLE stock_basic (
	ts_code VARCHAR(20) NOT NULL COMMENT 'TS代码', 
	symbol VARCHAR(20) COMMENT '股票代码', 
	name VARCHAR(50) COMMENT '股票名称', 
	area VARCHAR(50) COMMENT '所在地域', 
	industry VARCHAR(50) COMMENT '所属行业', 
	cnspell VARCHAR(50) COMMENT '拼音缩写', 
	market VARCHAR(20) COMMENT '市场类型', 
	list_date VARCHAR(8) COMMENT '上市日期', 
	act_name VARCHAR(100) COMMENT '实控人名称', 
	act_ent_type VARCHAR(50) COMMENT '实控人企业性质', 
	PRIMARY KEY (ts_code)
);
