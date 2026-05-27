package exception;

// ============================================================
// EXCEÇÃO: LoginInvalidoException
// Lançada quando o CPF ou e-mail informados no login
// não correspondem a nenhum cliente cadastrado, ou quando
// as credenciais do administrador estão incorretas.
// ============================================================
public class LoginInvalidoException extends Exception {
    public LoginInvalidoException() {
        super("Usuário ou senha inválidos. Acesso negado.");
    }
}
