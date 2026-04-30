"""数据库工具方法.

提供建表语句导出等辅助功能.
"""

import os
from pathlib import Path

from sqlalchemy.dialects import mysql
from sqlalchemy.schema import CreateTable
from sqlalchemy.orm import DeclarativeMeta


def export_create_table_sql(
    model: DeclarativeMeta,
    output_dir: str = "/Users/lv/lv_repo/lv_stock_win/mysql_table_file",
) -> Path:
    """导出单张表的 MySQL 建表语句到指定目录.

    Args:
        model: SQLAlchemy 模型类.
        output_dir: 输出目录路径.

    Returns:
        生成的 SQL 文件路径.
    """
    os.makedirs(output_dir, exist_ok=True)

    stmt = CreateTable(model.__table__)
    sql = str(stmt.compile(dialect=mysql.dialect()))

    # 确保以分号结尾
    sql = sql.strip()
    if not sql.endswith(";"):
        sql += ";"

    file_path = Path(output_dir) / f"{model.__tablename__}.sql"
    file_path.write_text(sql + "\n", encoding="utf-8")
    return file_path
