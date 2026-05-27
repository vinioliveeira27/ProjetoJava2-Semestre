package interfaces;

// ============================================================
// INTERFACE: Pagavel
// Define o contrato que todas as formas de pagamento devem
// cumprir no sistema do Depósito Mão na Massa.
// Qualquer classe que implemente esta interface DEVE fornecer
// os dois métodos abaixo — garantindo padronização.
// ============================================================

public interface Pagavel {

    // --------------------------------------------------------
    // SEÇÃO 1 — MÉTODO DE PROCESSAMENTO
    // Executa a lógica de pagamento para o valor informado.
    // Cada implementação (PIX, Cartão) tem seu próprio
    // comportamento — isso é polimorfismo via interface.
    // --------------------------------------------------------
    void processarPagamento(double valor);

    // --------------------------------------------------------
    // SEÇÃO 2 — MÉTODO DE IDENTIFICAÇÃO
    // Retorna o nome da forma de pagamento para exibição
    // no resumo do pedido e no histórico do cliente.
    // --------------------------------------------------------
    String getNomePagamento();
}
