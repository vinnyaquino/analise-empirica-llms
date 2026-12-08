# Registro de execução

- Perfil: aluguel-sem-analise
- Consulta e tentativas: [tentativas/001](tentativas/001/metadados.json)
- Estado final da geração: ok (HTTP 200, motivo de término `stop`, 2086 tokens de prompt e 2817 de conclusão)
- Ocorrências e decisões do grupo: 2 ajuste(s) além da troca do nome da classe (ver histórico); tsDetect indisponível (ver abaixo).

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

Arquivos indisponíveis: `tsdetect/summary.json`. Motivo: todos os testes gerados pela LLM estão dentro de classes `@Nested` do JUnit 5, que o tsDetect não percorre. O `scripts/quality.py` recusou a medição com "Arquivo sem testes reconhecidos pelo tsDetect" (ver `execucao.log`). Por isso o Maven termina com BUILD FAILURE na etapa do tsDetect, depois de Surefire, JaCoCo e PIT concluídos. A suíte não foi reestruturada, para preservar o código gerado.

## Histórico de ajustes

| Caso ou método | Situação original | Alteração ou exclusão | Motivo e regra da especificação, se aplicável |
|---|---|---|---|
| Declaração da classe | `class CalculadoraCustoLocacaoTest` | Renomeada para `SuiteSemAnalise` | Ajuste de integração: o perfil executa `br.com.aluguelcarros.SuiteSemAnalise`. Nenhum teste alterado por isso. |
| `Quilometragem.semCustoQuandoDentroDaFranquia` | Esperava `360.00` (3 diárias ECONOMICO, 300 km) | Valor esperado corrigido para `342.00` | Oráculo incorreto: omitiu o desconto de 5% para 3 a 6 diárias (AL-06). 360 × 0,95 = 342,00. |
| `Quilometragem.tarifa1_50AcimaDe300KmExcedente` | Esperava `1080.00` (4 diárias, 400 km excedentes) | Valor esperado corrigido para `1056.00` | Mesmo erro (AL-06): 480 × 0,95 + 400 × 1,50 = 456 + 600 = 1056,00. |
