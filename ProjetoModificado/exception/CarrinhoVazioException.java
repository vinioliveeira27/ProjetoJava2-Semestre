package exception;

public class CarrinhoVazioException extends Exception {
    public CarrinhoVazioException() {
        super("O carrinho está vazio. Adicione materiais antes de finalizar.");
    }
}
