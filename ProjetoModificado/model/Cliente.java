package model;

public class Cliente extends Pessoa {

    
    
    
    
    
    private String bairro;
    private String rua;
    private String numero;

    
    
    
    
    
    public Cliente(String nome, String email, String cpf, String telefone,
                   String bairro, String rua, String numero) {
        super(nome, email, cpf, telefone);
        this.bairro = bairro;
        this.rua    = rua;
        this.numero = numero;
    }

    
    
    
    
    
    
    @Override
    public String exibirDados() {
        return "=== CLIENTE ===" +
               "\nNome:      " + getNome() +
               "\nEmail:     " + getEmail() +
               "\nCPF:       " + getCpf() +
               "\nTelefone:  " + getTelefone() +
               "\nEndereço:  " + rua + ", " + numero + " - " + bairro;
    }

    
    
    
    
    
    public String getEnderecoCompleto() {
        return rua + ", " + numero + " - " + bairro;
    }

    
    
    
    
    
    public String getBairro()           { return bairro; }
    public void   setBairro(String b)   { this.bairro = b; }
    public String getRua()              { return rua; }
    public void   setRua(String r)      { this.rua = r; }
    public String getNumero()           { return numero; }
    public void   setNumero(String n)   { this.numero = n; }
}
