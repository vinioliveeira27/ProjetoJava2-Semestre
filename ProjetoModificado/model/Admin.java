package model;

public class Admin extends Pessoa {

    
    
    
    
    
    private String cargo;

    
    
    
    
    public Admin(String nome, String email, String cpf, String telefone, String cargo) {
        super(nome, email, cpf, telefone);
        this.cargo = cargo;
    }

    
    
    
    
    
    @Override
    public String exibirDados() {
        return "=== ADMINISTRADOR ===" +
               "\nNome:  " + getNome() +
               "\nEmail: " + getEmail() +
               "\nCargo: " + cargo;
    }

    
    
    
    
    public String getCargo()             { return cargo; }
    public void   setCargo(String cargo) { this.cargo = cargo; }
}
