package exception;

// ============================================================
// EXCEÇÃO: ProdutoNaoEncontradoException
// Lançada quando o ID informado não corresponde a nenhum
// produto cadastrado no estoque do depósito.
// Ex: cliente digita um ID inválido ao adicionar ao carrinho.
// ============================================================
public class ProdutoNaoEncontradoException extends Exception {
    public ProdutoNaoEncontradoException(int id) {
        super("Produto com ID " + id + " não encontrado no estoque.");
    }
}
