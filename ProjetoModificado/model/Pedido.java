package model;

import java.util.ArrayList;
import java.util.List;

public class Pedido {

    
    
    
    
    
    private static int contadorPedido = 1000;

    
    
    
    
    
    
    
    
    
    private int               numeroPedido;
    private Cliente           cliente;
    private List<ItemCarrinho> itens;
    private String            formaPagamento;
    private double            total;
    private String            status;

    
    
    
    
    
    public Pedido(Cliente cliente, List<ItemCarrinho> itens, String formaPagamento) {
        this.numeroPedido   = contadorPedido++;
        this.cliente        = cliente;
        this.itens          = new ArrayList<>(itens);
        this.formaPagamento = formaPagamento;
        this.status         = "CONFIRMADO";
        calcularTotal();
    }

    
    
    
    
    
    private void calcularTotal() {
        total = 0;
        for (ItemCarrinho item : itens) {
            total += item.getSubtotal();
        }
    }

    
    
    
    
    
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

    
    
    
    
    
    public int                getNumeroPedido()          { return numeroPedido; }
    public Cliente            getCliente()               { return cliente; }
    public List<ItemCarrinho> getItens()                 { return itens; }
    public String             getFormaPagamento()        { return formaPagamento; }
    public double             getTotal()                 { return total; }
    public String             getStatus()                { return status; }
    public void               setStatus(String status)   { this.status = status; }
}
