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

## Código

`src/main/java/br/com/aluguelcarros/CalculadoraCustoLocacao.java`

```java
package br.com.aluguelcarros;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CalculadoraCustoLocacao
{
    public BigDecimal calcularCustoLocacao(CategoriaVeiculo categoria, NivelCliente nivelCliente, int numeroDiarias, int quilometrosRodados, int horasAtraso, TipoSeguro seguro, boolean possuiAtrasoAnterior)
    {
        if (categoria == null || nivelCliente == null || seguro == null)
        {
            throw new NullPointerException("Argumentos não podem ser nulos");
        }

        if (numeroDiarias <= 0)
        {
            throw new IllegalArgumentException("Número de diárias deve ser maior que zero");
        }

        if (quilometrosRodados < 0)
        {
            throw new IllegalArgumentException("Quilometragem rodada não pode ser negativa");
        }

        if (horasAtraso < 0)
        {
            throw new IllegalArgumentException("Horas de atraso não podem ser negativas");
        }

        BigDecimal valorDiaria;
        if (categoria == CategoriaVeiculo.ECONOMICO)
        {
            valorDiaria = new BigDecimal("120.00");
        }
        else if (categoria == CategoriaVeiculo.INTERMEDIARIO)
        {
            valorDiaria = new BigDecimal("180.00");
        }
        else
        {
            valorDiaria = new BigDecimal("280.00");
        }

        BigDecimal taxaDescontoDuracao;
        if (numeroDiarias <= 2)
        {
            taxaDescontoDuracao = BigDecimal.ZERO;
        }
        else if (numeroDiarias <= 6)
        {
            taxaDescontoDuracao = new BigDecimal("0.05");
        }
        else if (numeroDiarias <= 14)
        {
            taxaDescontoDuracao = new BigDecimal("0.10");
        }
        else
        {
            taxaDescontoDuracao = new BigDecimal("0.15");
        }

        BigDecimal valorBrutoDiarias = valorDiaria.multiply(BigDecimal.valueOf(numeroDiarias));
        BigDecimal descontoDuracao = valorBrutoDiarias.multiply(taxaDescontoDuracao);
        BigDecimal valorDiariasComDesconto = valorBrutoDiarias.subtract(descontoDuracao);

        // Cada condição representa um requisito independente para o benefício.
        BigDecimal taxaDescontoFidelidade;
        if (nivelCliente == NivelCliente.PRATA && numeroDiarias >= 7 && !possuiAtrasoAnterior)
        {
            taxaDescontoFidelidade = new BigDecimal("0.05");
        }
        else if (nivelCliente == NivelCliente.OURO && numeroDiarias >= 5 && !possuiAtrasoAnterior)
        {
            taxaDescontoFidelidade = new BigDecimal("0.10");
        }
        else
        {
            taxaDescontoFidelidade = BigDecimal.ZERO;
        }

        BigDecimal descontoFidelidade = valorDiariasComDesconto.multiply(taxaDescontoFidelidade);
        BigDecimal valorFinalDiarias = valorDiariasComDesconto.subtract(descontoFidelidade);

        // O uso de long evita estouro ao multiplicar uma quantidade grande de diárias.
        long franquiaQuilometros = 100L * numeroDiarias;
        long quilometrosExcedentes = (long) quilometrosRodados - franquiaQuilometros;
        BigDecimal custoQuilometragem;
        if (quilometrosExcedentes <= 0)
        {
            custoQuilometragem = BigDecimal.ZERO;
        }
        else
        {
            BigDecimal tarifaQuilometrica;
            if (quilometrosExcedentes <= 100)
            {
                tarifaQuilometrica = new BigDecimal("0.80");
            }
            else if (quilometrosExcedentes <= 300)
            {
                tarifaQuilometrica = new BigDecimal("1.00");
            }
            else
            {
                tarifaQuilometrica = new BigDecimal("1.50");
            }
            custoQuilometragem = BigDecimal.valueOf(quilometrosExcedentes).multiply(tarifaQuilometrica);
        }

        BigDecimal valorSeguroDiaria;
        if (seguro == TipoSeguro.SEM_SEGURO)
        {
            valorSeguroDiaria = BigDecimal.ZERO;
        }
        else if (seguro == TipoSeguro.BASICO)
        {
            valorSeguroDiaria = new BigDecimal("25.00");
        }
        else
        {
            valorSeguroDiaria = new BigDecimal("45.00");
        }
        BigDecimal custoSeguro = valorSeguroDiaria.multiply(BigDecimal.valueOf(numeroDiarias));

        BigDecimal custoAtraso;
        if (horasAtraso <= 1)
        {
            custoAtraso = BigDecimal.ZERO;
        }
        else if (horasAtraso <= 3)
        {
            custoAtraso = valorDiaria.multiply(new BigDecimal("0.20")).multiply(BigDecimal.valueOf(horasAtraso));
        }
        else
        {
            custoAtraso = valorDiaria;
        }

        BigDecimal total = valorFinalDiarias.add(custoQuilometragem).add(custoSeguro).add(custoAtraso);
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
```

