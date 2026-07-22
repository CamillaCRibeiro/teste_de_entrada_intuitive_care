from decimal import Decimal
from unittest.mock import MagicMock

from tests.conftest import mock_db_connection


class TestEstatisticas:
    def test_estatisticas_retorna_agregados(self, client):
        cursor = MagicMock()
        cursor.fetchone.return_value = {
            "total_despesas": Decimal("293576538543.47"),
            "media_geral": Decimal("128087495.00"),
        }
        cursor.fetchall.side_effect = [
            [
                {"uf": "SP", "total": Decimal("106893582999.96"), "qtd_operadoras": 327},
                {"uf": "RJ", "total": Decimal("75815584524.61"), "qtd_operadoras": 71},
            ],
            [
                {
                    "cnpj": "92693118000160",
                    "razao_social": "BRADESCO SAÚDE S.A.",
                    "uf": "RJ",
                    "total_despesas": Decimal("38972399731.49"),
                },
            ],
        ]

        with mock_db_connection("app.routers.estatisticas", cursor):
            response = client.get("/api/estatisticas")

        assert response.status_code == 200
        body = response.json()
        assert body["total_despesas"] == 293576538543.47
        assert body["media_geral"] == 128087495.0
        assert len(body["distribuicao_por_uf"]) == 2
        assert body["distribuicao_por_uf"][0]["uf"] == "SP"
        assert len(body["top_5_operadoras"]) == 1
        assert body["top_5_operadoras"][0]["cnpj"] == "92693118000160"
