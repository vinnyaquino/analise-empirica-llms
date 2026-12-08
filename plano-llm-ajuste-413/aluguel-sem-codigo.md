Você é especialista em testes unitários Java com JUnit 5. Use o material fornecido para projetar os casos de teste, escolher as entradas e determinar os resultados ou exceções esperados. Responda somente com o código Java completo da suíte JUnit 5, incluindo o pacote e os imports necessários. Entregue o código em texto puro, sem cercas de Markdown nem explicações.

# Custo de locação de carro

## API pública

Classe `CalculadoraCustoLocacao` no pacote `br.com.aluguelcarros`. O tipo `BigDecimal` é de `java.math`.

```java
public CalculadoraCustoLocacao()
public BigDecimal calcularCustoLocacao(CategoriaVeiculo categoria, NivelCliente nivelCliente,
    int numeroDiarias, int quilometrosRodados, int horasAtraso, TipoSeguro seguro,
    boolean possuiAtrasoAnterior)
```

- `CategoriaVeiculo` — `ECONOMICO`, `INTERMEDIARIO`, `SUV`.
- `NivelCliente` — `COMUM`, `PRATA`, `OURO`.
- `TipoSeguro` — `SEM_SEGURO`, `BASICO`, `COMPLETO`.

## Especificação

### Entradas válidas

Informe categoria, nível e seguro. O número de diárias deve ser positivo. Quilometragem rodada e horas de atraso devem ser inteiros não negativos. `possuiAtrasoAnterior` indica se o cliente tem registro de atraso anterior.

### Resultados e exceções

O total em reais soma diárias após descontos, quilometragem excedente, seguro e atraso. O retorno é um `BigDecimal` com duas casas decimais e arredondamento `HALF_UP`.

| Componente | Regra |
|---|---|
| Diária | `ECONOMICO` R$ 120, `INTERMEDIARIO` R$ 180, `SUV` R$ 280. |
| Desconto por duração | Sobre as diárias brutas: 1–2 → 0%, 3–6 → 5%, 7–14 → 10%, 15 ou mais → 15%. |
| Fidelidade | Sobre as diárias após o desconto por duração: `PRATA` 5% a partir de 7 diárias, `OURO` 10% a partir de 5. `COMUM` ou cliente com atraso anterior recebe 0%. |
| Quilometragem | Franquia de 100 km por diária. Cobra-se todo o excedente a uma única tarifa: até 100 km → R$ 0,80/km, 101–300 km → R$ 1,00/km, acima de 300 km → R$ 1,50/km. |
| Seguro por diária | `SEM_SEGURO` R$ 0, `BASICO` R$ 25, `COMPLETO` R$ 45. |
| Atraso | 0–1 h → isento, 2–3 h → 20% da diária sem desconto por hora, 4 h ou mais → uma diária sem desconto. |

Categoria, nível ou seguro nulo geram `NullPointerException`. Com esses argumentos presentes, menos de uma diária, quilometragem negativa ou atraso negativo geram `IllegalArgumentException`.

## Análise

# Critérios de teste — aluguel

### Análise caixa-preta do grupo

Fonte: [especificação de aluguel](../docs/aluguel/especificacao.md). `d` = diárias; `E` = quilometragem − franquia de `100 × d` km. Regras de preço supõem entradas válidas.

#### Classes de equivalência

| Parâmetro ou regra | Classe de equivalência | Domínio ou condição |
|---|---|---|
| Categoria | Válidas | `ECONOMICO` R$ 120; `INTERMEDIARIO` R$ 180; `SUV` R$ 280 por diária. |
| Categoria | Ausente | Nula. |
| Nível | Válidos | `COMUM` sem fidelidade; `PRATA` e `OURO` dependem de duração e histórico. |
| Nível | Ausente | Nulo. |
| Diárias | Inválida | `d` ≤ 0. |
| Diárias | Desconto por duração | 1–2: 0%; 3–6: 5%; 7–14: 10%; ≥ 15: 15%. |
| Quilometragem | Inválida | Negativa. |
| Quilometragem | Na franquia | 0 a `100 × d`. |
| Excedente `E` | Tarifas | 1–100: R$ 0,80/km; 101–300: R$ 1,00/km; > 300: R$ 1,50/km. |
| Seguro | Válidos | `SEM_SEGURO` R$ 0; `BASICO` R$ 25; `COMPLETO` R$ 45 por diária. |
| Seguro | Ausente | Nulo. |
| Atraso | Inválido | Horas negativas. |
| Atraso | Válido | 0–1 h: isento; 2–3 h: por hora; ≥ 4 h: uma diária. |
| Histórico de atraso | Com / sem | Com atraso anterior impede a fidelidade. |

