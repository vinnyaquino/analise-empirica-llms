# Relatório da atividade com LLMs

Substituam os campos entre colchetes. Preservem os títulos, os nomes dos perfis e as colunas. Usem `ND` para dado indisponível, com justificativa, e `0` para contagem efetivamente igual a zero.

## Identificação e ambiente

- Integrantes: Leandro Ferreira Henrique e Vinícius Aquino de Melo
- artifactId: `LeandroFerreiraHenrique-ViniciusAquinoDeMelo`
- Java: Oracle JDK 21.0.12.1 nas consultas oficiais e medições (Windows 11); OpenJDK 21.0.13.1 no piloto (Ubuntu)
- Maven: Apache Maven 3.9.16 pelo wrapper do projeto (`mvnw.cmd`) nas medições; Apache Maven 3.8.7 no piloto
- Sistema operacional: Windows 11 (10.0.26300), x86_64, nas consultas oficiais e medições; Ubuntu 24.04.5 LTS, x86_64, no piloto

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

- Configuração oficial: Groq Free, `openai/gpt-oss-120b`
- Python: 3.12.10 (Windows 11) nas consultas oficiais; 3.12.3 no piloto
- Plano congelado: [manifesto](plano-llm/manifesto.json), commit `8b86f05` de 01/12/2026, antes da primeira consulta. Plano do ajuste autorizado pelo docente: [manifesto do ajuste](plano-llm-ajuste-413/manifesto.json), commit `419d4e5` de 08/12/2026, também anterior à consulta ajustada.
- Ordem, tentativas e metadados: [log da API](evidencias/eventos.jsonl) e [log do ajuste](evidencias-ajuste-413/eventos.jsonl)
- Comando utilizado: `python scripts/gerar_testes_llm.py gerar`; depois do HTTP 413, `python scripts/gerar_testes_llm.py gerar --perfil <perfil>` para cada perfil restante, na ordem prevista; no ajuste, `python scripts/gerar_testes_llm.py gerar --plano plano-llm-ajuste-413 --perfil aluguel-sem-especificacao --saida evidencias-ajuste-413`
- Instruções de acesso, validação e reprodução: [guia do projeto](docs/consulta-llm.md)
- Incidentes e desvios observados:
  - `aluguel-sem-especificacao` foi recusado com HTTP 413 no plano Free: a Groq estimou 8.239 tokens (prompt mais teto de 4.096 de conclusão) para um limite de 8.000 tokens por minuto (`x-request-id` `req_01m8sqgfvyew6b4rzk9bwf1ttq`, [resposta](evidencias/aluguel-sem-especificacao/tentativas/001/resposta-bruta.json)). Como o prompt e os parâmetros estão congelados, o erro se repete a cada tentativa.
  - Por orientação do docente, condensamos a análise de aluguel em [analises-ajuste-413/aluguel.md](analises-ajuste-413/aluguel.md). Mantivemos todas as classes, limites, regras AL-01 a AL-22 e obrigações de caixa-branca, só com texto mais curto. Os blocos Código e API pública ficaram idênticos (o script confere o Código contra a produção), as análises de pôquer e acadêmico não mudaram e os parâmetros da API são os mesmos. O prompt passou de 17.039 para 11.404 bytes e foi aceito (HTTP 200, `stop`). Somente `aluguel-sem-especificacao` foi consultado com o plano ajustado; as outras 11 suítes vêm do plano oficial. Por isso, as comparações com essa condição de aluguel misturam dois efeitos: a falta da especificação e uma análise mais curta.
  - O script interrompe a fila em erro HTTP persistente; por isso os perfis seguintes ao 413 foram executados com `--perfil`, um a um, na ordem do manifesto.
  - Oito perfis receberam HTTP 429 transitório na primeira tentativa e foram concluídos na repetição automática do script (tentativa `002`).
  - Todas as 12 respostas aceitas terminaram com `stop`; nenhuma foi truncada.

## Análises anteriores às consultas

Os três arquivos abaixo foram preenchidos antes da geração e registram classes de equivalência, valores-limite, tabelas de decisão e obrigações de cobertura. A parte caixa-preta usa as especificações e a caixa-branca aponta as decisões e os caminhos das implementações.

