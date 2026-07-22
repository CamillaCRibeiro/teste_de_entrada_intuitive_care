import logging

import pymysql
from fastapi import FastAPI, Request
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse

from app.routers import estatisticas, operadoras

logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(levelname)s] %(name)s: %(message)s",
)

app = FastAPI(
    title="Despesas ANS API",
    description="API para consulta de operadoras e despesas — Teste 4",
    version="1.0.0",
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["http://localhost:5173"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(operadoras.router, prefix="/api")
app.include_router(estatisticas.router, prefix="/api")


@app.exception_handler(pymysql.Error)
async def pymysql_exception_handler(request: Request, exc: pymysql.Error):
    logging.getLogger(__name__).exception("Erro de banco de dados não tratado")
    return JSONResponse(
        status_code=500,
        content={"detail": "Erro interno do servidor"},
    )


@app.exception_handler(Exception)
async def generic_exception_handler(request: Request, exc: Exception):
    logging.getLogger(__name__).exception("Erro interno não tratado")
    return JSONResponse(
        status_code=500,
        content={"detail": "Erro interno do servidor"},
    )


@app.get("/")
def root():
    return {"message": "Despesas ANS API — acesse /docs para Swagger"}
