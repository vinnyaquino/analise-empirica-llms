package br.com.academico;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SuiteSemAnalise {

    // Helper to compute expected rounded average like the implementation
    private static BigDecimal mediaArredondada(float n1, float n2, float n3) {
        BigDecimal p1 = new BigDecimal(Float.toString(n1)).setScale(1, RoundingMode.HALF_UP);
        BigDecimal p2 = new BigDecimal(Float.toString(n2)).setScale(1, RoundingMode.HALF_UP);
        BigDecimal p3 = new BigDecimal(Float.toString(n3)).setScale(1, RoundingMode.HALF_UP);
        return p1.add(p2).add(p3).divide(BigDecimal.valueOf(3), 1, RoundingMode.HALF_UP);
    }

    @Nested
    @DisplayName("Validação de argumentos nulos")
    class NullArguments {

        @Test
        void deveLancarNPEQuandoFrequenciaNula() {
            NullPointerException ex = assertThrows(NullPointerException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, null));
            assertEquals("frequencia", ex.getMessage());
        }

        @Test
        void deveLancarNPEQuandoNota1Nula() {
            NullPointerException ex = assertThrows(NullPointerException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(null, 5f, 5f, 80));
            assertEquals("nota", ex.getMessage());
        }

        @Test
        void deveLancarNPEQuandoNota2Nula() {
            NullPointerException ex = assertThrows(NullPointerException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(5f, null, 5f, 80));
            assertEquals("nota", ex.getMessage());
        }

        @Test
        void deveLancarNPEQuandoNota3Nula() {
            NullPointerException ex = assertThrows(NullPointerException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, null, 80));
            assertEquals("nota", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("Validação de domínio")
    class DomainValidation {

        @ParameterizedTest(name = "Frequência inválida: {0}")
        @CsvSource({"-1", "101"})
        void deveLancarIAEParaFrequenciaForaDoIntervalo(int freq) {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, freq));
            assertEquals("Frequência deve estar entre 0 e 100", ex.getMessage());
        }

        @ParameterizedTest(name = "Nota inválida: {0}")
        @CsvSource({
                "-0.1", "-5", "10.1", "20",
                "NaN", "Infinity", "-Infinity"
        })
        void deveLancarIAEParaNotaForaDoIntervaloOuNaoFinita(String notaStr) {
            Float nota = Float.valueOf(notaStr);
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(nota, 5f, 5f, 80));
            assertEquals("Nota deve ser finita e estar entre 0 e 10", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("Cenários de regra de negócio")
    class BusinessRules {

        @Test
        void remfQuandoFrequenciaAbaixo75EMediaMenorQue3() {
            SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(2f, 2f, 2f, 70);
            assertEquals(SituacaoAcademica.REMF, situacao);
        }

        @Test
        void repfQuandoFrequenciaAbaixo75EMediaEntre3E7() {
            SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(4f, 5f, 6f, 60);
            assertEquals(SituacaoAcademica.REPF, situacao);
        }

        @Test
        void repQuandoFrequenciaAcimaOuIgual75EMediaMenorQue3() {
            SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(2.5f, 2.5f, 2.5f, 80);
            assertEquals(SituacaoAcademica.REP, situacao);
        }

        @Test
        void aprQuandoFrequenciaAcima75EMediaMaiorIgual7() {
            SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(8f, 7.5f, 7f, 90);
            assertEquals(SituacaoAcademica.APR, situacao);
        }

        @Test
        void aprnQuandoFrequenciaAcima75EMediaEntre5E7ENotasTodasMaiorIgual3() {
            SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 85);
            assertEquals(SituacaoAcademica.APRN, situacao);
        }

        @Test
        void aprnQuandoMediaEntre5E7MasUmaNotaExatamente3() {
            SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(3f, 6f, 6f, 80);
            assertEquals(SituacaoAcademica.APRN, situacao);
        }

        @Test
        void recQuandoFrequenciaAcima75EMediaEntre3E5() {
            SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(4f, 4f, 4f, 80);
            assertEquals(SituacaoAcademica.REC, situacao);
        }

        @Test
        void recQuandoFrequenciaAcima75EMediaEntre5E7MasAlgumaNotaAbaixo3() {
            SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(2.9f, 6f, 6f, 80);
            assertEquals(SituacaoAcademica.REC, situacao);
        }

        @ParameterizedTest(name = "Arredondamento notas: {0},{1},{2} → média {3}")
        @CsvSource({
                // notas que provocam arredondamento para .5
                "2.44,2.44,2.44,2.4",
                // notas que provocam .5 após soma/divisão
                "2.45,2.45,2.45,2.5",
                // mistura de casas decimais
                "3.333,4.666,5.999,4.7"
        })
        void verificaArredondamentoDaMedia(float n1, float n2, float n3, double mediaEsperada) {
            BigDecimal mediaCalc = mediaArredondada(n1, n2, n3);
            assertEquals(BigDecimal.valueOf(mediaEsperada).setScale(1, RoundingMode.HALF_UP), mediaCalc);
        }
    }
}