package br.com.academico;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SuiteCompleta {

    /* ---------- Invalid argument tests ---------- */

    @Test
    @DisplayName("Null frequency throws NullPointerException")
    void nullFrequency() {
        assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, null));
    }

    @Test
    @DisplayName("Frequency below 0 throws IllegalArgumentException")
    void frequencyBelowZero() {
        assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, -1));
    }

    @Test
    @DisplayName("Frequency above 100 throws IllegalArgumentException")
    void frequencyAboveHundred() {
        assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 101));
    }

    @Test
    @DisplayName("Null note throws NullPointerException")
    void nullNote() {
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
    @DisplayName("Non‑finite note throws IllegalArgumentException")
    void nonFiniteNote() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(Float.NaN, 5f, 5f, 80)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(Float.POSITIVE_INFINITY, 5f, 5f, 80)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(Float.NEGATIVE_INFINITY, 5f, 5f, 80))
        );
    }

    @Test
    @DisplayName("Note below 0 throws IllegalArgumentException")
    void noteBelowZero() {
        assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(-0.1f, 5f, 5f, 80));
    }

    @Test
    @DisplayName("Note above 10 throws IllegalArgumentException")
    void noteAboveTen() {
        assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(10.1f, 5f, 5f, 80));
    }

    /* ---------- Rounding tests ---------- */

    @Test
    @DisplayName("Rounding of individual notes (down, up, half-up)")
    void roundingIndividualNotes() {
        // 4.24 -> 4.2 (down)
        // 4.25 -> 4.3 (half-up)
        // 4.26 -> 4.3 (up)
        Float n1 = 4.24f;
        Float n2 = 4.25f;
        Float n3 = 4.26f;
        SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 80);
        // Media after rounding: (4.2 + 4.3 + 4.3) / 3 = 4.266... -> 4.3
        // Frequency >=75, media 4.3 => REC
        assertEquals(SituacaoAcademica.REC, result);
    }

    @Test
    @DisplayName("Rounding of average influences decision (boundary 5.0)")
    void averageRoundingBoundaryFive() {
        // Notes that produce average 4.95 before rounding -> 5.0 after rounding
        Float n1 = 5.0f; // 5.0
        Float n2 = 5.0f; // 5.0
        Float n3 = 4.9f; // 4.9
        // (5.0+5.0+4.9)/3 = 4.966... -> 5.0
        SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 80);
        // media >=5, all notes >=3 => APRN
        assertEquals(SituacaoAcademica.APRN, result);
    }

    @Test
    @DisplayName("Rounding of average influences decision (boundary 7.0)")
    void averageRoundingBoundarySeven() {
        // Notes that give average 6.95 -> rounds to 7.0
        Float n1 = 7.0f;
        Float n2 = 7.0f;
        Float n3 = 6.9f; // 6.9
        // (7+7+6.9)/3 = 6.966... -> 7.0
        SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 80);
        assertEquals(SituacaoAcademica.APR, result);
    }

    /* ---------- Decision rule tests ---------- */

    @Nested
    @DisplayName("Frequency < 75%")
    class FrequencyBelow75 {

        @Test
        @DisplayName("Media < 3 => REMF")
        void remf() {
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2f, 2f, 2f, 70);
            assertEquals(SituacaoAcademica.REMF, s);
        }

        @Test
        @DisplayName("Media >= 3 => REPF")
        void repf() {
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(3f, 3f, 3f, 70);
            assertEquals(SituacaoAcademica.REPF, s);
        }
    }

    @Nested
    @DisplayName("Frequency >= 75%")
    class FrequencyAtLeast75 {

        @Test
        @DisplayName("Media < 3 => REP")
        void rep() {
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2f, 2f, 2f, 80);
            assertEquals(SituacaoAcademica.REP, s);
        }

        @Test
        @DisplayName("Media >= 7 => APR")
        void apr() {
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(8f, 7f, 7f, 80);
            assertEquals(SituacaoAcademica.APR, s);
        }

        @Test
        @DisplayName("Media 5-<7 and all notes >=3 => APRN")
        void aprnAllNotesOk() {
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(5f, 6f, 5f, 80);
            assertEquals(SituacaoAcademica.APRN, s);
        }

        @Test
        @DisplayName("Media 5-<7 with a note <3 => REC")
        void recDueToLowNote() {
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(5f, 6f, 2.9f, 80);
            assertEquals(SituacaoAcademica.REC, s);
        }

        @Test
        @DisplayName("Media 3-<5 => REC")
        void recMediumMedia() {
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(4f, 4f, 4f, 80);
            assertEquals(SituacaoAcademica.REC, s);
        }
    }

    /* ---------- Edge cases ---------- */

    @Test
    @DisplayName("Boundary frequency 75")
    void boundaryFrequency75() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(3f, 3f, 3f, 75);
        // media = 3, freq >=75 => REC (since media >=3 but <5)
        assertEquals(SituacaoAcademica.REC, s);
    }

    @Test
    @DisplayName("Boundary frequency 74")
    void boundaryFrequency74() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(3f, 3f, 3f, 74);
        // media = 3, freq <75 => REPF
        assertEquals(SituacaoAcademica.REPF, s);
    }

    @Test
    @DisplayName("Boundary note 3.0 after rounding")
    void boundaryNoteThree() {
        // 2.95 rounds to 3.0, should be considered >=3
        Float n = 2.95f;
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(n, n, n, 80);
        // media = 3.0, freq >=75, media >=3 <5 => REC
        assertEquals(SituacaoAcademica.REC, s);
    }

    @Test
    @DisplayName("Boundary note 2.94 rounds to 2.9 (<3)")
    void boundaryNoteJustBelowThree() {
        Float n = 2.94f; // rounds to 2.9
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(n, 5f, 5f, 80);
        // media after rounding = (2.9+5.0+5.0)/3 = 4.3 -> REC (media <5)
        assertEquals(SituacaoAcademica.REC, s);
    }

    @Test
    @DisplayName("All notes at maximum 10, frequency 100 => APR")
    void allPerfect() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(10f, 10f, 10f, 100);
        assertEquals(SituacaoAcademica.APR, s);
    }

    @Test
    @DisplayName("All notes at minimum 0, frequency 0 => REMF")
    void allZeroLowFreq() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(0f, 0f, 0f, 0);
        assertEquals(SituacaoAcademica.REMF, s);
    }
}