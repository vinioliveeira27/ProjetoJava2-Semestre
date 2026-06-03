package model;

public class Produto {

    
    
    
    
    
    private static int contadorId = 1;

    
    
    
    
    
    
    private int    id;
    private String nome;
    private double preco;
    private int    quantidade;
    private String categoria;

    
    
    
    
    
    
    public Produto(String nome, double preco, int quantidade, String categoria) {
        this.id         = contadorId++;
        this.nome       = nome;
        this.preco      = preco;
        this.quantidade = quantidade;
        this.categoria  = categoria;
    }

    
    
    
    
    
    
    public String exibirDados() {
        return String.format("[%d] %-30s | R$ %8.2f | Qtd: %3d | %s",
                id, nome, preco, quantidade, categoria);
    }

    
    
    
    
    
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
