package model;

// ============================================================
// CLASSE: Cliente (extends Pessoa)
// Representa um cliente do Depósito Mão na Massa.
// Herda os dados básicos de Pessoa e adiciona o endereço
// de entrega — essencial para obras e reformas.
// ============================================================

public class Cliente extends Pessoa {

    // --------------------------------------------------------
    // SEÇÃO 1 — ATRIBUTOS DE ENDEREÇO
    // Armazenam o local de entrega dos materiais de construção.
    // Podem ser atualizados na hora de finalizar o pedido.
    // --------------------------------------------------------
    private String bairro;
    private String rua;
    private String numero;

    // --------------------------------------------------------
    // SEÇÃO 2 — CONSTRUTOR
    // Chama o construtor da superclasse (Pessoa) com os dados
    // básicos e inicializa os campos de endereço.
    // --------------------------------------------------------
    public Cliente(String nome, String email, String cpf, String telefone,
                   String bairro, String rua, String numero) {
        super(nome, email, cpf, telefone);
        this.bairro = bairro;
        this.rua    = rua;
        this.numero = numero;
    }

    // --------------------------------------------------------
    // SEÇÃO 3 — IMPLEMENTAÇÃO DO MÉTODO ABSTRATO
    // Sobrescreve exibirDados() de Pessoa (polimorfismo).
    // Exibe os dados completos do cliente, incluindo o
    // endereço de entrega dos materiais.
    // --------------------------------------------------------
    @Override
    public String exibirDados() {
        return "=== CLIENTE ===" +
               "\nNome:      " + getNome() +
               "\nEmail:     " + getEmail() +
               "\nCPF:       " + getCpf() +
               "\nTelefone:  " + getTelefone() +
               "\nEndereço:  " + rua + ", " + numero + " - " + bairro;
    }

    // --------------------------------------------------------
    // SEÇÃO 4 — MÉTODO AUXILIAR
    // Retorna o endereço completo em uma única String,
    // usado no resumo do pedido de entrega de materiais.
    // --------------------------------------------------------
    public String getEnderecoCompleto() {
        return rua + ", " + numero + " - " + bairro;
    }

    // --------------------------------------------------------
    // SEÇÃO 5 — GETTERS E SETTERS DE ENDEREÇO
    // Permitem atualizar o endereço de entrega durante
    // o processo de compra, se o cliente precisar.
    // --------------------------------------------------------
    public String getBairro()           { return bairro; }
    public void   setBairro(String b)   { this.bairro = b; }
    public String getRua()              { return rua; }
    public void   setRua(String r)      { this.rua = r; }
    public String getNumero()           { return numero; }
    public void   setNumero(String n)   { this.numero = n; }
}