- [Aluguel](analises/aluguel.md) (versão condensada usada apenas em `aluguel-sem-especificacao`: [analises-ajuste-413/aluguel.md](analises-ajuste-413/aluguel.md))
- [Pôquer](analises/poquer.md)
- [Acadêmico](analises/academico.md)

No aluguel, a atenção ficou nas faixas de cobrança e nas combinações que permitem ou impedem descontos. No pôquer, nas entradas inválidas, na prioridade das classificações e no uso do ás. No acadêmico, nos limites de frequência e notas e na ordem dos arredondamentos. As tabelas de caixa-branca também indicam quando uma condição só é avaliada depois de outra ser atendida.

## Execuções e evidências

Todas as medições usaram `powershell -ExecutionPolicy Bypass -File scripts\medir_todos.ps1`, que executa, para cada perfil, o comando abaixo e copia os relatórios para `evidencias/<perfil>/`. A propriedade `python.executable=python` é necessária no Windows, onde `python3` não existe. Antes da medição, cada resposta foi copiada para a suíte do perfil com `python scripts/transcrever_suite.py <perfil>`, que só troca o nome da classe gerada pelo nome esperado pelo perfil; os demais ajustes estão no histórico de cada registro. Nas evidências, o nome de usuário do Windows foi substituído por `<usuario>` nos caminhos locais gravados por Surefire, JaCoCo, PIT e Maven.

| Perfil | Comando executado | Resultado da execução e justificativa, se necessário | Registro |
|---|---|---|---|
| aluguel-completa | `mvnw.cmd -B -Paluguel-completa,medir,tsdetect -Dpython.executable=python verify` | 28 testes, 0 falhas e 0 erros; após corrigir 1 oráculo da LLM pela especificação; Surefire, JaCoCo e PIT concluídos; BUILD FAILURE apenas na etapa do tsDetect (classes `@Nested`) | [registro](evidencias/aluguel-completa/registro.md) |
| aluguel-sem-codigo | `mvnw.cmd -B -Paluguel-sem-codigo,medir,tsdetect -Dpython.executable=python verify` | 23 testes, 0 falhas e 0 erros; após corrigir 2 oráculos da LLM pela especificação; Surefire, JaCoCo e PIT concluídos; tsDetect concluído; BUILD SUCCESS | [registro](evidencias/aluguel-sem-codigo/registro.md) |
| aluguel-sem-especificacao | `mvnw.cmd -B -Paluguel-sem-especificacao,medir,tsdetect -Dpython.executable=python verify` | 30 testes, 0 falhas e 0 erros; após corrigir 3 oráculos da LLM pela especificação; Surefire, JaCoCo e PIT concluídos; tsDetect concluído; BUILD SUCCESS | [registro](evidencias/aluguel-sem-especificacao/registro.md) |
| aluguel-sem-analise | `mvnw.cmd -B -Paluguel-sem-analise,medir,tsdetect -Dpython.executable=python verify` | 25 testes, 0 falhas e 0 erros; após corrigir 2 oráculos da LLM pela especificação; Surefire, JaCoCo e PIT concluídos; BUILD FAILURE apenas na etapa do tsDetect (classes `@Nested`) | [registro](evidencias/aluguel-sem-analise/registro.md) |
| poquer-completa | `mvnw.cmd -B -Ppoquer-completa,medir,tsdetect -Dpython.executable=python verify` | 20 testes, 0 falhas e 0 erros; 1 ajuste de compilação; Surefire, JaCoCo e PIT concluídos; BUILD FAILURE apenas na etapa do tsDetect (classes `@Nested`) | [registro](evidencias/poquer-completa/registro.md) |
| poquer-sem-codigo | `mvnw.cmd -B -Ppoquer-sem-codigo,medir,tsdetect -Dpython.executable=python verify` | 19 testes, 0 falhas e 0 erros; 2 ajustes de compilação; Surefire, JaCoCo e PIT concluídos; BUILD FAILURE apenas na etapa do tsDetect (classes `@Nested`) | [registro](evidencias/poquer-sem-codigo/registro.md) |
| poquer-sem-especificacao | `mvnw.cmd -B -Ppoquer-sem-especificacao,medir,tsdetect -Dpython.executable=python verify` | 21 testes, 0 falhas e 0 erros; montagem de 2 dados de teste ajustada; Surefire, JaCoCo e PIT concluídos; BUILD FAILURE apenas na etapa do tsDetect (classes `@Nested`) | [registro](evidencias/poquer-sem-especificacao/registro.md) |
| poquer-sem-analise | `mvnw.cmd -B -Ppoquer-sem-analise,medir,tsdetect -Dpython.executable=python verify` | 17 testes, 0 falhas e 0 erros; montagem de 1 dado de teste ajustada; Surefire, JaCoCo e PIT concluídos; BUILD FAILURE apenas na etapa do tsDetect (classes `@Nested`) | [registro](evidencias/poquer-sem-analise/registro.md) |
| academico-completa | `mvnw.cmd -B -Pacademico-completa,medir,tsdetect -Dpython.executable=python verify` | 23 testes, 0 falhas e 0 erros; Surefire, JaCoCo e PIT concluídos; BUILD FAILURE apenas na etapa do tsDetect (classes `@Nested`) | [registro](evidencias/academico-completa/registro.md) |
| academico-sem-codigo | `mvnw.cmd -B -Pacademico-sem-codigo,medir,tsdetect -Dpython.executable=python verify` | 23 testes, 0 falhas e 0 erros; Surefire, JaCoCo e PIT concluídos; BUILD FAILURE apenas na etapa do tsDetect (classes `@Nested`) | [registro](evidencias/academico-sem-codigo/registro.md) |
| academico-sem-especificacao | `mvnw.cmd -B -Pacademico-sem-especificacao,medir,tsdetect -Dpython.executable=python verify` | 24 testes, 0 falhas e 0 erros; após corrigir 1 oráculo da LLM pela especificação; Surefire, JaCoCo e PIT concluídos; BUILD FAILURE apenas na etapa do tsDetect (classes `@Nested`) | [registro](evidencias/academico-sem-especificacao/registro.md) |
| academico-sem-analise | `mvnw.cmd -B -Pacademico-sem-analise,medir,tsdetect -Dpython.executable=python verify` | 24 testes, 0 falhas e 0 erros; Surefire, JaCoCo e PIT concluídos; BUILD FAILURE apenas na etapa do tsDetect (classes `@Nested`) | [registro](evidencias/academico-sem-analise/registro.md) |