#### Valores-limite

| Parâmetro ou regra | Valor-limite | Classes separadas e inclusão do limite |
|---|---|---|
| Diárias | 1 | Primeira válida; 0 é inválido. |
| Desconto por duração | 3, 7, 15 | Cada limite já pertence à faixa superior (5%, 10%, 15%). |
| Fidelidade PRATA / OURO | 7 / 5 diárias | O limite já atende à duração, sem atraso anterior. |
| Quilometragem | 0 | Válida; negativos inválidos. |
| Franquia | `100 × d` | O limite ainda é gratuito. |
| Excedente | 100, 300 | O limite fica na tarifa inferior. |
| Atraso | 0 | Válido; negativos inválidos. |
| Cobrança por atraso | 2, 4 | 2 já cobra por hora; 4 já cobra uma diária. |

#### Tabela de decisão

Descontos atingem só as diárias. Nas validações numéricas, objetos presentes.

| Regra | Combinação de condições | Ação prevista na especificação |
|---|---|---|
| AL-01 | Categoria, nível ou seguro nulo | `NullPointerException`, mesmo com número inválido. |
| AL-02 | Diárias < 1 | `IllegalArgumentException`. |
| AL-03 | Quilometragem negativa | `IllegalArgumentException`. |
| AL-04 | Atraso negativo | `IllegalArgumentException`. |
| AL-05 a AL-08 | 1–2, 3–6, 7–14, ≥ 15 diárias | Desconto de 0%, 5%, 10%, 15% nas diárias brutas. |
| AL-09 | Com atraso anterior | Sem fidelidade. |
| AL-10 | COMUM | Sem fidelidade. |
| AL-11 / AL-12 | PRATA sem atraso, < 7 / ≥ 7 diárias | Sem fidelidade / 5% sobre diárias já descontadas. |
| AL-13 / AL-14 | OURO sem atraso, < 5 / ≥ 5 diárias | Sem fidelidade / 10% sobre diárias já descontadas. |
| AL-15 a AL-18 | Na franquia; `E` 1–100; 101–300; > 300 | Sem extra; todo o excedente a R$ 0,80, 1,00 ou 1,50/km (não acumulativo). |
| AL-19 a AL-21 | Atraso 0–1 h; 2–3 h; ≥ 4 h | Isento; 20% da diária sem desconto por hora; uma diária sem desconto. |
| AL-22 | Entradas válidas | Diárias após os dois descontos + excedente + seguro × d + atraso, 2 casas `HALF_UP`. |

### Análise caixa-branca do grupo

Fonte: [CalculadoraCustoLocacao.java](../src/main/java/br/com/aluguelcarros/CalculadoraCustoLocacao.java), método `calcularCustoLocacao`. Validações em sequência: uma entrada só chega às seguintes se passar pelas anteriores.

| Método ou trecho | Decisão, condição ou caminho | Obrigação de cobertura |
|---|---|---|
| Nulos | `||` de categoria, nível, seguro; para no primeiro nulo. | Categoria nula; nível nulo; seguro nulo; os três presentes. |
| Diárias, quilometragem, atraso | Três `if` de rejeição em sequência. | Rejeição e continuidade de cada um, com os anteriores válidos. |
| Valor da diária | ECONOMICO, senão INTERMEDIARIO, senão SUV. | Os três resultados. |
| Desconto por duração | ≤ 2, ≤ 6, ≤ 14, senão 15%. | As quatro faixas, cada decisão verdadeira e falsa. |
| Fidelidade PRATA | PRATA `&&` ≥ 7 `&&` sem atraso anterior (curto-circuito). | Outro nível; PRATA curto; PRATA longo com atraso; concessão. |
| Fidelidade OURO | Só se PRATA falhou; OURO `&&` ≥ 5 `&&` sem atraso. | Outro nível; OURO curto; OURO longo com atraso; concessão. |
| Sem fidelidade | `else` final. | Por COMUM, duração insuficiente e histórico de atraso. |
| Franquia | Excedente ≤ 0 não cobra. | Abaixo e exatamente na franquia; excedente positivo. |
| Tarifa do excedente | ≤ 100, ≤ 300, senão 1,50. | As três tarifas. |
| Seguro | SEM_SEGURO, BASICO, senão COMPLETO. | Os três valores multiplicados por `d`. |
| Atraso | ≤ 1, ≤ 3, senão uma diária. | Os três ramos. |
| Soma final | Duração, depois fidelidade; soma; `setScale(2, HALF_UP)`. | Dois descontos juntos com seguro, excedente e atraso. |
| Franquia em `long` | `100L * d` evita estouro de `int`. | `d` alto, com franquia acima do limite de `int`, sem cobrança indevida. |
