from contextlib import contextmanager
from unittest.mock import MagicMock, patch

import pytest
from fastapi.testclient import TestClient

from app.main import app


@pytest.fixture
def client():
    return TestClient(app)


@contextmanager
def mock_db_connection(module_path: str, cursor: MagicMock):
    """Simula get_db_connection() retornando um cursor configurável."""
    mock_conn = MagicMock()
    mock_cursor_ctx = MagicMock()
    mock_cursor_ctx.__enter__ = MagicMock(return_value=cursor)
    mock_cursor_ctx.__exit__ = MagicMock(return_value=False)
    mock_conn.cursor.return_value = mock_cursor_ctx

    mock_conn_ctx = MagicMock()
    mock_conn_ctx.__enter__ = MagicMock(return_value=mock_conn)
    mock_conn_ctx.__exit__ = MagicMock(return_value=False)

    with patch(f"{module_path}.get_db_connection", return_value=mock_conn_ctx):
        yield cursor
