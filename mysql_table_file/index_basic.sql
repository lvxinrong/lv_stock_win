CREATE TABLE index_basic (
	ts_code VARCHAR(20) NOT NULL COMMENT 'TS代码', 
	name VARCHAR(50) COMMENT '指数名称', 
	market VARCHAR(20) COMMENT '市场类型', 
	publisher VARCHAR(50) COMMENT '发布方', 
	category VARCHAR(20) COMMENT '指数类别', 
	base_date VARCHAR(8) COMMENT '基期', 
	base_point NUMERIC(18, 4) COMMENT '基点点数', 
	list_date VARCHAR(8) COMMENT '发布日期', 
	PRIMARY KEY (ts_code)
);
