from datetime import date
from decimal import Decimal
from unittest.mock import MagicMock

import pymysql
import pytest

from app.routers.operadoras import _build_busca_clause
from tests.conftest import mock_db_connection


OPERADORA_ROW = {
    "registro_ans": "419761",
    "cnpj": "19541931000125",
    "razao_social": "18 DE JULHO ADMINISTRADORA DE BENEFÍCIOS LTDA",
    "modalidade": "Administradora de Benefícios",
    "uf": "MG",
    "data_registro_ans": date(2015, 5, 19),
}


class TestBuildBuscaClause:
    def test_sem_busca_retorna_clause_vazia(self):
        clause, params = _build_busca_clause(None)
        assert clause == ""
        assert params == []

    def test_busca_vazia_retorna_clause_vazia(self):
        clause, params = _build_busca_clause("   ")
        assert clause == ""
        assert params == []

    def test_busca_com_termo_monta_like(self):
        clause, params = _build_busca_clause("UNIMED")
        assert "razao_social LIKE %s" in clause
        assert "cnpj LIKE %s" in clause
        assert params == ["%UNIMED%", "%UNIMED%"]


class TestListarOperadoras:
    def test_listagem_paginada(self, client):
        cursor = MagicMock()
        cursor.fetchone.return_value = {"total": 1114}
        cursor.fetchall.return_value = [OPERADORA_ROW]

        with mock_db_connection("app.routers.operadoras", cursor):
            response = client.get("/api/operadoras?page=1&limit=20")

        assert response.status_code == 200
        body = response.json()
        assert body["page"] == 1
        assert body["limit"] == 20
        assert body["total"] == 1114
        assert body["total_pages"] == 56
        assert len(body["data"]) == 1
        assert body["data"][0]["cnpj"] == "19541931000125"

    def test_listagem_com_busca(self, client):
        cursor = MagicMock()
        cursor.fetchone.return_value = {"total": 1}
        cursor.fetchall.return_value = [OPERADORA_ROW]

        with mock_db_connection("app.routers.operadoras", cursor):
            response = client.get("/api/operadoras?busca=JULHO")

        assert response.status_code == 200
        assert response.json()["total"] == 1
        count_sql = cursor.execute.call_args_list[0][0][0]
        assert "LIKE" in count_sql

    def test_limit_invalido_retorna_422(self, client):
        response = client.get("/api/operadoras?limit=200")
        assert response.status_code == 422


class TestObterOperadora:
    def test_detalhe_encontrado(self, client):
        cursor = MagicMock()
        cursor.fetchone.return_value = OPERADORA_ROW

        with mock_db_connection("app.routers.operadoras", cursor):
            response = client.get("/api/operadoras/19541931000125")

        assert response.status_code == 200
        assert response.json()["razao_social"] == OPERADORA_ROW["razao_social"]

    def test_detalhe_nao_encontrado(self, client):
        cursor = MagicMock()
        cursor.fetchone.return_value = None

        with mock_db_connection("app.routers.operadoras", cursor):
            response = client.get("/api/operadoras/00000000000000")

        assert response.status_code == 404
        assert response.json()["detail"] == "Operadora não encontrada"


class TestObterDespesas:
    def test_despesas_ordenadas(self, client):
        cursor = MagicMock()
        cursor.fetchone.return_value = OPERADORA_ROW
        cursor.fetchall.return_value = [
            {"ano": 2025, "trimestre": 3, "valor_despesas": Decimal("100000.00")},
            {"ano": 2025, "trimestre": 4, "valor_despesas": Decimal("120000.00")},
        ]

        with mock_db_connection("app.routers.operadoras", cursor):
            response = client.get("/api/operadoras/19541931000125/despesas")

        assert response.status_code == 200
        body = response.json()
        assert body["cnpj"] == "19541931000125"
        assert len(body["despesas"]) == 2
        assert body["despesas"][0]["valor_despesas"] == 100000.0

    def test_despesas_operadora_inexistente(self, client):
        cursor = MagicMock()
        cursor.fetchone.return_value = None

        with mock_db_connection("app.routers.operadoras", cursor):
            response = client.get("/api/operadoras/00000000000000/despesas")

        assert response.status_code == 404

    def test_erro_banco_retorna_500(self, client):
        cursor = MagicMock()
        cursor.execute.side_effect = pymysql.Error("connection lost")

        with mock_db_connection("app.routers.operadoras", cursor):
            response = client.get("/api/operadoras/19541931000125")

        assert response.status_code == 500
        assert response.json()["detail"] == "Erro interno do servidor"
