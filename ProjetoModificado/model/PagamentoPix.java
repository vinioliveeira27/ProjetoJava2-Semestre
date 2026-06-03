package model;

import interfaces.Pagavel;

public class PagamentoPix implements Pagavel {

    
    
    
    
    
    private String chavePix;

    
    
    
    
    public PagamentoPix(String chavePix) {
        this.chavePix = chavePix;
    }

    
    
    
    
    
    
    
    @Override
    public void processarPagamento(double valor) {
        System.out.println("\n  [PIX] Gerando QR Code...");
        System.out.println("  Chave PIX:  " + chavePix);
        System.out.printf ("  Valor:      R$ %.2f%n", valor);
        System.out.println("  ✓ Pagamento via PIX aprovado!");
    }

    @Override
    public String getNomePagamento() {
        return "PIX";
    }
}
