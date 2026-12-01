Você é especialista em testes unitários Java com JUnit 5. Use o material fornecido para projetar os casos de teste, escolher as entradas e determinar os resultados ou exceções esperados. Responda somente com o código Java completo da suíte JUnit 5, incluindo o pacote e os imports necessários. Entregue o código em texto puro, sem cercas de Markdown nem explicações.

# Consolidação parcial acadêmica

## API pública

Classe `ConsolidacaoParcial` no pacote `br.com.academico`.

```java
public static SituacaoAcademica consolidarParcialmente(
    Float nota1, Float nota2, Float nota3, Integer frequencia)
```

O enum de retorno `SituacaoAcademica` contém `REMF`, `REPF`, `REP`, `APR`, `APRN` e `REC`.

## Código

`src/main/java/br/com/academico/ConsolidacaoParcial.java`

```java
package br.com.academico;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class ConsolidacaoParcial {
    public static SituacaoAcademica consolidarParcialmente(
            Float nota1, Float nota2, Float nota3, Integer frequencia) {
        Objects.requireNonNull(frequencia, "frequencia");
        if (frequencia < 0 || frequencia > 100) {
            throw new IllegalArgumentException("Frequência deve estar entre 0 e 100");
        }

        BigDecimal primeira = arredondarNota(nota1);
        BigDecimal segunda = arredondarNota(nota2);
        BigDecimal terceira = arredondarNota(nota3);
        BigDecimal media = primeira.add(segunda).add(terceira)
                .divide(BigDecimal.valueOf(3), 1, RoundingMode.HALF_UP);

        if (media.compareTo(BigDecimal.valueOf(3)) < 0) {
            return frequencia < 75 ? SituacaoAcademica.REMF : SituacaoAcademica.REP;
        }
        if (frequencia < 75) {
            return SituacaoAcademica.REPF;
        }
        if (media.compareTo(BigDecimal.valueOf(7)) >= 0) {
            return SituacaoAcademica.APR;
        }
        BigDecimal menorNota = primeira.min(segunda).min(terceira);
        if (media.compareTo(BigDecimal.valueOf(5)) >= 0 && menorNota.compareTo(BigDecimal.valueOf(3)) >= 0) {
            return SituacaoAcademica.APRN;
        }
        return SituacaoAcademica.REC;
    }

    private static BigDecimal arredondarNota(Float nota) {
        Objects.requireNonNull(nota, "nota");
        if (!Float.isFinite(nota) || nota < 0 || nota > 10) {
            throw new IllegalArgumentException("Nota deve ser finita e estar entre 0 e 10");
        }
        return new BigDecimal(nota.toString()).setScale(1, RoundingMode.HALF_UP);
    }
}
```

`src/main/java/br/com/academico/SituacaoAcademica.java`

```java
package br.com.academico;

public enum SituacaoAcademica {
    REPF, REP, REC, APR, APRN, REMF
}
```

## Especificação

### Entradas válidas

As três notas devem ser finitas e pertencer a [0, 10]. A frequência, em porcentagem inteira já calculada sobre a base aplicável, deve pertencer a [0, 100].

### Resultados e exceções

Cada nota é arredondada para uma casa decimal com `HALF_UP`. A média aritmética dessas três notas também é arredondada para uma casa decimal com `HALF_UP`. As decisões usam os valores arredondados.

| Condição | `SituacaoAcademica` |
|---|---|
| Frequência abaixo de 75% e média menor que 3 | `REMF` — reprovado por média e faltas |
| Frequência abaixo de 75% e média de pelo menos 3 | `REPF` — reprovado por faltas |
| Frequência de pelo menos 75% e média menor que 3 | `REP` — reprovado por média |
| Frequência de pelo menos 75% e média de pelo menos 7 | `APR` — aprovado por média |
| Frequência de pelo menos 75%, média de 5 até abaixo de 7 e todas as notas de pelo menos 3 | `APRN` — aprovado por notas |
| Frequência de pelo menos 75% e demais casos com média de pelo menos 3 | `REC` — em recuperação |

Para entradas com um único argumento inválido, nulos provocam `NullPointerException` e valores fora do domínio, incluindo notas não finitas, provocam `IllegalArgumentException`.

## Análise

# Critérios de teste — academico

### Análise caixa-preta do grupo

Fonte: [especificação acadêmica](../docs/academico/especificacao.md).

A situação do aluno depende da frequência, da média e, em uma das regras, de todas as notas serem pelo menos 3. Primeiro cada nota é arredondada para uma casa decimal; depois a média dessas notas também é arredondada. As decisões usam esses valores já arredondados.

#### Classes de equivalência

