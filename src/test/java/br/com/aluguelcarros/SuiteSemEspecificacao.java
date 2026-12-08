package br.com.aluguelcarros;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class SuiteSemEspecificacao {

    private final CalculadoraCustoLocacao calc = new CalculadoraCustoLocacao();

    /* ---------- Validações de argumentos ---------- */

    @Test
    @DisplayName("AL-01: categoria nula lança NullPointerException")
    void categoriaNula() {
        assertThrows(NullPointerException.class, () ->
                calc.calcularCustoLocacao(null, NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    @DisplayName("AL-01: nivelCliente nulo lança NullPointerException")
    void nivelNulo() {
        assertThrows(NullPointerException.class, () ->
                calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, null, 1, 0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    @DisplayName("AL-01: tipoSeguro nulo lança NullPointerException")
    void seguroNulo() {
        assertThrows(NullPointerException.class, () ->
                calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0, null, false));
    }

    @Test
    @DisplayName("AL-02: número de diárias <= 0 lança IllegalArgumentException")
    void diariasInvalidas() {
        Executable exec = () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 0, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertThrows(IllegalArgumentException.class, exec);
    }

    @Test
    @DisplayName("AL-03: quilometragem negativa lança IllegalArgumentException")
    void quilometragemNegativa() {
        Executable exec = () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, -10, 0, TipoSeguro.SEM_SEGURO, false);
        assertThrows(IllegalArgumentException.class, exec);
    }

    @Test
    @DisplayName("AL-04: horas de atraso negativas lançam IllegalArgumentException")
    void atrasoNegativo() {
        Executable exec = () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, -5, TipoSeguro.SEM_SEGURO, false);
        assertThrows(IllegalArgumentException.class, exec);
    }

    /* ---------- Valor da diária ---------- */

    @Test
    @DisplayName("Valor diário ECONOMICO = 120.00")
    void valorDiariaEconomico() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("120.00"), total);
    }

    @Test
    @DisplayName("Valor diário INTERMEDIARIO = 180.00")
    void valorDiariaIntermediario() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("180.00"), total);
    }

    @Test
    @DisplayName("Valor diário SUV = 280.00")
    void valorDiariaSUV() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("280.00"), total);
    }

    /* ---------- Desconto por duração ---------- */

    @Test
    @DisplayName("AL-05: 2 diárias sem desconto")
    void descontoDuracaoAte2() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 2, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("240.00"), total);
    }

    @Test
    @DisplayName("AL-06: 4 diárias com 5% de desconto")
    void descontoDuracao3a6() {
        // 4 * 120 = 480 ; 5% = 24 ; total = 456
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 4, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("456.00"), total);
    }

    @Test
    @DisplayName("AL-07: 10 diárias com 10% de desconto")
    void descontoDuracao7a14() {
        // 10 * 120 = 1200 ; 10% = 120 ; total = 1080
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 10, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("1080.00"), total);
    }

    @Test
    @DisplayName("AL-08: 20 diárias com 15% de desconto")
    void descontoDuracao15ouMais() {
        // 20 * 120 = 2400 ; 15% = 360 ; total = 2040
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 20, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("2040.00"), total);
    }

    /* ---------- Desconto fidelidade ---------- */

    @Test
    @DisplayName("AL-11: PRATA com <7 diárias sem fidelidade")
    void fidelidadePrataInvalidaDuracao() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.PRATA, 6, 0, 0, TipoSeguro.SEM_SEGURO, false);
        // 6 * 120 = 720 ; 5% duracao = 36 ; sem fidelidade => 684
        assertEquals(new BigDecimal("684.00"), total);
    }

    @Test
    @DisplayName("AL-12: PRATA com >=7 diárias e sem atraso anterior recebe 5% extra")
    void fidelidadePrataValida() {
        // 7 diárias, 5% duracao (7*120=840 -> 42) => 798
        // fidelidade 5% sobre 798 = 39.90 => 758.10
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.PRATA, 7, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("718.20"), total);
    }

    @Test
    @DisplayName("AL-09: PRATA com atraso anterior não recebe fidelidade")
    void fidelidadePrataComAtrasoAnterior() {
        // 7 diárias, duracao 5% = 42 ; 840-42=798 ; sem fidelidade = 798
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.PRATA, 7, 0, 0, TipoSeguro.SEM_SEGURO, true);
        assertEquals(new BigDecimal("756.00"), total);
    }

    @Test
    @DisplayName("AL-13: OURO com <5 diárias sem fidelidade")
    void fidelidadeOuroInvalidaDuracao() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.OURO, 4, 0, 0, TipoSeguro.SEM_SEGURO, false);
        // 4*120=480 ; 5% duracao=24 ; 456
        assertEquals(new BigDecimal("456.00"), total);
    }

    @Test
    @DisplayName("AL-14: OURO com >=5 diárias e sem atraso anterior recebe 10% extra")
    void fidelidadeOuroValida() {
        // 5 diárias, duracao 5% (5*120=600 ->30) => 570
        // fidelidade 10% of 570 =57 => 513
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.OURO, 5, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("513.00"), total);
    }

    /* ---------- Quilometragem ---------- */

    @Test
    @DisplayName("AL-15: quilometragem dentro da franquia (0 extra)")
    void quilometragemDentroFranquia() {
        // 3 diárias, franquia = 300 km, uso 250 km
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 3, 250, 0, TipoSeguro.SEM_SEGURO, false);
        // 3*120=360 ; sem desconto (<=2? no, 3-6 =>5%): 360-18=342
        assertEquals(new BigDecimal("342.00"), total);
    }

    @Test
    @DisplayName("AL-16: excedente 100 km (tarifa 0.80)")
    void quilometragemExcedente100() {
        // 2 diárias, franquia 200 km, uso 310 km => excedente 110 km (tarifa 1.00)
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 2, 310, 0, TipoSeguro.SEM_SEGURO, false);
        // diarias 2*120=240 ; sem desconto ; excedente 110*1.00=110
        assertEquals(new BigDecimal("350.00"), total);
    }

    @Test
    @DisplayName("AL-17: excedente 250 km (tarifa 1.00)")
    void quilometragemExcedente250() {
        // 1 diária, franquia 100 km, uso 350 km => excedente 250 km (tarifa 1.00)
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 350, 0, TipoSeguro.SEM_SEGURO, false);
        // diarias 120 ; excedente 250*1.00=250 ; total 370
        assertEquals(new BigDecimal("370.00"), total);
    }

    @Test
    @DisplayName("AL-18: excedente 400 km (tarifa 1.50)")
    void quilometragemExcedente400() {
        // 1 diária, franquia 100 km, uso 600 km => excedente 500 km (tarifa 1.50)
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 600, 0, TipoSeguro.SEM_SEGURO, false);
        // 120 + 500*1.5 = 120 + 750 = 870
        assertEquals(new BigDecimal("870.00"), total);
    }

    /* ---------- Seguro ---------- */

    @Test
    @DisplayName("AL-19: sem seguro não adiciona custo")
    void semSeguro() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("120.00"), total);
    }

    @Test
    @DisplayName("AL-20: seguro básico R$25 por diária")
    void seguroBasico() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 2, 0, 0, TipoSeguro.BASICO, false);
        // 2*120=240 ; seguro 2*25=50 ; total 290
        assertEquals(new BigDecimal("290.00"), total);
    }

    @Test
    @DisplayName("AL-21: seguro completo R$45 por diária")
    void seguroCompleto() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 3, 0, 0, TipoSeguro.COMPLETO, false);
        // 3*120=360 ; seguro 3*45=135 ; total 495
        assertEquals(new BigDecimal("477.00"), total);
    }

    /* ---------- Atraso ---------- */

    @Test
    @DisplayName("AL-19: atraso 0h isento")
    void atrasoZero() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("120.00"), total);
    }

    @Test
    @DisplayName("AL-20: atraso 2h cobra 20% da diária por hora")
    void atrasoDuasHoras() {
        // 1 diária 120 ; 2h => 120*0.20*2 = 48 ; total 168
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 2, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("168.00"), total);
    }

    @Test
    @DisplayName("AL-21: atraso 4h cobra uma diária inteira")
    void atrasoQuatroHoras() {
        // 1 diária 120 ; atraso >=4 => +120 ; total 240
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 4, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("240.00"), total);
    }

    /* ---------- Combinação completa (AL-22) ---------- */

    @Test
    @DisplayName("Combinação de todos os fatores")
    void combinacaoCompleta() {
        // Dados:
        // categoria SUV (280), 8 diárias, nível OURO, sem atraso anterior,
        // quilometragem 1200 km, seguro COMPLETO, atraso 3h.
        // Cálculos passo a passo:
        // Valor bruto diárias: 8*280 = 2240
        // Desconto duração (7-14) 10% => 224
        // Valor após desconto duração: 2016
        // Fidelidade OURO (>=5 e sem atraso) 10% => 201.60
        // Valor final diárias: 1814.40
        // Franquia: 8*100 = 800 km, excedente = 400 km -> tarifa 1.50
        // Custo quilometragem: 400*1.5 = 600
        // Seguro: 8*45 = 360
        // Atraso 3h => 20% da diária por hora: 280*0.20*3 = 168
        // Total = 1814.40 + 600 + 360 + 168 = 2942.40
        BigDecimal total = calc.calcularCustoLocacao(
                CategoriaVeiculo.SUV,
                NivelCliente.OURO,
                8,
                1200,
                3,
                TipoSeguro.COMPLETO,
                false);
        assertEquals(new BigDecimal("2942.40"), total);
    }

    /* ---------- Teste de overflow da franquia (long) ---------- */

    @Test
    @DisplayName("Franquia com número de diárias alto não causa overflow")
    void franquiaLongOverflow() {
        int diarias = 30_000; // 100L * diarias = 3,000,000 km, fits in long
        // quilometragem exatamente na franquia
        int km = 100 * diarias;
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, diarias, km, 0, TipoSeguro.SEM_SEGURO, false);
        // Desconto 15% (diarias >=15)
        BigDecimal bruto = new BigDecimal("120").multiply(BigDecimal.valueOf(diarias));
        BigDecimal desconto = bruto.multiply(new BigDecimal("0.15"));
        BigDecimal esperado = bruto.subtract(desconto);
        assertEquals(esperado.setScale(2, java.math.RoundingMode.HALF_UP), total);
    }
}