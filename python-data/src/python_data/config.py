"""项目配置管理.

支持从环境变量或 .env 文件读取配置.
"""

import os
from dataclasses import dataclass

import tushare
from dotenv import load_dotenv

# 优先加载当前目录下的 .env 文件
load_dotenv()


@dataclass(frozen=True)
class TushareConfig:
    """Tushare 配置."""

    token: str = os.getenv("TUSHARE_TOKEN", "67990a36f3c9c0d5aac18599082f18fb4304a84728d49ab04a95613f")


@dataclass(frozen=True)
class MySQLConfig:
    """MySQL 配置."""

    host: str = os.getenv("MYSQL_HOST", "localhost")
    port: int = int(os.getenv("MYSQL_PORT", "3306"))
    user: str = os.getenv("MYSQL_USER", "root")
    password: str = os.getenv("MYSQL_PASSWORD", "123456")
    database: str = os.getenv("MYSQL_DATABASE", "stock_data")
    pool_size: int = int(os.getenv("MYSQL_POOL_SIZE", "5"))
    max_overflow: int = int(os.getenv("MYSQL_MAX_OVERFLOW", "10"))

    @property
    def url(self) -> str:
        """生成 SQLAlchemy 数据库 URL."""
        return (
            f"mysql+pymysql://{self.user}:{self.password}"
            f"@{self.host}:{self.port}/{self.database}"
            f"?charset=utf8mb4"
        )

    @property
    def server_url(self) -> str:
        """生成不包含数据库名的 URL，用于创建数据库."""
        return (
            f"mysql+pymysql://{self.user}:{self.password}"
            f"@{self.host}:{self.port}"
            f"?charset=utf8mb4"
        )


# 全局配置实例
tushare_config = TushareConfig()
mysql_config = MySQLConfig()


if __name__ == '__main__':
    tushare_config = TushareConfig()

    print(tushare_config)
