# Registro de execução

- Perfil: poquer-sem-especificacao
- Consulta e tentativas: [tentativas/002](tentativas/002/metadados.json) (a tentativa 001 recebeu HTTP 429 e foi repetida automaticamente pelo script)
- Estado final da geração: ok (HTTP 200, motivo de término `stop`, 3802 tokens de prompt e 2673 de conclusão)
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

Arquivos indisponíveis: `tsdetect/summary.json`. Motivo: todos os testes gerados pela LLM estão dentro de classes `@Nested` do JUnit 5, que o tsDetect não percorre. O `scripts/quality.py` recusou a medição com "Arquivo sem testes reconhecidos pelo tsDetect" (ver `execucao.log`). Por isso o Maven termina com BUILD FAILURE na etapa do tsDetect, depois de Surefire, JaCoCo e PIT concluídos. A suíte não foi reestruturada, para preservar o código gerado.

## Histórico de ajustes

| Caso ou método | Situação original | Alteração ou exclusão | Motivo e regra da especificação, se aplicável |
|---|---|---|---|
| Declaração da classe | `class MaoTest` | Renomeada para `SuiteSemEspecificacao` | Ajuste de integração: o perfil executa `br.com.poquer.SuiteSemEspecificacao`. Nenhum teste alterado por isso. |
| `deveLancarNullPointerExceptionQuandoElementoValorNulo` e `...ElementoNaipeNulo` | Montava a lista com `List.of(..., null, ...)` | Trocado por `java.util.Arrays.asList(...)` | `List.of` rejeita `null` ao montar o dado de teste, fora do `assertThrows`, e o teste quebrava antes de chamar `Mao`. A exceção esperada continua a mesma (PQ-02). |
