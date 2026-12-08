# Registro de execução

- Perfil: aluguel-completa
- Consulta e tentativas: [tentativas/001](tentativas/001/metadados.json)
- Estado final da geração: ok (HTTP 200, motivo de término `stop`, 4912 tokens de prompt e 3714 de conclusão)
- Ocorrências e decisões do grupo: 1 ajuste(s) além da troca do nome da classe (ver histórico); tsDetect indisponível (ver abaixo).

## Arquivos do perfil

| Evidência | Caminho relativo a este registro |
|---|---|
| Prompt enviado | `prompt.md` |
| Corpo completo da requisição enviada, com instruções de sistema quando usadas e sem credenciais | `requisicao.json` |
| Respostas e metadados por tentativa | `tentativas/` |
| Saída da execução Maven | `execucao.log` (execução original com falha: `execucao-original-com-falha.log`) |
| Surefire | `surefire/` |
| JaCoCo | `jacoco/` |
| PIT | `pit/` |
| tsDetect | `tsdetect/test-smells.csv` (parcial); `summary.json` indisponível |

Arquivos indisponíveis: `tsdetect/summary.json`. Motivo: o tsDetect reconheceu apenas 8 dos 28 métodos executados pelo Surefire, porque não percorre as classes `@Nested` do JUnit 5 geradas pela LLM. O `scripts/quality.py` recusou a medição com "Abrangência divergente por classe" (ver `execucao.log`). Por isso o Maven termina com BUILD FAILURE na etapa do tsDetect, depois de Surefire, JaCoCo e PIT concluídos. A suíte não foi reestruturada, para preservar o código gerado.

## Histórico de ajustes

| Caso ou método | Situação original | Alteração ou exclusão | Motivo e regra da especificação, se aplicável |
|---|---|---|---|
| Declaração da classe | `class CalculadoraCustoLocacaoTest` | Renomeada para `SuiteCompleta` | Ajuste de integração: o perfil executa `br.com.aluguelcarros.SuiteCompleta`. Nenhum teste alterado por isso. |
| `Seguro.seguroCompleto` | Esperava `495.00` para 3 diárias ECONOMICO com seguro COMPLETO | Valor esperado corrigido para `477.00` | Oráculo incorreto: a LLM omitiu o desconto de 5% para 3 a 6 diárias (AL-06). 360 × 0,95 + 3 × 45 = 477,00. Falha original em `execucao-original-com-falha.log`. |
