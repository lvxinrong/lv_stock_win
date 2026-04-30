"""Tushare 客户端封装.

提供单例 Pro API 实例及带重试的通用查询方法.
"""

import time
from typing import Any

import pandas as pd
import tushare as ts

from python_data.config import tushare_config


class TushareClient:
    """Tushare Pro API 封装客户端."""

    _instance: "TushareClient | None" = None

    def __new__(cls) -> "TushareClient":
        if cls._instance is None:
            cls._instance = super().__new__(cls)
            cls._instance._client = None
        return cls._instance

    def __init__(self) -> None:
        if self._client is not None:
            return
        if not tushare_config.token:
            raise ValueError(
                "TUSHARE_TOKEN 未配置，请在环境变量或 .env 文件中设置。"
            )
        ts.set_token(tushare_config.token)
        self._client = ts.pro_api()

    @property
    def client(self) -> Any:
        """获取底层 tushare pro_api 对象。"""
        return self._client

    def query(
        self,
        api_name: str,
        retries: int = 3,
        retry_delay: float = 1.0,
        **kwargs: Any,
    ) -> pd.DataFrame:
        """调用 Tushare API 并返回 DataFrame，支持失败重试。

        Args:
            api_name: Tushare 接口名称，如 'stock_basic'、'daily' 等。
            retries: 失败重试次数，默认 3 次。
            retry_delay: 每次重试间隔秒数，默认 1 秒。
            **kwargs: 接口所需参数。

        Returns:
            查询结果的 DataFrame；无数据时返回空 DataFrame。

        Raises:
            Exception: 超过重试次数后仍失败则抛出最后一次异常。
        """
        last_exception: Exception | None = None
        for attempt in range(1, retries + 1):
            try:
                df: pd.DataFrame = self._client.query(api_name, **kwargs)
                return df
            except Exception as exc:
                last_exception = exc
                # Tushare 常见限流提示，适当加长等待时间
                if "每分钟最多" in str(exc) or "wait" in str(exc).lower():
                    time.sleep(retry_delay * 2)
                else:
                    time.sleep(retry_delay)
        raise last_exception  # type: ignore[misc]

    def test_connection(self) -> bool:
        """测试 Tushare 连接是否可用。

        通过调用 'stock_basic' 接口取 1 条数据验证。
        """
        try:
            df = self.query("stock_basic", limit=1)
            return not df.empty
        except Exception:
            return False


def get_tushare_client() -> TushareClient:
    """获取 TushareClient 单例。"""
    return TushareClient()
