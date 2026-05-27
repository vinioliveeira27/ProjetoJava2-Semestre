package exception;

// ============================================================
// EXCEÇÃO: CarrinhoVazioException
// Lançada quando o cliente tenta finalizar a compra sem
// ter adicionado nenhum material ao carrinho.
// ============================================================
public class CarrinhoVazioException extends Exception {
    public CarrinhoVazioException() {
        super("O carrinho está vazio. Adicione materiais antes de finalizar.");
    }
}