`src/main/java/br/com/aluguelcarros/CategoriaVeiculo.java`

```java
package br.com.aluguelcarros;

public enum CategoriaVeiculo
{
    ECONOMICO,
    INTERMEDIARIO,
    SUV
}
```

`src/main/java/br/com/aluguelcarros/NivelCliente.java`

```java
package br.com.aluguelcarros;

public enum NivelCliente
{
    COMUM,
    PRATA,
    OURO
}
```

`src/main/java/br/com/aluguelcarros/TipoSeguro.java`

```java
package br.com.aluguelcarros;

public enum TipoSeguro
{
    SEM_SEGURO,
    BASICO,
    COMPLETO
}
```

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

Fonte: [especificação de aluguel](../docs/aluguel/especificacao.md).

A ideia é separar as situações que mudam o preço e também as entradas que o programa deve recusar. Nas regras de preço, consideramos que as entradas são válidas. Chamamos de `d` o número de diárias e de `E` a quilometragem rodada menos a franquia de `100 × d` km.

#### Classes de equivalência

| Parâmetro ou regra | Classe de equivalência | Domínio ou condição |
|---|---|---|
| Categoria | Econômico | `ECONOMICO`: diária de R$ 120. |
| Categoria | Intermediário | `INTERMEDIARIO`: diária de R$ 180. |
| Categoria | SUV | `SUV`: diária de R$ 280. |
| Categoria | Ausente | Categoria nula. |
| Nível do cliente | Comum | `COMUM`: sem desconto de fidelidade. |
| Nível do cliente | Prata | `PRATA`: benefício depende da duração e do histórico de atraso. |
| Nível do cliente | Ouro | `OURO`: benefício depende da duração e do histórico de atraso. |
| Nível do cliente | Ausente | Nível nulo. |
| Diárias | Quantidade inválida | `d` menor ou igual a 0. |
| Diárias | Sem desconto por duração | De 1 a 2 diárias. |
| Diárias | Desconto de 5% | De 3 a 6 diárias. |
| Diárias | Desconto de 10% | De 7 a 14 diárias. |
| Diárias | Desconto de 15% | A partir de 15 diárias. |
| Quilometragem total | Inválida | Quilometragem negativa. |
| Quilometragem total | Dentro da franquia | Quilometragem entre 0 e `100 × d`, inclusive. |
| Quilometragem excedente | Primeira tarifa | `E` entre 1 e 100 km: R$ 0,80 por km excedente. |
| Quilometragem excedente | Segunda tarifa | `E` entre 101 e 300 km: R$ 1,00 por km excedente. |
| Quilometragem excedente | Terceira tarifa | `E` acima de 300 km: R$ 1,50 por km excedente. |
| Seguro | Sem seguro | `SEM_SEGURO`: R$ 0 por diária. |
| Seguro | Básico | `BASICO`: R$ 25 por diária. |
| Seguro | Completo | `COMPLETO`: R$ 45 por diária. |
| Seguro | Ausente | Seguro nulo. |
| Atraso | Inválido | Horas de atraso negativas. |
| Atraso | Isento | De 0 a 1 hora. |
| Atraso | Cobrança por hora | De 2 a 3 horas. |
| Atraso | Cobrança de uma diária | A partir de 4 horas. |
| Histórico de atraso | Sem atraso anterior | Permite o benefício de fidelidade se as outras condições forem atendidas. |
| Histórico de atraso | Com atraso anterior | Impede o desconto de fidelidade. |

#### Valores-limite

