import logging

import pymysql
from fastapi import APIRouter, HTTPException

from app.database import get_db_connection
from app.schemas import DistribuicaoUf, EstatisticasResponse, TopOperadora

logger = logging.getLogger(__name__)

router = APIRouter(prefix="/estatisticas", tags=["estatisticas"])


@router.get("", response_model=EstatisticasResponse)
def obter_estatisticas():
    try:
        with get_db_connection() as conn:
            with conn.cursor() as cursor:
                cursor.execute(
                    """
                    SELECT
                        COALESCE(SUM(valor_despesas), 0) AS total_despesas,
                        COALESCE(AVG(valor_despesas), 0) AS media_geral
                    FROM despesas_consolidadas
                    """
                )
                totais = cursor.fetchone()

                cursor.execute(
                    """
                    SELECT
                        o.uf,
                        SUM(dc.valor_despesas) AS total,
                        COUNT(DISTINCT o.cnpj) AS qtd_operadoras
                    FROM despesas_consolidadas dc
                    INNER JOIN operadoras o ON o.cnpj = dc.cnpj
                    GROUP BY o.uf
                    ORDER BY total DESC
                    """
                )
                distribuicao = cursor.fetchall()

                cursor.execute(
                    """
                    SELECT
                        o.cnpj,
                        o.razao_social,
                        o.uf,
                        SUM(dc.valor_despesas) AS total_despesas
                    FROM despesas_consolidadas dc
                    INNER JOIN operadoras o ON o.cnpj = dc.cnpj
                    GROUP BY o.cnpj, o.razao_social, o.uf
                    ORDER BY total_despesas DESC
                    LIMIT 5
                    """
                )
                top5 = cursor.fetchall()
    except pymysql.Error:
        logger.exception("Erro ao calcular estatísticas")
        raise HTTPException(status_code=500, detail="Erro interno do servidor")

    return EstatisticasResponse(
        total_despesas=totais["total_despesas"],
        media_geral=totais["media_geral"],
        distribuicao_por_uf=[DistribuicaoUf(**row) for row in distribuicao],
        top_5_operadoras=[TopOperadora(**row) for row in top5],
    )
