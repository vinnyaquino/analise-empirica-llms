Você é especialista em testes unitários Java com JUnit 5. Use o material fornecido para projetar os casos de teste, escolher as entradas e determinar os resultados ou exceções esperados. Responda somente com o código Java completo da suíte JUnit 5, incluindo o pacote e os imports necessários. Entregue o código em texto puro, sem cercas de Markdown nem explicações.

# Classificação de mão de pôquer

## API pública

Classe `Mao` no pacote `br.com.poquer`.

```java
public Mao(java.util.List<ValorCarta> valores, java.util.List<Naipe> naipes)
public ClassificacaoMao classificar() // método de Mao
```

O enum `ValorCarta` contém `AS`, `DOIS`, `TRES`, `QUATRO`, `CINCO`, `SEIS`, `SETE`, `OITO`, `NOVE`, `DEZ`, `VALETE`, `DAMA` e `REI`. O enum `Naipe` contém `COPAS`, `OUROS`, `PAUS` e `ESPADAS`.

## Código

`src/main/java/br/com/poquer/ClassificacaoMao.java`

```java
package br.com.poquer;

public enum ClassificacaoMao {
    SEQUENCIA_REAL_DO_MESMO_NAIPE, SEQUENCIA_DO_MESMO_NAIPE, QUADRA, TRINCA_E_PAR, CINCO_DO_MESMO_NAIPE,
    SEQUENCIA, TRINCA, DOIS_PARES, UM_PAR, CARTA_ALTA
}
```

`src/main/java/br/com/poquer/Mao.java`

```java
package br.com.poquer;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Mao {
    private final List<ValorCarta> valores;
    private final List<Naipe> naipes;

    public Mao(List<ValorCarta> valores, List<Naipe> naipes) {
        this.valores = List.copyOf(valores);
        this.naipes = List.copyOf(naipes);
        if (this.valores.size() != 5 || this.naipes.size() != 5) {
            throw new IllegalArgumentException("Uma mão deve conter cinco valores e cinco naipes");
        }

        Set<Map.Entry<ValorCarta, Naipe>> cartasDistintas = new HashSet<>();
        for (int indice = 0; indice < this.valores.size(); indice++) {
            if (!cartasDistintas.add(Map.entry(this.valores.get(indice), this.naipes.get(indice)))) {
                throw new IllegalArgumentException("Uma mão deve conter cinco cartas distintas");
            }
        }
    }

    public ClassificacaoMao classificar() {
        List<Integer> valoresOrdenados = valores.stream()
                .map(ValorCarta::numero).distinct().sorted().toList();
        boolean sequenciaAltaComAs = valoresOrdenados.equals(List.of(1, 10, 11, 12, 13));
        boolean sequencia = sequenciaAltaComAs
                || (valoresOrdenados.size() == 5 && valoresOrdenados.get(4) - valoresOrdenados.get(0) == 4);
        boolean mesmoNaipe = naipes.stream().allMatch(naipe -> naipe == naipes.get(0));

        int[] frequencias = new int[14];
        for (ValorCarta valor : valores) {
            frequencias[valor.numero()]++;
        }
        int pares = 0;
        int maiorFrequencia = 0;
        for (int frequencia : frequencias) {
            if (frequencia == 2) {
                pares++;
            }
            maiorFrequencia = Math.max(maiorFrequencia, frequencia);
        }

        if (mesmoNaipe && sequenciaAltaComAs) {
            return ClassificacaoMao.SEQUENCIA_REAL_DO_MESMO_NAIPE;
        }
        if (mesmoNaipe && sequencia) {
            return ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE;
        }
        if (maiorFrequencia == 4) {
            return ClassificacaoMao.QUADRA;
        }
        if (maiorFrequencia == 3 && pares == 1) {
            return ClassificacaoMao.TRINCA_E_PAR;
        }
        if (mesmoNaipe) {
            return ClassificacaoMao.CINCO_DO_MESMO_NAIPE;
        }
        if (sequencia) {
            return ClassificacaoMao.SEQUENCIA;
        }
        if (maiorFrequencia == 3) {
            return ClassificacaoMao.TRINCA;
        }
        if (pares == 2) {
            return ClassificacaoMao.DOIS_PARES;
        }
        if (pares == 1) {
            return ClassificacaoMao.UM_PAR;
        }
        return ClassificacaoMao.CARTA_ALTA;
    }
}
```

