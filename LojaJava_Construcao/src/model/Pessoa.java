package model;

// ============================================================
// CLASSE ABSTRATA: Pessoa
// Define a estrutura comum para todas as pessoas do sistema:
// clientes e administradores do depósito de construção.
// Por ser abstrata, não pode ser instanciada diretamente —
// serve como molde para Cliente e Admin.
// ============================================================

public abstract class Pessoa {

    // --------------------------------------------------------
    // SEÇÃO 1 — ATRIBUTOS COMUNS
    // Campos presentes tanto em clientes quanto em admins.
    // O acesso é feito via getters/setters (encapsulamento).
    // --------------------------------------------------------
    private String nome;
    private String email;
    private String cpf;
    private String telefone;

    // --------------------------------------------------------
    // SEÇÃO 2 — CONSTRUTOR
    // Inicializa os dados básicos de qualquer pessoa.
    // Chamado pelas subclasses via super(...).
    // --------------------------------------------------------
    public Pessoa(String nome, String email, String cpf, String telefone) {
        this.nome     = nome;
        this.email    = email;
        this.cpf      = cpf;
        this.telefone = telefone;
    }

    // --------------------------------------------------------
    // SEÇÃO 3 — MÉTODO ABSTRATO (POLIMORFISMO)
    // Cada subclasse deve implementar sua própria versão de
    // exibirDados(), personalizada para o tipo de pessoa.
    // Isso é polimorfismo — mesmo nome, comportamentos diferentes.
    // --------------------------------------------------------
    public abstract String exibirDados();

    // --------------------------------------------------------
    // SEÇÃO 4 — GETTERS E SETTERS
    // Permitem ler e alterar os dados sem acessar
    // os atributos diretamente de fora da classe.
    // --------------------------------------------------------
    public String getNome()                    { return nome; }
    public void   setNome(String nome)         { this.nome = nome; }
    public String getEmail()                   { return email; }
    public void   setEmail(String email)       { this.email = email; }
    public String getCpf()                     { return cpf; }
    public void   setCpf(String cpf)           { this.cpf = cpf; }
    public String getTelefone()                { return telefone; }
    public void   setTelefone(String telefone) { this.telefone = telefone; }
}
