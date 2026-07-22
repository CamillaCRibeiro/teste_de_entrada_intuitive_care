import logging
import math
from typing import Annotated

import pymysql
from fastapi import APIRouter, HTTPException, Query

from app.database import get_db_connection
from app.schemas import (
    DespesaItem,
    DespesasResponse,
    Operadora,
    OperadoraListResponse,
    PaginationParams,
)

logger = logging.getLogger(__name__)

router = APIRouter(prefix="/operadoras", tags=["operadoras"])

SELECT_OPERADORA = """
    SELECT registro_ans, cnpj, razao_social, modalidade, uf, data_registro_ans
    FROM operadoras
    WHERE cnpj = %s
"""


def _row_to_operadora(row: dict) -> Operadora:
    return Operadora(**row)


def _build_busca_clause(busca: str | None) -> tuple[str, list]:
    """Monta cláusula WHERE e parâmetros para busca parcial (razão social ou CNPJ)."""
    if not busca or not busca.strip():
        return "", []
    termo = f"%{busca.strip()}%"
    clause = " WHERE (razao_social LIKE %s OR cnpj LIKE %s)"
    return clause, [termo, termo]


@router.get("", response_model=OperadoraListResponse)
def listar_operadoras(params: Annotated[PaginationParams, Query()]):
    where_clause, query_params = _build_busca_clause(params.busca)
    offset = (params.page - 1) * params.limit

    try:
        with get_db_connection() as conn:
            with conn.cursor() as cursor:
                cursor.execute(
                    f"SELECT COUNT(*) AS total FROM operadoras{where_clause}",
                    query_params,
                )
                total = cursor.fetchone()["total"]

                cursor.execute(
                    f"""
                    SELECT registro_ans, cnpj, razao_social, modalidade, uf, data_registro_ans
                    FROM operadoras
                    {where_clause}
                    ORDER BY razao_social
                    LIMIT %s OFFSET %s
                    """,
                    [*query_params, params.limit, offset],
                )
                rows = cursor.fetchall()
    except pymysql.Error:
        logger.exception("Erro ao listar operadoras")
        raise HTTPException(status_code=500, detail="Erro interno do servidor")

    total_pages = math.ceil(total / params.limit) if total > 0 else 0
    return OperadoraListResponse(
        data=[_row_to_operadora(row) for row in rows],
        page=params.page,
        limit=params.limit,
        total=total,
        total_pages=total_pages,
    )


@router.get("/{cnpj}", response_model=Operadora)
def obter_operadora(cnpj: str):
    # CNPJ alfanumérico (até 14 caracteres), sem máscara — alinhado ao VARCHAR(14) do Teste 3
    try:
        with get_db_connection() as conn:
            with conn.cursor() as cursor:
                cursor.execute(SELECT_OPERADORA, (cnpj,))
                row = cursor.fetchone()
    except pymysql.Error:
        logger.exception("Erro ao buscar operadora cnpj=%s", cnpj)
        raise HTTPException(status_code=500, detail="Erro interno do servidor")

    if row is None:
        logger.warning("Operadora não encontrada: cnpj=%s", cnpj)
        raise HTTPException(status_code=404, detail="Operadora não encontrada")

    return _row_to_operadora(row)


@router.get("/{cnpj}/despesas", response_model=DespesasResponse)
def obter_despesas(cnpj: str):
    try:
        with get_db_connection() as conn:
            with conn.cursor() as cursor:
                cursor.execute(SELECT_OPERADORA, (cnpj,))
                if cursor.fetchone() is None:
                    logger.warning("Operadora não encontrada: cnpj=%s", cnpj)
                    raise HTTPException(status_code=404, detail="Operadora não encontrada")

                cursor.execute(
                    """
                    SELECT ano, trimestre, valor_despesas
                    FROM despesas_consolidadas
                    WHERE cnpj = %s
                    ORDER BY ano ASC, trimestre ASC
                    """,
                    (cnpj,),
                )
                rows = cursor.fetchall()
    except HTTPException:
        raise
    except pymysql.Error:
        logger.exception("Erro ao buscar despesas cnpj=%s", cnpj)
        raise HTTPException(status_code=500, detail="Erro interno do servidor")

    return DespesasResponse(
        cnpj=cnpj,
        despesas=[DespesaItem(**row) for row in rows],
    )