## Métricas por perfil

Em testes executados, registrem o total do Surefire e informem falhas, erros e ignorados nas colunas próprias. Em exclusões, contem os testes removidos antes da execução. Para linhas e ramos, usem o contador da classe principal no XML JaCoCo. Para mutação, contem apenas `KILLED` como mortos e incluam todos os mutantes reportados no denominador. Em outros estados, discriminem os nomes e as contagens.

| Perfil | Testes no Surefire | Falhas | Erros | Ignorados | Exclusões | Linhas cobertas/total | Ramos cobertos/total | KILLED/total | SURVIVED | NO_COVERAGE | TIMED_OUT | Outros estados |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| aluguel-completa | 28 | 0 | 0 | 0 | 0 | 54/54 | 45/48 | 35/40 | 5 | 0 | 0 | 0 |
| aluguel-sem-codigo | 23 | 0 | 0 | 0 | 0 | 54/54 | 45/48 | 34/40 | 6 | 0 | 0 | 0 |
| aluguel-sem-especificacao | 30 | 0 | 0 | 0 | 0 | 53/54 | 46/48 | 33/40 | 7 | 0 | 0 | 0 |
| aluguel-sem-analise | 25 | 0 | 0 | 0 | 0 | 54/54 | 45/48 | 36/40 | 4 | 0 | 0 | 0 |
| poquer-completa | 20 | 0 | 0 | 0 | 0 | 45/45 | 45/46 | 35/36 | 1 | 0 | 0 | 0 |
| poquer-sem-codigo | 19 | 0 | 0 | 0 | 0 | 45/45 | 45/46 | 35/36 | 1 | 0 | 0 | 0 |
| poquer-sem-especificacao | 21 | 0 | 0 | 0 | 0 | 45/45 | 46/46 | 36/36 | 0 | 0 | 0 | 0 |
| poquer-sem-analise | 17 | 0 | 0 | 0 | 0 | 45/45 | 46/46 | 36/36 | 0 | 0 | 0 | 0 |
| academico-completa | 23 | 0 | 0 | 0 | 0 | 22/23 | 21/22 | 25/27 | 2 | 0 | 0 | 0 |
| academico-sem-codigo | 23 | 0 | 0 | 0 | 0 | 22/23 | 22/22 | 22/27 | 5 | 0 | 0 | 0 |
| academico-sem-especificacao | 24 | 0 | 0 | 0 | 0 | 22/23 | 22/22 | 26/27 | 1 | 0 | 0 | 0 |
| academico-sem-analise | 24 | 0 | 0 | 0 | 0 | 22/23 | 22/22 | 19/27 | 8 | 0 | 0 | 0 |