| Parâmetro ou regra | Classe de equivalência | Domínio ou condição |
|---|---|---|
| Cada uma das três notas | Ausente | Nota nula. |
| Cada uma das três notas | Não finita | `NaN`, infinito positivo ou infinito negativo. |
| Cada uma das três notas | Abaixo do domínio | Nota finita menor que 0. |
| Cada uma das três notas | Válida | Nota finita entre 0 e 10, incluindo os extremos. |
| Cada uma das três notas | Acima do domínio | Nota finita maior que 10. |
| Frequência | Ausente | Frequência nula. |
| Frequência | Abaixo do domínio | Inteiro menor que 0. |
| Frequência | Válida, mas insuficiente | De 0 a 74%. |
| Frequência | Válida e suficiente | De 75 a 100%. |
| Frequência | Acima do domínio | Inteiro maior que 100. |
| Média arredondada | Abaixo do mínimo | Menor que 3. |
| Média arredondada | Recuperação com frequência suficiente | Pelo menos 3 e menor que 5. |
| Média arredondada | Depende das notas individuais | Pelo menos 5 e menor que 7. |
| Média arredondada | Aprovação por média com frequência suficiente | Pelo menos 7. |
| Notas arredondadas | Existe nota baixa | Pelo menos uma nota menor que 3. |
| Notas arredondadas | Todas atendem ao mínimo | Todas as notas são pelo menos 3. |
| Arredondamento de nota válida | Sem alteração | Nota já expressa em décimos exatos. |
| Arredondamento de nota válida | Abaixo da metade | Parte além do décimo inferior maior que zero e menor que 0,05: arredonda para baixo. |
| Arredondamento de nota válida | Na metade | Parte além do décimo inferior igual a 0,05: arredonda para cima. |
| Arredondamento de nota válida | Acima da metade | Parte além do décimo inferior maior que 0,05: arredonda para cima. |

As classes de notas se aplicam às três posições. Nas entradas inválidas, verificamos um argumento inválido por vez, como a especificação define. Para entradas válidas, combinamos frequência, média e notas individuais.

#### Valores-limite

| Parâmetro ou regra | Valor-limite | Classes separadas e inclusão do limite |
|---|---|---|
| Nota recebida | 0 | Zero é válido; negativos são inválidos, mesmo que o arredondamento pudesse levá-los a zero. |
| Nota recebida | 10 | Dez é válido; valores acima são inválidos, mesmo que pudessem arredondar para dez. |
| Frequência válida | 0 | Zero é válido; negativos são inválidos. |
| Frequência suficiente | 75 | Até 74% é insuficiente; 75% já atende à frequência mínima. |
| Frequência válida | 100 | Cem é válido; acima disso é inválido. |
| Média arredondada | 3 | Abaixo de 3 há reprovação por média; exatamente 3 sai dessa faixa. |
| Média arredondada | 5 | Abaixo de 5, com frequência suficiente e média de pelo menos 3, há recuperação; em 5 passa a importar o mínimo das notas. |
| Média arredondada | 7 | Abaixo de 7 pode haver recuperação ou aprovação por notas; exatamente 7 permite aprovação por média se a frequência for suficiente. |
| Cada nota arredondada | 3 | Abaixo de 3 impede aprovação por notas; exatamente 3 atende a esse requisito. |
| Arredondamento das notas | Meio décimo, isto é, 0,05 após o décimo inferior | Abaixo da metade arredonda para baixo; na metade e acima, para cima. Observar principalmente mudanças perto dos limites de decisão. |

Também precisamos conferir o arredondamento da média depois do arredondamento individual. A média intermediária vem da soma de três notas em décimos dividida por três; suas fronteiras devem ser exercitadas com combinações que realmente possam ocorrer.

#### Tabela de decisão

Nas regras AC-04 a AC-10, as entradas são válidas e as notas e a média já estão arredondadas. Quando uma condição não interfere na decisão, ela fica indiferente.

