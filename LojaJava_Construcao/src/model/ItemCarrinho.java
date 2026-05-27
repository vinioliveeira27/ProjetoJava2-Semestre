package model;

// ============================================================
// CLASSE: ItemCarrinho
// Representa um produto adicionado ao carrinho de compras.
// Associa um Produto a uma quantidade desejada pelo cliente.
// O subtotal é calculado automaticamente (preço × quantidade).
// ============================================================

public class ItemCarrinho {

    // --------------------------------------------------------
    // SEÇÃO 1 — ATRIBUTOS
    // produto: referência ao objeto Produto escolhido.
    // quantidade: quantas unidades o cliente quer comprar.
    // --------------------------------------------------------
    private Produto produto;
    private int     quantidade;

    // --------------------------------------------------------
    // SEÇÃO 2 — CONSTRUTOR
    // Vincula um produto a uma quantidade no carrinho.
    // --------------------------------------------------------
    public ItemCarrinho(Produto produto, int quantidade) {
        this.produto    = produto;
        this.quantidade = quantidade;
    }

    // --------------------------------------------------------
    // SEÇÃO 3 — CÁLCULO DO SUBTOTAL
    // Retorna o valor total deste item: preço × quantidade.
    // Usado para calcular o total do pedido.
    // --------------------------------------------------------
    public double getSubtotal() {
        return produto.getPreco() * quantidade;
    }

    // --------------------------------------------------------
    // SEÇÃO 4 — EXIBIÇÃO FORMATADA
    // Retorna uma linha formatada com nome do produto,
    // preço unitário, quantidade e subtotal.
    // --------------------------------------------------------
    public String exibir() {
        return String.format("%-30s | R$ %8.2f x %2d = R$ %.2f",
                produto.getNome(), produto.getPreco(), quantidade, getSubtotal());
    }

    // --------------------------------------------------------
    // SEÇÃO 5 — GETTERS E SETTERS
    // A quantidade pode ser alterada se o cliente quiser
    // comprar mais do mesmo produto (já no carrinho).
    // --------------------------------------------------------
    public Produto getProduto()          { return produto; }
    public int     getQuantidade()       { return quantidade; }
    public void    setQuantidade(int q)  { this.quantidade = q; }
}
