package model;

import interfaces.Pagavel;

public class PagamentoCartao implements Pagavel {

    
    
    
    
    
    
    private String tipoCartao;
    private int    parcelas;

    
    
    
    
    
    public PagamentoCartao(String tipoCartao, int parcelas) {
        this.tipoCartao = tipoCartao;
        this.parcelas   = parcelas;
    }

    
    
    
    
    
    
    
    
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
