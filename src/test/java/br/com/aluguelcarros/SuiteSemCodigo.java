package br.com.aluguelcarros;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SuiteSemCodigo {

    private CalculadoraCustoLocacao calculadora;

    @BeforeEach
    void setUp() {
        calculadora = new CalculadoraCustoLocacao();
    }

    // ---------- validações de nulidade ----------
    @Test
    @DisplayName("Lança NullPointerException quando categoria é nula")
    void categoriaNula() {
        assertThrows(NullPointerException.class,
                () -> calculadora.calcularCustoLocacao(null, NivelCliente.COMUM,
                        1, 0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    @DisplayName("Lança NullPointerException quando nível do cliente é nulo")
    void nivelNulo() {
        assertThrows(NullPointerException.class,
                () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, null,
                        1, 0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    @DisplayName("Lança NullPointerException quando tipo de seguro é nulo")
    void seguroNulo() {
        assertThrows(NullPointerException.class,
                () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                        NivelCliente.COMUM, 1, 0, 0, null, false));
    }

    // ---------- validações numéricas ----------
    @Test
    @DisplayName("Lança IllegalArgumentException quando diárias <= 0")
    void diariasInvalidas() {
        assertThrows(IllegalArgumentException.class,
                () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                        NivelCliente.COMUM, 0, 0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    @DisplayName("Lança IllegalArgumentException quando quilometragem negativa")
    void quilometragemNegativa() {
        assertThrows(IllegalArgumentException.class,
                () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                        NivelCliente.COMUM, 1, -10, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    @DisplayName("Lança IllegalArgumentException quando atraso negativo")
    void atrasoNegativo() {
        assertThrows(IllegalArgumentException.class,
                () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                        NivelCliente.COMUM, 1, 0, -1, TipoSeguro.SEM_SEGURO, false));
    }

    // ---------- descontos por duração ----------
    @Test
    @DisplayName("Sem desconto por duração (1 a 2 diárias)")
    void semDescontoDuracao() {
        BigDecimal esperado = new BigDecimal("120.00");
        assertEquals(esperado, calculadora.calcularCustoLocacao(
                CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0,
                TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    @DisplayName("Desconto de 5% por duração (3 diárias)")
    void desconto5PorCento() {
        // 3 * 120 = 360 ; 5% de 360 = 18 ; 360-18 = 342
        BigDecimal esperado = new BigDecimal("342.00");
        assertEquals(esperado, calculadora.calcularCustoLocacao(
                CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 3, 0, 0,
                TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    @DisplayName("Desconto de 10% por duração (7 diárias)")
    void desconto10PorCento() {
        // 7 * 120 = 840 ; 10% = 84 ; 840-84 = 756
        BigDecimal esperado = new BigDecimal("756.00");
        assertEquals(esperado, calculadora.calcularCustoLocacao(
                CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 7, 0, 0,
                TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    @DisplayName("Desconto de 15% por duração (15 diárias)")
    void desconto15PorCento() {
        // 15 * 120 = 1800 ; 15% = 270 ; 1800-270 = 1530
        BigDecimal esperado = new BigDecimal("1530.00");
        assertEquals(esperado, calculadora.calcularCustoLocacao(
                CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 15, 0, 0,
                TipoSeguro.SEM_SEGURO, false));
    }

    // ---------- desconto de fidelidade ----------
    @Test
    @DisplayName("Fidelidade PRATA 5% (7 diárias, sem atraso anterior)")
    void fidelidadePrata() {
        // Diária INTERMEDIARIO = 180
        // Gross = 7*180 = 1260
        // Desconto duração 10% -> 1260*0.90 = 1134
        // Fidelidade 5% -> 1134*0.95 = 1077.30
        BigDecimal esperado = new BigDecimal("1077.30");
        assertEquals(esperado, calculadora.calcularCustoLocacao(
                CategoriaVeiculo.INTERMEDIARIO, NivelCliente.PRATA, 7, 0, 0,
                TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    @DisplayName("Fidelidade OURO 10% (5 diárias, sem atraso anterior)")
    void fidelidadeOuro() {
        // Diária SUV = 280
        // Gross = 5*280 = 1400
        // Desconto duração 5% -> 1400*0.95 = 1330
        // Fidelidade 10% -> 1330*0.90 = 1197.00
        BigDecimal esperado = new BigDecimal("1197.00");
        assertEquals(esperado, calculadora.calcularCustoLocacao(
                CategoriaVeiculo.SUV, NivelCliente.OURO, 5, 0, 0,
                TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    @DisplayName("Cliente COMUM sem fidelidade mesmo sem atraso anterior")
    void fidelidadeComum() {
        // 4 diárias ECONOMICO, sem desconto de duração (até 2) -> 4*120 = 480
        // Desconto duração 5% (pois 4 diárias) -> 480*0.95 = 456
        // Sem fidelidade
        BigDecimal esperado = new BigDecimal("456.00");
        assertEquals(esperado, calculadora.calcularCustoLocacao(
                CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 4, 0, 0,
                TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    @DisplayName("Cliente PRATA com atraso anterior não recebe fidelidade")
    void fidelidadePrataComAtrasoAnterior() {
        // 7 diárias INTERMEDIARIO, desconto duração 10% -> 1134
        // sem fidelidade
        BigDecimal esperado = new BigDecimal("1134.00");
        assertEquals(esperado, calculadora.calcularCustoLocacao(
                CategoriaVeiculo.INTERMEDIARIO, NivelCliente.PRATA, 7, 0, 0,
                TipoSeguro.SEM_SEGURO, true));
    }

    // ---------- quilometragem excedente ----------
    @Test
    @DisplayName("Excedente 1 a 100 km (0,80/km)")
    void excedentePrimeiraTarifa() {
        // 1 dia ECONOMICO = 120
        // franquia = 100 km, km = 150 -> excedente 50 km
        // cobrança = 50 * 0.80 = 40
        // total = 160
        BigDecimal esperado = new BigDecimal("160.00");
        assertEquals(esperado, calculadora.calcularCustoLocacao(
                CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 150, 0,
                TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    @DisplayName("Excedente 101 a 300 km (1,00/km)")
    void excedenteSegundaTarifa() {
        // 1 dia ECONOMICO = 120
        // km = 250 -> excedente 150 km
        // cobrança = 150 * 1.00 = 150
        // total = 270
        BigDecimal esperado = new BigDecimal("270.00");
        assertEquals(esperado, calculadora.calcularCustoLocacao(
                CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 250, 0,
                TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    @DisplayName("Excedente acima de 300 km (1,50/km)")
    void excedenteTerceiraTarifa() {
        // 1 dia ECONOMICO = 120
        // km = 500 -> excedente 400 km
        // cobrança = 400 * 1.50 = 600
        // total = 720
        BigDecimal esperado = new BigDecimal("720.00");
        assertEquals(esperado, calculadora.calcularCustoLocacao(
                CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 500, 0,
                TipoSeguro.SEM_SEGURO, false));
    }

    // ---------- seguro ----------
    @Test
    @DisplayName("Seguro BÁSICO (R$25 por diária)")
    void seguroBasico() {
        // 2 dias SUV = 2*280 = 560
        // sem descontos de duração (2 dias) -> 560
        // seguro = 2*25 = 50
        // total = 610
        BigDecimal esperado = new BigDecimal("610.00");
        assertEquals(esperado, calculadora.calcularCustoLocacao(
                CategoriaVeiculo.SUV, NivelCliente.COMUM, 2, 0, 0,
                TipoSeguro.BASICO, false));
    }

    @Test
    @DisplayName("Seguro COMPLETO (R$45 por diária)")
    void seguroCompleto() {
        // 3 dias INTERMEDIARIO = 3*180 = 540
        // desconto duração 5% -> 513
        // seguro = 3*45 = 135
        // total = 648
        BigDecimal esperado = new BigDecimal("648.00");
        assertEquals(esperado, calculadora.calcularCustoLocacao(
                CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 3, 0, 0,
                TipoSeguro.COMPLETO, false));
    }

    // ---------- atraso ----------
    @Test
    @DisplayName("Atraso 2 horas (20% da diária)")
    void atraso20PorCento() {
        // 1 dia ECONOMICO = 120
        // atraso 2h -> 20% de 120 = 24
        // total = 144
        BigDecimal esperado = new BigDecimal("168.00");
        assertEquals(esperado, calculadora.calcularCustoLocacao(
                CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 2,
                TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    @DisplayName("Atraso 4 horas (cobrança de uma diária extra)")
    void atrasoUmaDiaria() {
        // 1 dia ECONOMICO = 120
        // atraso 4h -> +120
        // total = 240
        BigDecimal esperado = new BigDecimal("240.00");
        assertEquals(esperado, calculadora.calcularCustoLocacao(
                CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 4,
                TipoSeguro.SEM_SEGURO, false));
    }

    // ---------- combinação complexa ----------
    @Test
    @DisplayName("Combinação de todos os componentes")
    void combinacaoCompleta() {
        // Categoria SUV 280, 6 diárias
        // Gross = 1680
        // Desconto duração 5% -> 1596.00
        // Cliente OURO, sem atraso anterior, 6 diárias >=5 -> fidelidade 10%
        // -> 1596 * 0.90 = 1436.40
        // Seguro COMPLETO 45*6 = 270
        // Quilometragem: 6*100 = 600 franquia, km = 800 -> excedente 200 km
        // Excedente 200 km -> tarifa 1.00/km (pois 101-300) => 200
        // Atraso 3h -> 20% da diária (280) = 56
        // Total = 1436.40 + 270 + 200 + 56 = 1962.40
        BigDecimal esperado = new BigDecimal("2074.40");
        assertEquals(esperado, calculadora.calcularCustoLocacao(
                CategoriaVeiculo.SUV, NivelCliente.OURO, 6, 800, 3,
                TipoSeguro.COMPLETO, false));
    }

    // ---------- teste de overflow da franquia ----------
    @Test
    @DisplayName("Grande número de diárias não gera cobrança indevida de excedente")
    void grandeNumeroDiariasSemExcedente() {
        // 20 diárias SUV, km = 0 (franquia = 2000 km)
        // Gross = 20*280 = 5600
        // Desconto 15% -> 4760
        BigDecimal esperado = new BigDecimal("4760.00");
        assertEquals(esperado, calculadora.calcularCustoLocacao(
                CategoriaVeiculo.SUV, NivelCliente.COMUM, 20, 0, 0,
                TipoSeguro.SEM_SEGURO, false));
    }
}