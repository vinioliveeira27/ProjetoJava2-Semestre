package exception;

// ============================================================
// EXCEÇÃO: EstoqueInsuficienteException
// Lançada quando a quantidade solicitada pelo cliente
// ultrapassa o que há disponível no estoque do depósito.
// Ex: cliente quer 10 sacos de cimento, só há 3.
// ============================================================
public class EstoqueInsuficienteException extends Exception {
    public EstoqueInsuficienteException(String produto, int disponivel) {
        super("Estoque insuficiente para \"" + produto + "\". Disponível: " + disponivel);
    }
}
