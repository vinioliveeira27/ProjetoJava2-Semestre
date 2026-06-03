package service;

import model.Cliente;
import java.util.ArrayList;
import java.util.List;

public class ClienteService {

    
    
    
    
    
    private List<Cliente> clientes = new ArrayList<>();

    
    
    
    
    
    public void cadastrarCliente(Cliente c) {
        clientes.add(c);
    }

    
    
    
    
    
    
    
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