Os valores são da execução final, depois dos ajustes listados em cada registro. As falhas das execuções originais estão em `execucao-original-com-falha.log` (aluguel-completa e aluguel-sem-especificacao) e nos históricos de ajustes. Em `academico-sem-analise`, os 24 testes do Surefire vêm de 15 métodos, porque três deles são `@ParameterizedTest`. A linha não coberta nas quatro suítes do acadêmico é a declaração da classe (linha 7): ela só tem métodos estáticos e nunca é instanciada.

## Test smells por perfil

Usem o `summary.json` do tsDetect para registrar os métodos reconhecidos e as contagens. Listem os tipos com ocorrência positiva e indiquem a evidência. Se a medição estiver indisponível, usem `ND` e expliquem o motivo.

| Perfil | Métodos reconhecidos | Total de ocorrências | Tipos e contagens | Evidência ou justificativa de ND |
|---|---|---|---|---|
| aluguel-completa | ND | ND | ND | O tsDetect reconheceu 8 de 28 métodos; os demais estão em classes `@Nested`, que a ferramenta não percorre. O `quality.py` recusou com "Abrangência divergente por classe"; ver [registro](evidencias/aluguel-completa/registro.md) |
| aluguel-sem-codigo | 23 | 40 | Lazy Test: 23, Magic Number Test: 17 | [summary.json](evidencias/aluguel-sem-codigo/tsdetect/summary.json) |
| aluguel-sem-especificacao | 30 | 31 | Lazy Test: 30, Magic Number Test: 1 | [summary.json](evidencias/aluguel-sem-especificacao/tsdetect/summary.json) |
| aluguel-sem-analise | ND | ND | ND | Todos os testes estão em classes `@Nested`, que a ferramenta não percorre. O `quality.py` recusou com "Arquivo sem testes reconhecidos"; ver [registro](evidencias/aluguel-sem-analise/registro.md) |
| poquer-completa | ND | ND | ND | Todos os testes estão em classes `@Nested`, que a ferramenta não percorre. O `quality.py` recusou com "Arquivo sem testes reconhecidos"; ver [registro](evidencias/poquer-completa/registro.md) |
| poquer-sem-codigo | ND | ND | ND | Todos os testes estão em classes `@Nested`, que a ferramenta não percorre. O `quality.py` recusou com "Arquivo sem testes reconhecidos"; ver [registro](evidencias/poquer-sem-codigo/registro.md) |
| poquer-sem-especificacao | ND | ND | ND | Todos os testes estão em classes `@Nested`, que a ferramenta não percorre. O `quality.py` recusou com "Arquivo sem testes reconhecidos"; ver [registro](evidencias/poquer-sem-especificacao/registro.md) |
| poquer-sem-analise | ND | ND | ND | Todos os testes estão em classes `@Nested`, que a ferramenta não percorre. O `quality.py` recusou com "Arquivo sem testes reconhecidos"; ver [registro](evidencias/poquer-sem-analise/registro.md) |
| academico-completa | ND | ND | ND | O tsDetect reconheceu 16 de 23 métodos; os demais estão em classes `@Nested`, que a ferramenta não percorre. O `quality.py` recusou com "Abrangência divergente por classe"; ver [registro](evidencias/academico-completa/registro.md) |
| academico-sem-codigo | ND | ND | ND | Todos os testes estão em classes `@Nested`, que a ferramenta não percorre. O `quality.py` recusou com "Arquivo sem testes reconhecidos"; ver [registro](evidencias/academico-sem-codigo/registro.md) |
| academico-sem-especificacao | ND | ND | ND | O tsDetect reconheceu 15 de 24 métodos; os demais estão em classes `@Nested`, que a ferramenta não percorre. O `quality.py` recusou com "Abrangência divergente por classe"; ver [registro](evidencias/academico-sem-especificacao/registro.md) |
| academico-sem-analise | ND | ND | ND | Todos os testes estão em classes `@Nested`, que a ferramenta não percorre. O `quality.py` recusou com "Arquivo sem testes reconhecidos"; ver [registro](evidencias/academico-sem-analise/registro.md) |

