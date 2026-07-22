import logging
from contextlib import contextmanager
from typing import Generator

import pymysql
from pymysql.cursors import DictCursor

from app.config import settings

logger = logging.getLogger(__name__)


@contextmanager
def get_db_connection() -> Generator[pymysql.connections.Connection, None, None]:
    """Context manager para conexão PyMySQL com DictCursor."""
    conn = None
    try:
        conn = pymysql.connect(
            host=settings.db_host,
            port=settings.db_port,
            user=settings.db_user,
            password=settings.db_password,
            database=settings.db_name,
            charset="utf8mb4",
            cursorclass=DictCursor,
        )
        yield conn
    except pymysql.Error:
        logger.exception("Erro de conexão com o banco de dados")
        raise
    finally:
        if conn is not None:
            conn.close()
