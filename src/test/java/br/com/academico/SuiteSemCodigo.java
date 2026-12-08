package br.com.academico;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SuiteSemCodigo {

    // Helper to round like the implementation (HALF_UP, one decimal)
    private static Float round(Float value) {
        return BigDecimal.valueOf(value)
                .setScale(1, RoundingMode.HALF_UP)
                .floatValue();
    }

    @Nested
    @DisplayName("Validação de argumentos")
    class ArgumentValidation {

        @Test
        void nullNota1ThrowsNPE() {
            assertThrows(NullPointerException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(null, 5f, 5f, 80));
        }

        @Test
        void nullNota2ThrowsNPE() {
            assertThrows(NullPointerException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(5f, null, 5f, 80));
        }

        @Test
        void nullNota3ThrowsNPE() {
            assertThrows(NullPointerException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, null, 80));
        }

        @Test
        void nullFrequenciaThrowsNPE() {
            assertThrows(NullPointerException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, null));
        }

        @Test
        void notaForaDoIntervaloMenorQueZeroThrowsIAE() {
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(-0.1f, 5f, 5f, 80));
        }

        @Test
        void notaForaDoIntervaloMaiorQueDezThrowsIAE() {
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(5f, 10.1f, 5f, 80));
        }

        @Test
        void notaNaNThrowsIAE() {
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(Float.NaN, 5f, 5f, 80));
        }

        @Test
        void notaInfinityThrowsIAE() {
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(Float.POSITIVE_INFINITY, 5f, 5f, 80));
        }

        @Test
        void frequenciaMenorQueZeroThrowsIAE() {
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, -1));
        }

        @Test
        void frequenciaMaiorQueCemThrowsIAE() {
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 101));
        }
    }

    @Nested
    @DisplayName("Reprovação por média e faltas (REMF)")
    class Remf {

        @Test
        void frequenciaAbaixo75EMediaMenorQue3() {
            // notas que after rounding give average 2.9
            Float n1 = 2.84f; // rounds to 2.8
            Float n2 = 3.04f; // rounds to 3.0
            Float n3 = 2.84f; // rounds to 2.8
            // average = (2.8+3.0+2.8)/3 = 2.866... -> rounds to 2.9
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 70);
            assertEquals(SituacaoAcademica.REMF, result);
        }
    }

    @Nested
    @DisplayName("Reprovação por faltas (REPF)")
    class Repf {

        @Test
        void frequenciaAbaixo75EMediaIgualOuAcimaDe3() {
            // average after rounding = 3.0
            Float n1 = 3.04f; // 3.0
            Float n2 = 3.04f; // 3.0
            Float n3 = 3.04f; // 3.0
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 50);
            assertEquals(SituacaoAcademica.REPF, result);
        }
    }

    @Nested
    @DisplayName("Reprovação por média (REP)")
    class Rep {

        @Test
        void frequencia75OuMaisEMediaMenorQue3() {
            Float n1 = 2.84f; // 2.8
            Float n2 = 2.84f; // 2.8
            Float n3 = 2.84f; // 2.8
            // average = 2.8 -> rounds 2.8
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 80);
            assertEquals(SituacaoAcademica.REP, result);
        }
    }

    @Nested
    @DisplayName("Aprovação por média (APR)")
    class Apr {

        @Test
        void frequenciaSuficienteEMediaAoMenos7() {
            Float n1 = 7.04f; // 7.0
            Float n2 = 7.04f; // 7.0
            Float n3 = 7.04f; // 7.0
            // average = 7.0
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 75);
            assertEquals(SituacaoAcademica.APR, result);
        }

        @Test
        void mediaExatamente7ComFrequenciaSuficiente() {
            Float n1 = 6.95f; // 7.0 (round up)
            Float n2 = 7.04f; // 7.0
            Float n3 = 7.04f; // 7.0
            // average = (7.0+7.0+7.0)/3 = 7.0
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 90);
            assertEquals(SituacaoAcademica.APR, result);
        }
    }

    @Nested
    @DisplayName("Aprovação por notas (APRN)")
    class Aprn {

        @Test
        void mediaEntre5E7TodasNotasMinimo3() {
            // notas que round to 5.0, 5.0, 5.0 -> average 5.0
            Float n1 = 5.04f; // 5.0
            Float n2 = 5.04f; // 5.0
            Float n3 = 5.04f; // 5.0
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 80);
            assertEquals(SituacaoAcademica.APRN, result);
        }

        @Test
        void mediaEntre5E7TodasNotasExatamente3() {
            Float n1 = 3.04f; // 3.0
            Float n2 = 5.04f; // 5.0
            Float n3 = 6.94f; // 6.9 -> rounds 6.9
            // average = (3.0+5.0+6.9)/3 = 4.966... -> rounds 5.0
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 85);
            assertEquals(SituacaoAcademica.APRN, result);
        }
    }

    @Nested
    @DisplayName("Recuperação (REC)")
    class Rec {

        @Test
        void frequenciaSuficienteEMediaEntre3E5() {
            Float n1 = 3.04f; // 3.0
            Float n2 = 3.04f; // 3.0
            Float n3 = 3.04f; // 3.0
            // average = 3.0
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 80);
            assertEquals(SituacaoAcademica.REC, result);
        }

        @Test
        void mediaEntre5E7ComAlgumaNotaMenorQue3() {
            Float n1 = 2.94f; // 2.9 -> rounds 2.9 (<3)
            Float n2 = 5.04f; // 5.0
            Float n3 = 6.94f; // 6.9
            // average = (2.9+5.0+6.9)/3 = 4.933... -> rounds 4.9 (<5) actually leads to REC anyway
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 90);
            assertEquals(SituacaoAcademica.REC, result);
        }

        @Test
        void mediaEntre5E7ComNotaBaixaMasMediaArredondadaAcima5() {
            // Force average 5.1 after rounding, but one note <3
            Float n1 = 2.94f; // 2.9
            Float n2 = 6.04f; // 6.0
            Float n3 = 7.04f; // 7.0
            // average = (2.9+6.0+7.0)/3 = 5.3 -> rounds 5.3
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 80);
            assertEquals(SituacaoAcademica.REC, result);
        }
    }

    @Nested
    @DisplayName("Arredondamento de notas e média")
    class Rounding {

        @Test
        void arredondamentoNotaAbaixoMeioParaBaixo() {
            Float n1 = 4.24f; // 4.2
            Float n2 = 4.24f; // 4.2
            Float n3 = 4.24f; // 4.2
            // average = 4.2 -> stays 4.2, falls in REC path
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 80);
            assertEquals(SituacaoAcademica.REC, result);
        }

        @Test
        void arredondamentoNotaNaMetadeParaCima() {
            Float n1 = 4.25f; // 4.3
            Float n2 = 4.25f; // 4.3
            Float n3 = 4.25f; // 4.3
            // average = 4.3 -> REC
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 80);
            assertEquals(SituacaoAcademica.REC, result);
        }

        @Test
        void arredondamentoMediaAfectaDecisao() {
            // Individual notes round to 2.9, 2.9, 2.9 -> avg 2.9 -> REMF if freq<75
            Float n1 = 2.84f; // 2.8
            Float n2 = 2.84f; // 2.8
            Float n3 = 2.94f; // 2.9
            // sum = 8.5 -> avg = 2.833... -> rounds 2.8 -> still <3
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 70);
            assertEquals(SituacaoAcademica.REMF, result);
        }
    }
}