A LLM organizou em classes `@Nested` dez das doze suítes; só `aluguel-sem-codigo` e `aluguel-sem-especificacao` ficaram planas e puderam ser medidas. Não reestruturamos as suítes para não alterar o código gerado. A análise qualitativa de smells das demais está na discussão.

## Comparação entre condições

Calculem Completa menos cada ablação a partir das frações e arredondem apenas o resultado. Justifiquem `ND` quando a comparação estiver indisponível.

| Funcionalidade | Comparação | Δ linhas (pp) | Δ ramos (pp) | Δ mutação (pp) | Justificativa para ND |
|---|---|---|---|---|---|
| aluguel | Completa − Sem código | 0,00 | 0,00 | +2,50 | Não se aplica |
| aluguel | Completa − Sem especificação | +1,85 | -2,08 | +5,00 | Não se aplica. A condição foi gerada com a análise condensada do ajuste 413; ver incidentes. |
| aluguel | Completa − Sem análise | 0,00 | 0,00 | -2,50 | Não se aplica |
| poquer | Completa − Sem código | 0,00 | 0,00 | 0,00 | Não se aplica |
| poquer | Completa − Sem especificação | 0,00 | -2,17 | -2,78 | Não se aplica |
| poquer | Completa − Sem análise | 0,00 | -2,17 | -2,78 | Não se aplica |
| academico | Completa − Sem código | 0,00 | -4,55 | +11,11 | Não se aplica |
| academico | Completa − Sem especificação | 0,00 | -4,55 | -3,70 | Não se aplica |
| academico | Completa − Sem análise | 0,00 | -4,55 | +22,22 | Não se aplica |

Valores positivos indicam vantagem da suíte Completa. Os percentuais de cada suíte estão na discussão.

## Referência externa com EvoSuite

| Funcionalidade | Linhas cobertas/total | Ramos cobertos/total | KILLED/total | Evidência ou motivo de ND | Comparação com a LLM |
|---|---|---|---|---|---|
| aluguel | ND | ND | ND | Resultados do EvoSuite não recebidos pelo grupo até a elaboração deste relatório | ND |
| poquer | ND | ND | ND | Resultados do EvoSuite não recebidos pelo grupo até a elaboração deste relatório | ND |
| academico | ND | ND | ND | Resultados do EvoSuite não recebidos pelo grupo até a elaboração deste relatório | ND |

## Discussão

Para cada funcionalidade, citem IDs dos casos, métodos JUnit ou trechos das evidências. Comparem as quatro suítes lado a lado e expliquem as diferenças e o efeito da análise do grupo. Expliquem os test smells mais relevantes com exemplos das suítes. Identifiquem regras omitidas, redundâncias ou oráculos fracos quando observados e indiquem como revisariam os testes.

Resumo das quatro suítes por funcionalidade (linhas / ramos / mutantes mortos):

| Funcionalidade | Completa | Sem código | Sem especificação | Sem análise |
|---|---|---|---|---|
| aluguel | 100% / 93,75% / 87,50% (28 testes) | 100% / 93,75% / 85,00% (23) | 98,15% / 95,83% / 82,50% (30)¹ | 100% / 93,75% / 90,00% (25) |
| poquer | 100% / 97,83% / 97,22% (20) | 100% / 97,83% / 97,22% (19) | 100% / 100% / 100% (21) | 100% / 100% / 100% (17) |
| academico | 95,65% / 95,45% / 92,59% (23) | 95,65% / 100% / 81,48% (23) | 95,65% / 100% / 96,30% (24) | 95,65% / 100% / 70,37% (24 execuções de 15 métodos) |

