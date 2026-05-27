package model;

import interfaces.Pagavel;

// ============================================================
// CLASSE: PagamentoPix (implements Pagavel)
// Implementa o pagamento via PIX para compras no depósito.
// O cliente informa a chave PIX (CPF, e-mail ou telefone)
// e o sistema simula a geração de um QR Code para pagamento.
// ============================================================

public class PagamentoPix implements Pagavel {

    // --------------------------------------------------------
    // SEÇÃO 1 — ATRIBUTO
    // chavePix: identifica a conta destino do pagamento.
    // Pode ser CPF, CNPJ, e-mail, telefone ou chave aleatória.
    // --------------------------------------------------------
    private String chavePix;

    // --------------------------------------------------------
    // SEÇÃO 2 — CONSTRUTOR
    // Recebe a chave PIX informada pelo cliente.
    // --------------------------------------------------------
    public PagamentoPix(String chavePix) {
        this.chavePix = chavePix;
    }

    // --------------------------------------------------------
    // SEÇÃO 3 — IMPLEMENTAÇÃO DA INTERFACE Pagavel
    // processarPagamento(): exibe a simulação do PIX com
    // a chave e o valor a ser pago pelo material.
    // getNomePagamento(): retorna o nome formatado para
    // exibição no resumo do pedido.
    // --------------------------------------------------------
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
