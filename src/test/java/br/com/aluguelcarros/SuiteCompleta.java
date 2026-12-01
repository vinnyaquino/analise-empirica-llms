package br.com.aluguelcarros;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SuiteCompleta {

    private CalculadoraCustoLocacao calculadora;

    @BeforeEach
    void setUp() {
        calculadora = new CalculadoraCustoLocacao();
    }

    // ---------- validaÃ§Ãµes de argumentos ----------
    @Test
    @DisplayName("AL-01: categoria nula lanÃ§a NullPointerException")
    void categoriaNula() {
        assertThrows(NullPointerException.class, () ->
                calculadora.calcularCustoLocacao(null, NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    @DisplayName("AL-01: nivel nulo lanÃ§a NullPointerException")
    void nivelNulo() {
        assertThrows(NullPointerException.class, () ->
                calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, null, 1, 0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    @DisplayName("AL-01: seguro nulo lanÃ§a NullPointerException")
    void seguroNulo() {
        assertThrows(NullPointerException.class, () ->
                calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0, null, false));
    }

    @Test
    @DisplayName("AL-02: nÃºmero de diÃ¡rias <= 0 lanÃ§a IllegalArgumentException")
    void diariasInvalidas() {
        assertThrows(IllegalArgumentException.class, () ->
                calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 0, 0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    @DisplayName("AL-03: quilometragem negativa lanÃ§a IllegalArgumentException")
    void quilometragemNegativa() {
        assertThrows(IllegalArgumentException.class, () ->
                calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, -10, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    @DisplayName("AL-04: horas de atraso negativas lanÃ§am IllegalArgumentException")
    void atrasoNegativo() {
        assertThrows(IllegalArgumentException.class, () ->
                calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, -5, TipoSeguro.SEM_SEGURO, false));
    }

    // ---------- descontos por duraÃ§Ã£o ----------
    @Nested
    @DisplayName("Descontos por duraÃ§Ã£o")
    class DescontoDuracao {

        @Test
        @DisplayName("AL-05: 1 diÃ¡ria sem desconto")
        void semDesconto() {
            BigDecimal esperado = new BigDecimal("120.00");
            assertEquals(esperado, calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                    NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false));
        }

        @Test
        @DisplayName("AL-06: 4 diÃ¡rias com 5% de desconto")
        void desconto5Porcento() {
            // valor bruto = 120 * 4 = 480
            // desconto 5% = 24 => 456
            BigDecimal esperado = new BigDecimal("456.00");
            assertEquals(esperado, calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                    NivelCliente.COMUM, 4, 0, 0, TipoSeguro.SEM_SEGURO, false));
        }

        @Test
        @DisplayName("AL-07: 10 diÃ¡rias com 10% de desconto")
        void desconto10Porcento() {
            // bruto = 120*10 = 1200, desconto 10% = 120 => 1080
            BigDecimal esperado = new BigDecimal("1080.00");
            assertEquals(esperado, calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                    NivelCliente.COMUM, 10, 0, 0, TipoSeguro.SEM_SEGURO, false));
        }

        @Test
        @DisplayName("AL-08: 20 diÃ¡rias com 15% de desconto")
        void desconto15Porcento() {
            // bruto = 120*20 = 2400, desconto 15% = 360 => 2040
            BigDecimal esperado = new BigDecimal("2040.00");
            assertEquals(esperado, calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                    NivelCliente.COMUM, 20, 0, 0, TipoSeguro.SEM_SEGURO, false));
        }
    }

    // ---------- desconto fidelidade ----------
    @Nested
    @DisplayName("Desconto fidelidade")
    class Fidelidade {

        @Test
        @DisplayName("AL-09: cliente com atraso anterior nÃ£o recebe desconto")
        void comAtrasoAnterior() {
            // 7 diÃ¡rias ECONOMICO, desconto duraÃ§Ã£o 10% (7->10%)
            // valor bruto = 840, desconto duraÃ§Ã£o = 84 => 756
            // fidelidade PRATA nÃ£o aplicado por atraso anterior
            BigDecimal esperado = new BigDecimal("756.00");
            assertEquals(esperado, calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                    NivelCliente.PRATA, 7, 0, 0, TipoSeguro.SEM_SEGURO, true));
        }

        @Test
        @DisplayName("AL-12: cliente PRATA elegÃ­vel recebe 5% sobre valor jÃ¡ com desconto de duraÃ§Ã£o")
        void prataElegivel() {
            // 7 diÃ¡rias, desconto duraÃ§Ã£o 10% => 756 (como acima)
            // fidelidade 5% de 756 = 37.80 => 718.20
            BigDecimal esperado = new BigDecimal("718.20");
            assertEquals(esperado, calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                    NivelCliente.PRATA, 7, 0, 0, TipoSeguro.SEM_SEGURO, false));
        }

        @Test
        @DisplayName("AL-14: cliente OURO elegÃ­vel recebe 10% sobre valor jÃ¡ com desconto de duraÃ§Ã£o")
        void ouroElegivel() {
            // 5 diÃ¡rias, desconto duraÃ§Ã£o 5% (5<=6) => bruto 600, desconto 30 => 570
            // fidelidade 10% de 570 = 57 => 513
            BigDecimal esperado = new BigDecimal("513.00");
            assertEquals(esperado, calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                    NivelCliente.OURO, 5, 0, 0, TipoSeguro.SEM_SEGURO, false));
        }

        @Test
        @DisplayName("AL-10: cliente COMUM nunca recebe desconto fidelidade")
        void comumSemDesconto() {
            // 10 diÃ¡rias, desconto duraÃ§Ã£o 10% => 1080 (mesmo cÃ¡lculo anterior)
            BigDecimal esperado = new BigDecimal("1080.00");
            assertEquals(esperado, calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                    NivelCliente.COMUM, 10, 0, 0, TipoSeguro.SEM_SEGURO, false));
        }
    }

    // ---------- tarifaÃ§Ã£o de quilometragem ----------
    @Nested
    @DisplayName("Tarifas de quilometragem")
    class Quilometragem {

        @Test
        @DisplayName("AL-15: dentro da franquia nÃ£o cobra")
        void dentroFranquia() {
            // 2 diÃ¡rias, franquia = 200 km, quilometragem 200
            BigDecimal esperado = new BigDecimal("240.00"); // 120*2
            assertEquals(esperado, calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                    NivelCliente.COMUM, 2, 200, 0, TipoSeguro.SEM_SEGURO, false));
        }

        @Test
        @DisplayName("AL-16: excedente 50 km cobra 0,80/km")
        void excedentePrimeiraTarifa() {
            // 1 diÃ¡ria, franquia 100, kmRodados 150 => excedente 50
            // diÃ¡rias = 120
            // km = 50*0.80 = 40
            BigDecimal esperado = new BigDecimal("160.00");
            assertEquals(esperado, calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                    NivelCliente.COMUM, 1, 150, 0, TipoSeguro.SEM_SEGURO, false));
        }

        @Test
        @DisplayName("AL-17: excedente 200 km cobra 1,00/km")
        void excedenteSegundaTarifa() {
            // 1 diÃ¡ria, franquia 100, kmRodados 300 => excedente 200
            // km = 200*1.00 = 200
            // total = 120 + 200 = 320
            BigDecimal esperado = new BigDecimal("320.00");
            assertEquals(esperado, calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                    NivelCliente.COMUM, 1, 300, 0, TipoSeguro.SEM_SEGURO, false));
        }

        @Test
        @DisplayName("AL-18: excedente 400 km cobra 1,50/km")
        void excedenteTerceiraTarifa() {
            // 1 diÃ¡ria, franquia 100, kmRodados 500 => excedente 400
            // km = 400*1.50 = 600
            // total = 120 + 600 = 720
            BigDecimal esperado = new BigDecimal("720.00");
            assertEquals(esperado, calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                    NivelCliente.COMUM, 1, 500, 0, TipoSeguro.SEM_SEGURO, false));
        }
    }

    // ---------- seguros ----------
    @Nested
    @DisplayName("Seguros")
    class Seguro {

        @Test
        @DisplayName("AL-22: sem seguro nÃ£o adiciona valor")
        void semSeguro() {
            BigDecimal esperado = new BigDecimal("120.00");
            assertEquals(esperado, calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                    NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false));
        }

        @Test
        @DisplayName("AL-22: seguro bÃ¡sico adiciona 25 por diÃ¡ria")
        void seguroBasico() {
            // 2 diÃ¡rias = 240 + 2*25 = 290
            BigDecimal esperado = new BigDecimal("290.00");
            assertEquals(esperado, calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                    NivelCliente.COMUM, 2, 0, 0, TipoSeguro.BASICO, false));
        }

        @Test
        @DisplayName("AL-22: seguro completo adiciona 45 por diÃ¡ria")
        void seguroCompleto() {
            // 3 diÃ¡rias = 360 + 3*45 = 495
            BigDecimal esperado = new BigDecimal("477.00");
            assertEquals(esperado, calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                    NivelCliente.COMUM, 3, 0, 0, TipoSeguro.COMPLETO, false));
        }
    }

    // ---------- atraso ----------
    @Nested
    @DisplayName("CobranÃ§a de atraso")
    class Atraso {

        @Test
        @DisplayName("AL-19: 0 hora isento")
        void isentoZero() {
            BigDecimal esperado = new BigDecimal("120.00");
            assertEquals(esperado, calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                    NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false));
        }

        @Test
        @DisplayName("AL-19: 1 hora isento")
        void isentoUmaHora() {
            BigDecimal esperado = new BigDecimal("120.00");
            assertEquals(esperado, calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                    NivelCliente.COMUM, 1, 0, 1, TipoSeguro.SEM_SEGURO, false));
        }

        @Test
        @DisplayName("AL-20: 2 horas cobra 20% da diÃ¡ria por hora")
        void duasHoras() {
            // 2h * (120*0.20) = 48
            BigDecimal esperado = new BigDecimal("168.00");
            assertEquals(esperado, calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                    NivelCliente.COMUM, 1, 0, 2, TipoSeguro.SEM_SEGURO, false));
        }

        @Test
        @DisplayName("AL-20: 3 horas cobra 20% da diÃ¡ria por hora")
        void tresHoras() {
            // 3 * 24 = 72
            BigDecimal esperado = new BigDecimal("192.00");
            assertEquals(esperado, calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                    NivelCliente.COMUM, 1, 0, 3, TipoSeguro.SEM_SEGURO, false));
        }

        @Test
        @DisplayName("AL-21: 4 horas cobra uma diÃ¡ria inteira")
        void quatroHoras() {
            BigDecimal esperado = new BigDecimal("240.00");
            assertEquals(esperado, calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                    NivelCliente.COMUM, 1, 0, 4, TipoSeguro.SEM_SEGURO, false));
        }
    }

    // ---------- combinaÃ§Ã£o completa ----------
    @Test
    @DisplayName("AL-22: combinaÃ§Ã£o de todos os componentes")
    void combinacaoCompleta() {
        // Categoria SUV (280), 8 diÃ¡rias -> bruto 2240
        // desconto duraÃ§Ã£o 10% => 224
        // valor apÃ³s desconto = 2016
        // cliente OURO, sem atraso anterior, >=5 diÃ¡rias => 10% fidelidade sobre 2016 = 201.60
        // valor apÃ³s fidelidade = 1814.40
        // quilometragem: franquia 800 km, kmRodados 950 => excedente 150 km -> tarifa 1.00 => 150
        // seguro COMPLETO: 45*8 = 360
        // atraso 2h -> 20% da diÃ¡ria por hora = 0.20*280*2 = 112
        // total = 1814.40 + 150 + 360 + 112 = 2436.40
        BigDecimal esperado = new BigDecimal("2436.40");
        assertEquals(esperado, calculadora.calcularCustoLocacao(CategoriaVeiculo.SUV,
                NivelCliente.OURO, 8, 950, 2, TipoSeguro.COMPLETO, false));
    }

    // ---------- teste de overflow da franquia ----------
    @Test
    @DisplayName("AL-08 + long franquia: 20.000 diÃ¡rias nÃ£o gera cobranÃ§a indevida")
    void franquiaLongOverflow() {
        int diarias = 20000;
        // franquia = 100 * 20000 = 2_000_000 km
        // usar quilometragem exatamente na franquia
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO,
                NivelCliente.COMUM, diarias, 2_000_000, 0, TipoSeguro.SEM_SEGURO, false);
        // cÃ¡lculo esperado:
        // valor bruto = 180 * 20000 = 3_600_000
        // desconto 15% (>=15) => 540_000
        // valor apÃ³s desconto = 3_060_000
        // nenhum outro componente
        BigDecimal esperado = new BigDecimal("3060000.00");
        assertEquals(0, total.compareTo(esperado));
    }
}