`src/main/java/br/com/poquer/Naipe.java`

```java
package br.com.poquer;

public enum Naipe {
    COPAS, OUROS, PAUS, ESPADAS
}
```

`src/main/java/br/com/poquer/ValorCarta.java`

```java
package br.com.poquer;

public enum ValorCarta {
    AS(1), DOIS(2), TRES(3), QUATRO(4), CINCO(5), SEIS(6), SETE(7),
    OITO(8), NOVE(9), DEZ(10), VALETE(11), DAMA(12), REI(13);

    private final int numero;

    ValorCarta(int numero) {
        this.numero = numero;
    }

    int numero() {
        return numero;
    }
}
```

## Especificação

### Entradas válidas

Passe duas listas com cinco elementos cada. `valores[i]` e `naipes[i]` formam uma carta. Os cinco pares devem ser distintos. A ordem da mão é livre, desde que valor e naipe de cada carta permaneçam juntos ao reordenar as listas.

### Resultados e exceções

Uma sequência tem cinco valores consecutivos distintos. O ás pode ocupar a primeira posição na sequência mais baixa ou a última na sequência mais alta. Em outras posições, a passagem de rei para ás quebra a sequência.

O método devolve a primeira classificação aplicável, nesta ordem de prioridade:

1. `SEQUENCIA_REAL_DO_MESMO_NAIPE` — 10–J–Q–K–A do mesmo naipe.
2. `SEQUENCIA_DO_MESMO_NAIPE` — sequência do mesmo naipe.
3. `QUADRA` — quatro cartas do mesmo valor.
4. `TRINCA_E_PAR` — três cartas de um valor e duas de outro.
5. `CINCO_DO_MESMO_NAIPE` — cinco cartas do mesmo naipe sem sequência.
6. `SEQUENCIA` — sequência com mais de um naipe.
7. `TRINCA` — três cartas do mesmo valor.
8. `DOIS_PARES` — dois pares de valores distintos.
9. `UM_PAR` — duas cartas do mesmo valor.
10. `CARTA_ALTA` — demais mãos.

Lista nula ou elemento nulo provoca `NullPointerException`. Lista com tamanho diferente de cinco ou par de valor e naipe repetido provoca `IllegalArgumentException`.

## Análise

# Critérios de teste — poquer

### Análise caixa-preta do grupo

Fonte: [especificação de pôquer](../docs/poquer/especificacao.md).

Aqui precisamos conferir tanto a montagem de uma mão válida quanto a classificação dela. Cada carta é formada pelo valor e pelo naipe na mesma posição das listas. Repetir só o valor é permitido; repetir o mesmo valor com o mesmo naipe não é.

#### Classes de equivalência

| Parâmetro ou regra | Classe de equivalência | Domínio ou condição |
|---|---|---|
| Listas | Ausentes | Lista de valores ou lista de naipes nula. |
| Elementos | Ausentes | Um elemento nulo em qualquer uma das listas. |
| Tamanho de cada lista | Menor que o necessário | Menos de cinco elementos. |
| Tamanho de cada lista | Correto | Exatamente cinco elementos. |
| Tamanho de cada lista | Maior que o permitido | Mais de cinco elementos. |
| Cartas | Distintas | Cinco pares de valor e naipe diferentes entre si. |
| Cartas | Repetidas | Pelo menos um par de valor e naipe aparece mais de uma vez. |
| Naipes | Todos iguais | As cinco cartas são do mesmo naipe. |
| Naipes | Misturados | Há pelo menos dois naipes na mão. |
| Repetições de valor | Quadra | Distribuição de quantidades 4 + 1. |
| Repetições de valor | Trinca e par | Distribuição 3 + 2. |
| Repetições de valor | Apenas trinca | Distribuição 3 + 1 + 1. |
| Repetições de valor | Dois pares | Distribuição 2 + 2 + 1. |
| Repetições de valor | Um par | Distribuição 2 + 1 + 1 + 1. |
| Repetições de valor | Todos diferentes | Cinco valores distintos; ainda é preciso conferir sequência e naipes. |
| Sequência | Ás no começo | Cinco valores consecutivos, do ás ao cinco. |
| Sequência | Ás no final | Cinco valores consecutivos, do dez ao ás. |
| Sequência | Sem ás | Cinco valores consecutivos entre dois e rei. |
| Sequência | Não forma sequência | Há valores repetidos ou lacunas, e a mão não é uma das sequências válidas com ás. |
| Uso do ás | Volta de rei para ás em posição não permitida | A passagem por rei e ás não forma uma das duas sequências válidas com ás; é um caso da classe sem sequência que merece atenção. |

