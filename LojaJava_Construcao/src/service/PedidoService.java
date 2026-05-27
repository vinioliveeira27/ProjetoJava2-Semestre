package service;

import model.Cliente;
import model.ItemCarrinho;
import model.Pedido;

import java.util.ArrayList;
import java.util.List;

// ============================================================
// CLASSE: PedidoService
// Camada de serviço que gerencia os pedidos realizados
// no Depósito Mão na Massa.
// Cria, armazena e consulta pedidos, separando essa lógica
// da interface gráfica (LojaApp).
// ============================================================

public class PedidoService {

    // --------------------------------------------------------
    // SEÇÃO 1 — REPOSITÓRIO EM MEMÓRIA
    // Armazena todos os pedidos gerados na sessão.
    // --------------------------------------------------------
    private List<Pedido> pedidos = new ArrayList<>();

    // --------------------------------------------------------
    // SEÇÃO 2 — CRIAÇÃO DE PEDIDO
    // Instancia um novo Pedido com os dados do cliente,
    // itens do carrinho e forma de pagamento.
    // Adiciona na lista e retorna o pedido criado para
    // que a interface possa exibir o resumo.
    // --------------------------------------------------------
    public Pedido criarPedido(Cliente cliente, List<ItemCarrinho> carrinho, String formaPagamento) {
        Pedido pedido = new Pedido(cliente, carrinho, formaPagamento);
        pedidos.add(pedido);
        return pedido;
    }

    // --------------------------------------------------------
    // SEÇÃO 3 — CONSULTAS
    // listarPedidos(): todos os pedidos (para ADM).
    // buscarPedidosPorCliente(): filtra os pedidos de um
    //   cliente específico pelo CPF.
    // --------------------------------------------------------
    public List<Pedido> listarPedidos() {
        return pedidos;
    }

    public List<Pedido> buscarPedidosPorCliente(String cpf) {
        List<Pedido> resultado = new ArrayList<>();
        for (Pedido p : pedidos) {
            if (p.getCliente().getCpf().equals(cpf)) resultado.add(p);
        }
        return resultado;
    }
}
