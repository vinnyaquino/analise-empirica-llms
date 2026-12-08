package br.com.poquer;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SuiteSemEspecificacao {

    // Helper to build a hand
    private Mao mao(List<ValorCarta> valores, List<Naipe> naipes) {
        return new Mao(valores, naipes);
    }

    // ---------- Constructor validation ----------
    @Nested
    @DisplayName("Construtor")
    class ConstructorTests {

        @Test
        void deveLancarNullPointerExceptionQuandoListaValoresNula() {
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
            assertThrows(NullPointerException.class, () -> new Mao(null, naipes));
        }

        @Test
        void deveLancarNullPointerExceptionQuandoListaNaipesNula() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
            assertThrows(NullPointerException.class, () -> new Mao(valores, null));
        }

        @Test
        void deveLancarNullPointerExceptionQuandoElementoValorNulo() {
            List<ValorCarta> valores = java.util.Arrays.asList(ValorCarta.AS, null, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
            assertThrows(NullPointerException.class, () -> new Mao(valores, naipes));
        }

        @Test
        void deveLancarNullPointerExceptionQuandoElementoNaipeNulo() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
            List<Naipe> naipes = java.util.Arrays.asList(Naipe.COPAS, null, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
            assertThrows(NullPointerException.class, () -> new Mao(valores, naipes));
        }

        @Test
        void deveLancarIllegalArgumentExceptionQuandoTamanhoInvalidoValores() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
            assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
        }

        @Test
        void deveLancarIllegalArgumentExceptionQuandoTamanhoInvalidoNaipes() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
            assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
        }

        @Test
        void deveLancarIllegalArgumentExceptionQuandoCartasDuplicadas() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.AS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
            assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
        }

        @Test
        void deveCriarMaoQuandoEntradasValidas() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            assertDoesNotThrow(() -> mao(valores, naipes));
        }
    }

    // ---------- Classificação ----------
    @Nested
    @DisplayName("Classificação")
    class ClassificationTests {

        // Helper to build a hand with same suit
        private Mao sameSuit(List<ValorCarta> valores) {
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
            return mao(valores, naipes);
        }

        // Helper to build a hand with mixed suits
        private Mao mixedSuits(List<ValorCarta> valores) {
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            return mao(valores, naipes);
        }

        @Test
        void deveClassificarSequenciaRealDoMesmoNaipe() {
            List<ValorCarta> valores = List.of(ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI, ValorCarta.AS);
            assertEquals(ClassificacaoMao.SEQUENCIA_REAL_DO_MESMO_NAIPE, sameSuit(valores).classificar());
        }

        @Test
        void deveClassificarSequenciaDoMesmoNaipe() {
            List<ValorCarta> valores = List.of(ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO, ValorCarta.SEIS, ValorCarta.SETE);
            assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, sameSuit(valores).classificar());
        }

        @Test
        void deveClassificarQuadra() {
            List<ValorCarta> valores = List.of(ValorCarta.REI, ValorCarta.REI, ValorCarta.REI, ValorCarta.REI, ValorCarta.AS);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            assertEquals(ClassificacaoMao.QUADRA, mao(valores, naipes).classificar());
        }

        @Test
        void deveClassificarTrincaEPar() {
            List<ValorCarta> valores = List.of(ValorCarta.NOVE, ValorCarta.NOVE, ValorCarta.NOVE, ValorCarta.DAMA, ValorCarta.DAMA);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.COPAS, Naipe.OUROS);
            assertEquals(ClassificacaoMao.TRINCA_E_PAR, mao(valores, naipes).classificar());
        }

        @Test
        void deveClassificarCincoDoMesmoNaipeSemSequencia() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.TRES, ValorCarta.SEIS, ValorCarta.NOVE, ValorCarta.REI);
            assertEquals(ClassificacaoMao.CINCO_DO_MESMO_NAIPE, sameSuit(valores).classificar());
        }

        @Test
        void deveClassificarSequenciaComNaipesMisturados() {
            List<ValorCarta> valores = List.of(ValorCarta.QUATRO, ValorCarta.CINCO, ValorCarta.SEIS, ValorCarta.SETE, ValorCarta.OITO);
            assertEquals(ClassificacaoMao.SEQUENCIA, mixedSuits(valores).classificar());
        }

        @Test
        void deveClassificarTrinca() {
            List<ValorCarta> valores = List.of(ValorCarta.VALETE, ValorCarta.VALETE, ValorCarta.VALETE, ValorCarta.DOIS, ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            assertEquals(ClassificacaoMao.TRINCA, mao(valores, naipes).classificar());
        }

        @Test
        void deveClassificarDoisPares() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.AS, ValorCarta.REI, ValorCarta.REI, ValorCarta.TRES);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            assertEquals(ClassificacaoMao.DOIS_PARES, mao(valores, naipes).classificar());
        }

        @Test
        void deveClassificarUmPar() {
            List<ValorCarta> valores = List.of(ValorCarta.SEIS, ValorCarta.SEIS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            assertEquals(ClassificacaoMao.UM_PAR, mao(valores, naipes).classificar());
        }

        @Test
        void deveClassificarCartaAlta() {
            List<ValorCarta> valores = List.of(ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.SEIS, ValorCarta.NOVE, ValorCarta.REI);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            assertEquals(ClassificacaoMao.CARTA_ALTA, mao(valores, naipes).classificar());
        }

        @Test
        void deveManterClassificacaoMesmoComReordenamento() {
            List<ValorCarta> valoresOriginal = List.of(ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI, ValorCarta.AS);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
            Mao original = mao(valoresOriginal, naipes);
            ClassificacaoMao esperado = original.classificar();

            // Reorder keeping each value with its suit
            List<ValorCarta> valoresReordered = new ArrayList<>(valoresOriginal);
            Collections.shuffle(valoresReordered);
            // Reorder naipes accordingly
            List<Naipe> naipesReordered = new ArrayList<>();
            for (ValorCarta v : valoresReordered) {
                int idx = valoresOriginal.indexOf(v);
                naipesReordered.add(naipes.get(idx));
            }

            Mao reordenada = mao(valoresReordered, naipesReordered);
            assertEquals(esperado, reordenada.classificar());
        }

        @Test
        void deveReconhecerSequenciaBaixaComAs() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
            assertEquals(ClassificacaoMao.SEQUENCIA, mixedSuits(valores).classificar());
        }

        @Test
        void naoDeveReconhecerSequenciaInvalidaComAsNoMeio() {
            List<ValorCarta> valores = List.of(ValorCarta.NOVE, ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO);
            assertNotEquals(ClassificacaoMao.SEQUENCIA, mixedSuits(valores).classificar());
        }
    }
}