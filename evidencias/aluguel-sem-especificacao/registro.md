# Registro de execução

- Perfil: aluguel-sem-especificacao
- Consulta e tentativas: tentativa original [tentativas/001](tentativas/001/metadados.json) com HTTP 413; consulta ajustada em [evidencias-ajuste-413/aluguel-sem-especificacao/tentativas/001](../../evidencias-ajuste-413/aluguel-sem-especificacao/tentativas/001/metadados.json)
- Estado final da geração: ok (HTTP 200, motivo de término `stop`, 3260 tokens de prompt e 3853 de conclusão)
- Ocorrências e decisões do grupo: o prompt oficial foi recusado pela Groq (HTTP 413, 8.239 tokens solicitados contra limite de 8.000 por minuto). Por orientação do docente, a análise de aluguel foi condensada em `analises-ajuste-413/aluguel.md`, sem retirar critérios, e o perfil foi consultado com o plano `plano-llm-ajuste-413/`; 3 ajuste(s) além da troca do nome da classe (ver histórico); tsDetect medido.

## Arquivos do perfil

| Evidência | Caminho relativo a este registro |
|---|---|
| Prompt enviado | `prompt.md` (oficial, recusado); ajustado em `../../evidencias-ajuste-413/aluguel-sem-especificacao/prompt.md` |
| Corpo completo da requisição enviada, com instruções de sistema quando usadas e sem credenciais | `requisicao.json` (oficial); ajustado em `../../evidencias-ajuste-413/aluguel-sem-especificacao/requisicao.json` |
| Respostas e metadados por tentativa | `tentativas/` e `../../evidencias-ajuste-413/aluguel-sem-especificacao/tentativas/` |
| Saída da execução Maven | `execucao.log` (execução original com falha: `execucao-original-com-falha.log`) |
| Surefire | `surefire/` |
| JaCoCo | `jacoco/` |
| PIT | `pit/` |
| tsDetect | `tsdetect/test-smells.csv` e `tsdetect/summary.json` |

Arquivos indisponíveis: nenhum.

## Histórico de ajustes

| Caso ou método | Situação original | Alteração ou exclusão | Motivo e regra da especificação, se aplicável |
|---|---|---|---|
| Declaração da classe | `class CalculadoraCustoLocacaoTest` | Renomeada para `SuiteSemEspecificacao` | Ajuste de integração: o perfil executa `br.com.aluguelcarros.SuiteSemEspecificacao`. Nenhum teste alterado por isso. |
| `fidelidadePrataValida` | Esperava `758.10` (PRATA, 7 diárias) | Valor esperado corrigido para `718.20` | Oráculo incorreto: 7 diárias têm 10% de desconto por duração (AL-07), não 5%. 840 × 0,90 = 756; fidelidade 5% → 718,20 (AL-12). |
| `fidelidadePrataComAtrasoAnterior` | Esperava `798.00` | Valor esperado corrigido para `756.00` | Mesmo erro de faixa (AL-07); com atraso anterior não há fidelidade (AL-09): 840 × 0,90 = 756,00. |
| `seguroCompleto` | Esperava `495.00` para 3 diárias com seguro COMPLETO | Valor esperado corrigido para `477.00` | Oráculo incorreto: omitiu o desconto de 5% para 3 a 6 diárias (AL-06). 342 + 135 = 477,00. Falha original em `execucao-original-com-falha.log`. |
