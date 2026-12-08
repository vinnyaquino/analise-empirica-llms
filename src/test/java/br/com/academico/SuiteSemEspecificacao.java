package br.com.academico;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SuiteSemEspecificacao {

    /* ---------- validações de argumentos ---------- */

    @Test
    @DisplayName("Frequência nula lança NullPointerException")
    void testFrequenciaNula() {
        assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, null));
    }

    @Test
    @DisplayName("Nota nula em qualquer posição lança NullPointerException")
    void testNotaNula() {
        assertAll(
                () -> assertThrows(NullPointerException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(null, 5f, 5f, 80)),
                () -> assertThrows(NullPointerException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(5f, null, 5f, 80)),
                () -> assertThrows(NullPointerException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, null, 80))
        );
    }

    @Test
    @DisplayName("Frequência fora do intervalo lança IllegalArgumentException")
    void testFrequenciaForaDoIntervalo() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, -1)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 101))
        );
    }

    @Test
    @DisplayName("Nota fora do intervalo ou não finita lança IllegalArgumentException")
    void testNotaInvalida() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(Float.NaN, 5f, 5f, 80)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(Float.POSITIVE_INFINITY, 5f, 5f, 80)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(-0.1f, 5f, 5f, 80)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(10.1f, 5f, 5f, 80))
        );
    }

    /* ---------- arredondamento de notas ---------- */

    @Test
    @DisplayName("Arredondamento HALF_UP - abaixo da metade")
    void testArredondamentoAbaixoDaMetade() {
        // 4.24 -> 4.2
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(4.24f, 7f, 7f, 80);
        // média = (4.2+7.0+7.0)/3 = 6.07 -> 6.1, entre 5 e 7, todas notas >=3, deve ser APRN
        assertEquals(SituacaoAcademica.APRN, s);
    }

    @Test
    @DisplayName("Arredondamento HALF_UP - exatamente na metade")
    void testArredondamentoNaMetade() {
        // 4.25 -> 4.3
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(4.25f, 7f, 7f, 80);
        // média = (4.3+7.0+7.0)/3 = 6.1 -> 6.1, APRN
        assertEquals(SituacaoAcademica.APRN, s);
    }

    @Test
    @DisplayName("Arredondamento HALF_UP - acima da metade")
    void testArredondamentoAcimaDaMetade() {
        // 4.26 -> 4.3
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(4.26f, 7f, 7f, 80);
        // média = (4.3+7.0+7.0)/3 = 6.1 -> 6.1, APRN
        assertEquals(SituacaoAcademica.APRN, s);
    }

    /* ---------- regras de negócio ---------- */

    @Nested
    @DisplayName("Regras de reprovação e recuperação")
    class ReprovacaoRecuperacao {

        @Test
        @DisplayName("AC-04: frequência <75 e média <3 → REMF")
        void ac04Remf() {
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2f, 2f, 2f, 70);
            assertEquals(SituacaoAcademica.REMF, s);
        }

        @Test
        @DisplayName("AC-06: frequência >=75 e média <3 → REP")
        void ac06Rep() {
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2f, 2f, 2f, 80);
            assertEquals(SituacaoAcademica.REP, s);
        }

        @Test
        @DisplayName("AC-05: frequência <75 e média >=3 → REPF")
        void ac05Repf() {
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 70);
            assertEquals(SituacaoAcademica.REPF, s);
        }

        @Test
        @DisplayName("AC-09: frequência >=75 e 3<= média <5 → REC")
        void ac09RecMediaBaixa() {
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(3f, 3f, 4f, 80);
            // média = (3.0+3.0+4.0)/3 = 3.33 -> 3.3
            assertEquals(SituacaoAcademica.REC, s);
        }

        @Test
        @DisplayName("AC-10: frequência >=75, 5<= média <7, nota mínima <3 → REC")
        void ac10RecNotaBaixa() {
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2.9f, 6f, 6f, 80);
            // notas arredondadas: 2.9 -> 2.9 (>=3? no), 6.0,6.0 ; média = (2.9+6+6)/3 = 4.97 -> 5.0
            // média >=5, menor nota <3 → REC
            assertEquals(SituacaoAcademica.REC, s);
        }
    }

    @Nested
    @DisplayName("Regras de aprovação")
    class Aprovacao {

        @Test
        @DisplayName("AC-07: frequência >=75 e média >=7 → APR")
        void ac07Apr() {
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(7f, 8f, 9f, 80);
            // média = (7+8+9)/3 = 8.0
            assertEquals(SituacaoAcademica.APR, s);
        }

        @Test
        @DisplayName("AC-07: média exatamente 7 → APR")
        void ac07AprLimite() {
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(7f, 7f, 7f, 75);
            assertEquals(SituacaoAcademica.APR, s);
        }

        @Test
        @DisplayName("AC-08: frequência >=75, 5<= média <7, todas notas >=3 → APRN")
        void ac08Aprn() {
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 80);
            // média = 5.0
            assertEquals(SituacaoAcademica.APRN, s);
        }

        @Test
        @DisplayName("AC-08: média exatamente 5 e notas exatamente 3 → APRN")
        void ac08AprnLimite() {
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(3f, 5f, 7f, 75);
            // notas arredondadas 3.0,5.0,7.0 ; média = 5.0
            assertEquals(SituacaoAcademica.APRN, s);
        }
    }

    /* ---------- testes de limites de frequência ---------- */

    @Test
    @DisplayName("Frequência 0 (insuficiente) com média >=3 → REPF")
    void frequenciaZeroRepf() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 0);
        assertEquals(SituacaoAcademica.REPF, s);
    }

    @Test
    @DisplayName("Frequência 74 (insuficiente) com média <3 → REMF")
    void frequencia74Remf() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2f, 2f, 2f, 74);
        assertEquals(SituacaoAcademica.REMF, s);
    }

    @Test
    @DisplayName("Frequência 75 (suficiente) com média <3 → REP")
    void frequencia75Rep() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2f, 2f, 2f, 75);
        assertEquals(SituacaoAcademica.REP, s);
    }

    @Test
    @DisplayName("Frequência 100 (suficiente) com média alta → APR")
    void frequencia100Apr() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(9f, 9f, 9f, 100);
        assertEquals(SituacaoAcademica.APR, s);
    }

    /* ---------- testes de limites de notas ---------- */

    @Test
    @DisplayName("Nota 0 válida")
    void notaZeroValida() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(0f, 0f, 10f, 80);
        // média = (0+0+10)/3 = 3.33 -> 3.3 → REPF (freq >=75? no, freq 80 >=75, média >=3, freq >=75 -> REPF)
        assertEquals(SituacaoAcademica.REC, s);
    }

    @Test
    @DisplayName("Nota 10 válida")
    void notaDezValida() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(10f, 10f, 10f, 80);
        assertEquals(SituacaoAcademica.APR, s);
    }

    /* ---------- teste de arredondamento da média ---------- */

    @Test
    @DisplayName("Arredondamento da média influencia decisão (média 4.95 → 5.0)")
    void arredondamentoMediaLimite() {
        // notas 4.9,5.0,5.0 → arredondadas 4.9,5.0,5.0 ; soma = 14.9 → /3 = 4.966... → 5.0
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(4.9f, 5f, 5f, 80);
        // média >=5, menor nota 4.9 >=3 → APRN
        assertEquals(SituacaoAcademica.APRN, s);
    }

    @Test
    @DisplayName("Arredondamento da média para baixo (média 4.94 → 4.9)")
    void arredondamentoMediaParaBaixo() {
        // notas 4.9,4.9,5.0 → soma 14.8 → /3 = 4.933... → 4.9
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(4.9f, 4.9f, 5f, 80);
        // média <5 → REC
        assertEquals(SituacaoAcademica.REC, s);
    }
}