package br.com.poquer;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SuiteCompleta {

    private Mao criarMao(List<ValorCarta> valores, List<Naipe> naipes) {
        return new Mao(valores, naipes);
    }

    private List<ValorCarta> v(ValorCarta... v) {
        return List.of(v);
    }

    private List<Naipe> n(Naipe... n) {
        return List.of(n);
    }

    @Nested
    @DisplayName("Validação de construção")
    class Construção {

        @Test
        void listaValoresNulaDeveLançarNPE() {
            assertThrows(NullPointerException.class, () -> new Mao(null, n(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS)));
        }

        @Test
        void listaNaipesNulaDeveLançarNPE() {
            assertThrows(NullPointerException.class, () -> new Mao(v(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO), null));
        }

        @Test
        void elementoNuloEmValoresDeveLançarNPE() {
            List<ValorCarta> valores = new ArrayList<>(v(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO));
            valores.set(2, null);
            assertThrows(NullPointerException.class, () -> new Mao(valores, n(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS)));
        }

        @Test
        void elementoNuloEmNaipesDeveLançarNPE() {
            List<Naipe> naipes = new ArrayList<>(n(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS));
            naipes.set(4, null);
            assertThrows(NullPointerException.class, () -> new Mao(v(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO), naipes));
        }

        @Test
        void tamanhoIncorretoMenorQueCincoDeveLançarIAE() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Mao(v(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO),
                            n(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS)));
        }

        @Test
        void tamanhoIncorretoMaiorQueCincoDeveLançarIAE() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Mao(v(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO, ValorCarta.SEIS),
                            n(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS)));
        }

        @Test
        void cartasDuplicadasDeveLançarIAE() {
            List<ValorCarta> valores = v(ValorCarta.AS, ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO);
            List<Naipe> naipes = n(Naipe.COPAS, Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS);
            assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
        }

        @Test
        void construtorAceitaMãoVálida() {
            assertDoesNotThrow(() -> criarMao(
                    v(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO),
                    n(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS)));
        }
    }

    @Nested
    @DisplayName("Classificações de mão")
    class Classificações {

        @Test
        void sequenciaRealDoMesmoNaipe() {
            Mao mao = criarMao(
                    v(ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI, ValorCarta.AS),
                    n(Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS));
            assertEquals(ClassificacaoMao.SEQUENCIA_REAL_DO_MESMO_NAIPE, mao.classificar());
        }

        @Test
        void sequenciaDoMesmoNaipe() {
            Mao mao = criarMao(
                    v(ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO, ValorCarta.SEIS, ValorCarta.SETE),
                    n(Naipe.PAUS, Naipe.PAUS, Naipe.PAUS, Naipe.PAUS, Naipe.PAUS));
            assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, mao.classificar());
        }

        @Test
        void quadra() {
            Mao mao = criarMao(
                    v(ValorCarta.REI, ValorCarta.REI, ValorCarta.REI, ValorCarta.REI, ValorCarta.AS),
                    n(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS));
            assertEquals(ClassificacaoMao.QUADRA, mao.classificar());
        }

        @Test
        void trincaEPar() {
            Mao mao = criarMao(
                    v(ValorCarta.NOVE, ValorCarta.NOVE, ValorCarta.NOVE, ValorCarta.DAMA, ValorCarta.DAMA),
                    n(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.COPAS, Naipe.OUROS));
            assertEquals(ClassificacaoMao.TRINCA_E_PAR, mao.classificar());
        }

        @Test
        void cincoDoMesmoNaipeSemSequencia() {
            Mao mao = criarMao(
                    v(ValorCarta.AS, ValorCarta.TRES, ValorCarta.SEIS, ValorCarta.NOVE, ValorCarta.REI),
                    n(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS));
            assertEquals(ClassificacaoMao.CINCO_DO_MESMO_NAIPE, mao.classificar());
        }

        @Test
        void sequenciaComNaipesMisturados() {
            Mao mao = criarMao(
                    v(ValorCarta.QUATRO, ValorCarta.CINCO, ValorCarta.SEIS, ValorCarta.SETE, ValorCarta.OITO),
                    n(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS));
            assertEquals(ClassificacaoMao.SEQUENCIA, mao.classificar());
        }

        @Test
        void trincaSemPar() {
            Mao mao = criarMao(
                    v(ValorCarta.VALETE, ValorCarta.VALETE, ValorCarta.VALETE, ValorCarta.DOIS, ValorCarta.TRES),
                    n(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.COPAS, Naipe.OUROS));
            assertEquals(ClassificacaoMao.TRINCA, mao.classificar());
        }

        @Test
        void doisPares() {
            Mao mao = criarMao(
                    v(ValorCarta.CINCO, ValorCarta.CINCO, ValorCarta.NOVE, ValorCarta.NOVE, ValorCarta.REI),
                    n(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS));
            assertEquals(ClassificacaoMao.DOIS_PARES, mao.classificar());
        }

        @Test
        void umPar() {
            Mao mao = criarMao(
                    v(ValorCarta.SEIS, ValorCarta.SEIS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO),
                    n(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS));
            assertEquals(ClassificacaoMao.UM_PAR, mao.classificar());
        }

        @Test
        void cartaAlta() {
            Mao mao = criarMao(
                    v(ValorCarta.AS, ValorCarta.TRES, ValorCarta.SEIS, ValorCarta.NOVE, ValorCarta.REI),
                    n(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS));
            assertEquals(ClassificacaoMao.CARTA_ALTA, mao.classificar());
        }

        @Test
        void sequenciaBaixaComAsNoInicio() {
            Mao mao = criarMao(
                    v(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO),
                    n(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS));
            assertEquals(ClassificacaoMao.SEQUENCIA, mao.classificar());
        }

        @Test
        void ordemDiferenteMantémClassificacao() {
            List<ValorCarta> valores = new ArrayList<>(v(ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI, ValorCarta.AS));
            List<Naipe> naipes = new ArrayList<>(n(Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS));
            // embaralhar mantendo pares valor/naipe
            Collections.swap(valores, 0, 3);
            Collections.swap(naipes, 0, 3);
            Collections.swap(valores, 1, 4);
            Collections.swap(naipes, 1, 4);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.SEQUENCIA_REAL_DO_MESMO_NAIPE, mao.classificar());
        }
    }
}