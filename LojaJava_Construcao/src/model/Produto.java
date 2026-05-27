package model;

// ============================================================
// CLASSE: Produto
// Representa um produto do depósito de material de construção.
// Cada instância corresponde a um item do catálogo, como
// sacos de cimento, ferramentas, tintas, tubos, etc.
// ============================================================

public class Produto {

    // --------------------------------------------------------
    // SEÇÃO 1 — CONTADOR AUTOMÁTICO DE ID
    // Variável estática compartilhada por todos os objetos.
    // Garante que cada produto receba um ID único e crescente.
    // --------------------------------------------------------
    private static int contadorId = 1;

    // --------------------------------------------------------
    // SEÇÃO 2 — ATRIBUTOS DO PRODUTO
    // Armazenam as informações de cada item do estoque.
    // Categoria ex: Cimento, Ferramentas, Tintas, Hidráulica,
    // Elétrica, Alvenaria, Acabamento, Segurança.
    // --------------------------------------------------------
    private int    id;
    private String nome;
    private double preco;
    private int    quantidade;
    private String categoria;

    // --------------------------------------------------------
    // SEÇÃO 3 — CONSTRUTOR
    // Cria um novo produto atribuindo automaticamente o ID.
    // O nome, preço, quantidade e categoria são passados
    // como parâmetros pelo código que instancia o produto.
    // --------------------------------------------------------
    public Produto(String nome, double preco, int quantidade, String categoria) {
        this.id         = contadorId++;
        this.nome       = nome;
        this.preco      = preco;
        this.quantidade = quantidade;
        this.categoria  = categoria;
    }

    // --------------------------------------------------------
    // SEÇÃO 4 — EXIBIÇÃO FORMATADA
    // Retorna uma linha formatada para exibir o produto
    // na interface, com ID, nome, preço, quantidade e
    // categoria alinhados em colunas.
    // --------------------------------------------------------
    public String exibirDados() {
        return String.format("[%d] %-30s | R$ %8.2f | Qtd: %3d | %s",
                id, nome, preco, quantidade, categoria);
    }

    // --------------------------------------------------------
    // SEÇÃO 5 — GETTERS E SETTERS
    // Métodos de acesso e modificação dos atributos privados.
    // Seguem o princípio de encapsulamento (POO).
    // --------------------------------------------------------
    public int    getId()                      { return id; }
    public String getNome()                    { return nome; }
    public void   setNome(String nome)         { this.nome = nome; }
    public double getPreco()                   { return preco; }
    public void   setPreco(double preco)       { this.preco = preco; }
    public int    getQuantidade()              { return quantidade; }
    public void   setQuantidade(int q)         { this.quantidade = q; }
    public String getCategoria()               { return categoria; }
    public void   setCategoria(String c)       { this.categoria = c; }
}