¹ Gerada com a análise condensada do ajuste 413.

- **aluguel:** a cobertura de linhas ficou praticamente saturada nas quatro condições, e as diferenças aparecem nos ramos e na mutação. As suítes Completa, Sem código e Sem análise deixaram os mesmos ramos sem cobertura nas decisões de fidelidade (linhas 83 e 87 de `CalculadoraCustoLocacao`): nenhuma delas testou PRATA com menos de 7 diárias (AL-11), OURO com menos de 5 (AL-13) nem OURO com atraso anterior. Essas regras estavam explícitas na tabela de decisão do grupo, mas a LLM não as transformou em testes nem com a análise no prompt. A Sem especificação, que recebeu só código e análise, foi a única a seguir as obrigações de caixa-branca uma a uma (`valorDiariaEconomico/Intermediario/SUV`, `fidelidadePrataInvalidaDuracao`, `fidelidadeOuroInvalidaDuracao`) e por isso teve mais ramos cobertos (95,83%). Em compensação, ela não testou nenhum excedente de 1 a 100 km (AL-16; linha 112 sem cobertura) e teve a menor mutação (82,50%). Os mutantes sobreviventes são quase todos de fronteira (`ConditionalsBoundaryMutator`): `numeroDiarias <= 14` (linha 68) sobreviveu nas quatro suítes, porque nenhuma testou 14 diárias, e `quilometrosExcedentes <= 100` e `<= 300` (linhas 110 e 114) sobreviveram porque nenhuma testou excedente de exatamente 100 ou 300 km. O mutante da linha 103 (`<= 0` para `< 0`) é equivalente: com excedente 0 o custo é 0 em qualquer tarifa. A comparação principal, Completa − Sem análise, deu 0 pp em linhas e ramos e −2,50 pp em mutação: a Sem análise matou um mutante a mais só porque escolheu 6 diárias em `desconto5PorCentoPara6DiasIntermediario`, enquanto a Completa usou 4 em `desconto5Porcento`. No aluguel, portanto, a análise do grupo não melhorou as métricas. O problema mais grave foi a correção dos oráculos: as quatro suítes tinham resultados esperados errados (8 testes ao todo), sempre em contas que combinam regras. Em `SuiteCompleta.Seguro.seguroCompleto`, `SuiteSemAnalise.Quilometragem.semCustoQuandoDentroDaFranquia` e `SuiteSemEspecificacao.seguroCompleto`, a LLM esqueceu o desconto de 5% para 3 a 6 diárias (AL-06); em `SuiteSemEspecificacao.fidelidadePrataValida`, aplicou 5% em vez de 10% para 7 diárias (AL-07); em `SuiteSemCodigo.atraso20PorCento` e `combinacaoCompleta`, cobrou o atraso de 2 a 3 h uma vez só, em vez de por hora (AL-20). Este último erro só apareceu na condição sem código, em que a LLM dependia da frase da especificação ("20% da diária sem desconto por hora"), que admite leitura ambígua. Todos foram corrigidos pela especificação e estão nos registros. Também há redundância: em `aluguel/SuiteCompleta`, `semDesconto`, `Seguro.semSeguro` e `Atraso.isentoZero` fazem exatamente a mesma chamada (1 diária, ECONOMICO, sem extras).

