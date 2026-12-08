# Registro de execução

- Perfil: academico-sem-especificacao
- Consulta e tentativas: [tentativas/002](tentativas/002/metadados.json) (a tentativa 001 recebeu HTTP 429 e foi repetida automaticamente pelo script)
- Estado final da geração: ok (HTTP 200, motivo de término `stop`, 3105 tokens de prompt e 2895 de conclusão)
- Ocorrências e decisões do grupo: 1 ajuste(s) além da troca do nome da classe (ver histórico); tsDetect indisponível (ver abaixo).

## Arquivos do perfil

| Evidência | Caminho relativo a este registro |
|---|---|
| Prompt enviado | `prompt.md` |
| Corpo completo da requisição enviada, com instruções de sistema quando usadas e sem credenciais | `requisicao.json` |
| Respostas e metadados por tentativa | `tentativas/` |
| Saída da execução Maven | `execucao.log` |
| Surefire | `surefire/` |
| JaCoCo | `jacoco/` |
| PIT | `pit/` |
| tsDetect | `tsdetect/test-smells.csv` (parcial); `summary.json` indisponível |

Arquivos indisponíveis: `tsdetect/summary.json`. Motivo: o tsDetect reconheceu apenas 15 dos 24 métodos executados pelo Surefire, porque não percorre as classes `@Nested` do JUnit 5 geradas pela LLM. O `scripts/quality.py` recusou a medição com "Abrangência divergente por classe" (ver `execucao.log`). Por isso o Maven termina com BUILD FAILURE na etapa do tsDetect, depois de Surefire, JaCoCo e PIT concluídos. A suíte não foi reestruturada, para preservar o código gerado.

## Histórico de ajustes

| Caso ou método | Situação original | Alteração ou exclusão | Motivo e regra da especificação, se aplicável |
|---|---|---|---|
| Declaração da classe | `class ConsolidacaoParcialTest` | Renomeada para `SuiteSemEspecificacao` | Ajuste de integração: o perfil executa `br.com.academico.SuiteSemEspecificacao`. Nenhum teste alterado por isso. |
| `notaZeroValida` | Esperava `REPF` para notas 0, 0, 10 e frequência 80 | Valor esperado corrigido para `REC` | Oráculo incorreto: REPF exige frequência abaixo de 75%. Com 80% e média 3,3, a regra é AC-09 (recuperação). |
