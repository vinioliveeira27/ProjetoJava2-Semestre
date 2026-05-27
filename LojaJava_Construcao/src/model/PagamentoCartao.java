package model;

import interfaces.Pagavel;

// ============================================================
// CLASSE: PagamentoCartao (implements Pagavel)
// Implementa pagamento com cartão de crédito ou débito.
// No crédito, permite parcelamento em até 12x — útil para
// compras de materiais de construção de maior valor.
// ============================================================

public class PagamentoCartao implements Pagavel {

    // --------------------------------------------------------
    // SEÇÃO 1 — ATRIBUTOS
    // tipoCartao: "CRÉDITO" ou "DÉBITO".
    // parcelas: número de parcelas (só aplicável no crédito).
    //           No débito, sempre será 1.
    // --------------------------------------------------------
    private String tipoCartao;
    private int    parcelas;

    // --------------------------------------------------------
    // SEÇÃO 2 — CONSTRUTOR
    // Recebe o tipo do cartão e o número de parcelas.
    // Para débito, parcelas deve ser passado como 1.
    // --------------------------------------------------------
    public PagamentoCartao(String tipoCartao, int parcelas) {
        this.tipoCartao = tipoCartao;
        this.parcelas   = parcelas;
    }

    // --------------------------------------------------------
    // SEÇÃO 3 — IMPLEMENTAÇÃO DA INTERFACE Pagavel
    // processarPagamento(): simula a aprovação do cartão.
    //   No crédito parcelado, exibe o valor de cada parcela.
    //   No débito ou crédito à vista, exibe o total direto.
    // getNomePagamento(): retorna descrição formatada, ex:
    //   "Cartão CRÉDITO (3x)" ou "Cartão DÉBITO".
    // --------------------------------------------------------
    @Override
    public void processarPagamento(double valor) {
        System.out.println("\n  [CARTÃO] Processando " + tipoCartao + "...");
        if (tipoCartao.equalsIgnoreCase("CRÉDITO") && parcelas > 1) {
            double parcela = valor / parcelas;
            System.out.printf("  Valor total:   R$ %.2f%n", valor);
            System.out.printf("  Parcelado em:  %dx de R$ %.2f%n", parcelas, parcela);
        } else {
            System.out.printf("  Valor:         R$ %.2f%n", valor);
        }
        System.out.println("  ✓ Pagamento via Cartão aprovado!");
    }

    @Override
    public String getNomePagamento() {
        return "Cartão " + tipoCartao + (parcelas > 1 ? " (" + parcelas + "x)" : "");
    }
}
