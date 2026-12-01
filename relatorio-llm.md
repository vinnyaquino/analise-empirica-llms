# Relatório da atividade com LLMs

Substituam os campos entre colchetes. Preservem os títulos, os nomes dos perfis e as colunas. Usem `ND` para dado indisponível, com justificativa, e `0` para contagem efetivamente igual a zero.

## Identificação e ambiente

- Integrantes: Leandro Ferreira Henrique e Vinícius Aquino de Melo
- artifactId: `LeandroFerreiraHenrique-ViniciusAquinoDeMelo`
- Java: OpenJDK 21.0.13.1
- Maven: Apache Maven 3.8.7
- Sistema operacional: Ubuntu 24.04.5 LTS, x86_64

## Checkpoint 1 — Configuração do acesso à LLM via API

- Marco previsto no cronograma: 17/11/2026.
- Execução realizada: 24/11/2026 às 19:46:08 (America/Fortaleza, UTC−03:00).
- Comando: `python3 scripts/gerar_testes_llm.py piloto --saida evidencias-piloto`.
- Resultado: `piloto: ok`, HTTP 200, modelo retornado `openai/gpt-oss-120b`.
- Prompt: `Responda apenas com a soma de 2 e 3.`
- Resposta recebida: `5`.
- Tentativas: 1; nenhuma falha registrada na consulta.

O acesso foi configurado no arquivo local `.env`, ignorado pelo Git. Na execução, a variável `GROQ_API_KEY` do ambiente do processo foi removida com `env -u GROQ_API_KEY` para garantir o uso da chave configurada nesse arquivo. As evidências foram verificadas e não contêm a credencial.

| Evidência | Arquivo |
|---|---|
| Configuração do piloto | [plano.json](evidencias-piloto/plano.json) |
| Registro da execução | [eventos.jsonl](evidencias-piloto/eventos.jsonl) |
| Estado final | [resumo.json](evidencias-piloto/resumo.json) |
| Prompt enviado | [prompt.md](evidencias-piloto/piloto/prompt.md) |
| Corpo da requisição | [requisicao.json](evidencias-piloto/piloto/requisicao.json) |
| Resposta original da API | [resposta-bruta.json](evidencias-piloto/piloto/tentativas/001/resposta-bruta.json) |
| Texto da resposta | [resposta.txt](evidencias-piloto/piloto/tentativas/001/resposta.txt) |
| Metadados da consulta | [metadados.json](evidencias-piloto/piloto/tentativas/001/metadados.json) |

## Reprodução das consultas por API

As consultas oficiais das doze suítes ainda não foram iniciadas. Os campos e links desta seção serão completados nas próximas entregas; as evidências do piloto estão registradas acima.

- Configuração oficial: Groq Free, `openai/gpt-oss-120b`
- Python: 3.12.3
- Plano congelado: [manifesto](plano-llm/manifesto.json)
- Ordem, tentativas e metadados: [log da API](evidencias/eventos.jsonl)
- Comando previsto para a geração oficial: `python3 scripts/gerar_testes_llm.py gerar`
- Instruções de acesso, validação e reprodução: [guia do projeto](docs/consulta-llm.md)
- Incidentes e desvios observados: aluguel-sem-especificacao recusado com HTTP 413 (limite de 8.000 tokens por minuto do plano Free). Ver seção Checkpoint 3.

## Análises anteriores às consultas

Para o checkpoint 2, previsto para 24/11, os três arquivos abaixo registram classes de equivalência, valores-limite, tabelas de decisão e obrigações de cobertura. A parte caixa-preta usa as especificações; a parte caixa-branca aponta as decisões e os caminhos das implementações. Os casos completos e os testes JUnit ficam para a etapa de geração.

- [Aluguel](analises/aluguel.md)
- [Pôquer](analises/poquer.md)
- [Acadêmico](analises/academico.md)

No aluguel, a atenção ficou nas faixas de cobrança e nas combinações que permitem ou impedem descontos. No pôquer, nas entradas inválidas, na prioridade das classificações e no uso do ás. No acadêmico, nos limites de frequência e notas e na ordem dos arredondamentos. As tabelas de caixa-branca também indicam quando uma condição só é avaliada depois de outra ser atendida.

