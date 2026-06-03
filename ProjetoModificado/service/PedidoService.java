package service;

import model.Cliente;
import model.ItemCarrinho;
import model.Pedido;

import java.util.ArrayList;
import java.util.List;

public class PedidoService {

    
    
    
    
    private List<Pedido> pedidos = new ArrayList<>();

    
    
    
    
    
    
    
    public Pedido criarPedido(Cliente cliente, List<ItemCarrinho> carrinho, String formaPagamento) {
        Pedido pedido = new Pedido(cliente, carrinho, formaPagamento);
        pedidos.add(pedido);
        return pedido;
    }

    
    
    
    
    
    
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
