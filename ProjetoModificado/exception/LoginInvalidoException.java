package exception;

public class LoginInvalidoException extends Exception {
    public LoginInvalidoException() {
        super("Usuário ou senha inválidos. Acesso negado.");
    }
}