Conferência local: a montagem dos 12 prompts e a verificação de seus hashes passaram com `preparar --plano target/plano-llm-checkpoint2-final` e `verificar --plano target/plano-llm-checkpoint2-final`, usando `python3 scripts/gerar_testes_llm.py`. Essa pasta é apenas uma conferência local, sem consulta à API. O plano oficial será preparado na próxima etapa.

## Execuções e evidências

| Perfil | Comando executado | Resultado da execução e justificativa, se necessário | Registro |
|---|---|---|---|
| aluguel-completa | `.\mvnw.cmd "-Paluguel-completa,medir,tsdetect" "-Dpython.executable=python" verify` | 28 testes, sem falhas após correção de um oráculo; tsDetect recusou a medição (classes `@Nested`) | [registro](evidencias/aluguel-completa/registro.md) |
| aluguel-sem-codigo | [comando] | [resultado] | [registro](evidencias/aluguel-sem-codigo/registro.md) |
| aluguel-sem-especificacao | [comando] | [resultado] | [registro](evidencias/aluguel-sem-especificacao/registro.md) |
| aluguel-sem-analise | [comando] | [resultado] | [registro](evidencias/aluguel-sem-analise/registro.md) |
| poquer-completa | [comando] | [resultado] | [registro](evidencias/poquer-completa/registro.md) |
| poquer-sem-codigo | [comando] | [resultado] | [registro](evidencias/poquer-sem-codigo/registro.md) |
| poquer-sem-especificacao | [comando] | [resultado] | [registro](evidencias/poquer-sem-especificacao/registro.md) |
| poquer-sem-analise | [comando] | [resultado] | [registro](evidencias/poquer-sem-analise/registro.md) |
| academico-completa | [comando] | [resultado] | [registro](evidencias/academico-completa/registro.md) |
| academico-sem-codigo | [comando] | [resultado] | [registro](evidencias/academico-sem-codigo/registro.md) |
| academico-sem-especificacao | [comando] | [resultado] | [registro](evidencias/academico-sem-especificacao/registro.md) |
| academico-sem-analise | [comando] | [resultado] | [registro](evidencias/academico-sem-analise/registro.md) |

## Métricas por perfil

Em testes executados, registrem o total do Surefire e informem falhas, erros e ignorados nas colunas próprias. Em exclusões, contem os testes removidos antes da execução. Para linhas e ramos, usem o contador da classe principal no XML JaCoCo. Para mutação, contem apenas `KILLED` como mortos e incluam todos os mutantes reportados no denominador. Em outros estados, discriminem os nomes e as contagens.

| Perfil | Testes no Surefire | Falhas | Erros | Ignorados | Exclusões | Linhas cobertas/total | Ramos cobertos/total | KILLED/total | SURVIVED | NO_COVERAGE | TIMED_OUT | Outros estados |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| aluguel-completa | 28 | 0 | 0 | 0 | 0 | 54/54 | 45/48 | 35/40 | 5 | 0 | 0 | 0 |
| aluguel-sem-codigo | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| aluguel-sem-especificacao | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| aluguel-sem-analise | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| poquer-completa | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| poquer-sem-codigo | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| poquer-sem-especificacao | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| poquer-sem-analise | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| academico-completa | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| academico-sem-codigo | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| academico-sem-especificacao | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| academico-sem-analise | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |

## Test smells por perfil

Usem o `summary.json` do tsDetect para registrar os métodos reconhecidos e as contagens. Listem os tipos com ocorrência positiva e indiquem a evidência. Se a medição estiver indisponível, usem `ND` e expliquem o motivo.

| Perfil | Métodos reconhecidos | Total de ocorrências | Tipos e contagens | Evidência ou justificativa de ND |
|---|---|---|---|---|
| aluguel-completa | ND | ND | ND | O tsDetect reconheceu 8 de 28 métodos por não percorrer classes `@Nested`; ver [registro](evidencias/aluguel-completa/registro.md) |
| aluguel-sem-codigo | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| aluguel-sem-especificacao | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| aluguel-sem-analise | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| poquer-completa | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| poquer-sem-codigo | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| poquer-sem-especificacao | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| poquer-sem-analise | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| academico-completa | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| academico-sem-codigo | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| academico-sem-especificacao | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| academico-sem-analise | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |

## Comparação entre condições

Calculem Completa menos cada ablação a partir das frações e arredondem apenas o resultado. Justifiquem `ND` quando a comparação estiver indisponível.

| Funcionalidade | Comparação | Δ linhas (pp) | Δ ramos (pp) | Δ mutação (pp) | Justificativa para ND |
|---|---|---|---|---|---|
| aluguel | Completa − Sem código | [valor] | [valor] | [valor] | [motivo ou não se aplica] |
| aluguel | Completa − Sem especificação | [valor] | [valor] | [valor] | [motivo ou não se aplica] |
| aluguel | Completa − Sem análise | [valor] | [valor] | [valor] | [motivo ou não se aplica] |
| poquer | Completa − Sem código | [valor] | [valor] | [valor] | [motivo ou não se aplica] |
| poquer | Completa − Sem especificação | [valor] | [valor] | [valor] | [motivo ou não se aplica] |
| poquer | Completa − Sem análise | [valor] | [valor] | [valor] | [motivo ou não se aplica] |
| academico | Completa − Sem código | [valor] | [valor] | [valor] | [motivo ou não se aplica] |
| academico | Completa − Sem especificação | [valor] | [valor] | [valor] | [motivo ou não se aplica] |
| academico | Completa − Sem análise | [valor] | [valor] | [valor] | [motivo ou não se aplica] |

## Referência externa com EvoSuite

| Funcionalidade | Linhas cobertas/total | Ramos cobertos/total | KILLED/total | Evidência ou motivo de ND | Comparação com a LLM |
|---|---|---|---|---|---|
| aluguel | [valor] | [valor] | [valor] | [referência] | [análise] |
| poquer | [valor] | [valor] | [valor] | [referência] | [análise] |
| academico | [valor] | [valor] | [valor] | [referência] | [análise] |

## Discussão

Para cada funcionalidade, citem IDs dos casos, métodos JUnit ou trechos das evidências. Comparem as quatro suítes lado a lado e expliquem as diferenças e o efeito da análise do grupo. Expliquem os test smells mais relevantes com exemplos das suítes. Identifiquem regras omitidas, redundâncias ou oráculos fracos quando observados e indiquem como revisariam os testes.

- aluguel: [análise]
- poquer: [análise]
- academico: [análise]

## Checkpoint 3 — Prompts completos e dados iniciais

- Plano oficial preparado e verificado com `preparar` e `verificar` e congelado no commit `8b86f05` em 01/12/2026, antes da primeira consulta oficial. Manifesto: [plano-llm/manifesto.json](plano-llm/manifesto.json).
- Consultas oficiais iniciadas em 01/12/2026 às 21:15 UTC ([eventos.jsonl](evidencias/eventos.jsonl)). Python 3.12.10 no Windows 11.
- Resultado: 11 de 12 perfis com HTTP 200 e motivo de término `stop`, sem respostas truncadas.
- Incidente: `aluguel-sem-especificacao` foi recusado com HTTP 413. A Groq informou "Request too large… TPM: Limit 8000, Requested 8239" (`x-request-id` `req_01m8sqgfvyew6b4rzk9bwf1ttq`). O erro é determinístico no plano Free, porque o prompt congelado mais o teto de 4.096 tokens excedem o limite por minuto. Não alteramos prompts nem parâmetros e solicitamos orientação ao docente. Como o script interrompe a fila nesse erro, os perfis seguintes foram executados individualmente com `--perfil`, na ordem prevista.
- Vários perfis receberam HTTP 429 transitório e foram concluídos na nova tentativa automática do script.
- Primeira medição: `aluguel-completa`, com 28 testes, 54/54 linhas, 45/48 ramos e 35/40 mutantes mortos. Houve um oráculo incorreto corrigido pela especificação, e o tsDetect ficou ND por não reconhecer classes `@Nested` ([registro](evidencias/aluguel-completa/registro.md)).