| Parâmetro ou regra | Valor-limite | Classes separadas e inclusão do limite |
|---|---|---|
| Diárias válidas | 1 | É a primeira quantidade válida; 0 e negativos são inválidos. |
| Desconto por duração | 3 | Até 2 diárias não há desconto; 3 já entra nos 5%. |
| Desconto por duração | 7 | Até 6 diárias o desconto é 5%; 7 já entra nos 10%. |
| Desconto por duração | 15 | Até 14 diárias o desconto é 10%; 15 já entra nos 15%. |
| Fidelidade PRATA | 7 diárias | Abaixo de 7 não atende à duração; 7 atende, se não houver atraso anterior. |
| Fidelidade OURO | 5 diárias | Abaixo de 5 não atende à duração; 5 atende, se não houver atraso anterior. |
| Quilometragem total | 0 | Zero é válido; valores negativos são inválidos. |
| Franquia | `100 × d` km | O próprio limite ainda é gratuito; acima dele começa a cobrança do excedente. |
| Tarifa do excedente | 100 km excedentes | 100 ainda usa R$ 0,80/km; acima disso, até 300, usa R$ 1,00/km. |
| Tarifa do excedente | 300 km excedentes | 300 ainda usa R$ 1,00/km; acima disso usa R$ 1,50/km. |
| Atraso válido | 0 horas | Zero é válido; negativos são inválidos. |
| Cobrança por atraso | 2 horas | Até 1 hora há isenção; 2 já entra na cobrança por hora. |
| Cobrança por atraso | 4 horas | Até 3 horas a cobrança é por hora; 4 já cobra uma diária. |

Categoria, nível e seguro são opções fechadas, então entram como classes e combinações, sem um limite numérico entre elas.

#### Tabela de decisão

As regras abaixo tratam partes do cálculo que podem ser combinadas. Os descontos atingem somente as diárias. Para conferir as validações numéricas, mantemos categoria, nível e seguro presentes.

| Regra | Combinação de condições | Ação prevista na especificação |
|---|---|---|
| AL-01 | Categoria, nível ou seguro nulo | Lançar `NullPointerException`, mesmo se também houver entrada numérica inválida. |
| AL-02 | Objetos presentes e diárias menores que 1 | Lançar `IllegalArgumentException`. |
| AL-03 | Objetos presentes e quilometragem negativa | Lançar `IllegalArgumentException`. |
| AL-04 | Objetos presentes e atraso negativo | Lançar `IllegalArgumentException`. |
| AL-05 | De 1 a 2 diárias | Manter o valor bruto das diárias, sem desconto por duração. |
| AL-06 | De 3 a 6 diárias | Descontar 5% das diárias brutas. |
| AL-07 | De 7 a 14 diárias | Descontar 10% das diárias brutas. |
| AL-08 | Pelo menos 15 diárias | Descontar 15% das diárias brutas. |
| AL-09 | Qualquer nível, com atraso anterior | Não aplicar desconto de fidelidade. |
| AL-10 | Cliente COMUM, sem atraso anterior, qualquer duração válida | Não aplicar desconto de fidelidade. |
| AL-11 | Cliente PRATA, sem atraso anterior, menos de 7 diárias | Não aplicar desconto de fidelidade. |
| AL-12 | Cliente PRATA, sem atraso anterior, pelo menos 7 diárias | Aplicar 5% sobre as diárias já descontadas por duração. |
| AL-13 | Cliente OURO, sem atraso anterior, menos de 5 diárias | Não aplicar desconto de fidelidade. |
| AL-14 | Cliente OURO, sem atraso anterior, pelo menos 5 diárias | Aplicar 10% sobre as diárias já descontadas por duração. |
| AL-15 | Quilometragem dentro da franquia | Não cobrar quilometragem extra. |
| AL-16 | Excedente de 1 a 100 km | Cobrar todo o excedente a R$ 0,80/km. |
| AL-17 | Excedente de 101 a 300 km | Cobrar todo o excedente a R$ 1,00/km. |
| AL-18 | Excedente acima de 300 km | Cobrar todo o excedente a R$ 1,50/km. |
| AL-19 | Atraso de 0 a 1 hora | Não cobrar atraso. |
| AL-20 | Atraso de 2 a 3 horas | Cobrar 20% da diária sem desconto por hora de atraso. |
| AL-21 | Atraso de pelo menos 4 horas | Cobrar uma diária sem desconto. |
| AL-22 | Entradas válidas, qualquer combinação de categoria e seguro | Usar os preços das classes acima; somar diárias após os dois descontos, excedente, seguro por diária e atraso. Retornar duas casas decimais com `HALF_UP`. |

