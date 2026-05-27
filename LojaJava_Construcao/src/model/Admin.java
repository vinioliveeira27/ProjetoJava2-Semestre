package model;

// ============================================================
// CLASSE: Admin (extends Pessoa)
// Representa um funcionário administrador do depósito.
// Herda os dados de Pessoa e adiciona o cargo do funcionário.
// Tem acesso ao painel de gestão de estoque e pedidos.
// ============================================================

public class Admin extends Pessoa {

    // --------------------------------------------------------
    // SEÇÃO 1 — ATRIBUTO ESPECÍFICO
    // Cargo do funcionário dentro do depósito.
    // Ex: "Gerente de Estoque", "Supervisor", "Atendente".
    // --------------------------------------------------------
    private String cargo;

    // --------------------------------------------------------
    // SEÇÃO 2 — CONSTRUTOR
    // Inicializa os dados herdados de Pessoa e o cargo.
    // --------------------------------------------------------
    public Admin(String nome, String email, String cpf, String telefone, String cargo) {
        super(nome, email, cpf, telefone);
        this.cargo = cargo;
    }

    // --------------------------------------------------------
    // SEÇÃO 3 — IMPLEMENTAÇÃO DO MÉTODO ABSTRATO
    // Sobrescreve exibirDados() de Pessoa (polimorfismo).
    // Exibe os dados do administrador, incluindo o cargo.
    // --------------------------------------------------------
    @Override
    public String exibirDados() {
        return "=== ADMINISTRADOR ===" +
               "\nNome:  " + getNome() +
               "\nEmail: " + getEmail() +
               "\nCargo: " + cargo;
    }

    // --------------------------------------------------------
    // SEÇÃO 4 — GETTER E SETTER DO CARGO
    // Permite consultar e atualizar o cargo do funcionário.
    // --------------------------------------------------------
    public String getCargo()             { return cargo; }
    public void   setCargo(String cargo) { this.cargo = cargo; }
}
