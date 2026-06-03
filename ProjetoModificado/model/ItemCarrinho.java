package model;

public class ItemCarrinho {

    
    
    
    
    
    private Produto produto;
    private int     quantidade;

    
    
    
    
    public ItemCarrinho(Produto produto, int quantidade) {
        this.produto    = produto;
        this.quantidade = quantidade;
    }

    
    
    
    
    
    public double getSubtotal() {
        return produto.getPreco() * quantidade;
    }

    
    
    
    
    
    public String exibir() {
        return String.format("%-30s | R$ %8.2f x %2d = R$ %.2f",
                produto.getNome(), produto.getPreco(), quantidade, getSubtotal());
    }

    
    
    
    
    
    public Produto getProduto()          { return produto; }
    public int     getQuantidade()       { return quantidade; }
    public void    setQuantidade(int q)  { this.quantidade = q; }
}