Um ponto importante é que o excedente não é cobrado por faixas acumuladas: a tarifa da faixa vale para todo o excedente. Também precisamos conferir a combinação dos componentes para perceber se algum deles foi esquecido no total.

### Análise caixa-branca do grupo

Fonte: [CalculadoraCustoLocacao.java](../src/main/java/br/com/aluguelcarros/CalculadoraCustoLocacao.java). Todos os trechos abaixo pertencem a `calcularCustoLocacao`.

Aqui a preocupação é fazer os testes passarem pelas alternativas do código. Nas validações, uma entrada só chega às checagens seguintes se tiver passado pelas anteriores.

| Método ou trecho | Decisão, condição ou caminho | Obrigação de cobertura |
|---|---|---|
| Validação de categoria, nível e seguro | Basta um dos três ser nulo para interromper o cálculo. A checagem para no primeiro nulo. | Cobrir categoria nula; categoria presente e nível nulo; categoria e nível presentes com seguro nulo; e os três presentes. Assim cada condição chega a ser avaliada como verdadeira e falsa. |
| Validação das diárias | Verifica se a quantidade é menor ou igual a zero. | Cobrir rejeição e continuidade, com os objetos presentes. |
| Validação da quilometragem | Verifica se a quilometragem é negativa. | Cobrir rejeição e continuidade, depois de passar pela validação das diárias. |
| Validação do atraso | Verifica se o atraso é negativo. | Cobrir rejeição e continuidade, com os dados anteriores válidos. |
| Escolha do valor da diária | Primeiro verifica ECONOMICO, depois INTERMEDIARIO; o restante válido é SUV. | Percorrer os três resultados, incluindo a segunda decisão verdadeira e falsa quando a primeira falha. |
| Desconto por duração | Verifica, em ordem, até 2, até 6 e até 14 diárias; depois fica a faixa de 15 ou mais. | Percorrer as quatro faixas. Cada decisão precisa ser verdadeira e falsa nas entradas que chegam até ela. |
| Fidelidade PRATA | Exige nível PRATA, pelo menos 7 diárias e ausência de atraso anterior. Uma condição falsa impede avaliar as seguintes. | Cobrir nível diferente; PRATA com duração insuficiente; PRATA com duração suficiente e atraso anterior; e concessão do benefício. A checagem do histórico só é alcançada quando nível e duração atendem. |
| Fidelidade OURO | Só é verificada quando o benefício PRATA não foi concedido. Exige OURO, pelo menos 5 diárias e ausência de atraso anterior. | Alcançar a decisão e cobrir nível diferente; OURO com duração insuficiente; OURO com duração suficiente e atraso anterior; e concessão. O histórico só é avaliado depois de nível e duração atenderem. |
| Fidelidade sem benefício | É o caminho final quando as duas decisões de fidelidade falham. | Alcançar a taxa zero por cliente COMUM, por duração insuficiente e por histórico de atraso. |
| Franquia de quilometragem | Se o excedente for zero ou negativo, não cobra; se for positivo, escolhe uma tarifa. | Cobrir os dois resultados da decisão, distinguindo quilometragem abaixo da franquia e exatamente na franquia. |
| Tarifa do excedente | Com excedente positivo, verifica até 100 km e depois até 300 km. | Percorrer as três tarifas e os resultados verdadeiro e falso de cada decisão alcançada. |
| Seguro | Primeiro verifica SEM_SEGURO, depois BASICO; o restante válido é COMPLETO. | Percorrer os três valores de seguro e sua multiplicação pelo número de diárias. |
| Cobrança de atraso | Verifica até 1 hora, depois até 3; o restante cobra uma diária. | Percorrer isenção, cobrança por hora e cobrança de uma diária. |
| Cálculo dos descontos e soma final | Primeiro aplica duração, depois fidelidade sobre o valor restante; soma os outros componentes e ajusta as casas decimais. | Exercitar os dois descontos juntos e combinações com seguro, excedente e atraso. Conferir ordem dos descontos, inclusão de cada parcela e escala de duas casas. Esse trecho é um caminho de cálculo, sem decisão própria. |
| Cálculo da franquia com `long` | A multiplicação por 100 usa um tipo que comporta valores maiores que `int`. | Incluir diárias válidas altas o suficiente para a franquia ultrapassar o limite de `int`, verificando que isso não cria uma cobrança de excedente indevida. |