- **poquer:** foi a funcionalidade com métricas mais altas e mais parecidas entre as condições: 100% de linhas nas quatro e mutação entre 97,22% e 100%. O único mutante sobrevivente, na Completa e na Sem código, está na linha 15 de `Mao` (`valores.size() != 5 || naipes.size() != 5`). Essas suítes nunca testaram a lista de naipes com tamanho errado e a de valores correta, então a segunda condição nunca decidiu sozinha. A Sem especificação (`deveLancarIllegalArgumentExceptionQuandoTamanhoInvalidoNaipes`) e a Sem análise (segundo `assertThrows` de `tamanhoInvalido`) fizeram esse teste. A obrigação estava na nossa análise ("primeira lista correta e segunda errada"), mas a Completa não a seguiu. Por isso, Completa − Sem análise ficou em −2,17 pp de ramos e −2,78 pp de mutação. Atribuímos a falta de efeito da análise ao domínio conhecido: as regras do pôquer são populares, e mesmo sem código, especificação ou análise a LLM produziu um teste para cada classificação (PQ-05 a PQ-14). As métricas, porém, não mostram regras omitidas que o código trata "de graça": a Completa não testou a passagem inválida de rei para ás (por exemplo, K-A-2-3-4), classe destacada na nossa análise, enquanto as outras três testaram (`passagemReiParaAsInvalidaNaoEhSequencia`, `naoDeveReconhecerSequenciaInvalidaComAsNoMeio` e `sequenciaQuebrada`). Os problemas desta funcionalidade foram de construção, e não de oráculo: em duas suítes a LLM inventou constantes que não existem (`ValorCarta.JACK` e `ValorCarta.J`, embora a API pública liste `VALETE`) e deixou uma variável inexistente (`correto`) depois de declarar `corretos`; em outras duas montou dados com `List.of(..., null, ...)`, que lança `NullPointerException` antes do `assertThrows`. Esses testes passariam pelo motivo errado se o oráculo fosse justamente `NullPointerException` fora do `assertThrows`; corrigimos só a montagem.

- **academico:** foi a funcionalidade em que a análise mais fez diferença. A comparação principal, Completa − Sem análise, deu +22,22 pp de mutação (92,59% contra 70,37%), o maior efeito do estudo. Os 8 mutantes que sobreviveram na Sem análise são todos de fronteira e correspondem exatamente aos valores-limite da nossa tabela: frequência 0 e 100 (linha 24), média exatamente 3 (linha 34), frequência 74/75 (linhas 35 e 37), média exatamente 7 (linha 40) e notas 0 e 10 (linha 52). A Sem análise também foi a menor suíte (15 métodos e 1.662 tokens de resposta, contra cerca de 2.400 a 2.900 nas outras condições). A Completa tem testes de fronteira explícitos (`boundaryFrequency75`, `boundaryFrequency74`, `averageRoundingBoundarySeven`, `boundaryNoteThree`), e a Sem especificação, que também recebeu a análise, nomeou os testes pelos IDs da nossa tabela de decisão (`ac04Remf`, `ac07AprLimite`, `ac08AprnLimite`, `frequencia74Remf`, `frequencia75Rep`, `notaZeroValida`, `notaDezValida`), o que mostra a análise guiando a escolha dos casos; ela chegou a 96,30%. A Sem código recebeu a análise, mas ainda deixou 5 mutantes vivos, por não testar notas exatamente 0 e 10 nem frequências 0 e 100. A Completa perdeu um ramo (linha 44) por causa de um oráculo fraco: `recDueToLowNote` deveria exercitar AC-10 (média de 5 a 7 com uma nota abaixo de 3), mas usa notas 5, 6 e 2,9, cuja média é 4,6, e cai em REC pela média baixa (AC-09). O teste passa, mas não verifica a regra que o nome promete. O único oráculo errado foi `academico/SuiteSemEspecificacao.notaZeroValida`, que esperava REPF com 80% de frequência; o comentário gerado mostra o raciocínio contraditório da LLM, e corrigimos para REC (AC-09).

### Test smells