As classes de naipes, repetições e sequência se combinam. A tabela de decisão abaixo resolve qual classificação tem prioridade. Ao mudar a ordem, precisamos manter juntos o valor e o naipe de cada carta; a classificação deve continuar a mesma.

#### Valores-limite

| Parâmetro ou regra | Valor-limite | Classes separadas e inclusão do limite |
|---|---|---|
| Tamanho de cada lista | 5 | Só cinco elementos é válido; quantidades abaixo e acima são inválidas. Conferir cada lista separadamente. |
| Quantidade de cartas distintas | 5 | Com listas de tamanho cinco, menos de cinco pares distintos indica carta repetida. Cinco é válido. |
| Repetição de um valor | 2 | Duas cartas formam um par; uma ocorrência não forma par e três já formam trinca. |
| Repetição de um valor | 3 | Três cartas formam trinca; a classificação também depende de as outras duas formarem par. |
| Repetição de um valor | 4 | Quatro cartas formam quadra. É o máximo possível de um valor em uma mão válida, pois existem quatro naipes. |
| Quantidade de pares | 1 e 2 | Um par e dois pares são categorias diferentes; com zero pares, outras regras decidem o resultado. |

Os naipes e os nomes das classificações são categorias, então não faz sentido inventar um valor numérico logo abaixo ou acima deles. As posições permitidas do ás entram nas classes e nas regras de sequência.

#### Tabela de decisão

Para as regras PQ-05 a PQ-14, consideramos mãos válidas e seguimos a prioridade da especificação: vale a primeira classificação aplicável. As regras de erro são verificadas isoladamente, sem assumir uma prioridade que a especificação não definiu para vários erros juntos.

| Regra | Combinação de condições | Ação prevista na especificação |
|---|---|---|
| PQ-01 | Uma lista nula | Lançar `NullPointerException`. |
| PQ-02 | Elemento nulo em uma das listas | Lançar `NullPointerException`. |
| PQ-03 | Lista com tamanho diferente de cinco | Lançar `IllegalArgumentException`. |
| PQ-04 | Mesmo par de valor e naipe repetido | Lançar `IllegalArgumentException`. |
| PQ-05 | Sequência do dez ao ás, todas do mesmo naipe | Retornar `SEQUENCIA_REAL_DO_MESMO_NAIPE`. |
| PQ-06 | Outra sequência válida, todas do mesmo naipe | Retornar `SEQUENCIA_DO_MESMO_NAIPE`. |
| PQ-07 | Quatro cartas de um valor | Retornar `QUADRA`. |
| PQ-08 | Três cartas de um valor e duas de outro | Retornar `TRINCA_E_PAR`. |
| PQ-09 | Todas do mesmo naipe, sem sequência | Retornar `CINCO_DO_MESMO_NAIPE`. |
| PQ-10 | Sequência válida com naipes misturados | Retornar `SEQUENCIA`. |
| PQ-11 | Três cartas de um valor e as outras duas de valores diferentes entre si | Retornar `TRINCA`. |
| PQ-12 | Dois pares de valores diferentes | Retornar `DOIS_PARES`. |
| PQ-13 | Apenas um par | Retornar `UM_PAR`. |
| PQ-14 | Valores distintos, naipes misturados e sem sequência | Retornar `CARTA_ALTA`. |
| PQ-15 | Mesmas cartas válidas, reordenadas mantendo cada valor junto de seu naipe | Manter a classificação. |

### Análise caixa-branca do grupo

Fonte: [Mao.java](../src/main/java/br/com/poquer/Mao.java).

As classificações têm retornos antecipados: quando uma regra é atendida, o método termina ali. Para alcançar uma regra posterior, a mão precisa passar pelas anteriores sem ser classificada.

