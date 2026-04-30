"""MySQL 客户端封装.

基于 SQLAlchemy 提供连接池及常用数据库操作方法.
"""

from contextlib import contextmanager
from typing import Any, Generator

import pandas as pd
from sqlalchemy import create_engine, text
from sqlalchemy.engine import Engine
from sqlalchemy.exc import SQLAlchemyError

from python_data.config import mysql_config


class MySQLClient:
    """MySQL 封装客户端，使用 SQLAlchemy 连接池。"""

    _instance: "MySQLClient | None" = None

    def __new__(cls) -> "MySQLClient":
        if cls._instance is None:
            cls._instance = super().__new__(cls)
            cls._instance._engine: Engine | None = None
        return cls._instance

    def __init__(self) -> None:
        if self._engine is not None:
            return
        self._ensure_database()
        self._engine = create_engine(
            mysql_config.url,
            pool_size=mysql_config.pool_size,
            max_overflow=mysql_config.max_overflow,
            pool_pre_ping=True,
            pool_recycle=3600,
            echo=False,
        )

    def _ensure_database(self) -> None:
        """若目标数据库不存在则自动创建."""
        engine = create_engine(mysql_config.server_url)
        with engine.connect() as conn:
            conn.execute(
                text(f"CREATE DATABASE IF NOT EXISTS {mysql_config.database} CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci")
            )
        engine.dispose()

    @property
    def engine(self) -> Engine:
        """获取 SQLAlchemy Engine 实例。"""
        if self._engine is None:
            raise RuntimeError("MySQL 引擎未初始化")
        return self._engine

    @contextmanager
    def session(self) -> Generator[Any, None, None]:
        """提供原生连接上下文管理器。

        Yields:
            sqlalchemy 原生连接对象 (Connection)。
        """
        conn = self._engine.connect()
        try:
            yield conn
            conn.commit()
        except Exception:
            conn.rollback()
            raise
        finally:
            conn.close()

    def execute(self, sql: str, params: dict[str, Any] | None = None) -> Any:
        """执行 SQL 语句（INSERT / UPDATE / DELETE / DDL）。

        Args:
            sql: SQL 语句字符串，支持 :name 参数绑定。
            params: 参数字典。

        Returns:
            sqlalchemy Result 对象。
        """
        with self.session() as conn:
            result = conn.execute(text(sql), params or {})
            return result

    def read_sql(self, sql: str, params: dict[str, Any] | None = None) -> pd.DataFrame:
        """执行查询并返回 DataFrame。

        Args:
            sql: SELECT 语句。
            params: 参数字典。

        Returns:
            查询结果的 DataFrame。
        """
        with self.engine.connect() as conn:
            return pd.read_sql(text(sql), conn, params=params or {})

    def to_sql(
        self,
        df: pd.DataFrame,
        table_name: str,
        if_exists: str = "append",
        index: bool = False,
        chunksize: int = 1000,
        dtype: dict[str, Any] | None = None,
    ) -> None:
        """将 DataFrame 写入数据库表。

        Args:
            df: 待写入的数据。
            table_name: 目标表名。
            if_exists: 'fail' / 'replace' / 'append'，默认 'append'。
            index: 是否写入 DataFrame 索引，默认 False。
            chunksize: 每次写入的行数，默认 1000。
            dtype: 指定列的数据类型字典。
        """
        with self.engine.connect() as conn:
            df.to_sql(
                name=table_name,
                con=conn,
                if_exists=if_exists,
                index=index,
                chunksize=chunksize,
                dtype=dtype,
            )
            conn.commit()

    def table_exists(self, table_name: str) -> bool:
        """检查表是否存在。"""
        return self.engine.dialect.has_table(self.engine.connect(), table_name)

    def test_connection(self) -> bool:
        """测试数据库连接是否可用。"""
        try:
            with self.engine.connect() as conn:
                conn.execute(text("SELECT 1"))
            return True
        except SQLAlchemyError:
            return False


def get_mysql_client() -> MySQLClient:
    """获取 MySQLClient 单例。"""
    return MySQLClient()