| Regra | Combinação de condições | Ação prevista na especificação |
|---|---|---|
| AC-01 | Um argumento nulo e os demais válidos | Lançar `NullPointerException`. |
| AC-02 | Uma nota não finita ou fora de 0 a 10, demais argumentos válidos | Lançar `IllegalArgumentException`. |
| AC-03 | Frequência fora de 0 a 100, notas válidas | Lançar `IllegalArgumentException`. |
| AC-04 | Frequência abaixo de 75% e média menor que 3 | Retornar `REMF`: reprovação por média e faltas. |
| AC-05 | Frequência abaixo de 75% e média de pelo menos 3 | Retornar `REPF`: reprovação por faltas. Notas individuais ficam indiferentes. |
| AC-06 | Frequência de pelo menos 75% e média menor que 3 | Retornar `REP`: reprovação por média. |
| AC-07 | Frequência de pelo menos 75% e média de pelo menos 7 | Retornar `APR`: aprovação por média. O mínimo das notas não é exigido nessa regra. |
| AC-08 | Frequência de pelo menos 75%, média de 5 até abaixo de 7 e todas as notas de pelo menos 3 | Retornar `APRN`: aprovação por notas. |
| AC-09 | Frequência de pelo menos 75% e média de 3 até abaixo de 5 | Retornar `REC`: recuperação, independentemente do mínimo das notas. |
| AC-10 | Frequência de pelo menos 75%, média de 5 até abaixo de 7 e alguma nota menor que 3 | Retornar `REC`: recuperação. |

### Análise caixa-branca do grupo

Fonte: [ConsolidacaoParcial.java](../src/main/java/br/com/academico/ConsolidacaoParcial.java).

O método retorna assim que encontra a situação do aluno. Por isso, para analisar uma decisão do final, é preciso garantir que as anteriores deixem o cálculo continuar.

| Método ou trecho | Decisão, condição ou caminho | Obrigação de cobertura |
|---|---|---|
| `consolidarParcialmente`, frequência nula | `requireNonNull` interrompe a execução antes de qualquer cálculo se a frequência estiver ausente. | Cobrir frequência nula e frequência presente, pela API pública. |
| `consolidarParcialmente`, faixa de frequência | Rejeita frequência menor que zero ou maior que cem. Se a primeira condição for verdadeira, a segunda não é avaliada. | Cobrir abaixo de zero; acima de cem com a primeira condição falsa; e intervalo válido com ambas falsas. |
| `arredondarNota`, nota nula | Cada nota passa por `requireNonNull` antes da validação numérica. | Exercitar nota nula em cada uma das três posições e notas presentes. Manter frequência e notas anteriores válidas para alcançar a posição desejada. |
| `arredondarNota`, validade numérica | Rejeita nota não finita, menor que zero ou maior que dez, nessa ordem. Cada condição verdadeira dispensa as seguintes. | Cobrir não finita; finita negativa; finita maior que dez; e finita válida. Alcançar o método por cada uma das três notas na chamada pública. |
| `arredondarNota`, arredondamento individual | Depois da validação, converte a nota para decimal e arredonda para uma casa com `HALF_UP`. | Exercitar manutenção do décimo e arredondamentos para baixo e para cima, incluindo a metade. Verificar o efeito na situação retornada, pois o método auxiliar é privado. |
| `consolidarParcialmente`, cálculo da média | Soma as três notas já arredondadas e divide por três, também arredondando para uma casa. | Exercitar combinações em que o arredondamento individual e o da média influenciem uma classificação, mantendo a ordem das duas etapas. Não há uma decisão própria nesse trecho. |
| `consolidarParcialmente`, média menor que três | Se for verdadeira, termina com uma das reprovações por média; se for falsa, segue para a frequência. | Cobrir os dois resultados da decisão. |
| `consolidarParcialmente`, frequência no retorno por média baixa | Dentro do caminho de média menor que três, escolhe REMF se a frequência for menor que 75, ou REP caso contrário. | Percorrer as duas alternativas desse retorno. |
| `consolidarParcialmente`, frequência após média de pelo menos três | Se a frequência for menor que 75, retorna REPF; caso contrário, segue para as regras de aprovação. | Cobrir retorno por faltas e continuidade, com média de pelo menos três. |
| `consolidarParcialmente`, média de pelo menos sete | Só é alcançada com frequência suficiente. Decide entre APR e continuar para a aprovação por notas. | Cobrir os dois resultados, incluindo média exatamente no limite. |
| `consolidarParcialmente`, escolha da menor nota | Usa o mínimo das três notas para verificar se todas atendem ao mínimo individual. | Fazer a menor nota aparecer em cada posição e considerar empates, para não depender da ordem das notas. |
| `consolidarParcialmente`, aprovação por notas | Exige média de pelo menos cinco e menor nota de pelo menos três. A segunda condição só é avaliada se a primeira for verdadeira. Esse trecho recebe média de pelo menos três e menor que sete, com frequência suficiente. | Cobrir média abaixo de cinco, que dispensa a segunda condição; média de pelo menos cinco com nota baixa; e média de pelo menos cinco com todas as notas no mínimo, retornando APRN. |
| `consolidarParcialmente`, recuperação | É o retorno final quando a aprovação por notas falha. | Alcançar REC tanto por média abaixo de cinco quanto por nota individual abaixo de três com média de pelo menos cinco. |
