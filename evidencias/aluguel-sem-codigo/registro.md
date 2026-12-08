# Registro de execução

- Perfil: aluguel-sem-codigo
- Consulta e tentativas: [tentativas/001](tentativas/001/metadados.json)
- Estado final da geração: ok (HTTP 200, motivo de término `stop`, 3592 tokens de prompt e 3770 de conclusão)
- Ocorrências e decisões do grupo: 2 ajuste(s) além da troca do nome da classe (ver histórico); tsDetect medido.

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
| tsDetect | `tsdetect/test-smells.csv` e `tsdetect/summary.json` |

Arquivos indisponíveis: nenhum.

## Histórico de ajustes

| Caso ou método | Situação original | Alteração ou exclusão | Motivo e regra da especificação, se aplicável |
|---|---|---|---|
| Declaração da classe | `class CalculadoraCustoLocacaoTest` | Renomeada para `SuiteSemCodigo` | Ajuste de integração: o perfil executa `br.com.aluguelcarros.SuiteSemCodigo`. Nenhum teste alterado por isso. |
| `atraso20PorCento` | Esperava `144.00` (1 diária, 2 h de atraso) | Valor esperado corrigido para `168.00` | Oráculo incorreto: a especificação cobra 20% da diária sem desconto **por hora** de atraso entre 2 e 3 h (AL-20). 120 + 2 × 24 = 168,00. |
| `combinacaoCompleta` | Esperava `1962.40` (SUV, 6 diárias, 3 h de atraso) | Valor esperado corrigido para `2074.40` | Mesmo erro: atraso de 3 h custa 3 × 56 = 168, e não 56 (AL-20). 1436,40 + 270 + 200 + 168 = 2074,40. |
