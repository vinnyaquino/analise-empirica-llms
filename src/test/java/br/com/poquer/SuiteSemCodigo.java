package br.com.poquer;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SuiteSemCodigo {

    private Mao criarMao(List<ValorCarta> valores, List<Naipe> naipes) {
        return new Mao(valores, naipes);
    }

    @Nested
    @DisplayName("Validação de parâmetros")
    class ValidacaoParametros {

        @Test
        void listaValoresNulaDeveLancarNPE() {
            List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
            assertThrows(NullPointerException.class, () -> new Mao(null, naipes));
        }

        @Test
        void listaNaipesNulaDeveLancarNPE() {
            List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO,
                    ValorCarta.CINCO);
            assertThrows(NullPointerException.class, () -> new Mao(valores, null));
        }

        @Test
        void elementoNuloEmValoresDeveLancarNPE() {
            List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, null, ValorCarta.TRES, ValorCarta.QUATRO,
                    ValorCarta.CINCO);
            List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
            assertThrows(NullPointerException.class, () -> new Mao(valores, naipes));
        }

        @Test
        void elementoNuloEmNaipesDeveLancarNPE() {
            List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO,
                    ValorCarta.CINCO);
            List<Naipe> naipes = Arrays.asList(Naipe.COPAS, null, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
            assertThrows(NullPointerException.class, () -> new Mao(valores, naipes));
        }

        @Test
        void tamanhoDiferenteDeCincoDeveLancarIllegalArgumentException() {
            List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES);
            List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
            assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
        }

        @Test
        void cartasDuplicadasDevemLancarIllegalArgumentException() {
            List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, ValorCarta.AS, ValorCarta.TRES, ValorCarta.QUATRO,
                    ValorCarta.CINCO);
            List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
            assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
        }
    }

    @Nested
    @DisplayName("Classificações de mão")
    class Classificacoes {

        @Test
        void sequenciaRealDoMesmoNaipe() {
            List<ValorCarta> valores = Arrays.asList(ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA,
                    ValorCarta.REI, ValorCarta.AS);
            List<Naipe> naipes = Collections.nCopies(5, Naipe.OUROS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.SEQUENCIA_REAL_DO_MESMO_NAIPE, mao.classificar());
        }

        @Test
        void sequenciaDoMesmoNaipe() {
            List<ValorCarta> valores = Arrays.asList(ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO,
                    ValorCarta.SEIS, ValorCarta.SETE);
            List<Naipe> naipes = Collections.nCopies(5, Naipe.PAUS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, mao.classificar());
        }

        @Test
        void quadra() {
            List<ValorCarta> valores = Arrays.asList(ValorCarta.REI, ValorCarta.REI, ValorCarta.REI, ValorCarta.REI,
                    ValorCarta.AS);
            List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.QUADRA, mao.classificar());
        }

        @Test
        void trincaEPar() {
            List<ValorCarta> valores = Arrays.asList(ValorCarta.NOVE, ValorCarta.NOVE, ValorCarta.NOVE,
                    ValorCarta.DAMA, ValorCarta.DAMA);
            List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.COPAS, Naipe.OUROS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.TRINCA_E_PAR, mao.classificar());
        }

        @Test
        void cincoDoMesmoNaipeSemSequencia() {
            List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, ValorCarta.TRES, ValorCarta.SEIS,
                    ValorCarta.NOVE, ValorCarta.REI);
            List<Naipe> naipes = Collections.nCopies(5, Naipe.ESPADAS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.CINCO_DO_MESMO_NAIPE, mao.classificar());
        }

        @Test
        void sequenciaComNaipesMisturados() {
            List<ValorCarta> valores = Arrays.asList(ValorCarta.QUATRO, ValorCarta.CINCO, ValorCarta.SEIS,
                    ValorCarta.SETE, ValorCarta.OITO);
            List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.SEQUENCIA, mao.classificar());
        }

        @Test
        void trincaSemPar() {
            List<ValorCarta> valores = Arrays.asList(ValorCarta.VALETE, ValorCarta.VALETE, ValorCarta.VALETE, ValorCarta.AS,
                    ValorCarta.DOIS);
            // J is not defined; using VALETE (Jack)
            List<ValorCarta> corretos = Arrays.asList(ValorCarta.VALETE, ValorCarta.VALETE, ValorCarta.VALETE,
                    ValorCarta.AS, ValorCarta.DOIS);
            List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.COPAS, Naipe.OUROS);
            Mao mao = criarMao(corretos, naipes);
            assertEquals(ClassificacaoMao.TRINCA, mao.classificar());
        }

        @Test
        void doisPares() {
            List<ValorCarta> valores = Arrays.asList(ValorCarta.CINCO, ValorCarta.CINCO, ValorCarta.NOVE,
                    ValorCarta.NOVE, ValorCarta.REI);
            List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.DOIS_PARES, mao.classificar());
        }

        @Test
        void umPar() {
            List<ValorCarta> valores = Arrays.asList(ValorCarta.SEIS, ValorCarta.SEIS, ValorCarta.DOIS,
                    ValorCarta.TRES, ValorCarta.CINCO);
            List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.UM_PAR, mao.classificar());
        }

        @Test
        void cartaAlta() {
            List<ValorCarta> valores = Arrays.asList(ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.CINCO,
                    ValorCarta.SETE, ValorCarta.NOVE);
            List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.CARTA_ALTA, mao.classificar());
        }

        @Test
        void ordemDiferenteMantemClassificacao() {
            List<ValorCarta> valores = Arrays.asList(ValorCarta.DAMA, ValorCarta.REI, ValorCarta.AS,
                    ValorCarta.DEZ, ValorCarta.VALETE);
            List<Naipe> naipes = Collections.nCopies(5, Naipe.OUROS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.SEQUENCIA_REAL_DO_MESMO_NAIPE, mao.classificar());
        }

        @Test
        void sequenciaBaixaComAs() {
            List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES,
                    ValorCarta.QUATRO, ValorCarta.CINCO);
            List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.SEQUENCIA, mao.classificar());
        }

        @Test
        void passagemReiParaAsInvalidaNaoEhSequencia() {
            List<ValorCarta> valores = Arrays.asList(ValorCarta.REI, ValorCarta.AS, ValorCarta.DOIS,
                    ValorCarta.TRES, ValorCarta.CINCO);
            List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.CARTA_ALTA, mao.classificar());
        }
    }
}