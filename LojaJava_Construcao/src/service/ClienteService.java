package service;

import model.Cliente;
import java.util.ArrayList;
import java.util.List;

// ============================================================
// CLASSE: ClienteService
// Camada de serviço responsável por gerenciar os clientes
// cadastrados no Depósito Mão na Massa.
// Centraliza as operações de cadastro, consulta e validação,
// separando a lógica de negócio da interface (LojaApp).
// ============================================================

public class ClienteService {

    // --------------------------------------------------------
    // SEÇÃO 1 — REPOSITÓRIO EM MEMÓRIA
    // Lista que armazena todos os clientes cadastrados
    // durante a execução do sistema.
    // --------------------------------------------------------
    private List<Cliente> clientes = new ArrayList<>();

    // --------------------------------------------------------
    // SEÇÃO 2 — CADASTRO
    // Adiciona um novo cliente à lista de cadastrados.
    // Chamado após validação do CPF duplicado.
    // --------------------------------------------------------
    public void cadastrarCliente(Cliente c) {
        clientes.add(c);
    }

    // --------------------------------------------------------
    // SEÇÃO 3 — CONSULTAS
    // listarClientes(): retorna todos os clientes (para ADM).
    // buscarPorCpf(): localiza um cliente pelo CPF,
    //   usado no login e na verificação de duplicidade.
    // cpfExiste(): verificação rápida de CPF já cadastrado.
    // --------------------------------------------------------
    public List<Cliente> listarClientes() {
        return clientes;
    }

    public Cliente buscarPorCpf(String cpf) {
        for (Cliente c : clientes) {
            if (c.getCpf().equals(cpf)) return c;
        }
        return null;
    }

    public boolean cpfExiste(String cpf) {
        return buscarPorCpf(cpf) != null;
    }
}
