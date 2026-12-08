#!/usr/bin/env python3
"""Copia a resposta da LLM para a suíte JUnit do perfil, trocando só o nome da classe.

Uso: python scripts/transcrever_suite.py PERFIL [PERFIL ...]
Procura a última tentativa com resposta em evidencias-ajuste-413/ e depois em evidencias/.
Grava em UTF-8 sem BOM e com quebras de linha LF.
"""
import pathlib
import re
import sys

RAIZ = pathlib.Path(__file__).resolve().parents[1]
PACOTES = {"aluguel": "aluguelcarros", "poquer": "poquer", "academico": "academico"}
CLASSES = {"completa": "SuiteCompleta", "sem-codigo": "SuiteSemCodigo",
           "sem-especificacao": "SuiteSemEspecificacao", "sem-analise": "SuiteSemAnalise"}

for perfil in sys.argv[1:]:
    funcao, condicao = perfil.split("-", 1)
    candidatas = []
    for pasta in ("evidencias-ajuste-413", "evidencias"):
        base = RAIZ / pasta / perfil / "tentativas"
        if base.is_dir():
            candidatas += [t / "resposta.txt" for t in sorted(base.iterdir())
                           if (t / "resposta.txt").is_file() and (t / "resposta.txt").stat().st_size > 0]
        if candidatas:
            break
    if not candidatas:
        sys.exit(f"{perfil}: nenhuma resposta encontrada")
    origem = candidatas[-1]
    texto = origem.read_text(encoding="utf-8").lstrip("﻿").replace("\r\n", "\n")
    achado = re.search(r"^((?:public\s+)?(?:final\s+)?class\s+)(\w+)", texto, re.M)
    original, nova = achado.group(2), CLASSES[condicao]
    texto = re.sub(r"\b%s\b" % re.escape(original), nova, texto)
    destino = RAIZ / "src/test/java/br/com" / PACOTES[funcao] / (nova + ".java")
    destino.write_text(texto, encoding="utf-8", newline="\n")
    print(f"{perfil}: {origem.relative_to(RAIZ)} -> {destino.relative_to(RAIZ)} (classe {original} -> {nova})")
