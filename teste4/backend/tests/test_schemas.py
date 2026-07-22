import pytest
from pydantic import ValidationError

from app.schemas import PaginationParams


def test_pagination_defaults():
    params = PaginationParams()
    assert params.page == 1
    assert params.limit == 20
    assert params.busca is None


def test_pagination_custom_values():
    params = PaginationParams(page=3, limit=50, busca="UNIMED")
    assert params.page == 3
    assert params.limit == 50
    assert params.busca == "UNIMED"


def test_pagination_rejects_page_zero():
    with pytest.raises(ValidationError):
        PaginationParams(page=0)


def test_pagination_rejects_limit_above_max():
    with pytest.raises(ValidationError):
        PaginationParams(limit=101)


def test_pagination_rejects_limit_zero():
    with pytest.raises(ValidationError):
        PaginationParams(limit=0)
