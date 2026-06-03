package exception;

public class EstoqueInsuficienteException extends Exception {
    public EstoqueInsuficienteException(String produto, int disponivel) {
        super("Estoque insuficiente para \"" + produto + "\". Disponível: " + disponivel);
    }
}
