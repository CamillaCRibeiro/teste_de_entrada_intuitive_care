from datetime import date
from decimal import Decimal
from typing import Annotated

from pydantic import BaseModel, Field, PlainSerializer


def _serialize_decimal(value: Decimal) -> float:
    return float(round(value, 2))


Money = Annotated[
    Decimal,
    PlainSerializer(_serialize_decimal, return_type=float, when_used="json"),
]


class Operadora(BaseModel):
    registro_ans: str
    cnpj: str
    razao_social: str
    modalidade: str | None = None
    uf: str
    data_registro_ans: date | None = None


class OperadoraListResponse(BaseModel):
    data: list[Operadora]
    page: int
    limit: int
    total: int
    total_pages: int


class DespesaItem(BaseModel):
    ano: int
    trimestre: int
    valor_despesas: Money


class DespesasResponse(BaseModel):
    cnpj: str
    despesas: list[DespesaItem]


class DistribuicaoUf(BaseModel):
    uf: str
    total: Money
    qtd_operadoras: int


class TopOperadora(BaseModel):
    cnpj: str
    razao_social: str
    uf: str
    total_despesas: Money


class EstatisticasResponse(BaseModel):
    total_despesas: Money
    media_geral: Money
    distribuicao_por_uf: list[DistribuicaoUf]
    top_5_operadoras: list[TopOperadora]


class PaginationParams(BaseModel):
    page: int = Field(default=1, ge=1)
    limit: int = Field(default=20, ge=1, le=100)
    busca: str | None = None