Só `aluguel-sem-codigo` e `aluguel-sem-especificacao` puderam ser medidas, porque as outras dez usam classes `@Nested`, que o tsDetect não percorre. Nas duas medidas, o smell dominante é **Lazy Test** (23 de 23 e 30 de 30 métodos): todos os testes chamam o mesmo método de produção, `calcularCustoLocacao`. Isso decorre da API de um único método e não indica um problema real dos testes. Considerando o tamanho, a Sem código tem 1,74 ocorrência por método (40 em 23) e a Sem especificação, 1,03 (31 em 30). A diferença está em **Magic Number Test**: 17 ocorrências na Sem código contra 1 na Sem especificação. A Sem código passa os valores literais direto na asserção, como em `assertEquals(esperado, calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 2, ...))`, enquanto a Sem especificação guarda o resultado numa variável (`BigDecimal total = calc.calcularCustoLocacao(...)`) antes de comparar. Na leitura manual das suítes não medidas, os problemas mais relevantes são: testes duplicados (`aluguel/SuiteCompleta`: `semDesconto`, `semSeguro` e `isentoZero`); vários `assertThrows` no mesmo método (`poquer/SuiteSemAnalise.elementoNulo`), que dificultam saber qual caso falhou; e nomes que não correspondem ao caso exercitado (`academico/SuiteCompleta.recDueToLowNote`). Os comentários com a conta esperada, presentes em quase todas as suítes de aluguel, ajudaram a localizar os erros de oráculo, mas também mostram que a LLM "calcula" o esperado sem conferir as regras combinadas. Como melhoria, proporíamos dar nome aos valores de entrada e aos esperados (por exemplo, `DIARIAS_FAIXA_5_PORCENTO = 3`), o que elimina os Magic Numbers e deixa a regra testada visível no próprio teste; Lazy Test não tem correção útil aqui, porque a classe expõe um único método. Os achados das suítes medidas foram preservados como gerados.

### Efeito da análise do grupo e o que mudaríamos

O efeito da análise dependeu da funcionalidade. No acadêmico, em que o comportamento depende de várias fronteiras numéricas, ela foi decisiva (+22,22 pp de mutação). No pôquer, domínio conhecido pela LLM, e no aluguel, cujos problemas foram aritméticos, o efeito foi nulo ou levemente negativo. Mesmo com a análise no prompt, a LLM ignorou parte das regras explícitas nela (AL-11, AL-13 e AL-16 no aluguel; tamanho só da lista de naipes no pôquer) e errou 9 oráculos, 8 deles no aluguel. Mudaríamos o projeto de testes em quatro pontos: (1) escrever na análise os dois lados de cada fronteira (2 e 3, 6 e 7, 14 e 15 diárias; excedente 100 e 101, 300 e 301; 1 h e 2 h de atraso), porque a LLM tende a escolher um valor no meio da classe, e os mutantes que sobreviveram são exatamente desses pontos; (2) pedir um teste por regra da tabela de decisão, identificado pelo ID, como a LLM fez espontaneamente na suíte acadêmica sem especificação; (3) conferir todo oráculo contra a especificação antes de aceitar a suíte, porque testes que passam no código podem esconder resultados esperados escritos por raciocínio errado, como aconteceu nas quatro suítes de aluguel; (4) remover os testes duplicados e separar os `assertThrows` agrupados num mesmo método.

## Checkpoint 3 — Prompts completos e dados iniciais

- Plano oficial preparado e verificado com `preparar` e `verificar` e congelado no commit `8b86f05` em 01/12/2026, antes da primeira consulta oficial. Manifesto: [plano-llm/manifesto.json](plano-llm/manifesto.json).
- Consultas oficiais iniciadas em 01/12/2026 às 21:15 UTC ([eventos.jsonl](evidencias/eventos.jsonl)). Python 3.12.10 no Windows 11.
- Resultado: 11 de 12 perfis com HTTP 200 e motivo de término `stop`, sem respostas truncadas.
- Incidente: `aluguel-sem-especificacao` foi recusado com HTTP 413. A Groq informou "Request too large… TPM: Limit 8000, Requested 8239" (`x-request-id` `req_01m8sqgfvyew6b4rzk9bwf1ttq`). O erro é determinístico no plano Free, porque o prompt congelado mais o teto de 4.096 tokens excedem o limite por minuto. Não alteramos prompts nem parâmetros e solicitamos orientação ao docente. Como o script interrompe a fila nesse erro, os perfis seguintes foram executados individualmente com `--perfil`, na ordem prevista.
- Vários perfis receberam HTTP 429 transitório e foram concluídos na nova tentativa automática do script.
- Primeira medição: `aluguel-completa`, com 28 testes, 54/54 linhas, 45/48 ramos e 35/40 mutantes mortos. Houve um oráculo incorreto corrigido pela especificação, e o tsDetect ficou ND por não reconhecer classes `@Nested` ([registro](evidencias/aluguel-completa/registro.md)).
