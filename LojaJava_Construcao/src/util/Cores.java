package util;

// ============================================================
// CLASSE UTILITÁRIA: Cores
// Fornece constantes e métodos estáticos para colorir textos
// no terminal usando códigos ANSI.
// Usado para destacar mensagens de sucesso, erro, alertas e
// títulos no console do Depósito Mão na Massa.
// ============================================================

public class Cores {

    // --------------------------------------------------------
    // SEÇÃO 1 — CONSTANTES DE COR (ANSI ESCAPE CODES)
    // Cada constante é uma sequência de escape que o terminal
    // interpreta como uma cor. RESET volta ao padrão.
    // --------------------------------------------------------
    public static final String RESET    = "\u001B[0m";
    public static final String BOLD     = "\u001B[1m";
    public static final String VERDE    = "\u001B[32m";   // sucesso
    public static final String AMARELO  = "\u001B[33m";   // atenção
    public static final String AZUL     = "\u001B[34m";   // informação
    public static final String CIANO    = "\u001B[36m";   // destaque
    public static final String VERMELHO = "\u001B[31m";   // erro
    public static final String BRANCO   = "\u001B[37m";   // texto normal
    public static final String LARANJA  = "\u001B[38;5;208m"; // alerta

    // --------------------------------------------------------
    // SEÇÃO 2 — MÉTODOS DE ATALHO
    // Envolvem a string com a cor e o RESET automaticamente,
    // evitando que a cor "vaze" para o restante do texto.
    // --------------------------------------------------------
    public static String verde(String s)    { return VERDE    + s + RESET; }
    public static String amarelo(String s)  { return AMARELO  + s + RESET; }
    public static String azul(String s)     { return AZUL     + s + RESET; }
    public static String ciano(String s)    { return CIANO    + s + RESET; }
    public static String vermelho(String s) { return VERMELHO + s + RESET; }
    public static String laranja(String s)  { return LARANJA  + s + RESET; }
    public static String negrito(String s)  { return BOLD     + s + RESET; }
}
