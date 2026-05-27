package model;

import java.util.ArrayList;
import java.util.List;

// ============================================================
// CLASSE: Pedido
// Registra uma compra realizada no Depósito Mão na Massa.
// Agrupa o cliente, os itens comprados, a forma de pagamento
// e o status da entrega. Cada pedido recebe um número único.
// ============================================================

public class Pedido {

    // --------------------------------------------------------
    // SEÇÃO 1 — CONTADOR DE NÚMERO DE PEDIDO
    // Começa em 1000 para dar aparência profissional ao número
    // do pedido (ex: #1000, #1001...).
    // --------------------------------------------------------
    private static int contadorPedido = 1000;

    // --------------------------------------------------------
    // SEÇÃO 2 — ATRIBUTOS DO PEDIDO
    // numeroPedido: identificador único gerado automaticamente.
    // cliente: quem fez a compra (para entrega).
    // itens: lista de produtos comprados com suas quantidades.
    // formaPagamento: PIX, Cartão de Crédito ou Débito.
    // total: valor calculado a partir dos itens.
    // status: estado atual ("CONFIRMADO", "EM SEPARAÇÃO", etc.)
    // --------------------------------------------------------
    private int               numeroPedido;
    private Cliente           cliente;
    private List<ItemCarrinho> itens;
    private String            formaPagamento;
    private double            total;
    private String            status;

    // --------------------------------------------------------
    // SEÇÃO 3 — CONSTRUTOR
    // Gera o número do pedido, copia a lista de itens
    // (evitando referência compartilhada) e calcula o total.
    // --------------------------------------------------------
    public Pedido(Cliente cliente, List<ItemCarrinho> itens, String formaPagamento) {
        this.numeroPedido   = contadorPedido++;
        this.cliente        = cliente;
        this.itens          = new ArrayList<>(itens);
        this.formaPagamento = formaPagamento;
        this.status         = "CONFIRMADO";
        calcularTotal();
    }

    // --------------------------------------------------------
    // SEÇÃO 4 — CÁLCULO DO TOTAL
    // Soma o subtotal de todos os itens do pedido.
    // Chamado internamente no construtor.
    // --------------------------------------------------------
    private void calcularTotal() {
        total = 0;
        for (ItemCarrinho item : itens) {
            total += item.getSubtotal();
        }
    }

    // --------------------------------------------------------
    // SEÇÃO 5 — EXIBIÇÃO DO RESUMO DO PEDIDO
    // Monta um recibo formatado com borda, dados do cliente,
    // itens comprados, total, pagamento e status.
    // --------------------------------------------------------
    public String exibirResumo() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n╔══════════════════════════════════════════════╗");
        sb.append("\n║     🧱 RESUMO DO PEDIDO #").append(numeroPedido).append("             ║");
        sb.append("\n╠══════════════════════════════════════════════╣");
        sb.append("\n║ Cliente:  ").append(cliente.getNome());
        sb.append("\n║ Entrega:  ").append(cliente.getEnderecoCompleto());
        sb.append("\n╠══════════════════════════════════════════════╣");
        sb.append("\n║ MATERIAIS COMPRADOS:");
        for (ItemCarrinho item : itens) {
            sb.append("\n║   ").append(item.exibir());
        }
        sb.append("\n╠══════════════════════════════════════════════╣");
        sb.append(String.format("\n║ TOTAL:      R$ %.2f", total));
        sb.append("\n║ Pagamento:  ").append(formaPagamento);
        sb.append("\n║ Status:     ").append(status);
        sb.append("\n╚══════════════════════════════════════════════╝");
        return sb.toString();
    }

    // --------------------------------------------------------
    // SEÇÃO 6 — GETTERS E SETTERS
    // O status pode ser alterado conforme o andamento
    // da separação e entrega do material.
    // --------------------------------------------------------
    public int                getNumeroPedido()          { return numeroPedido; }
    public Cliente            getCliente()               { return cliente; }
    public List<ItemCarrinho> getItens()                 { return itens; }
    public String             getFormaPagamento()        { return formaPagamento; }
    public double             getTotal()                 { return total; }
    public String             getStatus()                { return status; }
    public void               setStatus(String status)   { this.status = status; }
}