| Método ou trecho | Decisão, condição ou caminho | Obrigação de cobertura |
|---|---|---|
| Construtor `Mao`, cópias das listas | `List.copyOf` rejeita listas nulas e elementos nulos antes das outras validações. | Exercitar construção normal e erro em cada lista, mantendo a primeira válida para alcançar a checagem da segunda. Isso cobre a chamada e sua saída por exceção, sem exigir cobertura interna da biblioteca Java. |
| Construtor `Mao`, tamanho das listas | A decisão rejeita tamanho de valores diferente de cinco ou tamanho de naipes diferente de cinco. Se o primeiro tamanho estiver errado, o segundo não é avaliado. | Cobrir primeira lista com tamanho errado; primeira correta e segunda errada; e ambas corretas. Considerar tamanhos menores e maiores que cinco. |
| Construtor `Mao`, inclusão no conjunto de cartas | A inclusão retorna falso quando o par de valor e naipe já existe; nesse caso o construtor lança exceção. | Cobrir inclusão de carta nova e detecção de duplicata, inclusive após várias inclusões válidas. |
| Construtor `Mao`, laço das cartas | Percorre as cinco posições depois de validar o tamanho. | Cobrir continuação e término normal do laço, além da interrupção por duplicata. Uma mão vazia não chega a esse laço. |
| `classificar`, preparação dos valores | Converte valores em números, remove repetições e ordena. | Passar por mãos com e sem valores repetidos e por diferentes ordens das mesmas cartas, preservando a classificação. |
| `classificar`, sequência alta com ás | Reconhece separadamente a combinação do dez ao ás. | Cobrir reconhecimento e não reconhecimento dessa combinação. |
| `classificar`, decisão geral de sequência | Se a sequência alta com ás for reconhecida, o restante é dispensado. Senão, exige cinco valores distintos e distância de quatro entre o maior e o menor. | Cobrir sequência alta; quantidade de valores distintos menor que cinco, que dispensa a distância; cinco distintos com distância igual a quatro; e cinco distintos com distância diferente de quatro. Incluir sequência baixa com ás e passagem inválida por rei e ás. |
| `classificar`, `allMatch` dos naipes | Confere se todos os naipes são iguais ao primeiro e para ao encontrar um diferente. | Cobrir todos iguais e mistura de naipes, com a diferença aparecendo cedo e também depois de comparações iguais. |
| `classificar`, laços de frequências e contagem de pares | Conta ocorrências de cada valor e incrementa pares quando uma frequência é exatamente dois. | Cobrir a condição de par verdadeira e falsa, obter zero, um e dois pares, e maiores frequências de um a quatro. Percorrer os laços até o final; em uma mão válida, o primeiro sempre recebe cinco cartas. |
| `classificar`, sequência real do mesmo naipe | Exige mesmo naipe e sequência alta com ás. A segunda condição só é avaliada se a primeira for verdadeira. | Cobrir naipes diferentes; mesmo naipe sem sequência alta; e ambas as condições verdadeiras, alcançando o retorno da sequência real. |
| `classificar`, outra sequência do mesmo naipe | Só é alcançada sem o retorno anterior. Exige mesmo naipe e sequência. | Cobrir naipes diferentes, que dispensam a segunda condição; mesmo naipe sem sequência; e sequência do mesmo naipe que não seja real. |
| `classificar`, quadra | Com as sequências do mesmo naipe descartadas, verifica maior frequência igual a quatro. | Cobrir retorno de quadra e continuidade para as próximas classificações. |
| `classificar`, trinca e par | Exige maior frequência igual a três e um par. Sem trinca, a quantidade de pares não é consultada nessa decisão. | Cobrir ausência de trinca; trinca sem par; e trinca com par. |
| `classificar`, cinco do mesmo naipe | Reutiliza a informação de mesmo naipe, depois de descartar as classificações anteriores. | Cobrir retorno dessa categoria e continuidade com naipes misturados. |
| `classificar`, sequência | Verifica sequência depois de descartar a possibilidade de todas as cartas serem do mesmo naipe. | Cobrir retorno de sequência com naipes misturados e continuidade sem sequência. |
| `classificar`, trinca | Verifica maior frequência igual a três, com trinca e par já descartada. | Cobrir retorno de trinca e continuidade sem trinca. |
| `classificar`, dois pares | Verifica quantidade de pares igual a dois. | Cobrir retorno de dois pares e continuidade com menos de dois. |
| `classificar`, um par e carta alta | Verifica um par; se falhar, retorna carta alta. | Cobrir o retorno de um par e o caminho final sem pares, sequência ou mesmo naipe. |

As obrigações usam combinações possíveis em mãos válidas. Não exigimos, por exemplo, uma quadra toda do mesmo naipe, porque isso repetiria cartas e seria rejeitado pelo construtor.
